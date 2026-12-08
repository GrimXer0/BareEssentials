package com.sameerasw.essentials

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sameerasw.essentials.domain.registry.FeatureRegistry
import com.sameerasw.essentials.ui.core.cards.FeatureCard
import com.sameerasw.essentials.ui.core.containers.RoundedCardContainer
import com.sameerasw.essentials.ui.core.sheets.FeatureHelpSheet
import com.sameerasw.essentials.ui.core.sheets.PerAppFreezeModeSheet
import com.sameerasw.essentials.ui.core.sheets.PermissionsBottomSheet
import com.sameerasw.essentials.ui.features.system.FreezeSettingsUI
import com.sameerasw.essentials.ui.features.security.AppOpsSettingsUI
import com.sameerasw.essentials.ui.features.system.ButtonRemapSettingsUI
import com.sameerasw.essentials.ui.features.system.HilightNotificationsSettingsUI
import com.sameerasw.essentials.ui.features.system.HilightProgressSettingsUI
import com.sameerasw.essentials.ui.features.system.HilightSettingsUI
import com.sameerasw.essentials.ui.features.system.HilightStatus
import com.sameerasw.essentials.ui.navigation.AppRoute
import com.sameerasw.essentials.ui.navigation.BottomBarSearch
import com.sameerasw.essentials.ui.navigation.BottomBarSpec
import com.sameerasw.essentials.ui.navigation.ProvideBottomBar
import com.sameerasw.essentials.utils.PermissionUIHelper
import com.sameerasw.essentials.viewmodels.MainViewModel

