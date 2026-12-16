package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CombatSubTab
import com.example.model.MainTab
import com.example.model.PanelUiState
import com.example.model.ProfileSubTab
import com.example.model.TacticalSubTab
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.CrimsonNeonToggle
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimDemoBadge
import com.example.ui.components.StatPill
import com.example.ui.components.ToggleFeatureRow
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PanelViewModel

@Composable
fun DashboardScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dash_pulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "pulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Master Control Card
        item {
            NeonPanelCard(
                isActive = state.masterHudActive,
                glowEnabled = state.glowEffectsEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(2.dp, CrimsonNeon.copy(alpha = pulseGlow), CircleShape)
                            .clickable { viewModel.openProfileFeature(ProfileSubTab.PLAYER_INFO) }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.player_avatar_crimson_1797395659080),
                            contentDescription = "Operator Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = state.operatorCallsign,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            SimDemoBadge(label = "VIP DEMO", accentColor = CyberAmber)
                        }
                        Text(
                            text = "${state.playerRank} • ${state.operatorUid}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                    CrimsonNeonToggle(
                        checked = state.masterHudActive,
                        onCheckedChange = viewModel::toggleMasterHud,
                        testTag = "master_hud_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Live Telemetry Summary Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill(
                        label = "FPS",
                        value = "${state.currentFps}",
                        valueColor = if (state.fpsBoostEnabled) NeonGreen else CyberAmber,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "PING",
                        value = "${state.currentPingMs}ms",
                        valueColor = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        label = "TEMP",
                        value = "${state.tempCelsius}°C",
                        valueColor = if (state.tempCelsius > 42f) CrimsonBright else NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrimsonActionButton(
                        text = if (state.fpsBoostEnabled) "Boosted ${state.powerProfile.targetFps}Hz" else "Boost FPS Sim",
                        icon = Icons.Filled.Speed,
                        onClick = { viewModel.triggerFpsBoostSequence() },
                        testTag = "dash_quick_boost_button",
                        modifier = Modifier.weight(1f)
                    )
                    CrimsonActionButton(
                        text = "Open ESP Sim",
                        icon = Icons.Filled.Visibility,
                        isSecondary = true,
                        onClick = { viewModel.openCombatFeature(CombatSubTab.ESP) },
                        testTag = "dash_open_esp_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick ON/OFF Module Matrix
        item {
            SectionHeader(
                title = "Quick Control Toggles",
                subtitle = "Instant ON/OFF simulation switches",
                badgeText = "${viewModel.activeModuleCount()}/5 ACTIVE"
            )
        }

        item {
            NeonPanelCard(isActive = false, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "ESP Overlay Visualizer",
                        subtitle = "Simulated 2D boxes, skeleton & snaplines",
                        icon = Icons.Filled.Visibility,
                        checked = state.espEnabled,
                        onCheckedChange = viewModel::toggleEsp,
                        testTag = "dash_esp_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Aim Assist Simulator",
                        subtitle = "Visual FOV ring & ballistic curve preview",
                        icon = Icons.Filled.CenterFocusStrong,
                        checked = state.aimAssistEnabled,
                        onCheckedChange = viewModel::toggleAimAssist,
                        testTag = "dash_aim_toggle"
                    )
                    ToggleFeatureRow(
                        title = "FPS Turbo Booster",
                        subtitle = "Simulated ${state.powerProfile.targetFps} FPS & RAM flush",
                        icon = Icons.Filled.Speed,
                        checked = state.fpsBoostEnabled,
                        onCheckedChange = viewModel::toggleFpsBoost,
                        accentColor = NeonGreen,
                        testTag = "dash_fps_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Tactical Radar Sweep",
                        subtitle = "Animated circular minimap & sonar ping",
                        icon = Icons.Filled.Radar,
                        checked = state.radarEnabled,
                        onCheckedChange = viewModel::toggleRadar,
                        accentColor = CyberCyan,
                        testTag = "dash_radar_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Custom Crosshair Studio",
                        subtitle = "${state.crosshairStyle.label} • ${state.crosshairColor.label}",
                        icon = Icons.Filled.GpsFixed,
                        checked = state.crosshairEnabled,
                        onCheckedChange = viewModel::toggleCrosshair,
                        accentColor = CyberAmber,
                        testTag = "dash_crosshair_toggle"
                    )
                }
            }
        }

        // Direct Module Launch Grid
        item {
            SectionHeader(
                title = "Panel Modules",
                subtitle = "Tap any module to open its interactive simulator",
                badgeText = "ALL MODULES"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "ESP Visualizer",
                        status = if (state.espEnabled) "ACTIVE" else "STANDBY",
                        icon = Icons.Filled.Visibility,
                        accent = CrimsonNeon,
                        testTag = "tile_esp",
                        onClick = { viewModel.openCombatFeature(CombatSubTab.ESP) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardModuleTile(
                        title = "Aim Assist",
                        status = "${state.aimTargetBone.label.uppercase()} LOCK",
                        icon = Icons.Filled.CenterFocusStrong,
                        accent = CrimsonBright,
                        testTag = "tile_aim",
                        onClick = { viewModel.openCombatFeature(CombatSubTab.AIM_ASSIST) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "Player Radar",
                        status = "${state.radarRangeMeters}M SWEEP",
                        icon = Icons.Filled.Radar,
                        accent = CyberCyan,
                        testTag = "tile_radar",
                        onClick = { viewModel.openTacticalFeature(TacticalSubTab.RADAR) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardModuleTile(
                        title = "Perf Monitor",
                        status = "${state.cpuLoadPercent}% CPU",
                        icon = Icons.Filled.Timeline,
                        accent = NeonGreen,
                        testTag = "tile_perf",
                        onClick = { viewModel.openTacticalFeature(TacticalSubTab.PERFORMANCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "Crosshair Lab",
                        status = state.crosshairStyle.label.uppercase(),
                        icon = Icons.Filled.GpsFixed,
                        accent = CyberAmber,
                        testTag = "tile_crosshair",
                        onClick = { viewModel.openCombatFeature(CombatSubTab.CROSSHAIR) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardModuleTile(
                        title = "VIP Features",
                        status = "${state.vipDemoPacks.count { it.isUnlocked }}/${state.vipDemoPacks.size} DEMO",
                        icon = Icons.Filled.Diamond,
                        accent = CyberAmber,
                        testTag = "tile_vip",
                        onClick = { viewModel.openProfileFeature(ProfileSubTab.PREMIUM) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardModuleTile(
                        title = "FPS Booster",
                        status = "${state.currentFps} FPS",
                        icon = Icons.Filled.Speed,
                        accent = NeonGreen,
                        testTag = "tile_fps",
                        onClick = { viewModel.openTacticalFeature(TacticalSubTab.FPS_BOOSTER) },
                        modifier = Modifier.weight(1f)
                    )
                    DashboardModuleTile(
                        title = "Settings",
                        status = state.recordingPreset.label.split(" ").first().uppercase(),
                        icon = Icons.Filled.Settings,
                        accent = TextSecondary,
                        testTag = "tile_settings",
                        onClick = { viewModel.navigateToTab(MainTab.SETTINGS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DashboardModuleTile(
    title: String,
    status: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = CarbonElevated.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(accent.copy(alpha = 0.12f), ObsidianBlack.copy(alpha = 0.1f))
                    )
                )
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
