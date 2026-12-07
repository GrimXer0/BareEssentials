package com.sameerasw.essentials.services.automation.modules

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.sameerasw.essentials.domain.diy.Automation
import com.sameerasw.essentials.domain.diy.Trigger
import com.sameerasw.essentials.services.automation.executors.CombinedActionExecutor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class IntentModule : AutomationModule {
    companion object {
        const val ID = "intent_module"
    }

    override val id: String = ID

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var appContext: Context? = null
    private var automations: List<Automation> = emptyList()
    private var registeredActions: Set<String> = emptySet()
    private var receiver: BroadcastReceiver? = null

    override fun start(context: Context) {
        appContext = context.applicationContext
        reregisterReceiver()
    }

    override fun stop(context: Context) {
        unregisterReceiver()
        appContext = null
    }

    override fun updateAutomations(automations: List<Automation>) {
        this.automations = automations
        reregisterReceiver()
    }

    private fun reregisterReceiver() {
        val context = appContext ?: return
        val actions =
            automations
                .mapNotNull { (it.trigger as? Trigger.IntentReceived)?.action?.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

        if (actions == registeredActions && receiver != null) return

        unregisterReceiver()
        if (actions.isEmpty()) return

        val filter = IntentFilter().apply {
            actions.forEach { addAction(it) }
        }
        val newReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val incomingAction = intent.action ?: return
                val matching = automations.filter { automation ->
                    val trigger = automation.trigger as? Trigger.IntentReceived ?: return@filter false
                    if (!automation.isEnabled) return@filter false
                    if (trigger.action.trim() != incomingAction) return@filter false
                    val key = trigger.extraKey.trim()
                    if (key.isNotEmpty()) {
                        if (!intent.hasExtra(key)) return@filter false
                        val expectedVal = trigger.extraValue.trim()
                        if (expectedVal.isNotEmpty()) {
                            @Suppress("DEPRECATION")
                            val actualVal = intent.extras?.get(key)?.toString()
                            if (actualVal != expectedVal) return@filter false
                        }
                    }
                    true
                }
                if (matching.isNotEmpty()) {
                    scope.launch {
                        matching.forEach { automation ->
                            CombinedActionExecutor.executeAll(ctx, automation.actionList)
                        }
                    }
                }
            }
        }
        ContextCompat.registerReceiver(context, newReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        receiver = newReceiver
        registeredActions = actions
    }

    private fun unregisterReceiver() {
        val context = appContext
        val current = receiver
        if (context != null && current != null) {
            try {
                context.unregisterReceiver(current)
            } catch (_: Exception) {
            }
        }
        receiver = null
        registeredActions = emptySet()
    }
}
