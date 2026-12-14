package com.santhoshveer.gotntfy

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.santhoshveer.gotntfy.data.NotificationStore
import com.santhoshveer.gotntfy.security.Sanitizer
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.time.OffsetDateTime
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import okio.ByteString
import org.json.JSONObject

class ListenerService : Service() {
    companion object {
        const val ACTION_STOP = "com.santhoshveer.gotntfy.STOP"
        const val EXTRA_OPEN_HISTORY = "open_history"
        private const val FOREGROUND_ID = 1
        private const val CHANNEL_STATUS = "gotntfy_status"
        private const val CHANNEL_ALERTS = "gotntfy_alerts"
        private const val DEDUP_PREFS = "gotntfy_dedup"
        private const val KEY_DEDUP_SCOPE = "scope"
        private const val KEY_DEDUP_IDS = "ids"
        private const val KEY_GOTIFY_LAST_ID = "gotify_last_id"
        private const val KEY_GOTIFY_BASELINE = "gotify_baseline_sec"
        private const val MAX_PAYLOAD_LEN = 16384
        private const val MAX_BACKFILL_BYTES = 262144
        private const val GOTIFY_BACKFILL_LIMIT = 50
        private const val MAX_PENDING = 32
        private const val MAX_SEEN = 256
        private val REMOTE_ID_REGEX = Regex("[A-Za-z0-9_-]{1,128}")

        val status = MutableStateFlow("Stopped")
        val running = MutableStateFlow(false)
        val received = MutableStateFlow(0L)
    }

