package com.santhoshveer.gotntfy

import android.Manifest
import android.app.ActivityManager
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SyncProblem
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.santhoshveer.gotntfy.data.NotificationStore
import com.santhoshveer.gotntfy.model.HistoryPage
import com.santhoshveer.gotntfy.model.ThemeMode
import com.santhoshveer.gotntfy.ui.AdaptiveTwoColumn
import com.santhoshveer.gotntfy.ui.ExpressiveCard
import com.santhoshveer.gotntfy.ui.ExpressiveSnackbarHost
import com.santhoshveer.gotntfy.ui.HistoryTab
import com.santhoshveer.gotntfy.ui.IconBadge
import com.santhoshveer.gotntfy.ui.SectionHeader
import com.santhoshveer.gotntfy.ui.StatusPill
import com.santhoshveer.gotntfy.ui.ThemePreviewSwatches
import com.santhoshveer.gotntfy.ui.theme.ExpressiveMotion
import com.santhoshveer.gotntfy.ui.theme.ExpressiveShapes
import com.santhoshveer.gotntfy.ui.theme.GotNtfyTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class AppDestination(
    val label: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private enum class ListenerVisualState {
    CONNECTED,
    CONNECTING,
    WAITING_NETWORK,
    RECONNECTING,
    ERROR,
    NEEDS_SETUP,
    STANDBY
}

private enum class NotificationPermissionStatus {
    ALLOWED,
    PERMISSION_REQUIRED,
    SYSTEM_DISABLED
}

private val AppDestinations = listOf(
    AppDestination("Home", "GotNtfy", Icons.Rounded.Home, Icons.Outlined.Home),
    AppDestination("History", "History", Icons.Rounded.History, Icons.Outlined.History),
    AppDestination("Settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    private val pendingTab = MutableStateFlow<Int?>(null)
    private val permissionCheckTick = MutableStateFlow(0L)
    private val permissionFeedback = MutableStateFlow<Pair<Long, String>?>(null)
    private var feedbackCounter = 0L

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        getSharedPreferences("appearance", MODE_PRIVATE)
            .edit()
            .putBoolean("notif_perm_requested", true)
            .apply()
        permissionCheckTick.value = permissionCheckTick.value + 1L
        val msg = if (granted && isSystemNotificationsEnabled()) {
            "Notifications enabled"
        } else {
            "Notification permission denied. Enable in system settings."
        }
        permissionFeedback.value = (++feedbackCounter) to msg
    }

    private fun isSystemNotificationsEnabled(): Boolean =
        getSystemService(NotificationManager::class.java)?.areNotificationsEnabled() == true

    private fun resolveNotificationPermissionStatus(): NotificationPermissionStatus {
        val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val enabled = isSystemNotificationsEnabled()
        return when {
            granted && enabled -> NotificationPermissionStatus.ALLOWED
            granted && !enabled -> NotificationPermissionStatus.SYSTEM_DISABLED
            else -> NotificationPermissionStatus.PERMISSION_REQUIRED
        }
    }

    private fun isBatteryUnrestricted(): Boolean {
        return runCatching {
            getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(packageName) == true
        }.getOrDefault(false)
    }

    private fun openAppNotificationSettings(): Boolean {
        val notifIntent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        }
        return runCatching {
            startActivity(notifIntent)
            true
        }.getOrElse {
            openAppDetailsSettings()
        }
    }

    private fun openAppDetailsSettings(): Boolean {
        val detailsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null)
        )
        return runCatching {
            startActivity(detailsIntent)
            true
        }.getOrDefault(false)
    }

    private fun openBatteryOptimizationSettings(): Boolean {
        if (openAppDetailsSettings()) return true
        return runCatching {
            startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
            true
        }.getOrDefault(false)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(ListenerService.EXTRA_OPEN_HISTORY, false)) {
            pendingTab.value = 1
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(ListenerService.EXTRA_OPEN_HISTORY, false) == true) {
            pendingTab.value = 1
        }
        val prefs = getSharedPreferences("appearance", MODE_PRIVATE)

        setContent {
            var theme by remember {
                mutableStateOf(
                    runCatching { ThemeMode.valueOf(prefs.getString("theme", "SYSTEM")!!) }
                        .getOrDefault(ThemeMode.SYSTEM)
                )
            }
            var dynamic by remember { mutableStateOf(prefs.getBoolean("dynamic", true)) }
            var autoStartBoot by remember { mutableStateOf(BootReceiver.isAutoStartEnabled(this@MainActivity)) }
            var batteryUnrestricted by remember { mutableStateOf(isBatteryUnrestricted()) }
            var savedConfig by remember { mutableStateOf<Config?>(null) }
            var ntfyDraft by remember { mutableStateOf(Config(provider = "ntfy")) }
            var gotifyDraft by remember { mutableStateOf(Config(provider = "gotify")) }
            var selectedProvider by remember { mutableStateOf("ntfy") }
            val config = if (selectedProvider == "gotify") gotifyDraft else ntfyDraft
            val hasSavedConfig = savedConfig != null && savedConfig?.validate() == null
            val isFormSaved = savedConfig != null && config.normalized() == savedConfig
            fun updateCurrentDraft(transform: (Config) -> Config) {
                if (selectedProvider == "gotify") {
                    gotifyDraft = transform(gotifyDraft)
                } else {
                    ntfyDraft = transform(ntfyDraft)
                }
            }
            var busy by remember { mutableStateOf(true) }
            var attemptedSave by remember { mutableStateOf(false) }
            var notice by remember { mutableStateOf<Pair<Long, String>?>(null) }
            var noticeId by remember { mutableLongStateOf(0L) }
            fun notify(message: String) {
                notice = (++noticeId) to message
            }

            var tab by remember { mutableIntStateOf(0) }
            var confirmClearLogs by remember { mutableStateOf(false) }
            var confirmClearData by remember { mutableStateOf(false) }
            var deletingRecord by remember { mutableStateOf(false) }

            val running by ListenerService.running.collectAsStateWithLifecycle()
            val status by ListenerService.status.collectAsStateWithLifecycle()
            val count by ListenerService.received.collectAsStateWithLifecycle()
            val logRevision by NotificationStore.updates.collectAsStateWithLifecycle()
            val storedCount by NotificationStore.storedCount.collectAsStateWithLifecycle()
            val externalTab by pendingTab.collectAsStateWithLifecycle()
            val permTick by permissionCheckTick.collectAsStateWithLifecycle()
            val permFeedback by permissionFeedback.collectAsStateWithLifecycle()

            var notifPermissionStatus by remember { mutableStateOf(resolveNotificationPermissionStatus()) }
            var currentPage by remember { mutableIntStateOf(1) }
            var historyPage by remember { mutableStateOf(HistoryPage()) }
            var historyLoading by remember { mutableStateOf(true) }

            val scope = rememberCoroutineScope()
            val haptic = LocalHapticFeedback.current
            val snackbarHostState = remember { SnackbarHostState() }
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        notifPermissionStatus = resolveNotificationPermissionStatus()
                        batteryUnrestricted = isBatteryUnrestricted()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            LaunchedEffect(permTick) {
                notifPermissionStatus = resolveNotificationPermissionStatus()
            }

            LaunchedEffect(permFeedback) {
                val feedback = permFeedback
                if (feedback != null) {
                    notify(feedback.second)
                    permissionFeedback.value = null
                }
            }

            LaunchedEffect(externalTab) {
                val target = externalTab
                if (target != null) {
                    tab = target
                    pendingTab.value = null
                }
            }

            LaunchedEffect(notice) {
                val current = notice
                if (current != null) {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = current.second,
                        duration = SnackbarDuration.Short
                    )
                    if (notice?.first == current.first) {
                        notice = null
                    }
                }
            }

            LaunchedEffect(Unit) {
                var loadedValid = false
                try {
                    val bundle = withContext(Dispatchers.IO) { Vault(this@MainActivity).loadBundle() }
                    ntfyDraft = bundle.ntfy
                    gotifyDraft = bundle.gotify
                    savedConfig = bundle.active
                    selectedProvider = bundle.active?.provider ?: "ntfy"
                    loadedValid = bundle.active != null && bundle.active.validate() == null
                } catch (_: Exception) {
                    notify("Secure storage unavailable. Save credentials again.")
                }
                withContext(Dispatchers.IO) {
                    runCatching { NotificationStore.get(this@MainActivity).count() }
                    val validBoot = loadedValid && BootReceiver.isAutoStartEnabled(this@MainActivity)
                    if (!loadedValid && BootReceiver.isAutoStartEnabled(this@MainActivity)) {
                        BootReceiver.setAutoStartEnabled(this@MainActivity, false)
                    } else {
                        BootReceiver.syncReceiverComponent(this@MainActivity, validBoot)
                    }
                    autoStartBoot = validBoot
                }
                notifPermissionStatus = resolveNotificationPermissionStatus()
                batteryUnrestricted = isBatteryUnrestricted()
                busy = false
            }

            LaunchedEffect(currentPage, logRevision) {
                historyLoading = true
                val loadedPage = withContext(Dispatchers.IO) {
                    runCatching {
                        NotificationStore.get(this@MainActivity).getPage(currentPage, NotificationStore.PAGE_SIZE)
                    }.getOrDefault(HistoryPage())
                }
                historyPage = loadedPage
                if (currentPage != loadedPage.page) {
                    currentPage = loadedPage.page
                }
                historyLoading = false
            }

            fun requestOrOpenNotificationSettings() {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val currentStatus = resolveNotificationPermissionStatus()
                notifPermissionStatus = currentStatus
                when (currentStatus) {
                    NotificationPermissionStatus.ALLOWED,
                    NotificationPermissionStatus.SYSTEM_DISABLED -> {
                        if (!openAppNotificationSettings()) {
                            notify("Unable to open notification settings")
                        }
                    }

                    NotificationPermissionStatus.PERMISSION_REQUIRED -> {
                        val requestedBefore = prefs.getBoolean("notif_perm_requested", false)
                        val showRationale = shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
                        if (!requestedBefore || showRationale) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else if (!openAppNotificationSettings()) {
                            notify("Unable to open notification settings")
                        }
                    }
                }
            }

            val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            val homeListState = rememberLazyListState()
            val historyListState = rememberLazyListState()
            val settingsListState = rememberLazyListState()
            val listStates = remember { listOf(homeListState, historyListState, settingsListState) }
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

            LaunchedEffect(tab) {
                scrollBehavior.state.heightOffset = 0f
            }

            GotNtfyTheme(theme, dynamic) {
                if (confirmClearLogs) {
                    AlertDialog(
                        onDismissRequest = { confirmClearLogs = false },
                        shape = ExpressiveShapes.Hero,
                        icon = {
                            IconBadge(
                                icon = Icons.Rounded.DeleteSweep,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        },
                        title = { Text("Clear notification logs?") },
                        text = {
                            Text(
                                "This permanently deletes all saved notification history from encrypted storage. Your server configuration and theme settings will stay intact.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    confirmClearLogs = false
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        val ok = withContext(Dispatchers.IO) {
                                            runCatching {
                                                NotificationStore.get(this@MainActivity).clearLogs()
                                                ListenerService.received.value = 0L
                                                true
                                            }.getOrDefault(false)
                                        }
                                        currentPage = 1
                                        notify(if (ok) "Notification logs cleared" else "Unable to clear logs")
                                    }
                                },
                                shape = ExpressiveShapes.Pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            ) {
                                Text("Clear logs")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { confirmClearLogs = false },
                                shape = ExpressiveShapes.Pill
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                if (confirmClearData) {
                    AlertDialog(
                        onDismissRequest = { confirmClearData = false },
                        shape = ExpressiveShapes.Hero,
                        icon = {
                            IconBadge(
                                icon = Icons.Rounded.DeleteForever,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        },
                        title = { Text("Clear all app data?") },
                        text = {
                            Text(
                                "This stops the listener and permanently deletes saved credentials, Android Keystore keys, encrypted notification logs, and app preferences. GotNtfy will close.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    confirmClearData = false
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    runCatching { stopService(Intent(this@MainActivity, ListenerService::class.java)) }
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            runCatching { BootReceiver.setAutoStartEnabled(this@MainActivity, false) }
                                            runCatching { NotificationStore.get(this@MainActivity).wipeAll() }
                                            runCatching { Vault(this@MainActivity).clear() }
                                            runCatching { getSharedPreferences("gotntfy_dedup", MODE_PRIVATE).edit().clear().commit() }
                                            runCatching { prefs.edit().clear().commit() }
                                        }
                                        val cleared = runCatching {
                                            getSystemService(ActivityManager::class.java)?.clearApplicationUserData() == true
                                        }.getOrDefault(false)
                                        if (!cleared) {
                                            savedConfig = null
                                            ntfyDraft = Config(provider = "ntfy")
                                            gotifyDraft = Config(provider = "gotify")
                                            selectedProvider = "ntfy"
                                            autoStartBoot = false
                                            currentPage = 1
                                            ListenerService.received.value = 0L
                                            notify("App data cleared")
                                        }
                                    }
                                },
                                shape = ExpressiveShapes.Pill,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            ) {
                                Text("Clear data")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { confirmClearData = false },
                                shape = ExpressiveShapes.Pill
                            ) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isCompact = maxWidth < 600.dp
                    val isExpanded = maxWidth >= 840.dp
                    val horizontalPad = if (isCompact) 16.dp else 24.dp

                    fun selectTab(target: Int) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        notice = null
                        snackbarHostState.currentSnackbarData?.dismiss()
                        if (tab == target) {
                            scope.launch { listStates[target].animateScrollToItem(0) }
                        } else {
                            tab = target
                        }
                    }

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (!isCompact) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                header = {
                                    Image(
                                        painter = painterResource(R.drawable.ic_gotntfy_brand),
                                        contentDescription = "GotNtfy",
                                        modifier = Modifier
                                            .padding(top = 12.dp, bottom = 16.dp)
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            ) {
                                Spacer(Modifier.weight(0.5f))
                                AppDestinations.forEachIndexed { index, dest ->
                                    NavigationRailItem(
                                        selected = tab == index,
                                        onClick = { selectTab(index) },
                                        icon = {
                                            Icon(
                                                imageVector = if (tab == index) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        Scaffold(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(if (isCompact) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier),
                            containerColor = MaterialTheme.colorScheme.background,
                            topBar = {
                                val destTitle = AppDestinations[tab].title
                                val statusAction: @Composable () -> Unit = {
                                    TopBarListenerStatusPill(
                                        running = running,
                                        status = status,
                                        saved = hasSavedConfig,
                                        onClick = { selectTab(if (hasSavedConfig) 0 else 2) }
                                    )
                                }
                                if (isCompact) {
                                    LargeTopAppBar(
                                        title = {
                                            Text(
                                                text = destTitle,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        actions = {
                                            Box(Modifier.padding(end = 12.dp)) { statusAction() }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background,
                                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                                        ),
                                        scrollBehavior = scrollBehavior
                                    )
                                } else {
                                    TopAppBar(
                                        title = {
                                            Text(
                                                text = destTitle,
                                                style = MaterialTheme.typography.headlineSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        actions = {
                                            Box(Modifier.padding(end = 16.dp)) { statusAction() }
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.background
                                        )
                                    )
                                }
                            },
                            snackbarHost = { ExpressiveSnackbarHost(hostState = snackbarHostState) },
                            bottomBar = {
                                AnimatedVisibility(
                                    visible = isCompact && !keyboardOpen,
                                    enter = expandVertically(ExpressiveMotion.fastSpatialSpring()) + fadeIn(),
                                    exit = shrinkVertically(ExpressiveMotion.fastSpatialSpring()) + fadeOut()
                                ) {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        tonalElevation = 0.dp
                                    ) {
                                        AppDestinations.forEachIndexed { index, dest ->
                                            NavigationBarItem(
                                                selected = tab == index,
                                                onClick = { selectTab(index) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (tab == index) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = dest.label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        ) { padding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(padding)
                                    .consumeWindowInsets(padding)
                                    .imePadding(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                AnimatedContent(
                                    targetState = tab,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 980.dp),
                                    transitionSpec = {
                                        val dir = if (targetState > initialState) 1 else -1
                                        (fadeIn(ExpressiveMotion.effectsSpring()) +
                                            slideInHorizontally(ExpressiveMotion.fastSpatialSpring()) { dir * (it / 14) } +
                                            scaleIn(initialScale = 0.985f, animationSpec = ExpressiveMotion.fastSpatialSpring()))
                                            .togetherWith(
                                                fadeOut(tween(140)) +
                                                    slideOutHorizontally(tween(180)) { -dir * (it / 18) }
                                            )
                                    },
                                    label = "tabs"
                                ) { page ->
                                    when (page) {
                                        0 -> HomeTab(
                                            listState = homeListState,
                                            horizontalPad = horizontalPad,
                                            twoColumn = !isCompact,
                                            running = running,
                                            status = status,
                                            provider = (savedConfig ?: config).provider,
                                            streamMode = (savedConfig ?: config).streamMode,
                                            count = count,
                                            storedCount = storedCount,
                                            saved = hasSavedConfig,
                                            busy = busy,
                                            onToggleService = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (running) {
                                                    runCatching { stopService(Intent(this@MainActivity, ListenerService::class.java)) }
                                                } else {
                                                    val activeSaved = savedConfig
                                                    val issue = activeSaved?.normalized()?.validate()
                                                    if (activeSaved == null || issue != null) {
                                                        notify(issue ?: "Save connection settings first")
                                                    } else {
                                                        try {
                                                            startForegroundService(Intent(this@MainActivity, ListenerService::class.java))
                                                            val perm = resolveNotificationPermissionStatus()
                                                            notifPermissionStatus = perm
                                                            if (perm == NotificationPermissionStatus.PERMISSION_REQUIRED) {
                                                                val requestedBefore = prefs.getBoolean("notif_perm_requested", false)
                                                                val showRationale = shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
                                                                if (!requestedBefore || showRationale) {
                                                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                                } else {
                                                                    notify("Enable notification permission in Settings to see alerts")
                                                                }
                                                            } else if (perm == NotificationPermissionStatus.SYSTEM_DISABLED) {
                                                                notify("Notifications are turned off in Android settings")
                                                            }
                                                        } catch (_: Exception) {
                                                            notify("Unable to start listener")
                                                        }
                                                    }
                                                }
                                            },
                                            onOpenHistory = { selectTab(1) },
                                            onOpenSettings = { selectTab(2) }
                                        )

                                        1 -> HistoryTab(
                                            listState = historyListState,
                                            horizontalPad = horizontalPad,
                                            pageState = historyPage,
                                            loading = historyLoading,
                                            deleting = deletingRecord,
                                            saved = hasSavedConfig,
                                            onSelectPage = { targetPage ->
                                                val safeTarget = targetPage.coerceIn(1, historyPage.totalPages.coerceAtLeast(1))
                                                if (safeTarget != currentPage && !historyLoading && !deletingRecord) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    currentPage = safeTarget
                                                    scope.launch { historyListState.animateScrollToItem(0) }
                                                }
                                            },
                                            onCopyRecord = { record ->
                                                val clipboard = getSystemService(ClipboardManager::class.java)
                                                val clip = ClipData.newPlainText(
                                                    record.title,
                                                    "${record.title}\n${record.message}"
                                                )
                                                clipboard?.setPrimaryClip(clip)
                                                notify("Copied to clipboard")
                                            },
                                            onDeleteRecord = { record ->
                                                if (!deletingRecord && record.id > 0L) {
                                                    deletingRecord = true
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    scope.launch {
                                                        val removed = withContext(Dispatchers.IO) {
                                                            runCatching {
                                                                NotificationStore.get(this@MainActivity).deleteById(record.id)
                                                            }.getOrDefault(false)
                                                        }
                                                        deletingRecord = false
                                                        notify(if (removed) "Notification deleted" else "Unable to delete notification")
                                                    }
                                                }
                                            },
                                            onGoHome = { selectTab(0) },
                                            onGoSettings = { selectTab(2) }
                                        )

                                        else -> SettingsTab(
                                            listState = settingsListState,
                                            horizontalPad = horizontalPad,
                                            twoColumn = isExpanded,
                                            config = config,
                                            formSaved = isFormSaved,
                                            hasSavedConfig = hasSavedConfig,
                                            switchingProvider = savedConfig != null && savedConfig?.provider != config.provider,
                                            running = running,
                                            busy = busy,
                                            attemptedSave = attemptedSave,
                                            storedCount = storedCount,
                                            notificationStatus = notifPermissionStatus,
                                            batteryUnrestricted = batteryUnrestricted,
                                            autoStartBoot = autoStartBoot,
                                            theme = theme,
                                            dynamic = dynamic,
                                            onNotificationAction = { requestOrOpenNotificationSettings() },
                                            onBatteryAction = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (!openBatteryOptimizationSettings()) {
                                                    notify("Unable to open battery settings")
                                                }
                                            },
                                            onToggleAutoStartBoot = { enabled ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (enabled && !hasSavedConfig) {
                                                    notify("Save connection settings first")
                                                } else {
                                                    scope.launch {
                                                        val updated = withContext(Dispatchers.IO) {
                                                            BootReceiver.setAutoStartEnabled(this@MainActivity, enabled)
                                                        }
                                                        if (updated) {
                                                            autoStartBoot = enabled
                                                            notify(
                                                                if (enabled) "Auto-start after reboot enabled"
                                                                else "Auto-start after reboot disabled"
                                                            )
                                                        } else {
                                                            autoStartBoot = BootReceiver.isAutoStartEnabled(this@MainActivity)
                                                            notify("Unable to update auto-start setting")
                                                        }
                                                    }
                                                }
                                            },
                                            onProviderChange = { provider ->
                                                if (provider != selectedProvider) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    selectedProvider = provider
                                                    attemptedSave = false
                                                }
                                            },
                                            onStreamModeChange = { mode ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                updateCurrentDraft { it.copy(streamMode = mode) }
                                            },
                                            onUrlChange = { value ->
                                                updateCurrentDraft { it.copy(url = value) }
                                            },
                                            onTopicChange = { value ->
                                                updateCurrentDraft { it.copy(topic = value) }
                                            },
                                            onGotifyAppIdChange = { value ->
                                                val allowed = value.filter { it.isDigit() || it == ',' || it == ' ' }
                                                updateCurrentDraft { it.copy(gotifyAppId = allowed) }
                                            },
                                            onTokenChange = { value ->
                                                updateCurrentDraft { it.copy(token = value) }
                                            },
                                            onSaveConfig = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                attemptedSave = true
                                                val rawIssue = config.validate()
                                                val normalized = config.normalized()
                                                val issue = rawIssue ?: normalized.validate()
                                                if (issue != null) {
                                                    notify(issue)
                                                } else {
                                                    busy = true
                                                    scope.launch {
                                                        try {
                                                            val bundle = withContext(Dispatchers.IO) { Vault(this@MainActivity).save(normalized) }
                                                            ntfyDraft = bundle.ntfy
                                                            gotifyDraft = bundle.gotify
                                                            savedConfig = bundle.active
                                                            selectedProvider = normalized.provider
                                                            attemptedSave = false
                                                            notify("Configuration saved")
                                                        } catch (_: Exception) {
                                                            notify("Unable to save secure configuration")
                                                        } finally {
                                                            busy = false
                                                        }
                                                    }
                                                }
                                            },
                                            onSelectTheme = { mode ->
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                theme = mode
                                                prefs.edit().putString("theme", mode.name).apply()
                                            },
                                            onToggleDynamic = { enabled ->
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                dynamic = enabled
                                                prefs.edit().putBoolean("dynamic", enabled).apply()
                                            },
                                            onRequestClearLogs = { confirmClearLogs = true },
                                            onRequestClearData = { confirmClearData = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isErrorStatus(status: String): Boolean =
    status.contains("failed", ignoreCase = true) ||
        status.contains("rejected", ignoreCase = true) ||
        status.contains("invalid", ignoreCase = true) ||
        status.contains("unavailable", ignoreCase = true) ||
        status.contains("required", ignoreCase = true)

private fun resolveListenerState(running: Boolean, status: String, saved: Boolean): ListenerVisualState = when {
    isErrorStatus(status) -> ListenerVisualState.ERROR
    running && status.startsWith("Connected", ignoreCase = true) -> ListenerVisualState.CONNECTED
    running && status.contains("Waiting for network", ignoreCase = true) -> ListenerVisualState.WAITING_NETWORK
    running && (status.contains("Disconnected", ignoreCase = true) || status.contains("retry", ignoreCase = true)) -> ListenerVisualState.RECONNECTING
    running -> ListenerVisualState.CONNECTING
    !saved -> ListenerVisualState.NEEDS_SETUP
    else -> ListenerVisualState.STANDBY
}

@Composable
private fun TopBarListenerStatusPill(
    running: Boolean,
    status: String,
    saved: Boolean,
    onClick: () -> Unit
) {
    val state = resolveListenerState(running, status, saved)
    val label = when (state) {
        ListenerVisualState.CONNECTED -> "Connected"
        ListenerVisualState.CONNECTING -> "Connecting"
        ListenerVisualState.WAITING_NETWORK -> "Offline"
        ListenerVisualState.RECONNECTING -> "Retrying"
        ListenerVisualState.ERROR -> "Alert"
        ListenerVisualState.NEEDS_SETUP -> "Setup"
        ListenerVisualState.STANDBY -> "Standby"
    }
    val container by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.tertiaryContainer
            ListenerVisualState.ERROR, ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.errorContainer
            ListenerVisualState.CONNECTING -> MaterialTheme.colorScheme.primaryContainer
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "topPillBg"
    )
    val content by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.onTertiaryContainer
            ListenerVisualState.ERROR, ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.onErrorContainer
            ListenerVisualState.CONNECTING -> MaterialTheme.colorScheme.onPrimaryContainer
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.onSecondaryContainer
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "topPillFg"
    )
    val dot by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.tertiary
            ListenerVisualState.ERROR, ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.error
            ListenerVisualState.CONNECTING -> MaterialTheme.colorScheme.primary
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.secondary
            ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.65f)
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "topPillDot"
    )

    StatusPill(
        text = label,
        containerColor = container,
        contentColor = content,
        dotColor = dot,
        pulsing = state == ListenerVisualState.CONNECTING || state == ListenerVisualState.RECONNECTING,
        onClick = onClick
    )
}

@Composable
private fun HomeTab(
    listState: LazyListState,
    horizontalPad: Dp,
    twoColumn: Boolean,
    running: Boolean,
    status: String,
    provider: String,
    streamMode: String,
    count: Long,
    storedCount: Int,
    saved: Boolean,
    busy: Boolean,
    onToggleService: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "home_hero_and_metrics") {
            AdaptiveTwoColumn(
                twoColumn = twoColumn,
                first = {
                    ListenerHeroCard(
                        running = running,
                        status = status,
                        provider = provider,
                        streamMode = streamMode,
                        saved = saved,
                        busy = busy,
                        onToggleService = onToggleService
                    )
                },
                second = {
                    ListenerMetricsCard(
                        count = count,
                        storedCount = storedCount,
                        provider = provider,
                        streamMode = streamMode,
                        running = running,
                        saved = saved,
                        onOpenHistory = onOpenHistory
                    )
                }
            )
        }

        item(key = "home_configure_action") {
            ExpressiveCard(
                shape = ExpressiveShapes.Card,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                animateSize = false
            ) {
                Surface(
                    onClick = onOpenSettings,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IconBadge(
                            icon = Icons.Rounded.Tune,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Configure connection",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (saved) "Manage server endpoint, boot & battery settings"
                                else "Enter HTTPS URL, ntfy topic or Gotify client token",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

    }
}

@Composable
private fun ListenerHeroCard(
    running: Boolean,
    status: String,
    provider: String,
    streamMode: String,
    saved: Boolean,
    busy: Boolean,
    onToggleService: () -> Unit
) {
    val state = resolveListenerState(running, status, saved)
    val isSpinning = state == ListenerVisualState.CONNECTING
    val showProgress = state == ListenerVisualState.CONNECTING || state == ListenerVisualState.RECONNECTING || busy

    val spinAngle = if (isSpinning) {
        val transition = rememberInfiniteTransition(label = "connectSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "syncAngle"
        )
        angle
    } else 0f

    val container by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.tertiaryContainer
            ListenerVisualState.ERROR -> MaterialTheme.colorScheme.errorContainer
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.secondaryContainer
            ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.surfaceContainerHigh
            ListenerVisualState.CONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroBg"
    )
    val content by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.onTertiaryContainer
            ListenerVisualState.ERROR -> MaterialTheme.colorScheme.onErrorContainer
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.onSecondaryContainer
            ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.onSurface
            ListenerVisualState.CONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.onPrimaryContainer
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroFg"
    )
    val badgeBg by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.tertiary
            ListenerVisualState.ERROR -> MaterialTheme.colorScheme.error
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.secondary
            ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.primaryContainer
            ListenerVisualState.CONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.primary
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroBadgeBg"
    )
    val badgeFg by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.onTertiary
            ListenerVisualState.ERROR -> MaterialTheme.colorScheme.onError
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.onSecondary
            ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.onPrimaryContainer
            ListenerVisualState.CONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.onPrimary
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroBadgeFg"
    )

    val statusIcon = when (state) {
        ListenerVisualState.CONNECTED -> Icons.Rounded.CloudDone
        ListenerVisualState.CONNECTING -> Icons.Rounded.Sync
        ListenerVisualState.WAITING_NETWORK -> Icons.Rounded.WifiOff
        ListenerVisualState.RECONNECTING -> Icons.Rounded.SyncProblem
        ListenerVisualState.ERROR -> if (status.contains("TLS", ignoreCase = true) || status.contains("rejected", ignoreCase = true)) {
            Icons.Rounded.GppBad
        } else {
            Icons.Rounded.ErrorOutline
        }
        ListenerVisualState.NEEDS_SETUP -> Icons.Rounded.CloudOff
        ListenerVisualState.STANDBY -> Icons.Rounded.CloudQueue
    }

    val transportTag = if (provider == "ntfy") streamMode.uppercase(Locale.ROOT) else "WSS"
    val providerTag = "${provider.uppercase(Locale.ROOT)} · $transportTag"
    val pillLabel = when (state) {
        ListenerVisualState.CONNECTED -> "$providerTag · Live"
        ListenerVisualState.CONNECTING -> "$providerTag · Connecting"
        ListenerVisualState.WAITING_NETWORK -> "$providerTag · Offline"
        ListenerVisualState.RECONNECTING -> "$providerTag · Reconnecting"
        ListenerVisualState.ERROR -> "$providerTag · Attention"
        ListenerVisualState.NEEDS_SETUP -> "Setup required"
        ListenerVisualState.STANDBY -> "$providerTag · Ready"
    }

    val description = when (state) {
        ListenerVisualState.CONNECTED -> "Receiving live push notifications and storing encrypted logs locally."
        ListenerVisualState.CONNECTING -> "Establishing encrypted TLS $transportTag stream session."
        ListenerVisualState.WAITING_NETWORK -> "Waiting for an active internet connection to resume."
        ListenerVisualState.RECONNECTING -> "Connection interrupted. Automatic backoff retry scheduled."
        ListenerVisualState.ERROR -> when {
            status.contains("TLS", ignoreCase = true) || status.contains("rejected", ignoreCase = true) ->
                "Verify your HTTPS server URL, certificate, and access token."
            else -> "Review your connection settings before restarting the listener."
        }
        ListenerVisualState.NEEDS_SETUP -> "Save your HTTPS server URL and credentials in Settings to start listening."
        ListenerVisualState.STANDBY -> "Configured and ready to start background push notifications."
    }

    val pillContainer by animateColorAsState(
        targetValue = if (state == ListenerVisualState.NEEDS_SETUP) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            content.copy(alpha = 0.12f)
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroPillBg"
    )
    val pillContent by animateColorAsState(
        targetValue = if (state == ListenerVisualState.NEEDS_SETUP) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            content
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroPillFg"
    )
    val pillDot by animateColorAsState(
        targetValue = when (state) {
            ListenerVisualState.CONNECTED -> MaterialTheme.colorScheme.tertiary
            ListenerVisualState.ERROR, ListenerVisualState.NEEDS_SETUP -> MaterialTheme.colorScheme.error
            ListenerVisualState.WAITING_NETWORK, ListenerVisualState.RECONNECTING -> MaterialTheme.colorScheme.secondary
            ListenerVisualState.CONNECTING, ListenerVisualState.STANDBY -> MaterialTheme.colorScheme.primary
        },
        animationSpec = ExpressiveMotion.effectsSpring(),
        label = "heroPillDot"
    )

    ExpressiveCard(
        shape = ExpressiveShapes.Hero,
        containerColor = container,
        contentColor = content
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier.size(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = badgeBg,
                    contentColor = badgeFg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(
                            targetState = statusIcon,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "heroStatusIcon"
                        ) { vector ->
                            Icon(
                                imageVector = vector,
                                contentDescription = pillLabel,
                                modifier = Modifier
                                    .size(26.dp)
                                    .rotate(if (vector == Icons.Rounded.Sync) spinAngle else 0f)
                            )
                        }
                    }
                }

                StatusPill(
                    text = pillLabel,
                    containerColor = pillContainer,
                    contentColor = pillContent,
                    dotColor = pillDot,
                    pulsing = state == ListenerVisualState.CONNECTING || state == ListenerVisualState.RECONNECTING
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.headlineMedium,
                    color = content
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = content.copy(alpha = 0.85f)
                )
            }

            AnimatedVisibility(
                visible = showProgress,
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(ExpressiveShapes.Pill),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    color = badgeBg,
                    trackColor = content.copy(alpha = 0.18f)
                )
            }

            Button(
                onClick = onToggleService,
                enabled = !busy && (running || saved),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = ExpressiveShapes.Pill,
                colors = if (running) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            ) {
                AnimatedContent(
                    targetState = running,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "serviceBtnContent"
                ) { active ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (active) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (active) "Stop service" else "Start service",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListenerMetricsCard(
    count: Long,
    storedCount: Int,
    provider: String,
    streamMode: String,
    running: Boolean,
    saved: Boolean,
    onOpenHistory: () -> Unit
) {
    val modeLabel = if (provider == "ntfy") streamMode.uppercase(Locale.ROOT) else "WSS"

    ExpressiveCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.NotificationsActive,
                    size = 46.dp,
                    iconSize = 22.dp,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Notifications received",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Session counter · $storedCount / ${NotificationStore.MAX_LOGS} in history",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                onClick = onOpenHistory,
                shape = ExpressiveShapes.InnerCard,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnimatedContent(
                        targetState = compactCount(count),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "receivedCount"
                    ) { formatted ->
                        Text(
                            text = formatted,
                            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconBadge(
                        icon = Icons.Rounded.History,
                        size = 42.dp,
                        iconSize = 22.dp,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusPill(
                    text = "${provider.uppercase(Locale.ROOT)} · $modeLabel",
                    icon = Icons.Rounded.Sensors,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusPill(
                    text = if (saved) "Configured" else "Not configured",
                    icon = if (saved) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                    containerColor = if (saved) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (saved) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
                StatusPill(
                    text = if (running) "Running" else "Idle",
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    dotColor = if (running) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                    pulsing = false
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(
    listState: LazyListState,
    horizontalPad: Dp,
    twoColumn: Boolean,
    config: Config,
    formSaved: Boolean,
    hasSavedConfig: Boolean,
    switchingProvider: Boolean,
    running: Boolean,
    busy: Boolean,
    attemptedSave: Boolean,
    storedCount: Int,
    notificationStatus: NotificationPermissionStatus,
    batteryUnrestricted: Boolean,
    autoStartBoot: Boolean,
    theme: ThemeMode,
    dynamic: Boolean,
    onNotificationAction: () -> Unit,
    onBatteryAction: () -> Unit,
    onToggleAutoStartBoot: (Boolean) -> Unit,
    onProviderChange: (String) -> Unit,
    onStreamModeChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onGotifyAppIdChange: (String) -> Unit,
    onTokenChange: (String) -> Unit,
    onSaveConfig: () -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleDynamic: (Boolean) -> Unit,
    onRequestClearLogs: () -> Unit,
    onRequestClearData: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "settings_permissions_and_reliability") {
            AdaptiveTwoColumn(
                twoColumn = twoColumn,
                first = {
                    NotificationPermissionCard(
                        status = notificationStatus,
                        onAction = onNotificationAction
                    )
                },
                second = {
                    BackgroundReliabilityCard(
                        batteryUnrestricted = batteryUnrestricted,
                        autoStartBoot = autoStartBoot,
                        saved = hasSavedConfig,
                        busy = busy,
                        onBatteryAction = onBatteryAction,
                        onToggleAutoStartBoot = onToggleAutoStartBoot
                    )
                }
            )
        }

        item(key = "settings_connection_and_appearance") {
            AdaptiveTwoColumn(
                twoColumn = twoColumn,
                first = {
                    ConnectionCard(
                        config = config,
                        saved = formSaved,
                        switchingProvider = switchingProvider,
                        running = running,
                        busy = busy,
                        attemptedSave = attemptedSave,
                        onProviderChange = onProviderChange,
                        onStreamModeChange = onStreamModeChange,
                        onUrlChange = onUrlChange,
                        onTopicChange = onTopicChange,
                        onGotifyAppIdChange = onGotifyAppIdChange,
                        onTokenChange = onTokenChange,
                        onSaveConfig = onSaveConfig
                    )
                },
                second = {
                    AppearanceSection(
                        selectedTheme = theme,
                        dynamic = dynamic,
                        onSelectTheme = onSelectTheme,
                        onToggleDynamic = onToggleDynamic
                    )
                }
            )
        }

        item(key = "settings_about_storage") {
            AboutAndStorageCard(
                busy = busy,
                storedCount = storedCount,
                onRequestClearLogs = onRequestClearLogs,
                onRequestClearData = onRequestClearData
            )
        }
    }
}

@Composable
private fun NotificationPermissionCard(
    status: NotificationPermissionStatus,
    onAction: () -> Unit
) {
    val allowed = status == NotificationPermissionStatus.ALLOWED
    val pillText = when (status) {
        NotificationPermissionStatus.ALLOWED -> "Allowed"
        NotificationPermissionStatus.PERMISSION_REQUIRED -> "Required"
        NotificationPermissionStatus.SYSTEM_DISABLED -> "Blocked"
    }
    val subtitle = when (status) {
        NotificationPermissionStatus.ALLOWED -> "Push alerts and listener status notifications are active."
        NotificationPermissionStatus.PERMISSION_REQUIRED -> "Grant notification permission so incoming ntfy and Gotify alerts appear."
        NotificationPermissionStatus.SYSTEM_DISABLED -> "Notifications are disabled in Android system settings for GotNtfy."
    }
    val actionLabel = when (status) {
        NotificationPermissionStatus.ALLOWED -> "Manage notification settings"
        NotificationPermissionStatus.PERMISSION_REQUIRED -> "Allow notifications"
        NotificationPermissionStatus.SYSTEM_DISABLED -> "Open notification settings"
    }

    ExpressiveCard(
        containerColor = if (allowed) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
        },
        border = if (allowed) null else BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
        animateSize = false
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = if (allowed) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                    containerColor = if (allowed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (allowed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = pillText,
                    icon = if (allowed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                    containerColor = if (allowed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                    contentColor = if (allowed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                )
            }

            if (allowed) {
                OutlinedButton(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = ExpressiveShapes.Pill
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = ExpressiveShapes.Pill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Icon(
                        imageVector = if (status == NotificationPermissionStatus.PERMISSION_REQUIRED) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.AutoMirrored.Rounded.OpenInNew
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun BackgroundReliabilityCard(
    batteryUnrestricted: Boolean,
    autoStartBoot: Boolean,
    saved: Boolean,
    busy: Boolean,
    onBatteryAction: () -> Unit,
    onToggleAutoStartBoot: (Boolean) -> Unit
) {
    ExpressiveCard(animateSize = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = if (batteryUnrestricted) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryAlert,
                    containerColor = if (batteryUnrestricted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (batteryUnrestricted) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Battery & Boot",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (batteryUnrestricted) {
                            "Unrestricted background battery enabled for reliable delivery."
                        } else {
                            "Set Battery to Unrestricted in App Info to prevent Doze disconnects."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = if (batteryUnrestricted) "Unrestricted" else "Optimized",
                    icon = if (batteryUnrestricted) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                    containerColor = if (batteryUnrestricted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (batteryUnrestricted) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            if (!batteryUnrestricted) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(17.dp)
                        )
                        Text(
                            text = "Open App Info → App battery usage → select Unrestricted so Android Doze does not pause your stream.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onBatteryAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = ExpressiveShapes.Pill
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (batteryUnrestricted) "Manage battery settings" else "Open battery settings",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.PowerSettingsNew,
                    size = 40.dp,
                    iconSize = 20.dp,
                    containerColor = if (autoStartBoot && saved) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (autoStartBoot && saved) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Auto-start after reboot",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            !saved -> "Save a valid server configuration first"
                            autoStartBoot -> "Restarts listener automatically after reboot"
                            else -> "Start listener manually after device restarts"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = autoStartBoot && saved,
                    enabled = !busy && saved,
                    onCheckedChange = onToggleAutoStartBoot,
                    thumbContent = {
                        Icon(
                            imageVector = if (autoStartBoot && saved) Icons.Rounded.Check else Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun ConnectionCard(
    config: Config,
    saved: Boolean,
    switchingProvider: Boolean,
    running: Boolean,
    busy: Boolean,
    attemptedSave: Boolean,
    onProviderChange: (String) -> Unit,
    onStreamModeChange: (String) -> Unit,
    onUrlChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onGotifyAppIdChange: (String) -> Unit,
    onTokenChange: (String) -> Unit,
    onSaveConfig: () -> Unit
) {
    val editable = !running && !busy
    val providers = listOf("ntfy", "gotify")
    val streamModes = listOf("wss" to "WSS", "sse" to "SSE")

    val urlError = if (attemptedSave || config.url.isNotEmpty()) config.validateUrl() else null
    val topicError = if (config.provider == "ntfy" && (attemptedSave || config.topic.isNotEmpty())) config.validateTopic() else null
    val appIdError = if (config.provider == "gotify" && config.gotifyAppId.isNotEmpty()) config.validateGotifyAppId() else null
    val tokenError = if ((attemptedSave && config.provider == "gotify") || config.token.isNotEmpty()) config.validateToken() else null

    ExpressiveCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.Wifi,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Connection",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Hidden by default · encrypted in Keystore",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = when {
                        running -> "Locked"
                        saved -> "Saved"
                        else -> "Unsaved"
                    },
                    icon = if (running) Icons.Rounded.Lock else if (saved) Icons.Rounded.CheckCircle else null,
                    containerColor = when {
                        running -> MaterialTheme.colorScheme.secondaryContainer
                        saved -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = when {
                        running -> MaterialTheme.colorScheme.onSecondaryContainer
                        saved -> MaterialTheme.colorScheme.onTertiaryContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            AnimatedVisibility(
                visible = running,
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Stop the listener before editing credentials.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                providers.forEachIndexed { index, provider ->
                    val selected = config.provider == provider
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = providers.size),
                        onClick = { onProviderChange(provider) },
                        selected = selected,
                        enabled = editable,
                        icon = {
                            SegmentedButtonDefaults.Icon(
                                active = selected,
                                inactiveContent = {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = null,
                                        modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                                    )
                                }
                            )
                        },
                        label = {
                            Text(
                                text = provider,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = config.provider == "ntfy",
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "ntfy stream endpoint",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        streamModes.forEachIndexed { index, (value, label) ->
                            val selected = config.streamMode == value
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = streamModes.size),
                                onClick = { onStreamModeChange(value) },
                                selected = selected,
                                enabled = editable,
                                icon = {
                                    SegmentedButtonDefaults.Icon(
                                        active = selected,
                                        inactiveContent = {
                                            Icon(
                                                imageVector = if (value == "wss") Icons.Rounded.Bolt else Icons.Rounded.Stream,
                                                contentDescription = null,
                                                modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                                            )
                                        }
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (value == "wss") "$label (Best)" else label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(17.dp)
                            )
                            Text(
                                text = if (config.streamMode == "sse") {
                                    "SSE (/sse) uses standard HTTPS streaming. Choose this if your reverse proxy or firewall blocks WebSockets."
                                } else {
                                    "WSS (/ws) is recommended. Persistent WebSocket framing uses less CPU and battery with 60s ping keepalive."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                }
            }

            AnimatedVisibility(
                visible = config.provider == "gotify",
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(17.dp)
                        )
                        Text(
                            text = "Client token covers all Gotify apps over WSS (/stream) with automatic HTTPS reconnect backfill. Filter by one or multiple App IDs (optional).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ExpressiveField(
                label = "HTTPS server URL",
                placeholder = if (config.provider == "ntfy") "https://ntfy.example.com" else "https://gotify.example.com",
                value = config.url,
                enabled = editable,
                icon = Icons.Rounded.Language,
                secret = true,
                keyboardType = KeyboardType.Uri,
                monospace = true,
                maxLength = 2048,
                error = urlError,
                resetKey = config.provider,
                onValueChange = onUrlChange
            )

            AnimatedVisibility(
                visible = config.provider == "ntfy",
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                ExpressiveField(
                    label = "Topic(s)",
                    placeholder = "my-alerts or alerts,backups",
                    value = config.topic,
                    enabled = editable,
                    icon = Icons.Rounded.Tag,
                    secret = true,
                    keyboardType = KeyboardType.Password,
                    monospace = true,
                    maxLength = 2048,
                    helperText = "Single topic or comma-separated list (up to ${Config.MAX_NTFY_TOPICS})",
                    error = topicError,
                    resetKey = config.provider,
                    onValueChange = onTopicChange
                )
            }

            AnimatedVisibility(
                visible = config.provider == "gotify",
                enter = expandVertically(ExpressiveMotion.spatialSpring()) + fadeIn(),
                exit = shrinkVertically(ExpressiveMotion.spatialSpring()) + fadeOut()
            ) {
                ExpressiveField(
                    label = "App ID filter(s) (optional)",
                    placeholder = "All apps, or e.g. 1,2,5",
                    value = config.gotifyAppId,
                    enabled = editable,
                    icon = Icons.Rounded.Apps,
                    secret = false,
                    keyboardType = KeyboardType.Ascii,
                    monospace = true,
                    maxLength = 512,
                    helperText = "Leave blank for all apps, or comma-separated App IDs (up to ${Config.MAX_GOTIFY_APP_IDS})",
                    error = appIdError,
                    resetKey = config.provider,
                    onValueChange = onGotifyAppIdChange
                )
            }

            ExpressiveField(
                label = if (config.provider == "ntfy") "Access token (optional)" else "Client token",
                placeholder = if (config.provider == "ntfy") "Bearer token if protected" else "Gotify client token",
                value = config.token,
                enabled = editable,
                icon = Icons.Rounded.Key,
                secret = true,
                keyboardType = KeyboardType.Password,
                monospace = true,
                maxLength = 512,
                error = tokenError,
                resetKey = config.provider,
                onValueChange = onTokenChange
            )

            Button(
                onClick = onSaveConfig,
                enabled = editable,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = ExpressiveShapes.Pill
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.2.dp,
                        strokeCap = StrokeCap.Round,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = if (saved) Icons.Rounded.CheckCircle else Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        saved -> "Saved"
                        switchingProvider && config.validate() == null -> "Switch & save"
                        else -> "Validate & save"
                    },
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun AppearanceSection(
    selectedTheme: ThemeMode,
    dynamic: Boolean,
    onSelectTheme: (ThemeMode) -> Unit,
    onToggleDynamic: (Boolean) -> Unit
) {
    val entries = listOf(
        Triple(ThemeMode.SYSTEM, "System default", "Follow device light or dark mode") to Icons.Rounded.SettingsBrightness,
        Triple(ThemeMode.LIGHT, "Light", "Warm expressive bright surfaces") to Icons.Rounded.LightMode,
        Triple(ThemeMode.DARK, "Dark", "Deep crimson-charcoal surfaces") to Icons.Rounded.DarkMode
    )

    val selectedLabel = when (selectedTheme) {
        ThemeMode.SYSTEM -> "System"
        ThemeMode.LIGHT -> "Light"
        ThemeMode.DARK -> "Dark"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = "Appearance",
            icon = Icons.Rounded.Palette,
            badge = selectedLabel
        )

        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            entries.forEachIndexed { idx, (meta, icon) ->
                val (mode, label, description) = meta
                val selected = selectedTheme == mode
                val shape = ExpressiveShapes.grouped(idx, entries.size)
                val rowBg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    animationSpec = ExpressiveMotion.effectsSpring(),
                    label = "themeModeBg$idx"
                )

                Surface(
                    shape = shape,
                    color = rowBg,
                    border = if (selected) BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .selectable(
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = { onSelectTheme(mode) }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        IconBadge(
                            icon = icon,
                            size = 40.dp,
                            iconSize = 20.dp,
                            containerColor = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ThemePreviewSwatches(mode = mode, dynamicColor = dynamic)
                        RadioButton(
                            selected = selected,
                            onClick = null
                        )
                    }
                }
            }
        }

        ExpressiveCard(animateSize = false) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.Palette,
                    size = 40.dp,
                    iconSize = 20.dp,
                    containerColor = if (dynamic) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (dynamic) MaterialTheme.colorScheme.onTertiaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Dynamic Color",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Adapt colors to your wallpaper",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = dynamic,
                    onCheckedChange = onToggleDynamic,
                    thumbContent = {
                        Icon(
                            imageVector = if (dynamic) Icons.Rounded.Check else Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(SwitchDefaults.IconSize)
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun AboutAndStorageCard(
    busy: Boolean,
    storedCount: Int,
    onRequestClearLogs: () -> Unit,
    onRequestClearData: () -> Unit
) {
    val versionName = BuildConfig.VERSION_NAME
    ExpressiveCard(animateSize = false) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_gotntfy_brand),
                    contentDescription = "GotNtfy logo",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(15.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "GotNtfy",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = ExpressiveShapes.Pill,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Text(
                                text = "v$versionName",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "Encrypted ntfy & Gotify notification listener",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = ExpressiveShapes.InnerCard,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    InfoRow("App Name", "GotNtfy")
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                    InfoRow("Version", versionName)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )
                    InfoRow("Stored Logs", "$storedCount / ${NotificationStore.MAX_LOGS}")
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRequestClearLogs,
                    enabled = !busy && storedCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = ExpressiveShapes.Pill,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Clear Notification Logs", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onRequestClearData,
                    enabled = !busy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = ExpressiveShapes.Pill,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Clear App Data", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun ExpressiveField(
    label: String,
    placeholder: String,
    value: String,
    enabled: Boolean,
    icon: ImageVector,
    secret: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    monospace: Boolean = false,
    maxLength: Int = 2048,
    helperText: String? = null,
    error: String? = null,
    resetKey: Any = Unit,
    onValueChange: (String) -> Unit
) {
    var visible by remember(enabled, resetKey) { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(30000)
            visible = false
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            val sanitized = next.replace("\r", "").replace("\n", "")
            if (sanitized.length <= maxLength) onValueChange(sanitized)
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        isError = error != null,
        supportingText = when {
            error != null -> {
                { Text(error, style = MaterialTheme.typography.labelSmall) }
            }
            helperText != null -> {
                {
                    Text(
                        text = helperText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> null
        },
        singleLine = true,
        shape = ExpressiveShapes.Input,
        textStyle = if (monospace) {
            MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace)
        } else {
            MaterialTheme.typography.bodyLarge
        },
        keyboardOptions = KeyboardOptions(
            autoCorrectEnabled = false,
            keyboardType = keyboardType
        ),
        leadingIcon = { Icon(imageVector = icon, contentDescription = null) },
        visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = {
            if (secret) {
                IconButton(onClick = { visible = !visible }, enabled = enabled) {
                    Icon(
                        imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (visible) "Hide $label" else "Show $label"
                    )
                }
            } else if (enabled && value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear $label",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun compactCount(count: Long): String {
    val (unit, suffix) = when {
        count >= 1_000_000L -> 1_000_000L to "M"
        count >= 100_000L -> 100_000L to "L"
        count >= 1_000L -> 1_000L to "k"
        else -> return count.toString()
    }
    return DecimalFormat("0.#", DecimalFormatSymbols(Locale.ROOT)).format(count.toDouble() / unit) + suffix
}
