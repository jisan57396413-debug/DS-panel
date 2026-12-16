package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.PanelUiState
import com.example.model.RecordingPreset
import com.example.ui.components.CrimsonActionButton
import com.example.ui.components.CrimsonChip
import com.example.ui.components.NeonPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetrySlider
import com.example.ui.components.ToggleFeatureRow
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PanelViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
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
                title = "Panel Settings",
                subtitle = "Customize neon effects, studio recording preset & session",
                badgeText = "CONFIG"
            )
        }

        // Studio Recording Preset
        item {
            NeonPanelCard(isActive = true, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "VIDEO RECORDING PRESET",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecordingPreset.entries.forEach { preset ->
                        CrimsonChip(
                            label = preset.label.split(" ").first(),
                            selected = state.recordingPreset == preset,
                            onClick = { viewModel.setRecordingPreset(preset) },
                            testTag = "settings_preset_${preset.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                TelemetrySlider(
                    label = "Neon Glow Intensity",
                    valueText = "${(state.glowIntensity * 100).roundToInt()}%",
                    value = state.glowIntensity,
                    onValueChange = viewModel::setGlowIntensity,
                    valueRange = 0.2f..1.0f,
                    testTag = "settings_glow_slider"
                )
            }
        }

        // Toggle Switches
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ToggleFeatureRow(
                        title = "Neon Glow & Scanline FX",
                        subtitle = "Enable animated crimson background beam",
                        icon = Icons.Filled.AutoAwesome,
                        checked = state.glowEffectsEnabled,
                        onCheckedChange = viewModel::toggleGlowEffects,
                        testTag = "settings_glow_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Demo Simulation Watermark",
                        subtitle = "Show 'FICTIONAL SIM DEMO' badge on HUD",
                        icon = Icons.Filled.BrandingWatermark,
                        checked = state.showSimWatermark,
                        onCheckedChange = viewModel::toggleSimWatermark,
                        accentColor = CyberAmber,
                        testTag = "settings_watermark_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Haptic Visual Pulse",
                        subtitle = "Animated tap feedback indicators",
                        icon = Icons.Filled.TouchApp,
                        checked = state.hapticFeedbackSim,
                        onCheckedChange = viewModel::toggleHapticSim,
                        accentColor = CyberCyan,
                        testTag = "settings_haptic_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Compact Panel Cards",
                        subtitle = "Tighter vertical density for small screens",
                        icon = Icons.Filled.ViewCompact,
                        checked = state.compactCardsMode,
                        onCheckedChange = viewModel::toggleCompactCards,
                        accentColor = NeonGreen,
                        testTag = "settings_compact_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Auto-Hide Idle Overlay",
                        subtitle = "Dim secondary badges after inactivity",
                        icon = Icons.Filled.VisibilityOff,
                        checked = state.autoHideIdleOverlay,
                        onCheckedChange = viewModel::toggleAutoHideOverlay,
                        accentColor = TextSecondary,
                        testTag = "settings_autohide_toggle"
                    )
                    ToggleFeatureRow(
                        title = "Floating Side Window Button",
                        subtitle = "Show draggable DS HUD tab on screen edge",
                        icon = Icons.Filled.ViewSidebar,
                        checked = state.sideWindowButtonVisible,
                        onCheckedChange = viewModel::toggleSideWindowButtonVisible,
                        accentColor = CrimsonBright,
                        testTag = "settings_side_window_toggle"
                    )
                }
            }
        }

        // Session & Recording Actions
        item {
            NeonPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CREATOR RECORDING ACTIONS",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrimsonBright
                )
                Spacer(modifier = Modifier.height(10.dp))

                CrimsonActionButton(
                    text = "Replay Animated Boot Intro",
                    icon = Icons.Filled.PlayCircle,
                    onClick = viewModel::startBootSequence,
                    testTag = "settings_replay_boot_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CrimsonActionButton(
                    text = "Reset All Simulations",
                    icon = Icons.Filled.RestartAlt,
                    isSecondary = true,
                    onClick = viewModel::resetAllSimulations,
                    testTag = "settings_reset_all_button",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                CrimsonActionButton(
                    text = "Lock & Return to Login",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    isSecondary = true,
                    onClick = viewModel::logoutToLogin,
                    testTag = "settings_logout_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "Crimson HUD v4.2 • Built strictly as a fictional entertainment & YouTube video showcase UI. No game files, memory hooks, or network cheats are present.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
