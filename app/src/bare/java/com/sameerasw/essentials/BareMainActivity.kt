package com.sameerasw.essentials

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import coil.compose.AsyncImage
import com.sameerasw.essentials.domain.DIYTabs
import com.sameerasw.essentials.domain.model.UpdateInfo
import com.sameerasw.essentials.domain.registry.FeatureRegistry
import com.sameerasw.essentials.domain.registry.TabHelpFeatures
import com.sameerasw.essentials.domain.registry.initPermissionRegistry
import com.sameerasw.essentials.translation.TranslatableText
import com.sameerasw.essentials.ui.activities.AutomationEditorScreen
import com.sameerasw.essentials.ui.activities.ModeEditorScreen
import com.sameerasw.essentials.ui.activities.YourAndroidContent
import com.sameerasw.essentials.ui.activities.YourAndroidViewModel
import com.sameerasw.essentials.ui.components.EssentialsFloatingToolbar
import com.sameerasw.essentials.ui.components.ToolbarIconEffect
import com.sameerasw.essentials.ui.components.ToolbarItem
import com.sameerasw.essentials.ui.components.menus.SegmentedDropdownMenu
import com.sameerasw.essentials.ui.components.menus.SegmentedDropdownMenuItem
import com.sameerasw.essentials.ui.composables.DIYScreen
import com.sameerasw.essentials.ui.composables.FreezeGridUI
import com.sameerasw.essentials.ui.core.sheets.AddRepoBottomSheet
import com.sameerasw.essentials.ui.core.sheets.FeatureHelpSheet
import com.sameerasw.essentials.ui.core.sheets.GitHubAuthSheet
import com.sameerasw.essentials.ui.core.sheets.UpdateBottomSheet
import com.sameerasw.essentials.ui.features.modes.ModesScreen
import com.sameerasw.essentials.ui.modifiers.AppRipple
import com.sameerasw.essentials.ui.modifiers.BlurDirection
import com.sameerasw.essentials.ui.modifiers.liquidRipple
import com.sameerasw.essentials.ui.modifiers.progressiveBlur
import com.sameerasw.essentials.ui.modifiers.scrollMotionBlur
import com.sameerasw.essentials.ui.navigation.AppNavTransitions
import com.sameerasw.essentials.ui.navigation.AppNavigationViewModel
import com.sameerasw.essentials.ui.navigation.AppRoute
import com.sameerasw.essentials.ui.navigation.AppRoutes
import com.sameerasw.essentials.ui.navigation.BottomBarHost
import com.sameerasw.essentials.ui.navigation.BottomBarSpec
import com.sameerasw.essentials.ui.navigation.LocalBottomBarHost
import com.sameerasw.essentials.ui.navigation.LocalOpenAutomationId
import com.sameerasw.essentials.ui.navigation.LocalPaneNavigation
import com.sameerasw.essentials.ui.navigation.LocalSelectedFeatureIds
import com.sameerasw.essentials.ui.navigation.PaneNavigation
import com.sameerasw.essentials.ui.navigation.ProvideBottomBar
import com.sameerasw.essentials.ui.navigation.ROUTE_METADATA_KEY
import com.sameerasw.essentials.ui.navigation.TwoPaneScene
import com.sameerasw.essentials.ui.navigation.TwoPaneSceneStrategy
import com.sameerasw.essentials.ui.navigation.UnderlayBlur
import com.sameerasw.essentials.ui.navigation.openFeatureIds
import com.sameerasw.essentials.ui.navigation.rememberPaneLayout
import com.sameerasw.essentials.ui.state.LocalMenuStateManager
import com.sameerasw.essentials.ui.state.MenuStateManager
import com.sameerasw.essentials.ui.theme.EssentialsTheme
import com.sameerasw.essentials.ui.theme.fabContainerColor
import com.sameerasw.essentials.ui.theme.fabContentColor
import com.sameerasw.essentials.utils.DeviceUtils
import com.sameerasw.essentials.utils.HapticUtil
import com.sameerasw.essentials.viewmodels.AppUpdatesViewModel
import com.sameerasw.essentials.viewmodels.GitHubAuthViewModel
import com.sameerasw.essentials.viewmodels.MainViewModel
import java.util.concurrent.CancellationException
import kotlin.math.abs
import kotlinx.coroutines.launch

class BareMainActivity : AppCompatActivity() {
    val viewModel: MainViewModel by viewModels()
    val updatesViewModel: AppUpdatesViewModel by viewModels()
    val gitHubAuthViewModel: GitHubAuthViewModel by viewModels()
    private val navViewModel: AppNavigationViewModel by viewModels()
    private val bottomBarHost = BottomBarHost()

    private val bareTabs = listOf(
        DIYTabs.ESSENTIALS,
        DIYTabs.FREEZE,
        DIYTabs.DIY,
        DIYTabs.MODES,
        DIYTabs.YOUR_ANDROID,
    )

    @OptIn(ExperimentalSharedTransitionApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        if (savedInstanceState == null) {
            AppRoutes.fromIntent(intent)?.let { navViewModel.navigate(it) }
        }

        HapticUtil.initialize(this)
        initPermissionRegistry()
        viewModel.check(this)

        setContent {
            val isPitchBlackThemeEnabled by viewModel.isPitchBlackThemeEnabled
            val isBlurEnabled by viewModel.isBlurEnabled
            val isSwipeTabsEnabled by viewModel.isSwipeTabsEnabled

            EssentialsTheme(pitchBlackTheme = isPitchBlackThemeEnabled) {
                CompositionLocalProvider(
                    LocalMenuStateManager provides remember { MenuStateManager() },
                    LocalBottomBarHost provides bottomBarHost,
                    LocalPaneNavigation provides remember {
                        PaneNavigation(
                            pop = { navViewModel.pop() },
                            lastNavWasPop = { navViewModel.lastNavWasPop },
                        )
                    },
                ) {
                    val backStack = navViewModel.backStack
                    val topRoute = backStack.lastOrNull() ?: AppRoute.Home
                    val isAtHome = backStack.size <= 1
                    val paneLayout = rememberPaneLayout()
                    val paneStrategy = remember(paneLayout) { TwoPaneSceneStrategy(paneLayout) }
                    navViewModel.isTwoPane = paneLayout != null
                    val barRoute = topRoute
                    val barAtHome = barRoute is AppRoute.Home
                    val context = LocalContext.current
                    val view = LocalView.current

                    var showGitHubAuthSheet by remember { mutableStateOf(false) }
                    var showNewAutomationSheet by remember { mutableStateOf(false) }
                    var showNewModeSheet by remember { mutableStateOf(false) }
                    var helpTab by remember { mutableStateOf<DIYTabs?>(null) }
                    helpTab?.let { tab ->
                        FeatureHelpSheet(TabHelpFeatures.forTab(tab), viewModel) { helpTab = null }
                    }
                    var isSearchActive by remember { mutableStateOf(false) }
                    var freezeSearchQuery by remember { mutableStateOf("") }
                    var freezeSearchSubmitSignal by remember { mutableIntStateOf(0) }
                    val gitHubToken by viewModel.gitHubToken
                    val gitHubUser by gitHubAuthViewModel.currentUser

                    LaunchedEffect(Unit) {
                        gitHubAuthViewModel.loadCachedUser(context)
                    }

                    LaunchedEffect(gitHubToken) {
                        if (gitHubToken != null && gitHubUser == null) {
                            gitHubAuthViewModel.loadUser(gitHubToken!!, context)
                        }
                    }

                    LaunchedEffect(Unit) {
                        viewModel.check(context)
                        if (!viewModel.isPostNotificationsEnabled.value) {
                            viewModel.requestNotificationPermission(this@BareMainActivity)
                        }
                        updatesViewModel.loadTrackedRepos(context)
                    }

                    val tabs = bareTabs
                    val pagerState = rememberPagerState(
                        initialPage = 0,
                        pageCount = { tabs.size },
                    )
                    val tabSwitchProgress = remember { Animatable(1f) }
                    var tabSwitchDirection by remember { mutableFloatStateOf(1f) }
                    val jumpToTab: suspend (Int) -> Unit = { target ->
                        val current = pagerState.currentPage
                        if (abs(target - current) <= 1) {
                            pagerState.animateScrollToPage(target)
                        } else {
                            tabSwitchDirection = if (target > current) 1f else -1f
                            tabSwitchProgress.snapTo(0f)
                            pagerState.scrollToPage(target)
                            tabSwitchProgress.animateTo(
                                1f,
                                spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow,
                                ),
                            )
                        }
                    }

                    LaunchedEffect(navViewModel.pendingTab) {
                        navViewModel.pendingTab?.let { tab ->
                            val index = tabs.indexOf(tab)
                            if (index != -1) jumpToTab(index)
                            navViewModel.pendingTab = null
                        }
                    }

                    LaunchedEffect(intent) {
                        intent?.getStringExtra("target_tab")?.let { tabName ->
                            try {
                                val tab = DIYTabs.valueOf(tabName)
                                val index = tabs.indexOf(tab)
                                if (index != -1) {
                                    pagerState.scrollToPage(index)
                                }
                                intent.removeExtra("target_tab")
                            } catch (_: Exception) {
                            }
                        }
                    }

                    LaunchedEffect(pagerState) {
                        var isFirst = true
                        snapshotFlow { pagerState.currentPage }.collect {
                            if (isFirst) {
                                isFirst = false
                            } else if (isSwipeTabsEnabled) {
                                HapticUtil.performHeavyHaptic(view)
                            }
                        }
                    }

                    var lastSwipeHapticBucket by remember { mutableIntStateOf(0) }
                    LaunchedEffect(pagerState) {
                        snapshotFlow { pagerState.currentPageOffsetFraction }.collect { offset ->
                            if (!isSwipeTabsEnabled) return@collect
                            val fraction = abs(offset)
                            val currentBucket = (fraction * 10).toInt()
                            if (currentBucket != lastSwipeHapticBucket) {
                                if (fraction > 0f) {
                                    HapticUtil.performSliderHaptic(view)
                                }
                                lastSwipeHapticBucket = currentBucket
                            }
                        }
                    }

                    val backProgress = remember { Animatable(0f) }
                    val scope = rememberCoroutineScope()

                    PredictiveBackHandler(enabled = isAtHome && pagerState.currentPage != 0) { progress ->
                        try {
                            progress.collect { backEvent ->
                                backProgress.snapTo(backEvent.progress)
                            }
                            scope.launch { jumpToTab(0) }
                            scope.launch {
                                backProgress.animateTo(0f, animationSpec = tween(400))
                            }
                        } catch (_: CancellationException) {
                            scope.launch {
                                backProgress.animateTo(0f, animationSpec = tween(300))
                            }
                        }
                    }

                    if (showGitHubAuthSheet) {
                        GitHubAuthSheet(
                            viewModel = gitHubAuthViewModel,
                            onDismissRequest = { showGitHubAuthSheet = false },
                        )
                    }

                    var showAddRepoSheet by remember { mutableStateOf(false) }
                    var repoToShowReleaseNotesFullName by remember { mutableStateOf<String?>(null) }
                    val trackedRepos by updatesViewModel.trackedRepos

                    val yourAndroidViewModel: YourAndroidViewModel = viewModel()
                    val deviceInfo = remember { DeviceUtils.getDeviceInfo(context) }
                    var showFabProfileMenu by remember { mutableStateOf(false) }

                    val backupAppListLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json"),
                    ) { uri ->
                        uri?.let { yourAndroidViewModel.exportAppList(context, it) }
                    }

                    val exportLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json"),
                    ) { uri ->
                        uri?.let {
                            contentResolver.openOutputStream(it)?.use { outputStream ->
                                updatesViewModel.exportTrackedRepos(context, outputStream)
                                Toast.makeText(
                                    context,
                                    getString(R.string.msg_export_success),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    }

                    val importLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument(),
                    ) { uri ->
                        uri?.let {
                            contentResolver.openInputStream(it)?.use { inputStream ->
                                if (updatesViewModel.importTrackedRepos(context, inputStream)) {
                                    updatesViewModel.loadTrackedRepos(context)
                                    Toast.makeText(
                                        context,
                                        getString(R.string.msg_import_success),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        getString(R.string.msg_import_failed),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            }
                        }
                    }

                    if (showAddRepoSheet) {
                        AddRepoBottomSheet(
                            viewModel = updatesViewModel,
                            onDismissRequest = {
                                showAddRepoSheet = false
                                updatesViewModel.clearSearch()
                            },
                            onTrackClick = {
                                showAddRepoSheet = false
                                updatesViewModel.clearSearch()
                            },
                        )
                    }

                    if (repoToShowReleaseNotesFullName != null) {
                        val repo = trackedRepos.find { it.fullName == repoToShowReleaseNotesFullName }
                        if (repo != null) {
                            val isNotesLoading = repo.latestReleaseBody.isNullOrBlank()
                            UpdateBottomSheet(
                                updateInfo = UpdateInfo(
                                    versionName = repo.latestTagName,
                                    releaseNotes = repo.latestReleaseBody ?: "",
                                    downloadUrl = repo.downloadUrl ?: "",
                                    releaseUrl = repo.latestReleaseUrl ?: "",
                                    isUpdateAvailable = repo.isUpdateAvailable,
                                ),
                                isChecking = isNotesLoading,
                                onDismissRequest = { repoToShowReleaseNotesFullName = null },
                            )
                        } else {
                            repoToShowReleaseNotesFullName = null
                        }
                    }

                    val tabContent: @Composable (DIYTabs, PaddingValues) -> Unit = { tab, contentPadding ->
                        val tabNameInToolbar =
                            viewModel.isToolbarShowLabels.value && tabs.size <= DIYTabs.MAX_LABELED_TOOLBAR_ITEMS
                        when (tab) {
                            DIYTabs.ESSENTIALS -> {
                                BareFeaturesScreen(
                                    viewModel = viewModel,
                                    onFeatureClick = { featureId ->
                                        navViewModel.navigate(AppRoute.FeatureSettings(featureId))
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = contentPadding,
                                )
                            }

                            DIYTabs.FREEZE -> {
                                FreezeGridUI(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = contentPadding,
                                    onGetStartedClick = {
                                        navViewModel.navigate(AppRoute.FeatureSettings("Freeze"))
                                    },
                                    onSettingsClick = {
                                        navViewModel.navigate(AppRoute.FeatureSettings("Freeze"))
                                    },
                                    searchQuery = freezeSearchQuery,
                                    searchSubmitSignal = freezeSearchSubmitSignal,
                                    onHelpClick = { helpTab = DIYTabs.FREEZE },
                                    tabNameInToolbar = tabNameInToolbar,
                                )
                            }

                            DIYTabs.DIY -> {
                                DIYScreen(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = contentPadding,
                                    showNewAutomationSheet = showNewAutomationSheet,
                                    onDismissNewAutomationSheet = { showNewAutomationSheet = false },
                                    onNewAutomationClick = { showNewAutomationSheet = true },
                                    onHelpClick = { helpTab = DIYTabs.DIY },
                                    tabNameInToolbar = tabNameInToolbar,
                                )
                            }

                            DIYTabs.MODES -> {
                                ModesScreen(
                                    viewModel = viewModel,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = contentPadding,
                                    showNewModeSheet = showNewModeSheet,
                                    onDismissNewModeSheet = { showNewModeSheet = false },
                                    onNewModeClick = { showNewModeSheet = true },
                                    onModeClick = { navViewModel.navigate(AppRoute.ModeEditor(it)) },
                                    onHelpClick = { helpTab = DIYTabs.MODES },
                                    tabNameInToolbar = tabNameInToolbar,
                                )
                            }

                            DIYTabs.YOUR_ANDROID -> {
                                YourAndroidContent(
                                    deviceInfo = deviceInfo,
                                    updatesViewModel = updatesViewModel,
                                    hasRunStartupAnimation = yourAndroidViewModel.hasRunStartupAnimation,
                                    onAnimationRun = { yourAndroidViewModel.hasRunStartupAnimation = true },
                                    exportLauncher = exportLauncher,
                                    importLauncher = importLauncher,
                                    backupAppListLauncher = backupAppListLauncher,
                                    viewModel = yourAndroidViewModel,
                                    onAddRepoClick = { showAddRepoSheet = true },
                                    onShowReleaseNotes = { repoToShowReleaseNotesFullName = it },
                                    modifier = Modifier.fillMaxSize(),
                                    onHelpClick = { helpTab = DIYTabs.YOUR_ANDROID },
                                )
                            }

                            else -> Unit
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        Scaffold(
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            topBar = {},
                        ) { _ ->
                            val statusBarHeightPx = with(LocalDensity.current) {
                                WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx()
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .progressiveBlur(
                                        blurRadius = if (isBlurEnabled) 40f else 0f,
                                        height = statusBarHeightPx * 1.15f,
                                        direction = BlurDirection.TOP,
                                    ),
                            ) {
                                val currentTab = remember(pagerState.currentPage) {
                                    tabs.getOrNull(pagerState.currentPage) ?: DIYTabs.FREEZE
                                }

                                val focusManager = LocalFocusManager.current
                                val searchFocusRequester = remember { FocusRequester() }
                                val pageTab = (barRoute as? AppRoute.TabPage)?.tab
                                val closeSearch = {
                                    focusManager.clearFocus()
                                    freezeSearchQuery = ""
                                    isSearchActive = false
                                }

                                BackHandler(enabled = (isAtHome || pageTab == DIYTabs.FREEZE) && isSearchActive) {
                                    closeSearch()
                                }

                                LaunchedEffect(pagerState.currentPage) {
                                    if (isSearchActive) closeSearch()
                                }

                                SharedTransitionLayout(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .zIndex(1f),
                                ) {
                                    val bottomBarState = rememberSharedContentState(key = "bottom_bar")
                                    val isDetail = !barAtHome
                                    val detailSpec = if (isDetail) bottomBarHost.specFor(barRoute) else null
                                    val detailSearch = detailSpec?.search
                                    val routeTitle = when (val route = barRoute) {
                                        is AppRoute.FeatureSettings ->
                                            FeatureRegistry.ALL_FEATURES
                                                .find { it.id == route.featureId }
                                                ?.let { stringResource(it.title) }
                                                ?: route.featureId
                                        is AppRoute.TabPage -> stringResource(route.tab.displayTitle)
                                        else -> ""
                                    }
                                    val barMode = if (((barAtHome || pageTab == DIYTabs.FREEZE) && isSearchActive) || detailSearch != null) {
                                        "search"
                                    } else {
                                        "bar"
                                    }

                                    AnimatedVisibility(
                                        visible = detailSpec?.hidden != true,
                                        enter = fadeIn() + slideInVertically { it },
                                        exit = fadeOut() + slideOutVertically { it },
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.BottomCenter,
                                        ) {
                                            AnimatedContent(
                                                targetState = barMode,
                                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                                label = "bottom_bar",
                                            ) { mode ->
                                                val morphBounds = if (transition.isRunning) {
                                                    Modifier.sharedBounds(bottomBarState, this@AnimatedContent)
                                                } else {
                                                    Modifier
                                                }

                                                if (mode == "search") {
                                                    LaunchedEffect(Unit) { searchFocusRequester.requestFocus() }
                                                    Surface(
                                                        modifier = Modifier
                                                            .then(morphBounds)
                                                            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                                                            .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                                            .fillMaxWidth(),
                                                        shape = SearchBarDefaults.inputFieldShape,
                                                        color = SearchBarDefaults.colors().containerColor,
                                                        shadowElevation = 6.dp,
                                                    ) {
                                                        if (detailSearch != null) {
                                                            SearchBarDefaults.InputField(
                                                                detailSearch.state,
                                                                onSearch = { focusManager.clearFocus() },
                                                                expanded = true,
                                                                onExpandedChange = {},
                                                                modifier = Modifier.focusRequester(searchFocusRequester),
                                                                placeholder = { Text(detailSearch.placeholder, maxLines = 1) },
                                                                leadingIcon = {
                                                                    IconButton(onClick = {
                                                                        HapticUtil.performVirtualKeyHaptic(view)
                                                                        focusManager.clearFocus()
                                                                        detailSearch.onClose()
                                                                    }) {
                                                                        Icon(
                                                                            painter = painterResource(id = R.drawable.rounded_arrow_back_24),
                                                                            contentDescription = stringResource(R.string.content_desc_back),
                                                                        )
                                                                    }
                                                                },
                                                                trailingIcon = {
                                                                    if (detailSearch.state.text.isNotEmpty()) {
                                                                        IconButton(onClick = { detailSearch.state.clearText() }) {
                                                                            Icon(
                                                                                painter = painterResource(id = R.drawable.rounded_close_24),
                                                                                contentDescription = stringResource(R.string.action_clear),
                                                                            )
                                                                        }
                                                                    }
                                                                },
                                                            )
                                                        } else {
                                                            SearchBarDefaults.InputField(
                                                                query = freezeSearchQuery,
                                                                onQueryChange = { freezeSearchQuery = it },
                                                                onSearch = {
                                                                    focusManager.clearFocus()
                                                                    freezeSearchSubmitSignal++
                                                                },
                                                                expanded = true,
                                                                onExpandedChange = {},
                                                                modifier = Modifier.focusRequester(searchFocusRequester),
                                                                placeholder = {
                                                                    Text(
                                                                        stringResource(R.string.search_frozen_apps_placeholder),
                                                                        maxLines = 1,
                                                                    )
                                                                },
                                                                leadingIcon = {
                                                                    IconButton(onClick = {
                                                                        HapticUtil.performVirtualKeyHaptic(view)
                                                                        closeSearch()
                                                                    }) {
                                                                        Icon(
                                                                            painter = painterResource(id = R.drawable.rounded_arrow_back_24),
                                                                            contentDescription = stringResource(R.string.content_desc_back),
                                                                        )
                                                                    }
                                                                },
                                                                trailingIcon = {
                                                                    if (freezeSearchQuery.isNotEmpty()) {
                                                                        IconButton(onClick = { freezeSearchQuery = "" }) {
                                                                            Icon(
                                                                                painter = painterResource(id = R.drawable.rounded_close_24),
                                                                                contentDescription = stringResource(R.string.action_clear),
                                                                            )
                                                                        }
                                                                    }
                                                                },
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    EssentialsFloatingToolbar(
                                                        modifier = morphBounds,
                                                        selectedIndex = pagerState.currentPage,
                                                        itemSlots = tabs.size,
                                                        showLabels = viewModel.isToolbarShowLabels.value && tabs.size <= DIYTabs.MAX_LABELED_TOOLBAR_ITEMS,
                                                        title = if (isDetail) detailSpec?.title ?: routeTitle else null,
                                                        isBeta = isDetail && detailSpec?.isBeta == true,
                                                        onBackClick = if (isDetail) detailSpec?.onBack ?: { navViewModel.pop() } else null,
                                                        backCollapsed = isDetail && bottomBarHost.dismissProgress >= AppNavTransitions.thresholdProgress,
                                                        items = tabs.mapIndexed { index, tab ->
                                                            ToolbarItem(
                                                                iconRes = tab.iconRes,
                                                                labelRes = tab.title,
                                                                onClick = {
                                                                    HapticUtil.performUIHaptic(view)
                                                                    scope.launch { jumpToTab(index) }
                                                                },
                                                                effect = when (tab) {
                                                                    DIYTabs.FREEZE -> ToolbarIconEffect.REVEAL
                                                                    DIYTabs.YOUR_ANDROID -> ToolbarIconEffect.SHAKE
                                                                    DIYTabs.DIY -> ToolbarIconEffect.FILL
                                                                    DIYTabs.MODES -> ToolbarIconEffect.SHINE
                                                                    else -> ToolbarIconEffect.LOGO
                                                                },
                                                            )
                                                        },
                                                        floatingActionButton = {
                                                            var fabCenter by remember { mutableStateOf(Offset.Zero) }
                                                            Box(
                                                                Modifier.onGloballyPositioned { fabCenter = it.boundsInRoot().center },
                                                            ) {
                                                                FloatingActionButton(
                                                                    onClick = {
                                                                        HapticUtil.performVirtualKeyHaptic(view)
                                                                        if (isDetail) {
                                                                            (detailSpec?.fabAction ?: detailSpec?.onHelpClick)?.invoke()
                                                                        } else when (currentTab) {
                                                                            DIYTabs.ESSENTIALS -> {
                                                                                helpTab = DIYTabs.ESSENTIALS
                                                                            }

                                                                            DIYTabs.FREEZE -> {
                                                                                AppRipple.fire(fabCenter)
                                                                                isSearchActive = true
                                                                            }

                                                                            DIYTabs.DIY -> {
                                                                                showNewAutomationSheet = true
                                                                            }

                                                                            DIYTabs.MODES -> {
                                                                                showNewModeSheet = true
                                                                            }

                                                                            DIYTabs.YOUR_ANDROID -> {
                                                                                if (gitHubUser != null) {
                                                                                    showFabProfileMenu = true
                                                                                } else {
                                                                                    showGitHubAuthSheet = true
                                                                                }
                                                                            }

                                                                            else -> Unit
                                                                        }
                                                                    },
                                                                    containerColor = fabContainerColor(),
                                                                    contentColor = fabContentColor(),
                                                                    shape = MaterialTheme.shapes.large,
                                                                    elevation = FloatingActionButtonDefaults.elevation(
                                                                        0.dp,
                                                                        0.dp,
                                                                        0.dp,
                                                                        0.dp,
                                                                    ),
                                                                ) {
                                                                    val fabKey: Any = if (isDetail) "detail:${detailSpec?.fabIconRes}" else currentTab
                                                                    AnimatedContent(
                                                                        targetState = fabKey,
                                                                        transitionSpec = {
                                                                            (fadeIn() + scaleIn(initialScale = 0.6f)) togetherWith
                                                                                (fadeOut() + scaleOut(targetScale = 0.6f))
                                                                        },
                                                                        label = "fab_icon",
                                                                    ) { key ->
                                                                        if (key !is DIYTabs) {
                                                                            Icon(
                                                                                painter = painterResource(id = detailSpec?.fabIconRes ?: R.drawable.rounded_help_24),
                                                                                contentDescription = detailSpec?.fabContentDescription ?: stringResource(R.string.action_help_guide),
                                                                            )
                                                                        } else {
                                                                            when (key) {
                                                                                DIYTabs.ESSENTIALS -> {
                                                                                    Icon(
                                                                                        painter = painterResource(id = R.drawable.rounded_help_24),
                                                                                        contentDescription = stringResource(R.string.action_help_guide),
                                                                                    )
                                                                                }

                                                                                DIYTabs.FREEZE -> {
                                                                                    Icon(
                                                                                        painter = painterResource(id = R.drawable.rounded_search_24),
                                                                                        contentDescription = stringResource(R.string.label_search_content_description),
                                                                                    )
                                                                                }

                                                                                DIYTabs.DIY -> {
                                                                                    Icon(
                                                                                        painter = painterResource(id = R.drawable.rounded_add_24),
                                                                                        contentDescription = stringResource(R.string.diy_editor_new_title),
                                                                                    )
                                                                                }

                                                                                DIYTabs.MODES -> {
                                                                                    Icon(
                                                                                        painter = painterResource(id = R.drawable.rounded_add_24),
                                                                                        contentDescription = stringResource(R.string.action_new_mode),
                                                                                    )
                                                                                }

                                                                                DIYTabs.YOUR_ANDROID -> {
                                                                                    if (gitHubUser != null) {
                                                                                        AsyncImage(
                                                                                            model = gitHubUser!!.avatarUrl,
                                                                                            contentDescription = stringResource(R.string.action_profile),
                                                                                            contentScale = ContentScale.Crop,
                                                                                            modifier = Modifier
                                                                                                .size(24.dp)
                                                                                                .clip(CircleShape),
                                                                                            placeholder = painterResource(id = R.drawable.brand_github),
                                                                                            error = painterResource(id = R.drawable.brand_github),
                                                                                        )
                                                                                    } else {
                                                                                        Icon(
                                                                                            painter = painterResource(id = R.drawable.brand_github),
                                                                                            contentDescription = stringResource(R.string.action_sign_in_github),
                                                                                        )
                                                                                    }
                                                                                }

                                                                                else -> Unit
                                                                            }
                                                                        }
                                                                    }
                                                                }

                                                                if (((!isDetail && currentTab == DIYTabs.YOUR_ANDROID) || pageTab == DIYTabs.YOUR_ANDROID) && gitHubUser != null) {
                                                                    SegmentedDropdownMenu(
                                                                        expanded = showFabProfileMenu,
                                                                        onDismissRequest = { showFabProfileMenu = false },
                                                                    ) {
                                                                        SegmentedDropdownMenuItem(
                                                                            text = { Text(gitHubUser!!.name ?: gitHubUser!!.login) },
                                                                            onClick = { showFabProfileMenu = false },
                                                                            leadingIcon = {
                                                                                Icon(
                                                                                    painter = painterResource(id = R.drawable.brand_github),
                                                                                    contentDescription = null,
                                                                                )
                                                                            },
                                                                        )
                                                                        SegmentedDropdownMenuItem(
                                                                            text = { TranslatableText(R.string.action_sign_out) },
                                                                            onClick = {
                                                                                gitHubAuthViewModel.signOut(context)
                                                                                showFabProfileMenu = false
                                                                            },
                                                                            leadingIcon = {
                                                                                Icon(
                                                                                    painter = painterResource(id = R.drawable.rounded_logout_24),
                                                                                    contentDescription = null,
                                                                                )
                                                                            },
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                val isMotionBlurEnabled by viewModel.isMotionBlurEnabled
                                val bottomBlurHeight by animateDpAsState(
                                    targetValue = when {
                                        isAtHome -> 130.dp
                                        else -> bottomBarHost.specFor(topRoute)?.bottomBlurHeight ?: 150.dp
                                    },
                                    label = "bottom_blur_height",
                                )
                                val bottomBlurHeightPx = with(LocalDensity.current) { bottomBlurHeight.toPx() }

                                CompositionLocalProvider(
                                    LocalSelectedFeatureIds provides if (paneLayout != null) backStack.openFeatureIds() else emptySet(),
                                    LocalOpenAutomationId provides if (paneLayout != null) (topRoute as? AppRoute.AutomationEditor)?.automationId else null,
                                ) {
                                    AppNavTransitions.TrackPredictiveBackRelease()
                                    NavDisplay(
                                        backStack = backStack,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .liquidRipple(
                                                trigger = AppRipple.trigger,
                                                origin = AppRipple.origin,
                                                enabled = viewModel.isRippleEnabled.value,
                                                durationMillis = 2800,
                                                amplitudeDp = 34f,
                                                frequency = 12f,
                                                decay = 4.5f,
                                                speedDp = 1400f,
                                            )
                                            .progressiveBlur(
                                                blurRadius = if (isBlurEnabled) 40f else 0f,
                                                height = bottomBlurHeightPx,
                                                direction = BlurDirection.BOTTOM,
                                            ),
                                        onBack = { navViewModel.pop() },
                                        sceneStrategies = listOf(paneStrategy),
                                        entryDecorators = listOf(
                                            rememberSaveableStateHolderNavEntryDecorator(),
                                            rememberViewModelStoreNavEntryDecorator(),
                                            remember { AppNavTransitions.predictiveBackDecorator<AppRoute>() },
                                        ),
                                        transitionSpec = {
                                            if (initialState is TwoPaneScene || targetState is TwoPaneScene) AppNavTransitions.paneFade() else AppNavTransitions.push()
                                        },
                                        popTransitionSpec = {
                                            if (initialState is TwoPaneScene || targetState is TwoPaneScene) AppNavTransitions.paneFade() else AppNavTransitions.pop()
                                        },
                                        predictivePopTransitionSpec = { swipeEdge ->
                                            if (initialState is TwoPaneScene || targetState is TwoPaneScene) AppNavTransitions.paneFade() else AppNavTransitions.predictivePop(swipeEdge)
                                        },
                                        entryProvider = entryProvider<AppRoute> {
                                            entry<AppRoute.Home>(metadata = mapOf(ROUTE_METADATA_KEY to AppRoute.Home)) {
                                                UnderlayBlur(route = AppRoute.Home, backStack = backStack, lastNavWasPop = navViewModel.lastNavWasPop) {
                                                    CompositionLocalProvider(
                                                        LocalViewModelStoreOwner provides this@BareMainActivity,
                                                    ) {
                                                        HorizontalPager(
                                                            state = pagerState,
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .scale(1f - (backProgress.value * 0.05f))
                                                                .alpha(1f - (backProgress.value * 0.3f))
                                                                .graphicsLayer {
                                                                    val p = tabSwitchProgress.value
                                                                    alpha = p.coerceIn(0f, 1f)
                                                                    translationX = (1f - p) * tabSwitchDirection * 48.dp.toPx()
                                                                    val sc = 0.96f + 0.04f * p
                                                                    scaleX = sc
                                                                    scaleY = sc
                                                                }
                                                                .scrollMotionBlur(pagerState, enabled = isMotionBlurEnabled),
                                                            userScrollEnabled = isSwipeTabsEnabled && !isSearchActive && isAtHome,
                                                            key = { tabs.getOrNull(it)?.name ?: "page_$it" },
                                                        ) { targetPage ->
                                                            val statusBarHeight = WindowInsets.statusBars
                                                                .asPaddingValues()
                                                                .calculateTopPadding()
                                                            val contentPadding = PaddingValues(
                                                                top = statusBarHeight,
                                                                bottom = 150.dp,
                                                                start = 16.dp,
                                                                end = 16.dp,
                                                            )
                                                            tabs.getOrNull(targetPage)?.let { tabContent(it, contentPadding) }
                                                        }
                                                    }
                                                }
                                            }
                                            entry<AppRoute.TabPage>(metadata = { mapOf(ROUTE_METADATA_KEY to it) }) { route ->
                                                UnderlayBlur(route = route, backStack = backStack, lastNavWasPop = navViewModel.lastNavWasPop) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(MaterialTheme.colorScheme.surfaceContainer),
                                                    ) {
                                                        CompositionLocalProvider(
                                                            LocalViewModelStoreOwner provides this@BareMainActivity,
                                                        ) {
                                                            tabContent(
                                                                route.tab,
                                                                PaddingValues(
                                                                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding(),
                                                                    bottom = 150.dp,
                                                                    start = 16.dp,
                                                                    end = 16.dp,
                                                                ),
                                                            )
                                                        }
                                                        ProvideBottomBar(
                                                            route = route,
                                                            spec = BottomBarSpec(
                                                                title = stringResource(route.tab.displayTitle),
                                                                onBack = { navViewModel.pop() },
                                                                onHelpClick = { helpTab = route.tab },
                                                                fabIconRes = when (route.tab) {
                                                                    DIYTabs.FREEZE -> R.drawable.rounded_search_24
                                                                    DIYTabs.DIY -> R.drawable.rounded_add_24
                                                                    DIYTabs.MODES -> R.drawable.rounded_add_24
                                                                    DIYTabs.YOUR_ANDROID -> R.drawable.brand_github
                                                                    else -> null
                                                                },
                                                                fabContentDescription = when (route.tab) {
                                                                    DIYTabs.FREEZE -> stringResource(R.string.label_search_content_description)
                                                                    DIYTabs.DIY -> stringResource(R.string.diy_editor_new_title)
                                                                    DIYTabs.MODES -> stringResource(R.string.action_new_mode)
                                                                    DIYTabs.YOUR_ANDROID -> stringResource(
                                                                        if (gitHubUser != null) R.string.action_profile else R.string.action_sign_in_github,
                                                                    )
                                                                    else -> null
                                                                },
                                                                fabAction = when (route.tab) {
                                                                    DIYTabs.FREEZE -> { { isSearchActive = true } }
                                                                    DIYTabs.DIY -> { { showNewAutomationSheet = true } }
                                                                    DIYTabs.MODES -> { { showNewModeSheet = true } }
                                                                    DIYTabs.YOUR_ANDROID -> {
                                                                        {
                                                                            if (gitHubUser != null) {
                                                                                showFabProfileMenu = true
                                                                            } else {
                                                                                showGitHubAuthSheet = true
                                                                            }
                                                                        }
                                                                    }
                                                                    else -> null
                                                                },
                                                            ),
                                                        )
                                                    }
                                                }
                                            }
                                            entry<AppRoute.AutomationEditor>(metadata = { mapOf(ROUTE_METADATA_KEY to it) }) { route ->
                                                UnderlayBlur(route = route, backStack = backStack, lastNavWasPop = navViewModel.lastNavWasPop) {
                                                    CompositionLocalProvider(LocalViewModelStoreOwner provides this@BareMainActivity) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(MaterialTheme.colorScheme.surfaceContainer),
                                                        ) {
                                                            AutomationEditorScreen(
                                                                route = route,
                                                                onBack = { navViewModel.pop() },
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            entry<AppRoute.ModeEditor>(metadata = { mapOf(ROUTE_METADATA_KEY to it) }) { route ->
                                                UnderlayBlur(route = route, backStack = backStack, lastNavWasPop = navViewModel.lastNavWasPop) {
                                                    CompositionLocalProvider(LocalViewModelStoreOwner provides this@BareMainActivity) {
                                                        ModeEditorScreen(
                                                            route = route,
                                                            onBack = { navViewModel.pop() },
                                                        )
                                                    }
                                                }
                                            }
                                            entry<AppRoute.FeatureSettings>(metadata = { mapOf(ROUTE_METADATA_KEY to it) }) { route ->
                                                UnderlayBlur(route = route, backStack = backStack, lastNavWasPop = navViewModel.lastNavWasPop) {
                                                    CompositionLocalProvider(LocalViewModelStoreOwner provides this@BareMainActivity) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(MaterialTheme.colorScheme.surfaceContainer),
                                                        ) {
                                                            BareFeatureSettingsScreen(
                                                                route = route,
                                                                onBack = { navViewModel.pop() },
                                                                onNavigateToFeature = { id ->
                                                                    navViewModel.navigate(AppRoute.FeatureSettings(id))
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.check(this)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        AppRoutes.fromIntent(intent)?.let { navViewModel.navigate(it) }
    }

    override fun startActivity(
        intent: Intent,
        options: Bundle?,
    ) {
        val route = AppRoutes.fromIntent(intent)
        if (route != null && intent.component?.className != BareMainActivity::class.java.name) {
            navViewModel.navigate(route)
            return
        }
        super.startActivity(intent, options)
    }
}
