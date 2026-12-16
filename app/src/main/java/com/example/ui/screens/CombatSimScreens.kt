package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CombatSubTab
import com.example.model.CrosshairColorOption
import com.example.model.CrosshairStyle
import com.example.model.EspColorTheme
import com.example.model.PanelUiState
import com.example.model.TargetBone
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.CrimsonChip
import com.example.ui.components.CrimsonNeonToggle
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimDemoBadge
import com.example.ui.components.TelemetrySlider
import com.example.ui.components.ToggleFeatureRow
import com.example.ui.theme.BorderSubtle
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CombatSimHubScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-navigation segmented row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CombatSubTab.entries.forEach { tab ->
                CrimsonChip(
                    label = tab.title,
                    selected = state.combatSubTab == tab,
                    onClick = { viewModel.openCombatFeature(tab) },
                    testTag = "combat_tab_${tab.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (state.combatSubTab) {
            CombatSubTab.ESP -> EspVisualizerScreen(state, viewModel)
            CombatSubTab.AIM_ASSIST -> AimAssistSimulatorScreen(state, viewModel)
            CombatSubTab.CROSSHAIR -> CrosshairPreviewScreen(state, viewModel)
        }
    }
}

@Composable
fun EspVisualizerScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val espColor = state.espColorTheme.color
    val infiniteTransition = rememberInfiniteTransition(label = "esp_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "esp_pulse"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "ESP Visualizer",
                subtitle = "Interactive overlay simulation preview (tap targets)",
                badgeText = "VISUAL SIM ONLY"
            )
        }

        // Interactive ESP Viewport Canvas
        item {
            NeonPanelCard(
                isActive = state.espEnabled,
                accentColor = espColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.espEnabled) "LIVE VIEWPORT SIMULATION" else "ESP SIMULATOR PAUSED",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.espEnabled) espColor else TextMuted
                    )
                    CrimsonNeonToggle(
                        checked = state.espEnabled,
                        onCheckedChange = viewModel::toggleEsp,
                        accentColor = espColor,
                        testTag = "esp_master_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF060508))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                        .pointerInput(state.espTargets) {
                            detectTapGestures { tap ->
                                val tapX = tap.x / size.width
                                val tapY = tap.y / size.height
                                val nearest = state.espTargets.minByOrNull { t ->
                                    hypot(t.xFraction - tapX, t.yFraction - tapY)
                                }
                                if (nearest != null) {
                                    viewModel.selectEspTarget(nearest.id)
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Perspective grid lines
                        val stepX = size.width / 8f
                        val stepY = size.height / 6f
                        for (i in 1..7) {
                            drawLine(
                                color = Color(0xFF1A1218),
                                start = Offset(i * stepX, 0f),
                                end = Offset(i * stepX, size.height),
                                strokeWidth = 1f
                            )
                        }
                        for (j in 1..5) {
                            drawLine(
                                color = Color(0xFF1A1218),
                                start = Offset(0f, j * stepY),
                                end = Offset(size.width, j * stepY),
                                strokeWidth = 1f
                            )
                        }

                        // Horizon line
                        drawLine(
                            color = espColor.copy(alpha = 0.2f),
                            start = Offset(0f, size.height * 0.25f),
                            end = Offset(size.width, size.height * 0.25f),
                            strokeWidth = 1.5f
                        )

                        val center = Offset(size.width / 2f, size.height / 2f)

                        // FOV Ring
                        if (state.espEnabled) {
                            drawCircle(
                                color = espColor.copy(alpha = 0.35f * pulse),
                                radius = size.minDimension * state.espFovRadius,
                                center = center,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                )
                            )
                        }

                        // Simulated Loot Crate Highlights
                        if (state.espEnabled && state.espLootHighlight) {
                            val lootPos = Offset(size.width * 0.18f, size.height * 0.72f)
                            drawRect(
                                color = CyberAmber,
                                topLeft = Offset(lootPos.x - 14f, lootPos.y - 10f),
                                size = Size(28f, 20f),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }

                        // Simulated ESP Targets
                        if (state.espEnabled) {
                            state.espTargets.forEach { target ->
                                val tx = size.width * target.xFraction
                                val ty = size.height * target.yFraction
                                val boxW = 54.dp.toPx()
                                val boxH = 88.dp.toPx()
                                val topLeft = Offset(tx - boxW / 2f, ty - boxH / 2f)
                                val targetAccent = if (target.id == state.selectedEspTargetId) CyberAmber else espColor

                                // Snapline from bottom-center
                                if (state.espSnaplines) {
                                    drawLine(
                                        color = targetAccent.copy(alpha = 0.55f),
                                        start = Offset(size.width / 2f, size.height),
                                        end = Offset(tx, ty + boxH / 2f),
                                        strokeWidth = 1.3.dp.toPx()
                                    )
                                }

                                // 2D Corner Bounding Box
                                if (state.espBoxes) {
                                    drawRect(
                                        color = targetAccent.copy(alpha = 0.85f),
                                        topLeft = topLeft,
                                        size = Size(boxW, boxH),
                                        style = Stroke(width = if (target.id == state.selectedEspTargetId) 2.2.dp.toPx() else 1.4.dp.toPx())
                                    )
                                }

                                // Skeleton Rig
                                if (state.espSkeleton) {
                                    val head = Offset(tx, topLeft.y + boxH * 0.16f)
                                    val neck = Offset(tx, topLeft.y + boxH * 0.28f)
                                    val pelvis = Offset(tx, topLeft.y + boxH * 0.62f)
                                    val leftArm = Offset(tx - boxW * 0.34f, topLeft.y + boxH * 0.48f)
                                    val rightArm = Offset(tx + boxW * 0.34f, topLeft.y + boxH * 0.48f)
                                    val leftFoot = Offset(tx - boxW * 0.24f, topLeft.y + boxH * 0.92f)
                                    val rightFoot = Offset(tx + boxW * 0.24f, topLeft.y + boxH * 0.92f)

                                    drawCircle(targetAccent, radius = 6.dp.toPx(), center = head, style = Stroke(2f))
                                    drawLine(targetAccent, neck, pelvis, strokeWidth = 2f)
                                    drawLine(targetAccent, neck, leftArm, strokeWidth = 2f)
                                    drawLine(targetAccent, neck, rightArm, strokeWidth = 2f)
                                    drawLine(targetAccent, pelvis, leftFoot, strokeWidth = 2f)
                                    drawLine(targetAccent, pelvis, rightFoot, strokeWidth = 2f)
                                }

                                // HP Bar
                                if (state.espDistanceHp) {
                                    val barX = topLeft.x - 7.dp.toPx()
                                    drawLine(
                                        color = Color(0xFF2B1C22),
                                        start = Offset(barX, topLeft.y),
                                        end = Offset(barX, topLeft.y + boxH),
                                        strokeWidth = 3.dp.toPx()
                                    )
                                    val hpColor = if (target.hpPercent > 0.5f) NeonGreen else CyberAmber
                                    drawLine(
                                        color = hpColor,
                                        start = Offset(barX, topLeft.y + boxH),
                                        end = Offset(barX, topLeft.y + boxH * (1f - target.hpPercent)),
                                        strokeWidth = 3.dp.toPx()
                                    )
                                }
                            }
                        }
                    }

                    // Overlay Callsign Badges for selected target
                    val selected = state.espTargets.firstOrNull { it.id == state.selectedEspTargetId }
                    if (state.espEnabled && selected != null) {
                        SimDemoBadge(
                            label = "LOCKED: ${selected.callsign} • ${selected.distanceMeters}m • HP ${(selected.hpPercent * 100).roundToInt()}%",
                            accentColor = CyberAmber,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        )
                    }
                    SimDemoBadge(
                        label = "SIM VIEWPORT",
                        accentColor = espColor,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CrimsonActionButton(
                        text = "Spawn Wave",
                        icon = Icons.Filled.AddCircleOutline,
                        onClick = viewModel::spawnEspWave,
                        testTag = "esp_spawn_wave_button",
                        modifier = Modifier.weight(1f)
                    )
                    CrimsonActionButton(
                        text = "Reset",
                        icon = Icons.Filled.Refresh,
                        isSecondary = true,
                        onClick = viewModel::resetEspTargets,
                        testTag = "esp_reset_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ESP Color Theme + FOV Slider
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ESP COLOR THEME & FOV",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EspColorTheme.entries.forEach { theme ->
                        CrimsonChip(
                            label = theme.label,
                            selected = state.espColorTheme == theme,
                            onClick = { viewModel.setEspColorTheme(theme) },
                            accentColor = theme.color,
                            testTag = "esp_color_${theme.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                TelemetrySlider(
                    label = "Simulated FOV Radius",
                    valueText = "${(state.espFovRadius * 360).roundToInt()} px",
                    value = state.espFovRadius,
                    onValueChange = viewModel::setEspFovRadius,
                    valueRange = 0.15f..0.55f,
                    accentColor = espColor,
                    testTag = "esp_fov_slider"
                )
            }
        }

        // ESP Layer Toggles
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "2D Bounding Boxes",
                        subtitle = "Neon target frame outline",
                        icon = Icons.Filled.Visibility,
                        checked = state.espBoxes,
                        onCheckedChange = viewModel::toggleEspBoxes,
                        accentColor = espColor,
                        testTag = "esp_boxes_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Skeleton Bone Rig",
                        subtitle = "Simulated joint tracking lines",
                        icon = Icons.Filled.TrackChanges,
                        checked = state.espSkeleton,
                        onCheckedChange = viewModel::toggleEspSkeleton,
                        accentColor = espColor,
                        testTag = "esp_skeleton_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Snaplines",
                        subtitle = "Tracer vectors from HUD base",
                        icon = Icons.Filled.CenterFocusStrong,
                        checked = state.espSnaplines,
                        onCheckedChange = viewModel::toggleEspSnaplines,
                        accentColor = espColor,
                        testTag = "esp_snaplines_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Health & Distance Bar",
                        subtitle = "Vertical HP meter + range readout",
                        icon = Icons.Filled.Visibility,
                        checked = state.espDistanceHp,
                        onCheckedChange = viewModel::toggleEspDistanceHp,
                        accentColor = espColor,
                        testTag = "esp_hp_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Loot Crate Highlight",
                        subtitle = "Amber supply box indicator",
                        icon = Icons.Filled.Visibility,
                        checked = state.espLootHighlight,
                        onCheckedChange = viewModel::toggleEspLoot,
                        accentColor = CyberAmber,
                        testTag = "esp_loot_toggle"
                    )
                }
            }
        }
    }
}

