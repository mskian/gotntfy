package com.santhoshveer.gotntfy

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.runtime.Immutable
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject

@Immutable
data class Config(
    val provider: String = "ntfy",
    val streamMode: String = "wss",
    val url: String = "",
    val topic: String = "",
    val gotifyAppId: String = "",
    val token: String = ""
) {
    fun normalized(): Config {
        val normProvider = provider.trim().lowercase()
        val normStream = if (normProvider == "ntfy") {
            if (streamMode.trim().equals("sse", ignoreCase = true)) "sse" else "wss"
        } else {
            "wss"
        }
        val normTopic = if (normProvider == "ntfy") {
            topic.split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .joinToString(",")
        } else {
            ""
        }
        val normAppId = if (normProvider == "gotify") {
            gotifyAppId.split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { part ->
                    val parsed = part.toLongOrNull()
                    if (APP_ID_REGEX.matches(part) && parsed != null && parsed > 0L) {
                        parsed.toString()
                    } else {
                        part
                    }
                }
                .distinct()
                .joinToString(",")
        } else {
            ""
        }
        return copy(
            provider = normProvider,
            streamMode = normStream,
            url = url.trim(),
            topic = normTopic,
            gotifyAppId = normAppId,
            token = token.trim()
        )
    }

    fun parsedTopics(): List<String> {
        if (provider != "ntfy") return emptyList()
        return topic.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    fun parsedGotifyAppIds(): List<Long> {
        if (provider != "gotify") return emptyList()
        val raw = gotifyAppId.trim()
        if (raw.isEmpty()) return emptyList()
        return raw.split(',')
            .map { it.trim() }
            .filter { APP_ID_REGEX.matches(it) }
            .mapNotNull { it.toLongOrNull()?.takeIf { id -> id > 0L } }
            .distinct()
            .take(MAX_GOTIFY_APP_IDS)
    }

    fun validateUrl(): String? {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return "Enter a valid HTTPS server URL"
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) {
            return "HTTPS server URL cannot contain spaces"
        }
        val u = trimmed.toHttpUrlOrNull() ?: return "Enter a valid HTTPS server URL"
        if (
            u.scheme != "https" ||
            u.host.isBlank() ||
            u.username.isNotEmpty() ||
            u.password.isNotEmpty() ||
            u.query != null ||
            u.fragment != null ||
            trimmed.length > MAX_URL_LEN
        ) {
            return "HTTPS URL without credentials, query or fragment required"
        }
        return null
    }

    fun validateStreamMode(): String? {
        if (provider != "ntfy") return null
        if (streamMode != "wss" && streamMode != "sse") {
            return "Choose WSS or SSE stream mode"
        }
        return null
    }

    fun validateTopic(): String? {
        if (provider != "ntfy") return null
        val raw = topic.trim()
        if (raw.isEmpty()) {
            return "Enter one or more ntfy topics"
        }
        if (raw.length > MAX_TOPICS_INPUT_LEN) {
            return "Topic list is too long"
        }
        val parts = raw.split(',').map { it.trim() }
        if (parts.any { it.isEmpty() }) {
            return "Remove empty commas between topic names"
        }
        val unique = parts.distinct()
        if (unique.size > MAX_NTFY_TOPICS) {
            return "Maximum $MAX_NTFY_TOPICS topics allowed"
        }
        if (unique.any { !TOPIC_REGEX.matches(it) }) {
            return "Topics may use letters, numbers, _ or - (comma-separated)"
        }
        return null
    }

    fun validateGotifyAppId(): String? {
        if (provider != "gotify") return null
        val raw = gotifyAppId.trim()
        if (raw.isEmpty()) return null
        if (raw.length > MAX_APP_IDS_INPUT_LEN) {
            return "App ID list is too long"
        }
        val parts = raw.split(',').map { it.trim() }
        if (parts.any { it.isEmpty() }) {
            return "Remove empty commas between App IDs"
        }
        val parsed = ArrayList<Long>(parts.size)
        for (part in parts) {
            val id = part.toLongOrNull()
            if (!APP_ID_REGEX.matches(part) || id == null || id <= 0L) {
                return "Enter positive numeric App IDs separated by commas (e.g. 1,2,5)"
            }
            parsed.add(id)
        }
        if (parsed.distinct().size > MAX_GOTIFY_APP_IDS) {
            return "Maximum $MAX_GOTIFY_APP_IDS App IDs allowed"
        }
        return null
    }

    fun validateToken(): String? {
        val trimmed = token.trim()
        if (provider == "gotify" && trimmed.isEmpty()) {
            return "Enter your Gotify client token"
        }
        if (trimmed.length > MAX_TOKEN_LEN || trimmed.any { it.code !in 33..126 }) {
            return "Enter a valid access token"
        }
        return null
    }

    fun validate(): String? {
        if (provider != "ntfy" && provider != "gotify") return "Invalid provider"
        validateStreamMode()?.let { return it }
        validateUrl()?.let { return it }
        validateTopic()?.let { return it }
        validateGotifyAppId()?.let { return it }
        validateToken()?.let { return it }
        return null
    }

    private fun baseHttpsBuilder(): HttpUrl.Builder {
        val parsed = requireNotNull(url.trim().toHttpUrlOrNull()) { "Invalid HTTPS server URL" }
        require(parsed.scheme == "https") { "HTTPS scheme required" }
        return parsed.newBuilder().apply {
            if (parsed.pathSegments.isNotEmpty() && parsed.pathSegments.last().isEmpty()) {
                removePathSegment(parsed.pathSegments.size - 1)
            }
        }
    }

    fun ntfyStreamEndpoint(topics: List<String>): HttpUrl {
        require(provider == "ntfy") { "ntfy provider required" }
        val clean = topics.map { it.trim() }.filter { TOPIC_REGEX.matches(it) }.distinct().take(MAX_NTFY_TOPICS)
        require(clean.isNotEmpty()) { "At least one valid ntfy topic is required" }
        return baseHttpsBuilder()
            .addEncodedPathSegment(clean.joinToString(","))
            .addPathSegment(if (streamMode == "sse") "sse" else "ws")
            .build()
    }

    fun endpoint(): HttpUrl {
        return if (provider == "ntfy") {
            ntfyStreamEndpoint(parsedTopics())
        } else {
            baseHttpsBuilder().addPathSegment("stream").build()
        }
    }

    fun gotifyMessagesEndpoint(limit: Int = 50): HttpUrl {
        require(provider == "gotify") { "Gotify provider required" }
        val safeLimit = limit.coerceIn(1, 100)
        val appIds = parsedGotifyAppIds()
        return baseHttpsBuilder().apply {
            if (appIds.size == 1) {
                addPathSegment("application")
                addPathSegment(appIds.first().toString())
            }
            addPathSegment("message")
            addQueryParameter("limit", safeLimit.toString())
        }.build()
    }

    companion object {
        const val MAX_NTFY_TOPICS = 150
        const val MAX_GOTIFY_APP_IDS = 50
        private const val MAX_URL_LEN = 2048
        private const val MAX_TOPICS_INPUT_LEN = 2048
        private const val MAX_APP_IDS_INPUT_LEN = 512
        private const val MAX_TOKEN_LEN = 512
        val TOPIC_REGEX = Regex("[A-Za-z0-9_-]{1,64}")
        private val APP_ID_REGEX = Regex("[0-9]{1,9}")
    }
}

