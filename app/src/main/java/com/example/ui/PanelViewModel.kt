package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.PanelRepository
import com.example.domain.DeviceTelemetryProvider
import com.example.domain.SensitivityEngine
import com.example.model.AimDrillType
import com.example.model.AimTrainingSession
import com.example.model.AppSettingsState
import com.example.model.CalculatorInput
import com.example.model.CalculatorResult
import com.example.model.DeviceSnapshot
import com.example.model.HudButtonNode
import com.example.model.HudFingerMode
import com.example.model.OptimizationTip
import com.example.model.PlayStyle
import com.example.model.SensitivityProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PanelUiState(
    val isReady: Boolean = false,
    val profiles: List<SensitivityProfile> = emptyList(),
    val activeProfile: SensitivityProfile? = null,
    val aimSessions: List<AimTrainingSession> = emptyList(),
    val settings: AppSettingsState = AppSettingsState(),
    val deviceSnapshot: DeviceSnapshot? = null,
    val recommendations: List<OptimizationTip> = emptyList(),
    val hudNodes: List<HudButtonNode> = SensitivityEngine.getHudPreset(HudFingerMode.TWO_FINGER),
    val selectedHudMode: HudFingerMode = HudFingerMode.TWO_FINGER
)

class PanelViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PanelRepository(application)
    private val telemetryProvider = DeviceTelemetryProvider(application)

    private val _deviceSnapshot = MutableStateFlow<DeviceSnapshot?>(null)
    private val _selectedHudMode = MutableStateFlow(HudFingerMode.TWO_FINGER)
    private val _hudNodes = MutableStateFlow(SensitivityEngine.getHudPreset(HudFingerMode.TWO_FINGER))

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _calculatorResult = MutableStateFlow<CalculatorResult?>(null)
    val calculatorResult: StateFlow<CalculatorResult?> = _calculatorResult.asStateFlow()

    val uiState: StateFlow<PanelUiState> = combine(
        repository.profilesFlow,
        repository.activeProfileFlow,
        repository.aimSessionsFlow,
        repository.settingsFlow,
        _deviceSnapshot,
        _selectedHudMode,
        _hudNodes
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val profiles = values[0] as List<SensitivityProfile>
        val active = values[1] as SensitivityProfile?
        @Suppress("UNCHECKED_CAST")
        val sessions = values[2] as List<AimTrainingSession>
        val settings = values[3] as AppSettingsState
        val snapshot = values[4] as DeviceSnapshot?
        val hudMode = values[5] as HudFingerMode
        @Suppress("UNCHECKED_CAST")
        val hudNodes = values[6] as List<HudButtonNode>

        val isRedmiTarget = !settings.autoDetectDevice ||
            settings.targetDeviceProfile.contains("Redmi Note 10", ignoreCase = true)

        val tips = snapshot?.let {
            telemetryProvider.buildRecommendations(it, isRedmiTarget)
        } ?: emptyList()

        PanelUiState(
            isReady = profiles.isNotEmpty(),
            profiles = profiles,
            activeProfile = active ?: profiles.firstOrNull(),
            aimSessions = sessions,
            settings = settings,
            deviceSnapshot = snapshot,
            recommendations = tips,
            hudNodes = hudNodes,
            selectedHudMode = hudMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PanelUiState()
    )

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.ensureInitialSeed()
            }
            refreshDeviceTelemetry()
        }
    }

    fun refreshDeviceTelemetry() {
        viewModelScope.launch {
            val snap = withContext(Dispatchers.IO) {
                repository.captureDeviceSnapshot()
            }
            _deviceSnapshot.value = snap
        }
    }

    fun updateActiveProfile(transform: (SensitivityProfile) -> SensitivityProfile) {
        val current = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveProfile(transform(current), activate = true)
            }
            emitMessage("Sensitivity configuration saved")
        }
    }

    fun applyStyleRecommendation(style: PlayStyle) {
        val current = uiState.value.activeProfile ?: return
        val settings = uiState.value.settings
        val snap = _deviceSnapshot.value
        val screenInches = if (settings.autoDetectDevice && snap != null) {
            snap.screenSizeInches
        } else {
            settings.customScreenInches
        }
        val refresh = if (settings.autoDetectDevice && snap != null) {
            snap.refreshRateHz.toInt()
        } else {
            settings.preferredRefreshRate
        }
        val calc = SensitivityEngine.calculateSensitivity(
            CalculatorInput(
                deviceName = current.deviceName,
                ramGb = current.ramGb,
                screenInches = screenInches,
                targetDpi = current.recommendedDpi,
                refreshRateHz = refresh,
                playStyle = style
            )
        )
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveProfile(
                    current.copy(
                        playStyle = style.name,
                        general = calc.general,
                        redDot = calc.redDot,
                        scope2x = calc.scope2x,
                        scope4x = calc.scope4x,
                        sniperScope = calc.sniperScope,
                        freeLook = calc.freeLook,
                        recommendedDpi = calc.recommendedDpi,
                        fireButtonSize = calc.fireButtonSize
                    ),
                    activate = true
                )
            }
            emitMessage("Applied ${style.displayName} calibration")
        }
    }

    fun createOrUpdateProfile(profile: SensitivityProfile, activate: Boolean) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveProfile(profile, activate = activate)
            }
            emitMessage("Profile \"${profile.name}\" saved")
        }
    }

    fun activateProfile(profileId: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.activateProfile(profileId)
            }
            emitMessage("Active profile switched")
        }
    }

    fun deleteProfile(profileId: Long) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteProfile(profileId)
            }
            emitMessage("Profile deleted")
        }
    }

    fun resetAllToDefaults() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.resetToFactoryPresets()
            }
            _selectedHudMode.value = HudFingerMode.TWO_FINGER
            _hudNodes.value = SensitivityEngine.getHudPreset(HudFingerMode.TWO_FINGER)
            emitMessage("Restored Redmi Note 10 factory presets")
        }
    }

    fun selectHudMode(mode: HudFingerMode) {
        _selectedHudMode.value = mode
        val customJson = uiState.value.settings.customHudJson
        _hudNodes.value = SensitivityEngine.getHudPreset(mode, customJson)
        val active = uiState.value.activeProfile
        if (active != null) {
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    repository.saveProfile(active.copy(hudMode = mode.name), activate = true)
                }
            }
        }
    }

    fun updateHudNodePosition(nodeId: String, newX: Float, newY: Float) {
        _selectedHudMode.value = HudFingerMode.CUSTOM
        _hudNodes.value = _hudNodes.value.map { node ->
            if (node.id == nodeId) {
                node.copy(
                    xFraction = newX.coerceIn(0.08f, 0.92f),
                    yFraction = newY.coerceIn(0.10f, 0.90f)
                )
            } else node
        }
    }

    fun updateHudFireSize(sizePercent: Int) {
        _hudNodes.value = _hudNodes.value.map { node ->
            if (node.isPrimaryFire) node.copy(sizePercent = sizePercent.coerceIn(30, 80)) else node
        }
        val active = uiState.value.activeProfile
        if (active != null) {
            viewModelScope.launch {
                withContext(Dispatchers.IO) {
                    repository.saveProfile(
                        active.copy(fireButtonSize = sizePercent.coerceIn(30, 80)),
                        activate = true
                    )
                }
            }
        }
    }

    fun saveCustomHudLayout() {
        val nodes = _hudNodes.value
        val serialized = SensitivityEngine.serializeHudNodes(nodes)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.updateSettings { it.copy(customHudJson = serialized) }
                uiState.value.activeProfile?.let { active ->
                    repository.saveProfile(
                        active.copy(hudMode = HudFingerMode.CUSTOM.name),
                        activate = true
                    )
                }
            }
            _selectedHudMode.value = HudFingerMode.CUSTOM
            emitMessage("Custom HUD layout saved")
        }
    }

    fun resetCustomHudLayout() {
        _selectedHudMode.value = HudFingerMode.TWO_FINGER
        _hudNodes.value = SensitivityEngine.getHudPreset(HudFingerMode.TWO_FINGER)
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.updateSettings { it.copy(customHudJson = "") }
            }
            emitMessage("HUD layout reset to 2-Finger Classic")
        }
    }

    fun recordAimSession(
        drillType: AimDrillType,
        hits: Int,
        attempts: Int,
        headshots: Int,
        avgReactionMs: Int,
        bestReactionMs: Int,
        score: Int
    ) {
        val accuracy = if (attempts > 0) (hits * 100f) / attempts else 0f
        val session = AimTrainingSession(
            drillType = drillType.name,
            hits = hits,
            attempts = attempts,
            headshots = headshots,
            accuracyPercent = accuracy,
            avgReactionMs = avgReactionMs,
            bestReactionMs = bestReactionMs,
            score = score
        )
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveAimSession(session)
            }
            emitMessage("Drill saved: ${accuracy.toInt()}% accuracy • $score pts")
        }
    }

    fun clearAimHistory() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.clearAimHistory()
            }
            emitMessage("Aim training history cleared")
        }
    }

    fun runSensitivityCalculator(input: CalculatorInput) {
        _calculatorResult.value = SensitivityEngine.calculateSensitivity(input)
    }

    fun applyCalculatorResultToActive(result: CalculatorResult, style: PlayStyle) {
        val active = uiState.value.activeProfile ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.saveProfile(
                    active.copy(
                        playStyle = style.name,
                        general = result.general,
                        redDot = result.redDot,
                        scope2x = result.scope2x,
                        scope4x = result.scope4x,
                        sniperScope = result.sniperScope,
                        freeLook = result.freeLook,
                        recommendedDpi = result.recommendedDpi,
                        fireButtonSize = result.fireButtonSize
                    ),
                    activate = true
                )
            }
            emitMessage("Calculated sensitivity applied to ${active.name}")
        }
    }

    fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.updateSettings(transform)
            }
        }
    }

    suspend fun generateBackupJson(): String {
        return withContext(Dispatchers.IO) {
            repository.exportBackupJson(uiState.value.settings.customHudJson)
        }
    }

    fun importBackupJson(rawJson: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.importBackupJson(rawJson, replaceExisting)
            }
            result.onSuccess { count ->
                emitMessage("Imported $count profile(s) from backup")
            }.onFailure { err ->
                emitMessage("Import failed: ${err.message ?: "Invalid backup JSON"}")
            }
        }
    }

    private fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }
}
