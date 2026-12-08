package com.sameerasw.essentials.services.automation.executors

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.session.MediaSessionManager
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import com.sameerasw.essentials.domain.diy.Action
import com.sameerasw.essentials.services.NotificationListener
import com.sameerasw.essentials.utils.ShellUtils
import kotlinx.coroutines.delay

object DiyExtensionExecutor {
    fun runAdbCommand(
        context: Context,
        action: Action.RunAdbCommand,
    ) {
        val cmd = action.command.trim()
        if (cmd.isEmpty()) return
        if (!ShellUtils.hasPermission(context)) {
            error("Shizuku or Root permission required to run ADB command")
        }
        ShellUtils.runCommand(context, cmd, featureName = context.getString(action.title))
    }

    fun sendIntent(
        context: Context,
        action: Action.SendIntent,
    ) {
        val intentAction = action.action.trim()
        val intent = Intent().apply {
            if (intentAction.isNotEmpty()) {
                this.action = intentAction
            }
            val pkg = action.packageName.trim()
            val cls = action.className.trim()
            if (pkg.isNotEmpty() && cls.isNotEmpty()) {
                component = ComponentName(pkg, cls)
            } else if (pkg.isNotEmpty()) {
                setPackage(pkg)
            }
            val uriStr = action.dataUri.trim()
            if (uriStr.isNotEmpty()) {
                data = Uri.parse(uriStr)
            }
            parseExtras(action.extras).forEach { (key, value) ->
                when {
                    value.equals("true", ignoreCase = true) -> putExtra(key, true)
                    value.equals("false", ignoreCase = true) -> putExtra(key, false)
                    value.toIntOrNull() != null -> putExtra(key, value.toInt())
                    value.toLongOrNull() != null -> putExtra(key, value.toLong())
                    value.toDoubleOrNull() != null -> putExtra(key, value.toDouble())
                    else -> putExtra(key, value)
                }
            }
        }

        when (action.targetType) {
            Action.IntentTargetType.BROADCAST -> context.sendBroadcast(intent)
            Action.IntentTargetType.ACTIVITY -> {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            Action.IntentTargetType.SERVICE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    try {
                        context.startForegroundService(intent)
                    } catch (_: Exception) {
                        context.startService(intent)
                    }
                } else {
                    context.startService(intent)
                }
            }
        }
    }

    suspend fun playMediaInApp(
        context: Context,
        action: Action.PlayMediaInApp,
    ) {
        val pkg = action.packageName.trim()
        if (pkg.isEmpty()) return

        // 1. Try active MediaSession for the target app first
        if (tryPlayViaActiveSession(context, pkg)) return

        // 2. If not active and launchIfInactive is enabled, launch the app first
        if (action.launchIfInactive) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(launchIntent)
                    delay(1200L)
                    if (tryPlayViaActiveSession(context, pkg)) return
                } catch (_: Exception) {
                }
            }
        }

        // 3. Send targeted ACTION_MEDIA_BUTTON (KEYCODE_MEDIA_PLAY DOWN + UP) to the app
        sendTargetedMediaPlayBroadcast(context, pkg)
    }

    suspend fun setLauncher(
        context: Context,
        action: Action.SetLauncher,
    ) {
        val pkg = action.packageName.trim()
        if (pkg.isEmpty()) return
        if (!ShellUtils.hasPermission(context)) {
            error("Shizuku or Root permission required to set default launcher")
        }
        ShellUtils.runCommand(
            context,
            "cmd role add-role-holder --user 0 android.app.role.HOME $pkg",
            featureName = context.getString(action.title),
        )
        if (action.goHomeAfter) {
            delay(300L)
            ShellUtils.runCommand(
                context,
                "input keyevent KEYCODE_HOME",
                featureName = context.getString(action.title),
            )
        }
    }

    fun setFreezeMode(
        context: Context,
        action: Action.SetFreezeMode,
    ) {
        context.getSharedPreferences("essentials_prefs", Context.MODE_PRIVATE)
            .edit()
            .putInt("freeze_mode", if (action.suspend) 1 else 0)
            .apply()
    }

    private fun tryPlayViaActiveSession(
        context: Context,
        packageName: String,
    ): Boolean {
        return try {
            val sessionManager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
                ?: return false
            val listener = ComponentName(context, NotificationListener::class.java)
            val controller = sessionManager.getActiveSessions(listener)
                .firstOrNull { it.packageName == packageName }
                ?: return false
            controller.transportControls.play()
            true
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun sendTargetedMediaPlayBroadcast(
        context: Context,
        packageName: String,
    ) {
        val baseIntent = Intent(Intent.ACTION_MEDIA_BUTTON).setPackage(packageName)
        val resolved = context.packageManager.queryBroadcastReceivers(baseIntent, 0)
        val targetComponent = resolved.firstOrNull()?.activityInfo?.let {
            ComponentName(it.packageName, it.name)
        }
        val eventTime = SystemClock.uptimeMillis()
        for (keyAction in intArrayOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            val keyEvent = KeyEvent(eventTime, eventTime, keyAction, KeyEvent.KEYCODE_MEDIA_PLAY, 0)
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                if (targetComponent != null) {
                    component = targetComponent
                } else {
                    setPackage(packageName)
                }
                putExtra(Intent.EXTRA_KEY_EVENT, keyEvent)
            }
            context.sendBroadcast(intent)
        }
    }

    private fun parseExtras(raw: String): List<Pair<String, String>> =
        raw
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.contains("=") }
            .mapNotNull { line ->
                val idx = line.indexOf('=')
                if (idx <= 0) null else line.substring(0, idx).trim() to line.substring(idx + 1).trim()
            }
            .toList()
}
