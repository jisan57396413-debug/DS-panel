package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PanelUiState
import com.example.model.PowerProfile
import com.example.model.RenderPipeline
import com.example.model.TacticalSubTab
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.CrimsonChip
import com.example.ui.components.CrimsonNeonToggle
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SimDemoBadge
import com.example.ui.components.StatPill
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
fun TacticalHubScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TacticalSubTab.entries.forEach { tab ->
                CrimsonChip(
                    label = tab.title,
                    selected = state.tacticalSubTab == tab,
                    onClick = { viewModel.openTacticalFeature(tab) },
                    testTag = "tactical_tab_${tab.name.lowercase()}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (state.tacticalSubTab) {
            TacticalSubTab.RADAR -> PlayerRadarScreen(state, viewModel)
            TacticalSubTab.FPS_BOOSTER -> FpsBoosterScreen(state, viewModel)
            TacticalSubTab.PERFORMANCE -> PerformanceMonitorScreen(state, viewModel)
        }
    }
}

@Composable
fun PlayerRadarScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep_angle"
    )
    val safeZonePulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "safezone"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Player Radar",
                subtitle = "Demo tactical minimap sweep (tap any blip)",
                badgeText = "DEMO ONLY"
            )
        }

        item {
            NeonPanelCard(
                isActive = state.radarEnabled,
                accentColor = CyberCyan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SONAR RANGE: ${state.radarRangeMeters}M",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan
                    )
                    CrimsonNeonToggle(
                        checked = state.radarEnabled,
                        onCheckedChange = viewModel::toggleRadar,
                        accentColor = CyberCyan,
                        testTag = "radar_master_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF06080B))
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        .pointerInput(state.radarBlips) {
                            detectTapGestures { tap ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val maxR = minOf(size.width, size.height) * 0.42f
                                val nearest = state.radarBlips.minByOrNull { blip ->
                                    val rad = blip.angleDeg * (PI / 180.0)
                                    val bx = cx + cos(rad).toFloat() * maxR * blip.radiusFraction
                                    val by = cy + sin(rad).toFloat() * maxR * blip.radiusFraction
                                    hypot(bx - tap.x, by - tap.y)
                                }
                                if (nearest != null) {
                                    viewModel.selectRadarBlip(nearest.id)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.42f

                        // Concentric rings
                        listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
                            drawCircle(
                                color = CyberCyan.copy(alpha = 0.22f),
                                radius = maxR * factor,
                                center = center,
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                        // Cardinal crosshairs
                        drawLine(
                            color = CyberCyan.copy(alpha = 0.16f),
                            start = Offset(center.x - maxR, center.y),
                            end = Offset(center.x + maxR, center.y),
                            strokeWidth = 1f
                        )
                        drawLine(
                            color = CyberCyan.copy(alpha = 0.16f),
                            start = Offset(center.x, center.y - maxR),
                            end = Offset(center.x, center.y + maxR),
                            strokeWidth = 1f
                        )

                        // Safe zone ring
                        if (state.radarEnabled && state.radarShowSafeZone) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.45f),
                                radius = maxR * safeZonePulse,
                                center = center,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }

                        // Sweeping Radar Beam
                        if (state.radarEnabled && state.radarSweepActive) {
                            rotate(sweepAngle, pivot = center) {
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        0f to Color.Transparent,
                                        0.72f to Color.Transparent,
                                        0.98f to CrimsonNeon.copy(alpha = 0.48f),
                                        1f to CrimsonBright.copy(alpha = 0.75f),
                                        center = center
                                    ),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = true,
                                    topLeft = Offset(center.x - maxR, center.y - maxR),
                                    size = Size(maxR * 2f, maxR * 2f)
                                )
                            }
                        }

                        // Blips
                        if (state.radarEnabled) {
                            state.radarBlips.forEach { blip ->
                                val rad = blip.angleDeg * (PI / 180.0)
                                val bx = center.x + cos(rad).toFloat() * maxR * blip.radiusFraction
                                val by = center.y + sin(rad).toFloat() * maxR * blip.radiusFraction
                                val pos = Offset(bx, by)
                                val blipColor = when {
                                    blip.isLootDrop -> CyberAmber
                                    blip.isEnemy -> CrimsonNeon
                                    else -> NeonGreen
                                }
                                val isSelected = blip.id == state.selectedRadarBlipId
                                if (isSelected) {
                                    drawCircle(
                                        color = blipColor.copy(alpha = 0.35f),
                                        radius = 12.dp.toPx(),
                                        center = pos
                                    )
                                }
                                drawCircle(
                                    color = blipColor,
                                    radius = if (isSelected) 6.dp.toPx() else 4.5.dp.toPx(),
                                    center = pos
                                )
                            }
                        }

                        // Player center triangle/dot
                        drawCircle(
                            color = TextPrimary,
                            radius = 5.dp.toPx(),
                            center = center
                        )
                    }

                    val selectedBlip = state.radarBlips.firstOrNull { it.id == state.selectedRadarBlipId }
                    if (selectedBlip != null) {
                        SimDemoBadge(
                            label = "${selectedBlip.label} • ${selectedBlip.distanceMeters}M • ${selectedBlip.angleDeg.roundToInt()}°",
                            accentColor = if (selectedBlip.isEnemy) CrimsonBright else NeonGreen,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        )
                    }
                    SimDemoBadge(
                        label = "PING #${state.sonarPulseCounter}",
                        accentColor = CyberCyan,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(100, 200, 400).forEach { range ->
                        CrimsonChip(
                            label = "${range}m",
                            selected = state.radarRangeMeters == range,
                            onClick = { viewModel.setRadarRange(range) },
                            accentColor = CyberCyan,
                            testTag = "radar_range_$range",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = "Emit Sonar Ping Wave",
                    icon = Icons.Filled.Radar,
                    onClick = viewModel::triggerSonarPing,
                    testTag = "radar_ping_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "360° Sweep Beam",
                        subtitle = "Animated crimson sweep shader",
                        icon = Icons.Filled.Radar,
                        checked = state.radarSweepActive,
                        onCheckedChange = viewModel::toggleRadarSweep,
                        accentColor = CyberCyan,
                        testTag = "radar_sweep_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Safe Zone Ring Overlay",
                        subtitle = "Simulated battle zone perimeter",
                        icon = Icons.Filled.Bolt,
                        checked = state.radarShowSafeZone,
                        onCheckedChange = viewModel::toggleRadarSafeZone,
                        accentColor = CyberAmber,
                        testTag = "radar_safezone_toggle"
                    )
                }
            }
        }
    }
}

