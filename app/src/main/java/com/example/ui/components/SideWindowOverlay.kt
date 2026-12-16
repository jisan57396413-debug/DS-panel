package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CombatSubTab
import com.example.model.PanelUiState
import com.example.model.TacticalSubTab
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PanelViewModel
import kotlin.math.roundToInt

@Composable
fun SideWindowOverlay(
    state: PanelUiState,
    viewModel: PanelViewModel,
    modifier: Modifier = Modifier
) {
    if (!state.sideWindowButtonVisible) return

    var verticalOffsetPx by remember { mutableFloatStateOf(0f) }
    val infiniteTransition = rememberInfiniteTransition(label = "side_btn_glow")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "side_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Scrim when side window is open
        AnimatedVisibility(
            visible = state.isSideWindowOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { viewModel.toggleSideWindowOpen(false) }
            )
        }

        // Floating Side Edge Trigger Button (draggable vertically)
        AnimatedVisibility(
            visible = !state.isSideWindowOpen,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150)),
            modifier = Modifier
                .align(if (state.sideWindowOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                .offset { IntOffset(0, verticalOffsetPx.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        verticalOffsetPx = (verticalOffsetPx + dragAmount.y).coerceIn(-500f, 500f)
                    }
                }
        ) {
            val tabShape = if (state.sideWindowOnLeft) {
                RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            } else {
                RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
            }

            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("side_window_button")
                    .shadow(
                        elevation = if (state.glowEffectsEnabled) 12.dp else 4.dp,
                        shape = tabShape,
                        ambientColor = CrimsonNeon,
                        spotColor = CrimsonNeon
                    )
                    .clip(tabShape)
                    .clickable { viewModel.toggleSideWindowOpen(true) },
                shape = tabShape,
                color = CarbonElevated.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, CrimsonNeon.copy(alpha = glowPulse))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CrimsonNeon.copy(alpha = 0.24f),
                                    ObsidianBlack.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (state.sideWindowOnLeft) {
                            Icons.AutoMirrored.Filled.KeyboardArrowRight
                        } else {
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft
                        },
                        contentDescription = "Open Side Window",
                        tint = CrimsonBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "DS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "HUD",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = CrimsonBright
                    )
                }
            }
        }

        // Slide-out Floating Side Window Panel
        AnimatedVisibility(
            visible = state.isSideWindowOpen,
            enter = slideInHorizontally(tween(240)) { fullW ->
                if (state.sideWindowOnLeft) -fullW else fullW
            } + fadeIn(tween(200)),
            exit = slideOutHorizontally(tween(200)) { fullW ->
                if (state.sideWindowOnLeft) -fullW else fullW
            } + fadeOut(tween(180)),
            modifier = Modifier.align(
                if (state.sideWindowOnLeft) Alignment.CenterStart else Alignment.CenterEnd
            )
        ) {
            val windowShape = if (state.sideWindowOnLeft) {
                RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)
            } else {
                RoundedCornerShape(topStart = 18.dp, bottomStart = 18.dp)
            }

            Surface(
                modifier = Modifier
                    .width(290.dp)
                    .fillMaxHeight()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(vertical = 12.dp)
                    .testTag("side_window_panel"),
                shape = windowShape,
                color = CarbonSurface.copy(alpha = 0.97f),
                border = BorderStroke(1.5.dp, CrimsonNeon.copy(alpha = 0.8f)),
                shadowElevation = 18.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Side Window Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DS SIDE WINDOW",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CrimsonBright
                            )
                            Text(
                                text = "${state.currentFps} FPS • ${viewModel.activeModuleCount()}/5 ON",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonGreen
                            )
                        }
                        IconButton(
                            onClick = viewModel::toggleSideWindowDockSide,
                            modifier = Modifier.testTag("side_window_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "Switch Left or Right Side",
                                tint = CyberCyan
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleSideWindowOpen(false) },
                            modifier = Modifier.testTag("side_window_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close Side Window",
                                tint = TextSecondary
                            )
                        }
                    }

                    SimDemoBadge(
                        label = "QUICK FLOATING OVERLAY DEMO",
                        accentColor = CyberAmber
                    )

                    // Quick Module Switches
                    ToggleFeatureRow(
                        title = "Master HUD",
                        subtitle = "Global overlay state",
                        icon = Icons.Filled.Visibility,
                        checked = state.masterHudActive,
                        onCheckedChange = viewModel::toggleMasterHud,
                        testTag = "side_master_toggle"
                    )
                    ToggleFeatureRow(
                        title = "ESP Visualizer",
                        subtitle = "Boxes & skeleton",
                        icon = Icons.Filled.Visibility,
                        checked = state.espEnabled,
                        onCheckedChange = viewModel::toggleEsp,
                        testTag = "side_esp_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Aim Assist Sim",
                        subtitle = "${state.aimTargetBone.label} curve",
                        icon = Icons.Filled.CenterFocusStrong,
                        checked = state.aimAssistEnabled,
                        onCheckedChange = viewModel::toggleAimAssist,
                        testTag = "side_aim_toggle"
                    )
                    ToggleFeatureRow(
                        title = "FPS Turbo Sim",
                        subtitle = "${state.powerProfile.targetFps}Hz target",
                        icon = Icons.Filled.Speed,
                        checked = state.fpsBoostEnabled,
                        onCheckedChange = viewModel::toggleFpsBoost,
                        accentColor = NeonGreen,
                        testTag = "side_fps_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Player Radar",
                        subtitle = "${state.radarRangeMeters}m sweep",
                        icon = Icons.Filled.Radar,
                        checked = state.radarEnabled,
                        onCheckedChange = viewModel::toggleRadar,
                        accentColor = CyberCyan,
                        testTag = "side_radar_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Crosshair",
                        subtitle = state.crosshairStyle.label,
                        icon = Icons.Filled.GpsFixed,
                        checked = state.crosshairEnabled,
                        onCheckedChange = viewModel::toggleCrosshair,
                        accentColor = CyberAmber,
                        testTag = "side_crosshair_toggle"
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Quick Actions
                    CrimsonActionButton(
                        text = "Boost FPS Now",
                        icon = Icons.Filled.Speed,
                        onClick = { viewModel.triggerFpsBoostSequence() },
                        testTag = "side_boost_action",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CrimsonChip(
                            label = "ESP",
                            selected = false,
                            onClick = {
                                viewModel.openCombatFeature(CombatSubTab.ESP)
                                viewModel.toggleSideWindowOpen(false)
                            },
                            testTag = "side_jump_esp",
                            modifier = Modifier.weight(1f)
                        )
                        CrimsonChip(
                            label = "Radar",
                            selected = false,
                            onClick = {
                                viewModel.openTacticalFeature(TacticalSubTab.RADAR)
                                viewModel.toggleSideWindowOpen(false)
                            },
                            accentColor = CyberCyan,
                            testTag = "side_jump_radar",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
