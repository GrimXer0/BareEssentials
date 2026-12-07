package com.sameerasw.essentials.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.sameerasw.essentials.R
import com.sameerasw.essentials.domain.diy.Automation
import com.sameerasw.essentials.domain.diy.DIYRepository
import com.sameerasw.essentials.domain.diy.Trigger
import com.sameerasw.essentials.services.automation.executors.CombinedActionExecutor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DiyShortcutActivity : AppCompatActivity() {
    companion object {
        const val ACTION_RUN_DIY_SHORTCUT = "com.sameerasw.essentials.action.RUN_DIY_SHORTCUT"
        const val EXTRA_SHORTCUT_ID = "diy_shortcut_id"

        fun pinShortcut(
            context: Context,
            shortcutId: String,
            label: String,
        ): Boolean {
            if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
            val intent = Intent(context, DiyShortcutActivity::class.java).apply {
                action = ACTION_RUN_DIY_SHORTCUT
                putExtra(EXTRA_SHORTCUT_ID, shortcutId)
            }
            val info = ShortcutInfoCompat.Builder(context, "diy_shortcut_$shortcutId")
                .setShortLabel(label.ifBlank { context.getString(R.string.diy_trigger_app_shortcut) })
                .setIcon(IconCompat.createWithResource(context, R.drawable.rounded_rocket_launch_24))
                .setIntent(intent)
                .build()
            return ShortcutManagerCompat.requestPinShortcut(context, info, null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val shortcutId = intent?.getStringExtra(EXTRA_SHORTCUT_ID)
        if (!shortcutId.isNullOrBlank()) {
            val appCtx = applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                DIYRepository.automations.value
                    .filter {
                        it.isEnabled &&
                            it.type == Automation.Type.TRIGGER &&
                            (it.trigger as? Trigger.AppShortcut)?.shortcutId == shortcutId
                    }
                    .forEach { automation ->
                        CombinedActionExecutor.executeAll(appCtx, automation.actionList)
                    }
            }
        }
        finish()
    }
}
