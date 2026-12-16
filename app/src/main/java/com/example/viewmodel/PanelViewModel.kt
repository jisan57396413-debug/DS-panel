package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AppStage
import com.example.model.CombatSubTab
import com.example.model.CrosshairColorOption
import com.example.model.CrosshairStyle
import com.example.model.EspColorTheme
import com.example.model.EspSimulatedTarget
import com.example.model.MainTab
import com.example.model.PanelUiState
import com.example.model.PowerProfile
import com.example.model.ProfileSubTab
import com.example.model.RecordingPreset
import com.example.model.RenderPipeline
import com.example.model.TacticalSubTab
import com.example.model.TargetBone
import com.example.model.defaultEspTargets
import com.example.model.defaultRadarBlips
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

class PanelViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PanelUiState())
    val uiState: StateFlow<PanelUiState> = _uiState.asStateFlow()

    private var loadingJob: Job? = null
    private var telemetryJob: Job? = null

    init {
        startBootSequence()
        startTelemetrySimulationLoop()
    }

    fun startBootSequence() {
        loadingJob?.cancel()
        _uiState.update {
            it.copy(
                appStage = AppStage.LOADING,
                loadingProgress = 0f,
                loadingMessage = "INITIALIZING VISUAL ENGINE..."
            )
        }
        loadingJob = viewModelScope.launch {
            val steps = listOf(
                0.18f to "LOADING NEON SHADERS...",
                0.42f to "MOUNTING TACTICAL HUD OVERLAY...",
                0.68f to "CALIBRATING VISUAL SIMULATORS...",
                0.88f to "SYNCING DEMO TELEMETRY...",
                1.00f to "READY FOR RECORDING"
            )
            var current = 0f
            for ((target, message) in steps) {
                while (current < target) {
                    current = (current + 0.03f).coerceAtMost(target)
                    _uiState.update {
                        it.copy(loadingProgress = current, loadingMessage = message)
                    }
                    delay(38)
                }
                delay(140)
            }
            delay(260)
            _uiState.update { it.copy(appStage = AppStage.LOGIN) }
        }
    }

    fun skipBootSequence() {
        loadingJob?.cancel()
        _uiState.update {
            it.copy(loadingProgress = 1f, appStage = AppStage.LOGIN)
        }
    }

    fun signInDemo(callsignInput: String, accessKeyInput: String, asGuest: Boolean = false) {
        if (asGuest) {
            _uiState.update {
                it.copy(
                    operatorCallsign = "DS_GUEST",
                    loginError = null,
                    appStage = AppStage.MAIN,
                    currentTab = MainTab.DASHBOARD
                )
            }
            return
        }

        val cleanUser = callsignInput.trim()
        val cleanPass = accessKeyInput.trim()
        if (!cleanUser.equals("DS", ignoreCase = true) || cleanPass != "DS") {
            _uiState.update {
                it.copy(loginError = "Invalid username or password. Use Username: DS & Password: DS")
            }
            return
        }

        _uiState.update {
            it.copy(
                operatorCallsign = cleanUser.uppercase(),
                loginError = null,
                appStage = AppStage.MAIN,
                currentTab = MainTab.DASHBOARD
            )
        }
    }

    fun logoutToLogin() {
        _uiState.update {
            it.copy(
                appStage = AppStage.LOGIN,
                loginError = null
            )
        }
    }

    fun navigateToTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun openCombatFeature(subTab: CombatSubTab) {
        _uiState.update {
            it.copy(currentTab = MainTab.COMBAT, combatSubTab = subTab)
        }
    }

    fun openTacticalFeature(subTab: TacticalSubTab) {
        _uiState.update {
            it.copy(currentTab = MainTab.TACTICAL, tacticalSubTab = subTab)
        }
    }

    fun openProfileFeature(subTab: ProfileSubTab) {
        _uiState.update {
            it.copy(currentTab = MainTab.PROFILE, profileSubTab = subTab)
        }
    }

    fun handleBackToDashboard(): Boolean {
        val state = _uiState.value
        if (state.appStage == AppStage.MAIN && state.currentTab != MainTab.DASHBOARD) {
            _uiState.update { it.copy(currentTab = MainTab.DASHBOARD) }
            return true
        }
        return false
    }

    // Master & Quick Toggles
    fun toggleMasterHud(enabled: Boolean) {
        _uiState.update {
            it.copy(
                masterHudActive = enabled,
                statusFeedbackMessage = if (enabled) "Master HUD Simulation Active" else "Master HUD Standby"
            )
        }
    }

    // ESP Visualizer Controls
    fun toggleEsp(enabled: Boolean) = _uiState.update { it.copy(espEnabled = enabled) }
    fun toggleEspBoxes(enabled: Boolean) = _uiState.update { it.copy(espBoxes = enabled) }
    fun toggleEspSkeleton(enabled: Boolean) = _uiState.update { it.copy(espSkeleton = enabled) }
    fun toggleEspSnaplines(enabled: Boolean) = _uiState.update { it.copy(espSnaplines = enabled) }
    fun toggleEspDistanceHp(enabled: Boolean) = _uiState.update { it.copy(espDistanceHp = enabled) }
    fun toggleEspLoot(enabled: Boolean) = _uiState.update { it.copy(espLootHighlight = enabled) }
    fun setEspFovRadius(value: Float) = _uiState.update { it.copy(espFovRadius = value.coerceIn(0.15f, 0.55f)) }
    fun setEspColorTheme(theme: EspColorTheme) = _uiState.update { it.copy(espColorTheme = theme) }
    fun selectEspTarget(id: Int) {
        _uiState.update { state ->
            state.copy(
                selectedEspTargetId = id,
                espTargets = state.espTargets.map { t -> t.copy(isLocked = t.id == id) }
            )
        }
    }

    fun spawnEspWave() {
        val names = listOf("KRONOS_77", "SHADOW_X", "BLITZ_FF", "VIPER_PRO", "TITAN_99", "CRIMSON_Z")
        val newTargets = (1..3).map { idx ->
            EspSimulatedTarget(
                id = idx,
                callsign = names.random(),
                xFraction = Random.nextFloat() * 0.6f + 0.2f,
                yFraction = Random.nextFloat() * 0.45f + 0.25f,
                vx = (Random.nextFloat() - 0.5f) * 0.016f,
                vy = (Random.nextFloat() - 0.5f) * 0.012f,
                distanceMeters = Random.nextInt(22, 145),
                hpPercent = Random.nextFloat() * 0.65f + 0.35f,
                isLocked = idx == 1
            )
        }
        _uiState.update {
            it.copy(
                espTargets = newTargets,
                selectedEspTargetId = 1,
                statusFeedbackMessage = "Spawned 3 simulated ESP targets"
            )
        }
    }

    fun resetEspTargets() {
        _uiState.update {
            it.copy(espTargets = defaultEspTargets(), selectedEspTargetId = 1)
        }
    }

    // Aim Assist Simulator Controls
    fun toggleAimAssist(enabled: Boolean) = _uiState.update { it.copy(aimAssistEnabled = enabled) }
    fun toggleAimFovRing(enabled: Boolean) = _uiState.update { it.copy(aimShowFovRing = enabled) }
    fun toggleAimTrajectory(enabled: Boolean) = _uiState.update { it.copy(aimTrajectoryPreview = enabled) }
    fun toggleAimRecoilDampener(enabled: Boolean) = _uiState.update { it.copy(aimRecoilDampener = enabled) }
    fun toggleAimAutoTrack(enabled: Boolean) = _uiState.update { it.copy(aimAutoTrackDemo = enabled) }
    fun setAimFovSize(value: Float) = _uiState.update { it.copy(aimFovSize = value) }
    fun setAimSmoothness(value: Float) = _uiState.update { it.copy(aimSmoothness = value) }
    fun setAimLockSpeed(value: Float) = _uiState.update { it.copy(aimLockSpeed = value) }
    fun setAimSensitivity(value: Float) = _uiState.update { it.copy(aimSensitivity = value) }
    fun setAimTargetBone(bone: TargetBone) = _uiState.update { it.copy(aimTargetBone = bone) }
    fun triggerSimulatedLockPulse() {
        viewModelScope.launch {
            _uiState.update { it.copy(aimSimulatedLocked = true) }
            delay(1100)
            _uiState.update { it.copy(aimSimulatedLocked = false) }
        }
    }

    // FPS Booster & Performance Monitor
    fun toggleFpsBoost(enabled: Boolean) {
        if (enabled) {
            triggerFpsBoostSequence()
        } else {
            _uiState.update {
                it.copy(
                    fpsBoostEnabled = false,
                    isBoostingAnimation = false,
                    boostProgress = 0f,
                    statusFeedbackMessage = "FPS Boost Simulation Disabled"
                )
            }
        }
    }

    fun triggerFpsBoostSequence() {
        if (_uiState.value.isBoostingAnimation) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBoostingAnimation = true,
                    boostProgress = 0f
                )
            }
            var p = 0f
            while (p < 1f) {
                p = (p + 0.05f).coerceAtMost(1f)
                _uiState.update {
                    it.copy(
                        boostProgress = p,
                        ramClearedMb = (p * 1420).roundToInt()
                    )
                }
                delay(45)
            }
            _uiState.update {
                it.copy(
                    isBoostingAnimation = false,
                    fpsBoostEnabled = true,
                    boostProgress = 1f,
                    ramClearedMb = 1420,
                    statusFeedbackMessage = "Simulated Boost Complete: ${it.powerProfile.targetFps} FPS Mode"
                )
            }
        }
    }

    fun toggleThermalCooling(enabled: Boolean) = _uiState.update { it.copy(thermalCoolingEnabled = enabled) }
    fun setRenderPipeline(pipeline: RenderPipeline) = _uiState.update { it.copy(renderPipeline = pipeline) }
    fun setPowerProfile(profile: PowerProfile) = _uiState.update { it.copy(powerProfile = profile) }
    fun toggleHeavyLoadSim(enabled: Boolean) = _uiState.update { it.copy(heavyLoadSimActive = enabled) }

    // Player Radar Controls
    fun toggleRadar(enabled: Boolean) = _uiState.update { it.copy(radarEnabled = enabled) }
    fun toggleRadarSweep(enabled: Boolean) = _uiState.update { it.copy(radarSweepActive = enabled) }
    fun toggleRadarSafeZone(enabled: Boolean) = _uiState.update { it.copy(radarShowSafeZone = enabled) }
    fun setRadarRange(meters: Int) = _uiState.update { it.copy(radarRangeMeters = meters) }
    fun selectRadarBlip(id: Int) = _uiState.update { it.copy(selectedRadarBlipId = id) }
    fun triggerSonarPing() {
        _uiState.update {
            it.copy(
                sonarPulseCounter = it.sonarPulseCounter + 1,
                radarBlips = defaultRadarBlips().map { blip ->
                    blip.copy(
                        angleDeg = (blip.angleDeg + Random.nextInt(-18, 19) + 360) % 360,
                        radiusFraction = (blip.radiusFraction + (Random.nextFloat() - 0.5f) * 0.12f).coerceIn(0.18f, 0.85f)
                    )
                }
            )
        }
    }

    // Custom Crosshair Controls
    fun toggleCrosshair(enabled: Boolean) = _uiState.update { it.copy(crosshairEnabled = enabled) }
    fun setCrosshairStyle(style: CrosshairStyle) = _uiState.update { it.copy(crosshairStyle = style) }
    fun setCrosshairColor(color: CrosshairColorOption) = _uiState.update { it.copy(crosshairColor = color) }
    fun setCrosshairSize(size: Float) = _uiState.update { it.copy(crosshairSize = size) }
    fun setCrosshairThickness(thickness: Float) = _uiState.update { it.copy(crosshairThickness = thickness) }
    fun setCrosshairGap(gap: Float) = _uiState.update { it.copy(crosshairGap = gap) }
    fun setCrosshairOpacity(opacity: Float) = _uiState.update { it.copy(crosshairOpacity = opacity) }
    fun toggleCrosshairDot(enabled: Boolean) = _uiState.update { it.copy(crosshairCenterDot = enabled) }
    fun toggleCrosshairOutline(enabled: Boolean) = _uiState.update { it.copy(crosshairOutline = enabled) }
    fun toggleCrosshairRecoil(enabled: Boolean) = _uiState.update { it.copy(crosshairDynamicRecoil = enabled) }
    fun toggleCrosshairBackdrop(dark: Boolean) = _uiState.update { it.copy(crosshairDarkBackdrop = dark) }

    // Player Info & VIP Demo
    fun updateCallsign(name: String) {
        if (name.isNotBlank()) {
            _uiState.update { it.copy(operatorCallsign = name.trim().uppercase()) }
        }
    }

    fun toggleVipPackDemo(packId: String) {
        _uiState.update { state ->
            val updated = state.vipDemoPacks.map { pack ->
                if (pack.id == packId) pack.copy(isUnlocked = !pack.isUnlocked) else pack
            }
            val toggled = updated.firstOrNull { it.id == packId }
            state.copy(
                vipDemoPacks = updated,
                statusFeedbackMessage = if (toggled?.isUnlocked == true) {
                    "${toggled.title} Activated (Demo Preview)"
                } else {
                    "${toggled?.title} Deactivated"
                }
            )
        }
    }

    // Settings
    fun toggleGlowEffects(enabled: Boolean) = _uiState.update { it.copy(glowEffectsEnabled = enabled) }
    fun toggleHapticSim(enabled: Boolean) = _uiState.update { it.copy(hapticFeedbackSim = enabled) }
    fun toggleCompactCards(enabled: Boolean) = _uiState.update { it.copy(compactCardsMode = enabled) }
    fun toggleSimWatermark(enabled: Boolean) = _uiState.update { it.copy(showSimWatermark = enabled) }
    fun toggleAutoHideOverlay(enabled: Boolean) = _uiState.update { it.copy(autoHideIdleOverlay = enabled) }
    fun setGlowIntensity(value: Float) = _uiState.update { it.copy(glowIntensity = value) }
    fun toggleSideWindowOpen(open: Boolean) = _uiState.update { it.copy(isSideWindowOpen = open) }
    fun toggleSideWindowButtonVisible(visible: Boolean) = _uiState.update {
        it.copy(
            sideWindowButtonVisible = visible,
            isSideWindowOpen = if (!visible) false else it.isSideWindowOpen
        )
    }
    fun toggleSideWindowDockSide() = _uiState.update { it.copy(sideWindowOnLeft = !it.sideWindowOnLeft) }
    fun setRecordingPreset(preset: RecordingPreset) {
        _uiState.update {
            when (preset) {
                RecordingPreset.YOUTUBE_SHOWCASE -> it.copy(
                    recordingPreset = preset,
                    glowEffectsEnabled = true,
                    glowIntensity = 0.9f,
                    showSimWatermark = true
                )
                RecordingPreset.CLEAN_STREAM -> it.copy(
                    recordingPreset = preset,
                    glowEffectsEnabled = true,
                    glowIntensity = 0.65f,
                    showSimWatermark = true
                )
                RecordingPreset.DEBUG_TELEMETRY -> it.copy(
                    recordingPreset = preset,
                    glowEffectsEnabled = true,
                    glowIntensity = 1.0f,
                    showSimWatermark = true
                )
            }
        }
    }

    fun resetAllSimulations() {
        val currentStage = _uiState.value.appStage
        val callsign = _uiState.value.operatorCallsign
        _uiState.value = PanelUiState(
            appStage = currentStage,
            operatorCallsign = callsign,
            loadingProgress = 1f,
            statusFeedbackMessage = "All simulation parameters reset to default"
        )
    }

    fun clearFeedbackMessage() {
        _uiState.update { it.copy(statusFeedbackMessage = null) }
    }

    private fun startTelemetrySimulationLoop() {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            while (true) {
                delay(240)
                _uiState.update { state ->
                    if (state.appStage != AppStage.MAIN) return@update state

                    // Animate ESP simulated targets softly inside viewport bounds
                    val movedTargets = state.espTargets.map { target ->
                        var nx = target.xFraction + target.vx
                        var ny = target.yFraction + target.vy
                        var nvx = target.vx
                        var nvy = target.vy
                        if (nx < 0.14f || nx > 0.86f) {
                            nvx = -nvx
                            nx = nx.coerceIn(0.14f, 0.86f)
                        }
                        if (ny < 0.20f || ny > 0.78f) {
                            nvy = -nvy
                            ny = ny.coerceIn(0.20f, 0.78f)
                        }
                        target.copy(xFraction = nx, yFraction = ny, vx = nvx, vy = nvy)
                    }

                    // Compute realistic simulated FPS & Telemetry
                    val baseTargetFps = if (state.fpsBoostEnabled) state.powerProfile.targetFps else 60
                    val loadPenalty = if (state.heavyLoadSimActive) Random.nextInt(8, 17) else Random.nextInt(-3, 4)
                    val simFps = (baseTargetFps - loadPenalty).coerceIn(28, 144)
                    val simFrameTime = (1000f / simFps.toFloat()).coerceIn(6.5f, 35f)
                    val simCpu = ((if (state.heavyLoadSimActive) 84 else 46) - (if (state.fpsBoostEnabled) 12 else 0) + Random.nextInt(-4, 5)).coerceIn(18, 98)
                    val simGpu = ((if (state.heavyLoadSimActive) 91 else 52) - (if (state.fpsBoostEnabled) 8 else 0) + Random.nextInt(-5, 6)).coerceIn(20, 99)
                    val simTemp = ((if (state.heavyLoadSimActive) 43.2f else 37.8f) - (if (state.thermalCoolingEnabled) 2.6f else 0f) + (Random.nextFloat() - 0.5f) * 0.4f).coerceIn(31f, 48f)
                    val simPing = (if (state.fpsBoostEnabled) 17 else 28) + Random.nextInt(-3, 6)

                    state.copy(
                        espTargets = movedTargets,
                        currentFps = simFps,
                        currentPingMs = simPing.coerceAtLeast(9),
                        cpuLoadPercent = simCpu,
                        gpuLoadPercent = simGpu,
                        tempCelsius = (simTemp * 10f).roundToInt() / 10f,
                        fpsHistory = (state.fpsHistory.drop(1) + simFps.toFloat()),
                        frameTimeHistory = (state.frameTimeHistory.drop(1) + simFrameTime)
                    )
                }
            }
        }
    }

    fun activeModuleCount(): Int {
        val s = _uiState.value
        return listOf(
            s.espEnabled,
            s.aimAssistEnabled,
            s.fpsBoostEnabled,
            s.radarEnabled,
            s.crosshairEnabled
        ).count { it }
    }
}
