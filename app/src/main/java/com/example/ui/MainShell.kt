package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppStage
import com.example.model.MainTab
import com.example.model.PanelUiState
import com.example.ui.components.CrimsonBackgroundLayer
import com.example.ui.components.SideWindowOverlay
import com.example.ui.components.SimDemoBadge
import com.example.ui.screens.CombatSimHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileVipHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TacticalHubScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PanelViewModel

@Composable
fun CrimsonHudApp(viewModel: PanelViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CrimsonBackgroundLayer(
        glowEnabled = state.glowEffectsEnabled,
        glowIntensity = state.glowIntensity
    ) {
        AnimatedContent(
            targetState = state.appStage,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "app_stage_transition"
        ) { stage ->
            when (stage) {
                AppStage.LOADING -> LoadingScreen(
                    progress = state.loadingProgress,
                    statusMessage = state.loadingMessage,
                    onSkip = viewModel::skipBootSequence
                )

                AppStage.LOGIN -> LoginScreen(
                    initialCallsign = state.operatorCallsign,
                    loginError = state.loginError,
                    onSignIn = viewModel::signInDemo
                )

                AppStage.MAIN -> MainControlDeck(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDestination(MainTab.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(MainTab.COMBAT, Icons.Filled.GpsFixed, Icons.Outlined.GpsFixed),
    NavDestination(MainTab.TACTICAL, Icons.Filled.Radar, Icons.Outlined.Radar),
    NavDestination(MainTab.PROFILE, Icons.Filled.Person, Icons.Outlined.Person),
    NavDestination(MainTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
private fun MainControlDeck(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusFeedbackMessage) {
        val msg = state.statusFeedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    // Back button closes Side Window first, otherwise returns to Dashboard
    BackHandler(enabled = state.isSideWindowOpen || state.currentTab != MainTab.DASHBOARD) {
        if (state.isSideWindowOpen) {
            viewModel.toggleSideWindowOpen(false)
        } else {
            viewModel.handleBackToDashboard()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 680.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                HudTopBar(
                    state = state,
                    activeCount = viewModel.activeModuleCount()
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = CarbonSurface.copy(alpha = 0.96f),
                        contentColor = TextPrimary,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateToTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonNeon,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonNeon.copy(alpha = 0.18f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = CarbonSurface.copy(alpha = 0.94f),
                        contentColor = TextPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        mainDestinations.forEach { dest ->
                            val selected = state.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateToTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.title,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CrimsonNeon,
                                    selectedTextColor = CrimsonBright,
                                    indicatorColor = CrimsonNeon.copy(alpha = 0.18f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("rail_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        AnimatedContent(
                            targetState = state.currentTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "tab_content"
                        ) { tab ->
                            when (tab) {
                                MainTab.DASHBOARD -> DashboardScreen(state, viewModel)
                                MainTab.COMBAT -> CombatSimHubScreen(state, viewModel)
                                MainTab.TACTICAL -> TacticalHubScreen(state, viewModel)
                                MainTab.PROFILE -> ProfileVipHubScreen(state, viewModel)
                                MainTab.SETTINGS -> SettingsScreen(state, viewModel)
                            }
                        }
                    }
                }
            }
        }

        SideWindowOverlay(
            state = state,
            viewModel = viewModel
        )
    }
}

@Composable
private fun HudTopBar(
    state: PanelUiState,
    activeCount: Int
) {
    Surface(
        color = ObsidianBlack.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.launcher_icon_emblem_1797395657584),
                    contentDescription = "Crimson HUD Icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, CrimsonNeon, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "CRIMSON HUD",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = "$activeCount MODULES ACTIVE • ${state.currentFps} FPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.masterHudActive) NeonGreen else TextSecondary
                    )
                }
            }

            if (state.showSimWatermark) {
                SimDemoBadge(
                    label = "SIM DEMO",
                    accentColor = CyberAmber
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CarbonElevated,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text(
                        text = state.operatorCallsign,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