@Composable
fun FpsBoosterScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    val boostAnim by animateFloatAsState(
        targetValue = if (state.fpsBoostEnabled) 1f else state.boostProgress,
        animationSpec = tween(250),
        label = "fps_gauge"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "FPS Booster Simulation",
                subtitle = "Visual turbo optimizer & render profile preview",
                badgeText = "OPTIMIZER SIM"
            )
        }

        item {
            NeonPanelCard(
                isActive = state.fpsBoostEnabled || state.isBoostingAnimation,
                accentColor = NeonGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (state.fpsBoostEnabled) "TURBO SIM ACTIVE" else "STANDARD MODE",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.fpsBoostEnabled) NeonGreen else TextSecondary
                        )
                        Text(
                            text = "${state.currentFps} FPS • ${state.ramClearedMb} MB Sim Cache Cleared",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    CrimsonNeonToggle(
                        checked = state.fpsBoostEnabled,
                        onCheckedChange = viewModel::toggleFpsBoost,
                        accentColor = NeonGreen,
                        testTag = "fps_master_toggle"
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Circular Speedometer Gauge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(165.dp)) {
                        val stroke = 12.dp.toPx()
                        val pad = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = Color(0xFF1D161C),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.horizontalGradient(
                                colors = listOf(CrimsonNeon, CyberAmber, NeonGreen)
                            ),
                            startAngle = 140f,
                            sweepAngle = 260f * boostAnim.coerceIn(0.08f, 1f),
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${state.currentFps}",
                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                            color = if (state.fpsBoostEnabled) NeonGreen else TextPrimary
                        )
                        Text(
                            text = "SIM FPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = if (state.isBoostingAnimation) {
                        "Optimizing ${(state.boostProgress * 100).roundToInt()}%..."
                    } else if (state.fpsBoostEnabled) {
                        "Re-Run Boost Sequence"
                    } else {
                        "Initiate FPS Boost Sim"
                    },
                    icon = Icons.Filled.Speed,
                    onClick = viewModel::triggerFpsBoostSequence,
                    testTag = "fps_boost_run_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Power Profile & Render Pipeline
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "TARGET POWER PROFILE",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PowerProfile.entries.forEach { profile ->
                        CrimsonChip(
                            label = profile.label,
                            selected = state.powerProfile == profile,
                            onClick = { viewModel.setPowerProfile(profile) },
                            accentColor = NeonGreen,
                            testTag = "fps_profile_${profile.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "GRAPHICS PIPELINE (SIMULATED)",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RenderPipeline.entries.forEach { pipe ->
                        CrimsonChip(
                            label = pipe.label,
                            selected = state.renderPipeline == pipe,
                            onClick = { viewModel.setRenderPipeline(pipe) },
                            accentColor = CyberCyan,
                            testTag = "fps_pipeline_${pipe.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                ToggleFeatureRow(
                    title = "Thermal Cooling Simulation",
                    subtitle = "Lower simulated device heat curve (-2.6°C)",
                    icon = Icons.Filled.AcUnit,
                    checked = state.thermalCoolingEnabled,
                    onCheckedChange = viewModel::toggleThermalCooling,
                    accentColor = CyberCyan,
                    testTag = "fps_cooling_toggle"
                )
            }
        }
    }
}