@Composable
fun AimAssistSimulatorScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val infiniteTransition = rememberInfiniteTransition(label = "aim_sim")
    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "orbit"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Aim Assist Simulator",
                subtitle = "Visual FOV lock & recoil curve demonstration only",
                badgeText = "BALLISTIC DEMO"
            )
        }

        // Interactive Aim Canvas
        item {
            NeonPanelCard(
                isActive = state.aimAssistEnabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.aimSimulatedLocked) "TARGET LOCK PULSE ACTIVE" else "AIM VECTOR SIMULATOR",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.aimSimulatedLocked) NeonGreen else CrimsonBright
                    )
                    CrimsonNeonToggle(
                        checked = state.aimAssistEnabled,
                        onCheckedChange = viewModel::toggleAimAssist,
                        testTag = "aim_master_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianBlack)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val fovRadius = size.minDimension * state.aimFovSize

                        // Subtle cross axis
                        drawLine(
                            color = BorderSubtle,
                            start = Offset(0f, center.y),
                            end = Offset(size.width, center.y),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = BorderSubtle,
                            start = Offset(center.x, 0f),
                            end = Offset(center.x, size.height),
                            strokeWidth = 1f
                        )

                        // FOV Circle
                        if (state.aimAssistEnabled && state.aimShowFovRing) {
                            drawCircle(
                                color = if (state.aimSimulatedLocked) NeonGreen else CrimsonNeon,
                                radius = fovRadius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }

                        // Simulated moving target dummy inside FOV
                        val dummyX = center.x + cos(orbitPhase) * (fovRadius * 0.58f)
                        val dummyY = center.y + sin(orbitPhase * 1.4f) * (fovRadius * 0.42f)
                        val dummyPos = Offset(dummyX, dummyY)

                        val lockOffsetY = when (state.aimTargetBone) {
                            TargetBone.HEAD -> -16.dp.toPx()
                            TargetBone.CHEST -> 0f
                            TargetBone.ADAPTIVE -> -8.dp.toPx()
                        }
                        val lockPoint = Offset(dummyPos.x, dummyPos.y + lockOffsetY)

                        // Dummy silhouette
                        drawCircle(
                            color = CyberAmber.copy(alpha = 0.8f),
                            radius = 9.dp.toPx(),
                            center = Offset(dummyPos.x, dummyPos.y - 16.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawRect(
                            color = CyberAmber.copy(alpha = 0.55f),
                            topLeft = Offset(dummyPos.x - 12.dp.toPx(), dummyPos.y - 4.dp.toPx()),
                            size = Size(24.dp.toPx(), 28.dp.toPx()),
                            style = Stroke(width = 1.8.dp.toPx())
                        )

                        // Trajectory curve from reticle to target bone
                        if (state.aimAssistEnabled && state.aimTrajectoryPreview) {
                            val control = Offset(
                                (center.x + lockPoint.x) / 2f,
                                (center.y + lockPoint.y) / 2f - 28.dp.toPx() * (1f - state.aimSmoothness)
                            )
                            val path = Path().apply {
                                moveTo(center.x, center.y)
                                quadraticTo(control.x, control.y, lockPoint.x, lockPoint.y)
                            }
                            drawPath(
                                path = path,
                                color = if (state.aimSimulatedLocked) NeonGreen else CyberCyan,
                                style = Stroke(
                                    width = 2.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                                )
                            )
                            drawCircle(
                                color = CrimsonNeon,
                                radius = 5.dp.toPx(),
                                center = lockPoint
                            )
                        }

                        // Center reticle
                        drawCircle(
                            color = TextPrimary,
                            radius = 4.dp.toPx(),
                            center = center
                        )
                    }

                    SimDemoBadge(
                        label = "BONE: ${state.aimTargetBone.label.uppercase()}",
                        accentColor = CyberCyan,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = if (state.aimSimulatedLocked) "Lock Simulation Active..." else "Test Target Lock Pulse",
                    icon = Icons.Filled.CenterFocusStrong,
                    onClick = viewModel::triggerSimulatedLockPulse,
                    testTag = "aim_test_pulse_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Target Bone & Sliders
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "TARGET BONE PRIORITY (SIMULATED)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TargetBone.entries.forEach { bone ->
                        CrimsonChip(
                            label = bone.label,
                            selected = state.aimTargetBone == bone,
                            onClick = { viewModel.setAimTargetBone(bone) },
                            testTag = "aim_bone_${bone.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TelemetrySlider(
                    label = "FOV Ring Diameter",
                    valueText = "${(state.aimFovSize * 100).roundToInt()}%",
                    value = state.aimFovSize,
                    onValueChange = viewModel::setAimFovSize,
                    valueRange = 0.18f..0.48f,
                    testTag = "aim_fov_slider"
                )
                TelemetrySlider(
                    label = "Curve Smoothness",
                    valueText = "${(state.aimSmoothness * 100).roundToInt()}%",
                    value = state.aimSmoothness,
                    onValueChange = viewModel::setAimSmoothness,
                    testTag = "aim_smooth_slider"
                )
                TelemetrySlider(
                    label = "Lock Speed Simulation",
                    valueText = "${(state.aimLockSpeed * 100).roundToInt()}%",
                    value = state.aimLockSpeed,
                    onValueChange = viewModel::setAimLockSpeed,
                    accentColor = CyberCyan,
                    testTag = "aim_speed_slider"
                )
                TelemetrySlider(
                    label = "Drag Sensitivity Scale",
                    valueText = "${(state.aimSensitivity * 200).roundToInt()} DPI",
                    value = state.aimSensitivity,
                    onValueChange = viewModel::setAimSensitivity,
                    accentColor = CyberAmber,
                    testTag = "aim_sens_slider"
                )
            }
        }

        // Aim Feature Toggles
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "FOV Ring Display",
                        subtitle = "Show circular tracking boundary",
                        icon = Icons.Filled.CenterFocusStrong,
                        checked = state.aimShowFovRing,
                        onCheckedChange = viewModel::toggleAimFovRing,
                        testTag = "aim_fov_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Trajectory Curve Preview",
                        subtitle = "Visualize drag-headshot vector arc",
                        icon = Icons.Filled.TrackChanges,
                        checked = state.aimTrajectoryPreview,
                        onCheckedChange = viewModel::toggleAimTrajectory,
                        accentColor = CyberCyan,
                        testTag = "aim_traj_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Recoil Dampener Sim",
                        subtitle = "Simulated vertical kick stabilization",
                        icon = Icons.Filled.GpsFixed,
                        checked = state.aimRecoilDampener,
                        onCheckedChange = viewModel::toggleAimRecoilDampener,
                        accentColor = NeonGreen,
                        testTag = "aim_recoil_toggle"
                    )
                }
            }
        }
    }
}