@Immutable
data class VaultBundle(
    val active: Config? = null,
    val ntfy: Config = Config(provider = "ntfy"),
    val gotify: Config = Config(provider = "gotify")
)

class Vault(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val aad = (appContext.packageName + ":gotntfy-config:v1").toByteArray(Charsets.UTF_8)

    private fun key(create: Boolean): SecretKey = synchronized(Vault::class.java) {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey) ?: run {
            check(create)
            KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER).apply {
                init(
                    KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                    )
                        .setKeySize(256)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .setRandomizedEncryptionRequired(true)
                        .setUserAuthenticationRequired(false)
                        .build()
                )
            }.generateKey()
        }
    }

    private fun encodeProfile(c: Config): JSONObject = JSONObject()
        .put("provider", c.provider)
        .put("streamMode", c.streamMode)
        .put("url", c.url)
        .put("topic", c.topic)
        .put("gotifyAppId", c.gotifyAppId)
        .put("token", c.token)

    private fun decodeProfile(j: JSONObject?, provider: String): Config? {
        if (j == null) return null
        val parsed = Config(
            provider = provider,
            streamMode = j.optString("streamMode", "wss"),
            url = j.optString("url", ""),
            topic = j.optString("topic", ""),
            gotifyAppId = j.optString("gotifyAppId", ""),
            token = j.optString("token", "")
        ).normalized()
        return if (parsed.validate() == null) parsed else null
    }

    fun save(c: Config): VaultBundle = synchronized(Vault::class.java) {
        val normalized = c.normalized()
        require(normalized.validate() == null)
        val previous = runCatching { loadBundle() }.getOrDefault(VaultBundle())
        val ntfyProfile = if (normalized.provider == "ntfy") normalized else previous.ntfy.takeIf { it.validate() == null }
        val gotifyProfile = if (normalized.provider == "gotify") normalized else previous.gotify.takeIf { it.validate() == null }

        val profiles = JSONObject().apply {
            if (ntfyProfile != null) put("ntfy", encodeProfile(ntfyProfile))
            if (gotifyProfile != null) put("gotify", encodeProfile(gotifyProfile))
        }
        val payload = encodeProfile(normalized).put("profiles", profiles)

        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, key(true))
            updateAAD(aad)
        }
        val data = payload.toString().toByteArray(Charsets.UTF_8)
        try {
            val iv = cipher.iv
            check(iv.size == GCM_IV_LENGTH)
            val blob = iv + cipher.doFinal(data)
            check(
                prefs.edit()
                    .putString(CONFIG_KEY, Base64.encodeToString(blob, Base64.NO_WRAP))
                    .commit()
            )
        } finally {
            data.fill(0)
        }
        VaultBundle(
            active = normalized,
            ntfy = ntfyProfile ?: Config(provider = "ntfy"),
            gotify = gotifyProfile ?: Config(provider = "gotify")
        )
    }

    fun loadBundle(): VaultBundle = synchronized(Vault::class.java) {
        val raw = prefs.getString(CONFIG_KEY, null) ?: return@synchronized VaultBundle()
        require(raw.length <= MAX_ENCODED_LEN)
        val blob = Base64.decode(raw, Base64.NO_WRAP)
        require(blob.size in MIN_BLOB_LEN..MAX_BLOB_LEN)
        val cipher = Cipher.getInstance(TRANSFORMATION).apply {
            init(
                Cipher.DECRYPT_MODE,
                key(false),
                GCMParameterSpec(GCM_TAG_BITS, blob.copyOfRange(0, GCM_IV_LENGTH))
            )
            updateAAD(aad)
        }
        val plaintext = cipher.doFinal(blob.copyOfRange(GCM_IV_LENGTH, blob.size))
        val bundle = try {
            val j = JSONObject(String(plaintext, Charsets.UTF_8))
            val active = Config(
                provider = j.optString("provider", "ntfy"),
                streamMode = j.optString("streamMode", "wss"),
                url = j.optString("url", ""),
                topic = j.optString("topic", ""),
                gotifyAppId = j.optString("gotifyAppId", ""),
                token = j.optString("token", "")
            ).normalized()
            require(active.validate() == null)
            val profiles = j.optJSONObject("profiles")
            val ntfy = if (active.provider == "ntfy") {
                active
            } else {
                decodeProfile(profiles?.optJSONObject("ntfy"), "ntfy") ?: Config(provider = "ntfy")
            }
            val gotify = if (active.provider == "gotify") {
                active
            } else {
                decodeProfile(profiles?.optJSONObject("gotify"), "gotify") ?: Config(provider = "gotify")
            }
            VaultBundle(active = active, ntfy = ntfy, gotify = gotify)
        } finally {
            plaintext.fill(0)
        }
        bundle
    }

    fun load(): Config = loadBundle().active ?: Config()

    fun clear() = synchronized(Vault::class.java) {
        prefs.edit().clear().commit()
        runCatching {
            val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (ks.containsAlias(KEY_ALIAS)) {
                ks.deleteEntry(KEY_ALIAS)
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "gotntfy_vault"
        private const val CONFIG_KEY = "config_v1"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "gotntfy.vault.v1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_BITS = 128
        private const val MIN_BLOB_LEN = 29
        private const val MAX_BLOB_LEN = 24576
        private const val MAX_ENCODED_LEN = 34000
    }
}