@Composable
fun PerformanceMonitorScreen(
    state: PanelUiState,
    viewModel: PanelViewModel
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Performance Monitor",
                subtitle = "Live simulated FPS, Frame Time, CPU & GPU telemetry",
                badgeText = "LIVE TELEMETRY"
            )
        }

        // Top Metric Pills
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPill(
                    label = "CPU",
                    value = "${state.cpuLoadPercent}%",
                    valueColor = if (state.cpuLoadPercent > 80) CrimsonBright else CyberCyan,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "GPU",
                    value = "${state.gpuLoadPercent}%",
                    valueColor = if (state.gpuLoadPercent > 85) CrimsonBright else NeonGreen,
                    modifier = Modifier.weight(1f)
                )
                StatPill(
                    label = "TEMP",
                    value = "${state.tempCelsius}°C",
                    valueColor = if (state.tempCelsius > 42f) CyberAmber else NeonGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Live FPS Line Chart
        item {
            NeonPanelCard(isActive = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FPS STABILITY WAVEFORM",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonGreen
                    )
                    Text(
                        text = "${state.currentFps} FPS",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonGreen
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                TelemetryGraphCanvas(
                    values = state.fpsHistory,
                    minVal = 20f,
                    maxVal = 135f,
                    lineColor = NeonGreen,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )
            }
        }

        // Frame Time Jitter Graph
        item {
            NeonPanelCard(isActive = false, accentColor = CyberCyan, modifier = Modifier.fillMaxWidth()) {
                val latestFt = (state.frameTimeHistory.lastOrNull() ?: 16.6f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FRAME TIME (MS)",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberCyan
                    )
                    Text(
                        text = String.format("%.1f ms", latestFt),
                        style = MaterialTheme.typography.titleMedium,
                        color = CyberCyan
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                TelemetryGraphCanvas(
                    values = state.frameTimeHistory,
                    minVal = 5f,
                    maxVal = 36f,
                    lineColor = CyberCyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )
            }
        }

        // Stress Test Toggle
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "Simulate Heavy Combat Load",
                        subtitle = "Inject simulated particle & squad load spikes",
                        icon = Icons.Filled.Whatshot,
                        checked = state.heavyLoadSimActive,
                        onCheckedChange = viewModel::toggleHeavyLoadSim,
                        accentColor = CyberAmber,
                        testTag = "perf_heavy_load_toggle"
                    )
                    ToggleFeatureRow(
                        title = "FPS Turbo Pipeline",
                        subtitle = "Lock simulated target to ${state.powerProfile.targetFps} FPS",
                        icon = Icons.Filled.Memory,
                        checked = state.fpsBoostEnabled,
                        onCheckedChange = viewModel::toggleFpsBoost,
                        accentColor = NeonGreen,
                        testTag = "perf_turbo_toggle"
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryGraphCanvas(
    values: List<Float>,
    minVal: Float,
    maxVal: Float,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(ObsidianBlack)
            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        if (values.size < 2) return@Canvas
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val stepX = size.width / (values.size - 1).toFloat()

        // Horizontal guide lines
        listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
            drawLine(
                color = BorderSubtle.copy(alpha = 0.55f),
                start = Offset(0f, size.height * frac),
                end = Offset(size.width, size.height * frac),
                strokeWidth = 1f
            )
        }

        val linePath = Path()
        val fillPath = Path()

        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val norm = ((v - minVal) / range).coerceIn(0f, 1f)
            val y = size.height - norm * size.height
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
            if (idx == values.lastIndex) {
                fillPath.lineTo(x, size.height)
                fillPath.close()
            }
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.30f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