@Composable
fun CrosshairPreviewScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val infiniteTransition = rememberInfiniteTransition(label = "crosshair_recoil")
    val recoilPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "recoil_pulse"
    )
    val dynamicGap = state.crosshairGap + if (state.crosshairDynamicRecoil) recoilPulse else 0f
    val activeColor = state.crosshairColor.color.copy(alpha = state.crosshairOpacity)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Custom Crosshair Studio",
                subtitle = "Design & preview tactical HUD reticles in real time",
                badgeText = "RETICLE LAB"
            )
        }

        // Live Reticle Preview Box
        item {
            NeonPanelCard(
                isActive = state.crosshairEnabled,
                accentColor = state.crosshairColor.color,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.crosshairStyle.label.uppercase()} PREVIEW",
                        style = MaterialTheme.typography.labelLarge,
                        color = state.crosshairColor.color
                    )
                    CrimsonNeonToggle(
                        checked = state.crosshairEnabled,
                        onCheckedChange = viewModel::toggleCrosshair,
                        accentColor = state.crosshairColor.color,
                        testTag = "crosshair_master_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.crosshairDarkBackdrop) Color(0xFF070609) else Color(0xFF2D252B))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val len = state.crosshairSize.dp.toPx()
                        val gap = dynamicGap.dp.toPx()
                        val strokeW = state.crosshairThickness.dp.toPx()

                        // Subtle dummy backdrop silhouette
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = 28.dp.toPx(),
                            center = c
                        )

                        if (state.crosshairEnabled) {
                            fun drawSegment(start: Offset, end: Offset) {
                                if (state.crosshairOutline) {
                                    drawLine(
                                        color = Color.Black.copy(alpha = 0.85f),
                                        start = start,
                                        end = end,
                                        strokeWidth = strokeW + 3f,
                                        cap = StrokeCap.Round
                                    )
                                }
                                drawLine(
                                    color = activeColor,
                                    start = start,
                                    end = end,
                                    strokeWidth = strokeW,
                                    cap = StrokeCap.Round
                                )
                            }

                            when (state.crosshairStyle) {
                                CrosshairStyle.CLASSIC_PLUS -> {
                                    drawSegment(Offset(c.x - gap - len, c.y), Offset(c.x - gap, c.y))
                                    drawSegment(Offset(c.x + gap, c.y), Offset(c.x + gap + len, c.y))
                                    drawSegment(Offset(c.x, c.y - gap - len), Offset(c.x, c.y - gap))
                                    drawSegment(Offset(c.x, c.y + gap), Offset(c.x, c.y + gap + len))
                                }
                                CrosshairStyle.TACTICAL_DOT -> {
                                    if (state.crosshairOutline) {
                                        drawCircle(Color.Black, radius = strokeW * 1.9f + 2f, center = c)
                                    }
                                    drawCircle(activeColor, radius = strokeW * 1.9f, center = c)
                                    drawCircle(
                                        color = activeColor.copy(alpha = 0.45f),
                                        radius = gap + len * 0.5f,
                                        center = c,
                                        style = Stroke(width = 1.5.dp.toPx())
                                    )
                                }
                                CrosshairStyle.PREDATOR_X -> {
                                    val dGap = gap * 0.7f
                                    val dLen = len * 0.75f
                                    drawSegment(Offset(c.x - dGap, c.y - dGap), Offset(c.x - dGap - dLen, c.y - dGap - dLen))
                                    drawSegment(Offset(c.x + dGap, c.y - dGap), Offset(c.x + dGap + dLen, c.y - dGap - dLen))
                                    drawSegment(Offset(c.x - dGap, c.y + dGap), Offset(c.x - dGap - dLen, c.y + dGap + dLen))
                                    drawSegment(Offset(c.x + dGap, c.y + dGap), Offset(c.x + dGap + dLen, c.y + dGap + dLen))
                                }
                                CrosshairStyle.HOLO_CIRCLE -> {
                                    if (state.crosshairOutline) {
                                        drawCircle(Color.Black, radius = gap + len * 0.65f, center = c, style = Stroke(strokeW + 3f))
                                    }
                                    drawCircle(activeColor, radius = gap + len * 0.65f, center = c, style = Stroke(strokeW))
                                    drawSegment(Offset(c.x - gap - len, c.y), Offset(c.x - gap - len * 0.4f, c.y))
                                    drawSegment(Offset(c.x + gap + len * 0.4f, c.y), Offset(c.x + gap + len, c.y))
                                }
                                CrosshairStyle.SNIPER_CHEVRON -> {
                                    drawSegment(Offset(c.x, c.y - gap * 0.5f), Offset(c.x - len * 0.7f, c.y + len * 0.6f))
                                    drawSegment(Offset(c.x, c.y - gap * 0.5f), Offset(c.x + len * 0.7f, c.y + len * 0.6f))
                                    drawSegment(Offset(c.x, c.y + gap), Offset(c.x, c.y + gap + len * 0.9f))
                                }
                            }

                            if (state.crosshairCenterDot) {
                                drawCircle(
                                    color = activeColor,
                                    radius = (strokeW * 0.9f).coerceAtLeast(3f),
                                    center = c
                                )
                            }
                        }
                    }

                    CrimsonChip(
                        label = if (state.crosshairDarkBackdrop) "Dark BG" else "Arena BG",
                        selected = true,
                        onClick = { viewModel.toggleCrosshairBackdrop(!state.crosshairDarkBackdrop) },
                        testTag = "crosshair_backdrop_button",
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    )
                }
            }
        }

        // Style & Color Picker
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "RETICLE PRESET",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrosshairStyle.entries.take(3).forEach { style ->
                        CrimsonChip(
                            label = style.label,
                            selected = state.crosshairStyle == style,
                            onClick = { viewModel.setCrosshairStyle(style) },
                            testTag = "crosshair_style_${style.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CrosshairStyle.entries.drop(3).forEach { style ->
                        CrimsonChip(
                            label = style.label,
                            selected = state.crosshairStyle == style,
                            onClick = { viewModel.setCrosshairStyle(style) },
                            testTag = "crosshair_style_${style.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "NEON COLOR",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    CrosshairColorOption.entries.forEach { option ->
                        val isSelected = state.crosshairColor == option
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("crosshair_color_${option.name.lowercase()}")
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) TextPrimary else BorderSubtle,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.setCrosshairColor(option) }
                                .padding(6.dp)
                                .clip(CircleShape)
                                .background(option.color)
                        )
                    }
                }
            }
        }

        // Dimensions & Toggles
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                TelemetrySlider(
                    label = "Reticle Size",
                    valueText = "${state.crosshairSize.roundToInt()} dp",
                    value = state.crosshairSize,
                    onValueChange = viewModel::setCrosshairSize,
                    valueRange = 12f..44f,
                    accentColor = state.crosshairColor.color,
                    testTag = "crosshair_size_slider"
                )
                TelemetrySlider(
                    label = "Line Thickness",
                    valueText = "${state.crosshairThickness.roundToInt()} dp",
                    value = state.crosshairThickness,
                    onValueChange = viewModel::setCrosshairThickness,
                    valueRange = 1.5f..7f,
                    accentColor = state.crosshairColor.color,
                    testTag = "crosshair_thickness_slider"
                )
                TelemetrySlider(
                    label = "Center Gap",
                    valueText = "${state.crosshairGap.roundToInt()} dp",
                    value = state.crosshairGap,
                    onValueChange = viewModel::setCrosshairGap,
                    valueRange = 2f..20f,
                    accentColor = state.crosshairColor.color,
                    testTag = "crosshair_gap_slider"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "Center Precision Dot",
                        subtitle = "Display micro-pixel anchor dot",
                        icon = Icons.Filled.GpsFixed,
                        checked = state.crosshairCenterDot,
                        onCheckedChange = viewModel::toggleCrosshairDot,
                        accentColor = state.crosshairColor.color,
                        testTag = "crosshair_dot_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Contrast Outline",
                        subtitle = "Dark outer stroke for bright scenes",
                        icon = Icons.Filled.Visibility,
                        checked = state.crosshairOutline,
                        onCheckedChange = viewModel::toggleCrosshairOutline,
                        accentColor = state.crosshairColor.color,
                        testTag = "crosshair_outline_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Dynamic Recoil Spread",
                        subtitle = "Animate reticle bloom simulation",
                        icon = Icons.Filled.TrackChanges,
                        checked = state.crosshairDynamicRecoil,
                        onCheckedChange = viewModel::toggleCrosshairRecoil,
                        accentColor = state.crosshairColor.color,
                        testTag = "crosshair_recoil_toggle"
                    )
                }
            }
        }
    }
}
