package com.santhoshveer.gotntfy

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.UserManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val appContext = context.applicationContext
        val userManager = appContext.getSystemService(UserManager::class.java)
        if (userManager != null && !userManager.isUserUnlocked) {
            return
        }
        if (!isAutoStartEnabled(appContext)) {
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (!isAutoStartEnabled(appContext) || ListenerService.running.value) {
                    return@launch
                }
                val config = runCatching { Vault(appContext).load() }.getOrNull()
                if (config == null || config.validate() != null) {
                    return@launch
                }
                runCatching {
                    appContext.startForegroundService(Intent(appContext, ListenerService::class.java))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val PREFS_NAME = "appearance"
        private const val KEY_AUTO_START = "auto_start_boot"

        fun isAutoStartEnabled(context: Context): Boolean {
            return context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_AUTO_START, false)
        }

        fun setAutoStartEnabled(context: Context, enabled: Boolean): Boolean {
            val appContext = context.applicationContext
            if (enabled) {
                val config = runCatching { Vault(appContext).load() }.getOrNull()
                if (config == null || config.validate() != null) {
                    return false
                }
            }
            val savedPref = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_AUTO_START, enabled)
                .commit()
            if (!savedPref) return false
            return syncReceiverComponent(appContext, enabled)
        }

        fun syncReceiverComponent(context: Context, enabled: Boolean): Boolean {
            val appContext = context.applicationContext
            val component = ComponentName(appContext, BootReceiver::class.java)
            val state = if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            return runCatching {
                appContext.packageManager.setComponentEnabledSetting(
                    component,
                    state,
                    PackageManager.DONT_KILL_APP
                )
                true
            }.getOrDefault(false)
        }
    }
}