    private val brandIcon by lazy { BitmapFactory.decodeResource(resources, R.drawable.ic_gotntfy_brand) }
    private val pending = AtomicInteger(0)
    private val alertNotificationId = AtomicInteger(0)
    private val h = Handler(Looper.getMainLooper())
    private val rng = SecureRandom()
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val deliverMutex = Mutex()
    private val cleanupExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "gotntfy-io-cleanup").apply { isDaemon = true }
    }

    private val baseClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .connectionPool(ConnectionPool(1, 2, TimeUnit.MINUTES))
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .build()

    private val wsClient = baseClient.newBuilder()
        .pingInterval(60, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private val sseClient = baseClient.newBuilder()
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private val restClient = baseClient.newBuilder()
        .callTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var activeSocket: WebSocket? = null
    @Volatile
    private var activeEventSource: EventSource? = null
    @Volatile
    private var activeNtfyTopics: Set<String> = emptySet()
    @Volatile
    private var activeGotifyAppIds: Set<Long> = emptySet()
    @Volatile
    private var destroyed = false
    private var config: Config? = null
    private var attempt = 0
    private var active = false
    private var starting = false
    private var connecting = false
    private var lastForegroundText = ""
    private val retry = Runnable { connect() }
    private val seen = LinkedHashSet<String>()
    private var cm: ConnectivityManager? = null
    private var registered = false
    private var channelsCreated = false
    private var dedupScope = ""
    private var gotifyLastId = -1L
    private var gotifyBaselineSec = 0L

    private val network = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            h.post {
                if (!destroyed && active && !connecting && activeSocket == null && activeEventSource == null && hasUsableNetwork()) {
                    h.removeCallbacks(retry)
                    connect()
                }
            }
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            ) {
                h.post {
                    if (!destroyed && active && !connecting && activeSocket == null && activeEventSource == null) {
                        h.removeCallbacks(retry)
                        connect()
                    }
                }
            }
        }

        override fun onLost(network: Network) {
            h.post {
                if (!destroyed && active && !hasUsableNetwork()) {
                    h.removeCallbacks(retry)
                    connecting = false
                    detachAndCancelTransport()
                    report("Waiting for network")
                }
            }
        }
    }

    override fun onBind(intent: Intent?) = null

    private fun hasUsableNetwork(): Boolean {
        val connectivity = cm ?: return false
        val activeNet = connectivity.activeNetwork ?: return false
        val caps = connectivity.getNetworkCapabilities(activeNet) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun ensureChannels() {
        if (channelsCreated) return
        val nm = getSystemService(NotificationManager::class.java) ?: return
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_STATUS,
                "Listener status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ALERTS,
                "Push notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                setShowBadge(true)
            }
        )
        channelsCreated = true
    }

    private fun report(s: String) {
        if (destroyed) return
        status.value = s
        if (lastForegroundText == s && channelsCreated) return
        lastForegroundText = s
        ensureChannels()
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this,
            1,
            Intent(this, ListenerService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = Notification.Builder(this, CHANNEL_STATUS)
            .setSmallIcon(R.drawable.ic_gotntfy_notification)
            .setLargeIcon(brandIcon)
            .setContentTitle("GotNtfy")
            .setContentText(s)
            .setContentIntent(open)
            .setOngoing(true)
            .addAction(Notification.Action.Builder(null, "Stop", stop).build())
            .build()
        val started = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(FOREGROUND_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING)
            } else {
                startForeground(FOREGROUND_ID, notification)
            }
            true
        }.getOrDefault(false)
        if (!started) {
            active = false
            starting = false
            connecting = false
            status.value = "Foreground service failed"
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (destroyed || active || starting) return START_NOT_STICKY
        starting = true
        lastForegroundText = ""
        report("Validating configuration")
        if (!starting) return START_NOT_STICKY
        h.removeCallbacks(retry)
        detachAndCancelTransport()

        serviceScope.launch {
            val loaded = try {
                Vault(this@ListenerService).load()
            } catch (_: Exception) {
                null
            }
            val storeCount = runCatching { NotificationStore.get(this@ListenerService).count() }.getOrDefault(0)
            NotificationStore.storedCount.value = storeCount
            val scope = if (loaded != null && loaded.validate() == null) scopeKey(loaded) else ""
            val p = getSharedPreferences(DEDUP_PREFS, MODE_PRIVATE)
            val sameScope = scope.isNotEmpty() && p.getString(KEY_DEDUP_SCOPE, "") == scope
            val dedupIds = if (sameScope) {
                p.getString(KEY_DEDUP_IDS, "").orEmpty()
                    .split(',')
                    .filter { it.isNotEmpty() }
                    .takeLast(MAX_SEEN)
            } else {
                emptyList()
            }
            val loadedGotifyLastId = if (sameScope) p.getLong(KEY_GOTIFY_LAST_ID, -1L) else -1L
            val loadedGotifyBaseline = if (sameScope) p.getLong(KEY_GOTIFY_BASELINE, 0L) else 0L

            withContext(Dispatchers.Main) {
                if (destroyed || !starting) return@withContext
                starting = false
                if (loaded == null || loaded.validate() != null) {
                    status.value = "Invalid or unavailable configuration"
                    stopSelf()
                    return@withContext
                }
                val connectivity = getSystemService(ConnectivityManager::class.java)
                if (connectivity == null) {
                    status.value = "Network monitoring failed"
                    stopSelf()
                    return@withContext
                }
                config = loaded
                dedupScope = scope
                synchronized(seen) {
                    seen.clear()
                    seen.addAll(dedupIds)
                    gotifyLastId = loadedGotifyLastId
                    gotifyBaselineSec = loadedGotifyBaseline
                }
                attempt = 0
                active = true
                running.value = true
                cm = connectivity
                if (!registered) {
                    try {
                        connectivity.registerDefaultNetworkCallback(network)
                        registered = true
                    } catch (_: Exception) {
                        active = false
                        running.value = false
                        status.value = "Network monitoring failed"
                        stopSelf()
                        return@withContext
                    }
                }
                connect()
            }
        }
        return START_NOT_STICKY
    }

    private fun detachAndCancelTransport() {
        val ws = activeSocket
        val sse = activeEventSource
        activeSocket = null
        activeEventSource = null
        if (ws == null && sse == null) return
        runCatching {
            cleanupExecutor.execute {
                runCatching { ws?.cancel() }
                runCatching { sse?.cancel() }
            }
        }
    }

    private fun scopeKey(c: Config): String {
        val topicScope = if (c.provider == "ntfy") c.parsedTopics().sorted().joinToString(",") else ""
        val appScope = if (c.provider == "gotify") c.parsedGotifyAppIds().sorted().joinToString(",") else ""
        return MessageDigest.getInstance("SHA-256")
            .digest((c.provider + "|" + c.streamMode + "|" + c.url + "|" + topicScope + "|" + appScope + "|" + c.token).toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    private fun remoteHash(provider: String, remoteId: String): String = MessageDigest.getInstance("SHA-256")
        .digest((dedupScope + "|" + provider + "|" + remoteId).toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

    private fun persistDedupStateLocked() {
        getSharedPreferences(DEDUP_PREFS, MODE_PRIVATE)
            .edit()
            .putString(KEY_DEDUP_SCOPE, dedupScope)
            .putString(KEY_DEDUP_IDS, seen.joinToString(","))
            .putLong(KEY_GOTIFY_LAST_ID, gotifyLastId)
            .putLong(KEY_GOTIFY_BASELINE, gotifyBaselineSec)
            .apply()
    }

    private fun connect() {
        val c = config ?: return
        if (destroyed || !active || connecting || activeSocket != null || activeEventSource != null) return
        if (!hasUsableNetwork()) {
            report("Waiting for network")
            return
        }
        val transportLabel = if (c.provider == "ntfy" && c.streamMode == "sse") "SSE" else "WSS"

        if (c.provider == "ntfy") {
            val topics = c.parsedTopics()
            if (topics.isEmpty()) {
                active = false
                status.value = "Invalid or unavailable configuration"
                stopSelf()
                return
            }
            activeNtfyTopics = topics.toSet()
            activeGotifyAppIds = emptySet()
            connecting = true
            openNtfyStream(c, topics, transportLabel)
            return
        }

        val appIds = c.parsedGotifyAppIds().toSet()
        activeNtfyTopics = emptySet()
        activeGotifyAppIds = appIds
        connecting = true
        report("Connecting to gotify (WSS)")
        val endpoint = try {
            c.endpoint()
        } catch (_: Exception) {
            connecting = false
            active = false
            status.value = "Invalid or unavailable configuration"
            stopSelf()
            return
        }
        if (endpoint.scheme != "https") {
            connecting = false
            active = false
            status.value = "HTTPS endpoint required"
            stopSelf()
            return
        }
        val request = Request.Builder()
            .url(endpoint)
            .header("X-Gotify-Key", c.token)
            .build()
        val connectedStatus = if (appIds.size > 1) {
            "Connected · gotify (WSS · ${appIds.size} apps)"
        } else {
            "Connected · gotify (WSS)"
        }
        connectWebSocket(c, request, connectedStatus)
    }

    private fun openNtfyStream(c: Config, topics: List<String>, transportLabel: String) {
        report("Connecting to ntfy ($transportLabel)")
        val lastSeenId = synchronized(seen) { seen.lastOrNull() }
        val endpoint = try {
            c.ntfyStreamEndpoint(topics).newBuilder().apply {
                if (lastSeenId != null) {
                    addQueryParameter("since", lastSeenId)
                }
            }.build()
        } catch (_: Exception) {
            connecting = false
            active = false
            status.value = "Invalid or unavailable configuration"
            stopSelf()
            return
        }
        if (endpoint.scheme != "https") {
            connecting = false
            active = false
            status.value = "HTTPS endpoint required"
            stopSelf()
            return
        }
        val reqBuilder = Request.Builder().url(endpoint)
        if (c.token.isNotEmpty()) {
            reqBuilder.header("Authorization", "Bearer ${c.token}")
        }
        val connectedStatus = if (topics.size > 1) {
            "Connected · ntfy ($transportLabel · ${topics.size} topics)"
        } else {
            "Connected · ntfy ($transportLabel)"
        }
        if (c.streamMode == "sse") {
            reqBuilder.header("Accept", "text/event-stream")
            connectSse(c, reqBuilder.build(), connectedStatus)
        } else {
            connectWebSocket(c, reqBuilder.build(), connectedStatus)
        }
    }

    private fun connectWebSocket(c: Config, request: Request, connectedLabel: String) {
        val ws = wsClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                h.post {
                    if (!destroyed && active && activeSocket === webSocket) {
                        connecting = false
                        attempt = 0
                        report(connectedLabel)
                    }
                }
                if (c.provider == "gotify") {
                    serviceScope.launch {
                        deliverMutex.withLock {
                            if (!destroyed && active && activeSocket === webSocket) {
                                backfillGotify(c, webSocket, connectedLabel)
                            }
                        }
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.length > MAX_PAYLOAD_LEN) {
                    runCatching { webSocket.cancel() }
                    return
                }
                if (pending.incrementAndGet() > MAX_PENDING) {
                    pending.decrementAndGet()
                    runCatching { webSocket.cancel() }
                    return
                }
                serviceScope.launch {
                    try {
                        deliverMutex.withLock {
                            if (!destroyed && active && activeSocket === webSocket) {
                                processIncomingRaw(c, text, connectedLabel)
                            }
                        }
                    } finally {
                        pending.decrementAndGet()
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                runCatching { webSocket.cancel() }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                runCatching { webSocket.close(1000, null) }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                h.post {
                    if (!destroyed && activeSocket === webSocket) {
                        connecting = false
                        reconnect()
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                val code = response?.code
                runCatching { response?.close() }
                h.post {
                    if (!destroyed && activeSocket === webSocket) {
                        connecting = false
                        handleFailure(code, t)
                    }
                }
            }
        })
        activeSocket = ws
    }

    private fun connectSse(c: Config, request: Request, connectedLabel: String) {
        val factory = EventSources.createFactory(sseClient)
        val sse = factory.newEventSource(request, object : EventSourceListener() {
            override fun onOpen(eventSource: EventSource, response: Response) {
                h.post {
                    if (!destroyed && active && activeEventSource === eventSource) {
                        connecting = false
                        attempt = 0
                        report(connectedLabel)
                    }
                }
            }

            override fun onEvent(eventSource: EventSource, id: String?, type: String?, data: String) {
                if (type == "open" || type == "keepalive") return
                if (data.length > MAX_PAYLOAD_LEN) {
                    runCatching { eventSource.cancel() }
                    return
                }
                if (pending.incrementAndGet() > MAX_PENDING) {
                    pending.decrementAndGet()
                    runCatching { eventSource.cancel() }
                    return
                }
                serviceScope.launch {
                    try {
                        deliverMutex.withLock {
                            if (!destroyed && active && activeEventSource === eventSource) {
                                processIncomingRaw(c, data, connectedLabel)
                            }
                        }
                    } finally {
                        pending.decrementAndGet()
                    }
                }
            }

            override fun onClosed(eventSource: EventSource) {
                h.post {
                    if (!destroyed && activeEventSource === eventSource) {
                        connecting = false
                        reconnect()
                    }
                }
            }

            override fun onFailure(eventSource: EventSource, t: Throwable?, response: Response?) {
                val code = response?.code
                runCatching { response?.close() }
                h.post {
                    if (!destroyed && activeEventSource === eventSource) {
                        connecting = false
                        handleFailure(code, t)
                    }
                }
            }
        })
        activeEventSource = sse
    }

    private fun readBoundedUtf8(response: Response, maxBytes: Int): String? {
        val body = response.body ?: return null
        val declaredLen = body.contentLength()
        if (declaredLen > maxBytes.toLong()) return null
        val stream = body.byteStream()
        val buffer = ByteArray(4096)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = stream.read(buffer)
            if (read == -1) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toString(Charsets.UTF_8.name())
    }

    private fun backfillGotify(c: Config, webSocket: WebSocket, connectedLabel: String) {
        if (destroyed || !active || activeSocket !== webSocket || c.provider != "gotify") return
        val currentWatermark = synchronized(seen) { gotifyLastId }
        val currentBaseline = synchronized(seen) { gotifyBaselineSec }
        val targetAppIds = activeGotifyAppIds
        val seeding = currentWatermark < 0L
        val limit = when {
            seeding -> 1
            targetAppIds.size > 1 -> 100
            else -> GOTIFY_BACKFILL_LIMIT
        }
        val url = try {
            c.gotifyMessagesEndpoint(limit)
        } catch (_: Exception) {
            return
        }
        if (url.scheme != "https") return
        val request = Request.Builder()
            .url(url)
            .header("X-Gotify-Key", c.token)
            .header("Accept", "application/json")
            .get()
            .build()
        try {
            restClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return
                val rawBody = readBoundedUtf8(response, MAX_BACKFILL_BYTES) ?: return
                val root = JSONObject(rawBody)
                val messages = root.optJSONArray("messages") ?: return

                if (seeding) {
                    var maxId = 0L
                    for (i in 0 until messages.length()) {
                        val obj = messages.optJSONObject(i) ?: continue
                        val idVal = obj.optLong("id", -1L)
                        if (idVal > maxId) maxId = idVal
                    }
                    synchronized(seen) {
                        if (gotifyLastId < 0L) {
                            gotifyLastId = maxId
                            gotifyBaselineSec = Instant.now().epochSecond
                            persistDedupStateLocked()
                        }
                    }
                    return
                }

                var maxServerId = currentWatermark
                val candidates = ArrayList<Pair<Long, JSONObject>>()
                for (i in 0 until messages.length()) {
                    val obj = messages.optJSONObject(i) ?: continue
                    val idVal = obj.optLong("id", -1L)
                    if (idVal > maxServerId) maxServerId = idVal
                    if (idVal <= 0L || idVal <= currentWatermark) continue
                    if (targetAppIds.isNotEmpty() && obj.optLong("appid", -1L) !in targetAppIds) continue
                    if (currentWatermark == 0L && currentBaseline > 0L) {
                        val rawDate = obj.optString("date", "")
                        val ts = runCatching { OffsetDateTime.parse(rawDate).toInstant() }
                            .getOrElse { runCatching { Instant.parse(rawDate) }.getOrNull() }
                        if (ts == null || ts.epochSecond < currentBaseline - 5L) continue
                    }
                    candidates.add(idVal to obj)
                }

                if (candidates.isEmpty()) {
                    if (maxServerId > currentWatermark) {
                        synchronized(seen) {
                            if (maxServerId > gotifyLastId) {
                                gotifyLastId = maxServerId
                                persistDedupStateLocked()
                            }
                        }
                    }
                    return
                }
                candidates.sortBy { it.first }
                var synced = 0
                var highestSeen = currentWatermark
                var completedAll = candidates.size <= GOTIFY_BACKFILL_LIMIT
                for ((msgId, obj) in candidates.take(GOTIFY_BACKFILL_LIMIT)) {
                    if (destroyed || !active || activeSocket !== webSocket) {
                        completedAll = false
                        break
                    }
                    if (msgId > highestSeen) highestSeen = msgId
                    if (processIncomingJson(c, obj, connectedLabel)) {
                        synced++
                    }
                }
                val newWatermark = if (completedAll) maxOf(highestSeen, maxServerId) else highestSeen
                synchronized(seen) {
                    if (newWatermark > gotifyLastId) {
                        gotifyLastId = newWatermark
                        persistDedupStateLocked()
                    }
                }
                if (synced > 0) {
                    h.post {
                        if (!destroyed && active && activeSocket === webSocket) {
                            report("Connected · gotify (WSS · synced $synced)")
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun handleFailure(code: Int?, t: Throwable?) {
        if (code in listOf(401, 403, 404) || t is SSLException) {
            active = false
            connecting = false
            detachAndCancelTransport()
            status.value = if (t is SSLException) "TLS validation failed" else "Server rejected connection ($code)"
            stopSelf()
        } else {
            reconnect()
        }
    }

    private fun reconnect() {
        connecting = false
        detachAndCancelTransport()
        if (destroyed || !active) return
        if (!hasUsableNetwork()) {
            report("Waiting for network")
            return
        }
        report("Disconnected · retry scheduled")
        h.removeCallbacks(retry)
        val backoff = minOf(300000L, 2000L shl minOf(attempt++, 8)) + rng.nextInt(1500).toLong()
        h.postDelayed(retry, backoff)
    }

    private fun processIncomingRaw(c: Config, raw: String, connectedLabel: String): Boolean {
        return try {
            processIncomingJson(c, JSONObject(raw), connectedLabel)
        } catch (_: Exception) {
            false
        }
    }

    private fun processIncomingJson(c: Config, j: JSONObject, connectedLabel: String): Boolean {
        return try {
            val msgTopic = if (c.provider == "ntfy") {
                if (j.optString("event") != "message") return false
                val t = j.optString("topic", "").trim()
                if (!Config.TOPIC_REGEX.matches(t) || t !in activeNtfyTopics) return false
                t
            } else {
                val targetAppIds = activeGotifyAppIds
                if (targetAppIds.isNotEmpty()) {
                    val msgAppId = j.optLong("appid", -1L)
                    if (msgAppId !in targetAppIds) return false
                }
                ""
            }

            val id = j.optString("id")
            if (!REMOTE_ID_REGEX.matches(id)) return false
            val gotifyNumericId = if (c.provider == "gotify") {
                val parsed = id.toLongOrNull()
                if (parsed == null || parsed <= 0L) return false
                parsed
            } else {
                -1L
            }

            synchronized(seen) {
                if (id in seen) return false
            }

            val timestamp = if (c.provider == "ntfy") {
                Instant.ofEpochSecond(j.getLong("time"))
            } else {
                val rawDate = j.getString("date")
                runCatching { OffsetDateTime.parse(rawDate).toInstant() }
                    .getOrElse { Instant.parse(rawDate) }
            }
            val now = Instant.now()
            val age = now.epochSecond - timestamp.epochSecond
            if (age !in -300..86400) return false

            if (j.opt("message") !is String) return false
            val fallbackTitle = if (c.provider == "ntfy") msgTopic.ifBlank { "ntfy" } else "Gotify"
            val title = Sanitizer.cleanTitle(j.optString("title", ""), fallbackTitle)
            val message = Sanitizer.cleanMessage(j.getString("message"))
            if (message.isBlank()) return false

            val receivedAt = timestamp.toEpochMilli()
            val hash = remoteHash(c.provider, id)
            val rowId = NotificationStore.get(this).insert(
                remoteHash = hash,
                provider = c.provider,
                title = title,
                message = message,
                receivedAt = receivedAt
            )

            synchronized(seen) {
                seen.add(id)
                while (seen.size > MAX_SEEN) seen.remove(seen.first())
                if (c.provider == "gotify" && gotifyNumericId > gotifyLastId) {
                    gotifyLastId = gotifyNumericId
                    if (gotifyBaselineSec == 0L) {
                        gotifyBaselineSec = now.epochSecond
                    }
                }
                persistDedupStateLocked()
            }

            if (rowId == -1L) return false

            received.value = received.value + 1L
            postAlertNotification(title, message, receivedAt)
            status.value = connectedLabel
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun postAlertNotification(title: String, message: String, receivedAt: Long) {
        if (destroyed) return
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (!nm.areNotificationsEnabled()) return
        ensureChannels()
        val notifId = 1000 + ((alertNotificationId.getAndIncrement() and 0x7FFFFFFF) % 100000)
        val openHistory = PendingIntent.getActivity(
            this,
            notifId,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_HISTORY, true)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = Notification.Builder(this, CHANNEL_ALERTS)
            .setSmallIcon(R.drawable.ic_gotntfy_notification)
            .setLargeIcon(brandIcon)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setWhen(receivedAt)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setContentIntent(openHistory)
            .build()
        runCatching { nm.notify(notifId, notification) }
    }

    override fun onDestroy() {
        destroyed = true
        starting = false
        active = false
        connecting = false
        running.value = false
        lastForegroundText = ""
        h.removeCallbacksAndMessages(null)
        val ws = activeSocket
        val sse = activeEventSource
        activeSocket = null
        activeEventSource = null
        serviceScope.cancel()
        if (registered) {
            runCatching { cm?.unregisterNetworkCallback(network) }
            registered = false
        }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        val current = status.value
        val keepError = current.contains("failed", ignoreCase = true) ||
            current.contains("rejected", ignoreCase = true) ||
            current.contains("invalid", ignoreCase = true) ||
            current.contains("unavailable", ignoreCase = true) ||
            current.contains("required", ignoreCase = true)
        if (!keepError) status.value = "Stopped"
        runCatching {
            cleanupExecutor.execute {
                runCatching { ws?.cancel() }
                runCatching { sse?.cancel() }
                runCatching { baseClient.dispatcher.cancelAll() }
                runCatching { baseClient.connectionPool.evictAll() }
                runCatching { baseClient.dispatcher.executorService.shutdown() }
                runCatching { cleanupExecutor.shutdown() }
            }
        }
        super.onDestroy()
    }
}
