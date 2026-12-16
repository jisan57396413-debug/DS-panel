package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary

enum class AppStage {
    LOADING,
    LOGIN,
    MAIN
}

enum class MainTab(val title: String) {
    DASHBOARD("Dashboard"),
    COMBAT("Combat Sim"),
    TACTICAL("Tactical"),
    PROFILE("Operative"),
    SETTINGS("Settings")
}

enum class CombatSubTab(val title: String) {
    ESP("ESP Visualizer"),
    AIM_ASSIST("Aim Assist"),
    CROSSHAIR("Crosshair")
}

enum class TacticalSubTab(val title: String) {
    RADAR("Player Radar"),
    FPS_BOOSTER("FPS Booster"),
    PERFORMANCE("Perf Monitor")
}

enum class ProfileSubTab(val title: String) {
    PLAYER_INFO("Player Info"),
    PREMIUM("VIP Pass")
}

enum class EspColorTheme(val label: String, val color: Color) {
    CRIMSON("Crimson", CrimsonNeon),
    AMBER("Amber", CyberAmber),
    CYAN("Plasma", CyberCyan),
    EMERALD("Venom", NeonGreen)
}

enum class TargetBone(val label: String) {
    HEAD("Head"),
    CHEST("Chest"),
    ADAPTIVE("Adaptive")
}

enum class CrosshairStyle(val label: String) {
    CLASSIC_PLUS("Classic +"),
    TACTICAL_DOT("Tactical Dot"),
    PREDATOR_X("Predator X"),
    HOLO_CIRCLE("Holo Ring"),
    SNIPER_CHEVRON("Chevron")
}

enum class CrosshairColorOption(val label: String, val color: Color) {
    CRIMSON("Neon Red", CrimsonNeon),
    CYAN("Cyan", CyberCyan),
    GREEN("Toxic", NeonGreen),
    AMBER("Solar", CyberAmber),
    WHITE("Pure", TextPrimary)
}

enum class RenderPipeline(val label: String) {
    VULKAN("Vulkan Sim"),
    OPENGL("OpenGL 3.2"),
    LOW_LATENCY("Ultra Low-Lat")
}

enum class PowerProfile(val label: String, val targetFps: Int) {
    BALANCED("Balanced", 60),
    ESPORTS("Esports 90Hz", 90),
    OVERDRIVE("Overdrive 120Hz", 120)
}

enum class RecordingPreset(val label: String) {
    YOUTUBE_SHOWCASE("YouTube Showcase"),
    CLEAN_STREAM("Clean Stream"),
    DEBUG_TELEMETRY("Debug HUD")
}

data class EspSimulatedTarget(
    val id: Int,
    val callsign: String,
    val xFraction: Float,
    val yFraction: Float,
    val vx: Float,
    val vy: Float,
    val distanceMeters: Int,
    val hpPercent: Float,
    val isLocked: Boolean = false
)

data class RadarBlip(
    val id: Int,
    val label: String,
    val angleDeg: Float,
    val radiusFraction: Float,
    val isEnemy: Boolean,
    val isLootDrop: Boolean = false,
    val distanceMeters: Int
)

data class PremiumPack(
    val id: String,
    val title: String,
    val subtitle: String,
    val tierTag: String,
    val isUnlocked: Boolean = false
)

