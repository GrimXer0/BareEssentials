package com.sameerasw.essentials.ui.core.sheets

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sameerasw.essentials.R
import com.sameerasw.essentials.domain.diy.Action
import com.sameerasw.essentials.domain.diy.Trigger
import com.sameerasw.essentials.ui.activities.DiyShortcutActivity
import com.sameerasw.essentials.utils.LauncherUtils
import com.sameerasw.essentials.utils.PerAppFreezeModeStore
import com.sameerasw.essentials.viewmodels.MainViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdbCommandSettingsSheet(
    initialAction: Action.RunAdbCommand,
    onDismiss: () -> Unit,
    onSave: (Action.RunAdbCommand) -> Unit,
) {
    var command by remember(initialAction) { mutableStateOf(initialAction.command) }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_action_adb_command),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.diy_action_adb_command_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                label = { Text(stringResource(R.string.diy_action_adb_command_hint)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 5,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { onSave(Action.RunAdbCommand(command = command.trim())) },
                enabled = command.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendIntentSettingsSheet(
    initialAction: Action.SendIntent,
    onDismiss: () -> Unit,
    onSave: (Action.SendIntent) -> Unit,
) {
    var action by remember(initialAction) { mutableStateOf(initialAction.action) }
    var packageName by remember(initialAction) { mutableStateOf(initialAction.packageName) }
    var className by remember(initialAction) { mutableStateOf(initialAction.className) }
    var dataUri by remember(initialAction) { mutableStateOf(initialAction.dataUri) }
    var extras by remember(initialAction) { mutableStateOf(initialAction.extras) }
    var targetType by remember(initialAction) { mutableStateOf(initialAction.targetType) }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_action_send_intent),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = targetType == Action.IntentTargetType.BROADCAST,
                    onClick = { targetType = Action.IntentTargetType.BROADCAST },
                    label = { Text(stringResource(R.string.diy_action_send_intent_target_broadcast)) },
                )
                FilterChip(
                    selected = targetType == Action.IntentTargetType.ACTIVITY,
                    onClick = { targetType = Action.IntentTargetType.ACTIVITY },
                    label = { Text(stringResource(R.string.diy_action_send_intent_target_activity)) },
                )
                FilterChip(
                    selected = targetType == Action.IntentTargetType.SERVICE,
                    onClick = { targetType = Action.IntentTargetType.SERVICE },
                    label = { Text(stringResource(R.string.diy_action_send_intent_target_service)) },
                )
            }
            OutlinedTextField(
                value = action,
                onValueChange = { action = it },
                label = { Text(stringResource(R.string.diy_action_send_intent_action_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = packageName,
                onValueChange = { packageName = it },
                label = { Text(stringResource(R.string.diy_action_send_intent_package_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = className,
                onValueChange = { className = it },
                label = { Text(stringResource(R.string.diy_action_send_intent_class_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = dataUri,
                onValueChange = { dataUri = it },
                label = { Text(stringResource(R.string.diy_action_send_intent_data_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = extras,
                onValueChange = { extras = it },
                label = { Text(stringResource(R.string.diy_action_send_intent_extras_hint)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4,
            )
            Button(
                onClick = {
                    onSave(
                        Action.SendIntent(
                            action = action.trim(),
                            packageName = packageName.trim(),
                            className = className.trim(),
                            dataUri = dataUri.trim(),
                            extras = extras.trim(),
                            targetType = targetType,
                        ),
                    )
                },
                enabled = action.isNotBlank() || (packageName.isNotBlank() && className.isNotBlank()),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentTriggerSettingsSheet(
    initialTrigger: Trigger.IntentReceived?,
    onDismiss: () -> Unit,
    onSave: (Trigger.IntentReceived) -> Unit,
) {
    var action by remember(initialTrigger) { mutableStateOf(initialTrigger?.action ?: "") }
    var extraKey by remember(initialTrigger) { mutableStateOf(initialTrigger?.extraKey ?: "") }
    var extraValue by remember(initialTrigger) { mutableStateOf(initialTrigger?.extraValue ?: "") }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_trigger_intent_received),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = action,
                onValueChange = { action = it },
                label = { Text(stringResource(R.string.diy_trigger_intent_action_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = extraKey,
                onValueChange = { extraKey = it },
                label = { Text(stringResource(R.string.diy_trigger_intent_extra_key_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = extraValue,
                onValueChange = { extraValue = it },
                label = { Text(stringResource(R.string.diy_trigger_intent_extra_value_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = extraKey.isNotBlank(),
            )
            Button(
                onClick = {
                    onSave(
                        Trigger.IntentReceived(
                            action = action.trim(),
                            extraKey = extraKey.trim(),
                            extraValue = extraValue.trim(),
                        ),
                    )
                },
                enabled = action.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShortcutTriggerSettingsSheet(
    initialTrigger: Trigger.AppShortcut?,
    onDismiss: () -> Unit,
    onSave: (Trigger.AppShortcut) -> Unit,
) {
    val context = LocalContext.current
    val shortcutId = remember(initialTrigger) {
        initialTrigger?.shortcutId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
    }
    var label by remember(initialTrigger) { mutableStateOf(initialTrigger?.label ?: "") }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_trigger_app_shortcut),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text(stringResource(R.string.diy_trigger_app_shortcut_label_hint)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedButton(
                onClick = {
                    val ok = DiyShortcutActivity.pinShortcut(context, shortcutId, label.trim())
                    Toast.makeText(
                        context,
                        context.getString(
                            if (ok) R.string.diy_trigger_app_shortcut_pinned else R.string.diy_trigger_app_shortcut_pin_unsupported,
                        ),
                        Toast.LENGTH_SHORT,
                    ).show()
                },
                enabled = label.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.diy_trigger_app_shortcut_pin))
            }
            Button(
                onClick = {
                    onSave(Trigger.AppShortcut(shortcutId = shortcutId, label = label.trim()))
                },
                enabled = label.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayMediaInAppSettingsSheet(
    initialAction: Action.PlayMediaInApp,
    onDismiss: () -> Unit,
    onSave: (Action.PlayMediaInApp) -> Unit,
) {
    var packageName by remember(initialAction) { mutableStateOf(initialAction.packageName) }
    var appName by remember(initialAction) { mutableStateOf(initialAction.appName) }
    var launchIfInactive by remember(initialAction) { mutableStateOf(initialAction.launchIfInactive) }
    var showAppPicker by remember { mutableStateOf(false) }

    if (showAppPicker) {
        SingleAppSelectionSheet(
            includeSelf = false,
            onDismissRequest = { showAppPicker = false },
            onAppSelected = { app ->
                packageName = app.packageName
                appName = app.appName
                showAppPicker = false
            },
        )
    }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_action_play_media_in_app),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedButton(
                onClick = { showAppPicker = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (appName.isNotBlank()) "$appName ($packageName)" else if (packageName.isNotBlank()) packageName else stringResource(R.string.diy_action_play_media_select_app),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.diy_action_play_media_launch_if_inactive),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = launchIfInactive,
                    onCheckedChange = { launchIfInactive = it },
                )
            }
            Button(
                onClick = {
                    onSave(
                        Action.PlayMediaInApp(
                            packageName = packageName.trim(),
                            appName = appName.trim(),
                            launchIfInactive = launchIfInactive,
                        ),
                    )
                },
                enabled = packageName.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetLauncherSettingsSheet(
    initialAction: Action.SetLauncher,
    onDismiss: () -> Unit,
    onSave: (Action.SetLauncher) -> Unit,
) {
    val context = LocalContext.current
    val launchers = remember(context) {
        LauncherUtils.installedLaunchers(context).map { pkg ->
            pkg to LauncherUtils.label(context, pkg)
        }
    }
    var selectedPkg by remember(initialAction) { mutableStateOf(initialAction.packageName) }
    var selectedName by remember(initialAction) { mutableStateOf(initialAction.appName) }
    var goHomeAfter by remember(initialAction) { mutableStateOf(initialAction.goHomeAfter) }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_action_set_launcher),
                style = MaterialTheme.typography.titleLarge,
            )
            if (launchers.isEmpty()) {
                Text(
                    text = stringResource(R.string.diy_action_set_launcher_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                launchers.forEach { (pkg, name) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedPkg = pkg
                                selectedName = name
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selectedPkg == pkg,
                            onClick = {
                                selectedPkg = pkg
                                selectedName = name
                            },
                        )
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(text = name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = pkg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.diy_action_set_launcher_go_home),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Switch(
                    checked = goHomeAfter,
                    onCheckedChange = { goHomeAfter = it },
                )
            }
            Button(
                onClick = {
                    onSave(
                        Action.SetLauncher(
                            packageName = selectedPkg.trim(),
                            appName = selectedName.trim(),
                            goHomeAfter = goHomeAfter,
                        ),
                    )
                },
                enabled = selectedPkg.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetFreezeModeSettingsSheet(
    initialAction: Action.SetFreezeMode,
    onDismiss: () -> Unit,
    onSave: (Action.SetFreezeMode) -> Unit,
) {
    var suspend by remember(initialAction) { mutableStateOf(initialAction.suspend) }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.diy_action_set_freeze_mode),
                style = MaterialTheme.typography.titleLarge,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = !suspend,
                    onClick = { suspend = false },
                    label = { Text(stringResource(R.string.diy_freeze_mode_disable)) },
                )
                FilterChip(
                    selected = suspend,
                    onClick = { suspend = true },
                    label = { Text(stringResource(R.string.diy_freeze_mode_suspend)) },
                )
            }
            Button(
                onClick = { onSave(Action.SetFreezeMode(suspend = suspend)) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerAppFreezeModeSheet(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val pickedApps by viewModel.freezePickedApps
    var overrides by remember { mutableStateOf(PerAppFreezeModeStore.getAll(context)) }

    EssentialsBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.freeze_per_app_mode_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(R.string.freeze_per_app_mode_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (pickedApps.isEmpty()) {
                Text(
                    text = stringResource(R.string.freeze_per_app_mode_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                pickedApps.forEach { app ->
                    val current = overrides[app.packageName]
                    val label = when (current) {
                        0 -> stringResource(R.string.diy_freeze_mode_disable)
                        1 -> stringResource(R.string.diy_freeze_mode_suspend)
                        else -> stringResource(R.string.diy_freeze_mode_default)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(text = app.appName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FilterChip(
                            selected = current != null,
                            onClick = {
                                val next: Int? = when (current) {
                                    null -> 1
                                    1 -> 0
                                    else -> null
                                }
                                PerAppFreezeModeStore.setOverride(context, app.packageName, next)
                                overrides = PerAppFreezeModeStore.getAll(context)
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
    }
}