@Composable
fun BareFeatureSettingsScreen(
    route: AppRoute.FeatureSettings,
    onBack: () -> Unit,
    onNavigateToFeature: (String) -> Unit,
) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    remember(context) { viewModel.check(context) }
    val featureId = route.featureId
    val highlightSetting = route.highlightSetting
    val featureObj = remember(featureId) { FeatureRegistry.ALL_FEATURES.find { it.id == featureId } }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.check(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var appOpsSearchActive by remember { mutableStateOf(false) }
    val appOpsSearchState = rememberTextFieldState()
    var appOpsPage by remember { mutableIntStateOf(0) }
    var showHelpSheet by remember { mutableStateOf(false) }
    var permissionFeatureId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = featureId == "App Ops" && appOpsSearchActive) {
        appOpsSearchActive = false
        appOpsSearchState.clearText()
    }

    if (showHelpSheet && featureObj != null) {
        FeatureHelpSheet(feature = featureObj, viewModel = viewModel) {
            showHelpSheet = false
        }
    }

    permissionFeatureId?.let { id ->
        val feat = FeatureRegistry.ALL_FEATURES.find { it.id == id }
        val items = feat?.let { PermissionUIHelper.getPermissionItems(it.permissionKeys, context, viewModel) }.orEmpty()
        if (feat != null && items.isNotEmpty()) {
            PermissionsBottomSheet(
                onDismissRequest = { permissionFeatureId = null },
                featureTitle = feat.title,
                permissions = items,
            )
        } else {
            permissionFeatureId = null
        }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val scrollState = rememberScrollState()
    val hasScroll = featureId != "App Ops"

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (hasScroll) Modifier.verticalScroll(scrollState) else Modifier),
        ) {
            if (featureId != "App Ops") {
                Spacer(modifier = Modifier.height(statusBarHeight))
            }

            when (featureId) {
                "App Ops" -> {
                    AppOpsSettingsUI(
                        mainViewModel = viewModel,
                        query = appOpsSearchState.text.toString(),
                        onPageChange = { page ->
                            if (page != appOpsPage) appOpsSearchState.clearText()
                            appOpsPage = page
                        },
                    )
                }

                "Button remap" -> {
                    ButtonRemapSettingsUI(
                        viewModel = viewModel,
                        modifier = Modifier.padding(top = 16.dp),
                        highlightSetting = highlightSetting,
                    )
                }

                "Hilight" -> {
                    HilightStatus(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                    val children = remember {
                        listOf("Hilight notifications", "Hilight live progress").mapNotNull { id ->
                            FeatureRegistry.ALL_FEATURES.find { it.id == id }
                        }
                    }
                    if (children.isNotEmpty()) {
                        RoundedCardContainer(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            spacing = 2.dp,
                        ) {
                            children.forEach { child ->
                                FeatureCard(
                                    title = child.title,
                                    description = child.description,
                                    iconRes = child.iconRes,
                                    isEnabled = child.isEnabled(viewModel),
                                    isToggleEnabled = child.isToggleEnabled(viewModel, context),
                                    showToggle = child.showToggle,
                                    hasMoreSettings = child.hasMoreSettings,
                                    isUnsupported = !child.isDeviceSupported(context),
                                    onToggle = { enabled -> child.onToggle(viewModel, context, enabled) },
                                    onDisabledToggleClick = {
                                        if (child.permissionKeys.isNotEmpty()) {
                                            permissionFeatureId = child.id
                                        }
                                    },
                                    onClick = { onNavigateToFeature(child.id) },
                                )
                            }
                        }
                    }
                    HilightSettingsUI(
                        viewModel = viewModel,
                        highlightSetting = highlightSetting,
                    )
                }

                "Hilight notifications" -> {
                    HilightNotificationsSettingsUI(
                        viewModel = viewModel,
                        modifier = Modifier.padding(top = 16.dp),
                        highlightSetting = highlightSetting,
                    )
                }

                "Hilight live progress" -> {
                    HilightProgressSettingsUI(
                        viewModel = viewModel,
                        modifier = Modifier.padding(top = 16.dp),
                        highlightSetting = highlightSetting,
                    )
                }

                "Freeze" -> {
                    var showPerAppFreezeSheet by remember { mutableStateOf(false) }
                    if (showPerAppFreezeSheet) {
                        PerAppFreezeModeSheet(
                            viewModel = viewModel,
                            onDismiss = { showPerAppFreezeSheet = false },
                        )
                    }
                    RoundedCardContainer(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp),
                        spacing = 2.dp,
                    ) {
                        FeatureCard(
                            title = R.string.freeze_per_app_mode_title,
                            description = R.string.freeze_per_app_mode_desc,
                            iconRes = R.drawable.rounded_mode_cool_24,
                            isEnabled = true,
                            showToggle = false,
                            hasMoreSettings = true,
                            onToggle = {},
                            onClick = { showPerAppFreezeSheet = true },
                        )
                    }
                    FreezeSettingsUI(
                        viewModel = viewModel,
                        modifier = Modifier.padding(top = 8.dp),
                        highlightKey = highlightSetting,
                    )
                }
            }

            if (featureId != "App Ops") {
                Spacer(modifier = Modifier.height(150.dp))
            }
        }

        ProvideBottomBar(
            route = route,
            spec = BottomBarSpec(
                title = featureObj?.let { stringResource(it.title) } ?: featureId,
                isBeta = featureObj?.isBeta == true,
                onBack = onBack,
                fabIconRes = if (featureId == "App Ops") R.drawable.rounded_search_24 else null,
                fabAction = if (featureId == "App Ops") { { appOpsSearchActive = true } } else null,
                fabContentDescription = if (featureId == "App Ops") stringResource(R.string.label_search_content_description) else null,
                search = if (featureId == "App Ops" && appOpsSearchActive) {
                    BottomBarSearch(
                        state = appOpsSearchState,
                        placeholder = stringResource(if (appOpsPage == 0) R.string.app_ops_search_apps else R.string.app_ops_search_ops),
                        onClose = {
                            appOpsSearchActive = false
                            appOpsSearchState.clearText()
                        },
                    )
                } else {
                    null
                },
                bottomBlurHeight = if (featureId == "App Ops") 130.dp else null,
                onHelpClick = if (featureObj != null) { { showHelpSheet = true } } else null,
            ),
        )
    }
}
