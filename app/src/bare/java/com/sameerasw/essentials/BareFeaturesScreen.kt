package com.sameerasw.essentials

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sameerasw.essentials.data.repository.SettingsRepository
import com.sameerasw.essentials.domain.model.Feature
import com.sameerasw.essentials.domain.registry.FeatureRegistry
import com.sameerasw.essentials.translation.TranslatableText
import com.sameerasw.essentials.ui.core.cards.FeatureCard
import com.sameerasw.essentials.ui.core.containers.RoundedCardContainer
import com.sameerasw.essentials.ui.core.sheets.ImportConfigConfirmationSheet
import com.sameerasw.essentials.ui.core.sheets.PermissionsBottomSheet
import com.sameerasw.essentials.ui.navigation.LocalSelectedFeatureIds
import com.sameerasw.essentials.utils.HapticUtil
import com.sameerasw.essentials.utils.PermissionUIHelper
import com.sameerasw.essentials.viewmodels.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BARE_FEATURE_IDS = listOf(
    "App Ops",
    "Button remap",
    "Hilight",
)

@Composable
fun BareFeaturesScreen(
    viewModel: MainViewModel,
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
) {
    val context = LocalContext.current
    val view = LocalView.current
    val selectedFeatureIds = LocalSelectedFeatureIds.current
    val features = remember {
        BARE_FEATURE_IDS.mapNotNull { id ->
            FeatureRegistry.ALL_FEATURES.find { it.id == id }
        }
    }

    var permissionFeature by remember { mutableStateOf<Feature?>(null) }
    var selectedImportUri by remember { mutableStateOf<Uri?>(null) }
    var showImportConfirmSheet by remember { mutableStateOf(false) }

    val onImportConfig: (Boolean) -> Unit = { keepPrefs ->
        selectedImportUri?.let { uri ->
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    if (viewModel.importConfigs(context, inputStream, keepPrefs)) {
                        Toast
                            .makeText(context, context.getString(R.string.settings_config_imported), Toast.LENGTH_SHORT)
                            .show()
                    } else {
                        Toast
                            .makeText(context, context.getString(R.string.settings_config_import_failed), Toast.LENGTH_SHORT)
                            .show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, context.getString(R.string.settings_config_import_failed), Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            } finally {
                selectedImportUri = null
                showImportConfirmSheet = false
            }
        }
    }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
        ) { uri ->
            uri?.let {
                try {
                    context.contentResolver.openOutputStream(it)?.use { outputStream ->
                        viewModel.exportConfigs(context, outputStream)
                        Toast
                            .makeText(context, context.getString(R.string.settings_config_exported), Toast.LENGTH_SHORT)
                            .show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, context.getString(R.string.settings_config_export_failed), Toast.LENGTH_SHORT).show()
                    e.printStackTrace()
                }
            }
        }

    val importLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            uri?.let {
                selectedImportUri = it
                showImportConfirmSheet = true
            }
        }

    if (showImportConfirmSheet) {
        ImportConfigConfirmationSheet(
            onDismissRequest = {
                showImportConfirmSheet = false
                selectedImportUri = null
            },
            onConfirmOverride = { onImportConfig(false) },
            onConfirmMerge = { onImportConfig(true) },
        )
    }

    permissionFeature?.let { feature ->
        val items = PermissionUIHelper.getPermissionItems(feature.permissionKeys, context, viewModel)
        if (items.isNotEmpty()) {
            PermissionsBottomSheet(
                onDismissRequest = { permissionFeature = null },
                featureTitle = feature.title,
                permissions = items,
            )
        } else {
            permissionFeature = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Bare Essentials",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp),
        )

        RoundedCardContainer(spacing = 2.dp) {
            features.forEach { feature ->
                val isSupported = feature.isDeviceSupported(context)
                FeatureCard(
                    title = feature.title,
                    description = feature.description,
                    iconRes = feature.iconRes,
                    isEnabled = feature.isEnabled(viewModel),
                    isToggleEnabled = feature.isToggleEnabled(viewModel, context),
                    showToggle = feature.showToggle,
                    hasMoreSettings = feature.hasMoreSettings,
                    isBeta = feature.isBeta,
                    isUnsupported = !isSupported,
                    isSelected = feature.id in selectedFeatureIds,
                    onToggle = { enabled -> feature.onToggle(viewModel, context, enabled) },
                    onDisabledToggleClick = {
                        if (feature.permissionKeys.isNotEmpty()) {
                            permissionFeature = feature
                        }
                    },
                    onClick = { onFeatureClick(feature.id) },
                )
            }
            val settingsRepo = remember(context) { SettingsRepository(context) }
            var isGenAiEnabled by remember {
                mutableStateOf(settingsRepo.getBoolean(SettingsRepository.KEY_GENAI_AUTOMATION_ENABLED, false))
            }
            FeatureCard(
                title = "Gemini Nano DIY",
                description = "Use on-device Gemini Nano to create DIY automations",
                iconRes = R.drawable.rounded_auto_awesome_24,
                isEnabled = isGenAiEnabled,
                showToggle = true,
                hasMoreSettings = false,
                onToggle = { enabled ->
                    isGenAiEnabled = enabled
                    settingsRepo.putBoolean(SettingsRepository.KEY_GENAI_AUTOMATION_ENABLED, enabled)
                },
                onClick = {
                    val next = !isGenAiEnabled
                    isGenAiEnabled = next
                    settingsRepo.putBoolean(SettingsRepository.KEY_GENAI_AUTOMATION_ENABLED, next)
                },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Button(
                onClick = {
                    HapticUtil.performVirtualKeyHaptic(view)
                    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                    exportLauncher.launch("essentials_config_$timeStamp.json")
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp),
                shape = ButtonGroupDefaults.connectedLeadingButtonShapes().shape,
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_vertical_align_top_24),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                TranslatableText(R.string.btn_export_config)
            }
            Button(
                onClick = {
                    HapticUtil.performVirtualKeyHaptic(view)
                    importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 44.dp),
                shape = ButtonGroupDefaults.connectedTrailingButtonShapes().shape,
            ) {
                Icon(
                    painter = painterResource(R.drawable.rounded_vertical_align_bottom_24),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                TranslatableText(R.string.btn_import_config)
            }
        }
    }
}