data class PanelUiState(
    // App Flow
    val appStage: AppStage = AppStage.LOADING,
    val loadingProgress: Float = 0f,
    val loadingMessage: String = "INITIALIZING VISUAL ENGINE...",
    val operatorCallsign: String = "DS",
    val operatorUid: String = "UID-8842-9104",
    val loginError: String? = null,

    // Navigation
    val currentTab: MainTab = MainTab.DASHBOARD,
    val combatSubTab: CombatSubTab = CombatSubTab.ESP,
    val tacticalSubTab: TacticalSubTab = TacticalSubTab.RADAR,
    val profileSubTab: ProfileSubTab = ProfileSubTab.PLAYER_INFO,

    // Master & Quick Toggles
    val masterHudActive: Boolean = true,

    // ESP Visualizer (Simulation)
    val espEnabled: Boolean = true,
    val espBoxes: Boolean = true,
    val espSkeleton: Boolean = true,
    val espSnaplines: Boolean = true,
    val espDistanceHp: Boolean = true,
    val espLootHighlight: Boolean = false,
    val espFovRadius: Float = 0.36f,
    val espColorTheme: EspColorTheme = EspColorTheme.CRIMSON,
    val espTargets: List<EspSimulatedTarget> = defaultEspTargets(),
    val selectedEspTargetId: Int = 1,

    // Aim Assist Simulator (Simulation)
    val aimAssistEnabled: Boolean = true,
    val aimShowFovRing: Boolean = true,
    val aimTrajectoryPreview: Boolean = true,
    val aimRecoilDampener: Boolean = true,
    val aimAutoTrackDemo: Boolean = true,
    val aimFovSize: Float = 0.42f,
    val aimSmoothness: Float = 0.72f,
    val aimLockSpeed: Float = 0.65f,
    val aimSensitivity: Float = 0.80f,
    val aimTargetBone: TargetBone = TargetBone.HEAD,
    val aimSimulatedLocked: Boolean = false,

    // FPS Booster & Performance Monitor
    val fpsBoostEnabled: Boolean = false,
    val isBoostingAnimation: Boolean = false,
    val boostProgress: Float = 0f,
    val thermalCoolingEnabled: Boolean = true,
    val renderPipeline: RenderPipeline = RenderPipeline.VULKAN,
    val powerProfile: PowerProfile = PowerProfile.OVERDRIVE,
    val currentFps: Int = 60,
    val currentPingMs: Int = 24,
    val cpuLoadPercent: Int = 48,
    val gpuLoadPercent: Int = 54,
    val tempCelsius: Float = 38.4f,
    val ramClearedMb: Int = 0,
    val heavyLoadSimActive: Boolean = false,
    val fpsHistory: List<Float> = List(28) { 60f },
    val frameTimeHistory: List<Float> = List(28) { 16.6f },

    // Player Radar (Demo)
    val radarEnabled: Boolean = true,
    val radarSweepActive: Boolean = true,
    val radarShowSafeZone: Boolean = true,
    val radarRangeMeters: Int = 200,
    val radarBlips: List<RadarBlip> = defaultRadarBlips(),
    val selectedRadarBlipId: Int? = 1,
    val sonarPulseCounter: Int = 0,

    // Custom Crosshair Preview
    val crosshairEnabled: Boolean = true,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.PREDATOR_X,
    val crosshairColor: CrosshairColorOption = CrosshairColorOption.CRIMSON,
    val crosshairSize: Float = 26f,
    val crosshairThickness: Float = 3f,
    val crosshairGap: Float = 8f,
    val crosshairOpacity: Float = 0.95f,
    val crosshairCenterDot: Boolean = true,
    val crosshairOutline: Boolean = true,
    val crosshairDynamicRecoil: Boolean = true,
    val crosshairDarkBackdrop: Boolean = true,

    // Player Info
    val playerRank: String = "GRANDMASTER V",
    val playerGuild: String = "CRIMSON REAPERS",
    val playerKd: String = "4.82",
    val playerHeadshotRate: String = "68.4%",
    val playerWinRate: String = "41.2%",
    val playerBooyahStreak: Int = 9,

    // Premium VIP Features (Fictional Demo)
    val vipDemoPacks: List<PremiumPack> = defaultPremiumPacks(),
    val statusFeedbackMessage: String? = null,

    // Settings
    val glowEffectsEnabled: Boolean = true,
    val hapticFeedbackSim: Boolean = true,
    val compactCardsMode: Boolean = false,
    val showSimWatermark: Boolean = true,
    val autoHideIdleOverlay: Boolean = false,
    val glowIntensity: Float = 0.85f,
    val recordingPreset: RecordingPreset = RecordingPreset.YOUTUBE_SHOWCASE,

    // Floating Side Window Button & Panel
    val sideWindowButtonVisible: Boolean = true,
    val isSideWindowOpen: Boolean = false,
    val sideWindowOnLeft: Boolean = false
)

fun defaultEspTargets(): List<EspSimulatedTarget> = listOf(
    EspSimulatedTarget(1, "VORTEX_99", 0.28f, 0.42f, 0.008f, 0.004f, 42, 0.86f, true),
    EspSimulatedTarget(2, "NOVA_STRIKE", 0.68f, 0.36f, -0.007f, 0.005f, 78, 0.62f, false),
    EspSimulatedTarget(3, "APEX_VIPER", 0.52f, 0.62f, 0.006f, -0.006f, 114, 0.38f, false)
)

fun defaultRadarBlips(): List<RadarBlip> = listOf(
    RadarBlip(1, "ENEMY ALPHA", 35f, 0.48f, isEnemy = true, distanceMeters = 96),
    RadarBlip(2, "ENEMY BRAVO", 142f, 0.68f, isEnemy = true, distanceMeters = 136),
    RadarBlip(3, "ENEMY DELTA", 285f, 0.34f, isEnemy = true, distanceMeters = 68),
    RadarBlip(4, "ALLY_KAI", 215f, 0.25f, isEnemy = false, distanceMeters = 50),
    RadarBlip(5, "AIRDROP CRATE", 88f, 0.78f, isEnemy = false, isLootDrop = true, distanceMeters = 156)
)

fun defaultPremiumPacks(): List<PremiumPack> = listOf(
    PremiumPack(
        id = "pack_crimson_elite",
        title = "Crimson Overlord HUD",
        subtitle = "Animated plasma frame shaders & dual-ring ESP reticles",
        tierTag = "CREATOR VIP",
        isUnlocked = true
    ),
    PremiumPack(
        id = "pack_144hz_telemetry",
        title = "144Hz Pro Telemetry",
        subtitle = "Extended frame-time waveform & thermal curve preview",
        tierTag = "PRO DEMO",
        isUnlocked = false
    ),
    PremiumPack(
        id = "pack_yt_overlay",
        title = "YouTube Studio Intro Pack",
        subtitle = "Clean watermark toggle & broadcast-ready HUD preset",
        tierTag = "STUDIO",
        isUnlocked = false
    ),
    PremiumPack(
        id = "pack_stealth_radar",
        title = "Stealth Recon Radar",
        subtitle = "Multi-ping sonar ring & safe-zone collapse estimator",
        tierTag = "ELITE",
        isUnlocked = false
    )
)
