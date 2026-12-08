package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiTacticalAiRepository
import com.example.data.ai.LocalTacticalEngine
import com.example.data.ai.TacticalAiRepository
import com.example.data.ai.TacticalAnalysisResult
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.local.TacticalLogDatabase
import com.example.data.local.TacticalLogEntity
import com.example.data.local.TacticalPreferencesRepository
import com.example.data.model.BattlefieldContext
import com.example.data.model.GadgetLineup
import com.example.data.model.GameMode
import com.example.data.model.OperatorRole
import com.example.data.model.SupplyStatus
import com.example.data.model.TacticalBriefing
import com.example.data.model.TacticalMap
import com.example.data.model.TacticalSector
import com.example.network.NetworkMonitor
import com.example.voice.VoiceCommandController
import com.example.voice.VoiceListenState
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TacticalUiState(
    val context: BattlefieldContext = BattlefieldContext(),
    val currentMap: TacticalMap = DeltaForceCatalog.findMap("zero_dam"),
    val intelInput: String = "",
    val autoVoiceBroadcast: Boolean = true,
    val preferOfflineMode: Boolean = false,
    val isDeviceOnline: Boolean = true,
    val isFirebaseAvailable: Boolean = false,
    val analysisState: TacticalAnalysisResult = TacticalAnalysisResult.Idle,
    val latestBriefing: TacticalBriefing? = null,
    val voiceListenState: VoiceListenState = VoiceListenState.Idle,
    val isSpeechServiceAvailable: Boolean = true,
    val isSpeaking: Boolean = false,
    val highlightedLineupId: String? = null
) {
    val isUsingOfflineEngine: Boolean
        get() = !isFirebaseAvailable || preferOfflineMode || !isDeviceOnline
}

class TacticalViewModel(application: Application) : AndroidViewModel(application) {

    private val geminiRepository: TacticalAiRepository = GeminiTacticalAiRepository()
    private val localOfflineEngine: TacticalAiRepository = LocalTacticalEngine()
    private val prefsRepo = TacticalPreferencesRepository(application)
    private val logDao = TacticalLogDatabase.getInstance(application).tacticalLogDao()
    private val voiceController = VoiceCommandController(application)
    private val networkMonitor = NetworkMonitor(application)

    private val isFirebaseAvailable: Boolean =
        FirebaseApp.getApps(application).isNotEmpty()

    private val _contextState = MutableStateFlow(BattlefieldContext())
    private val _intelInput = MutableStateFlow("")
    private val _analysisState = MutableStateFlow<TacticalAnalysisResult>(TacticalAnalysisResult.Idle)
    private val _latestBriefing = MutableStateFlow<TacticalBriefing?>(null)
    private val _autoVoice = MutableStateFlow(true)
    private val _preferOffline = MutableStateFlow(false)
    private val _isDeviceOnline = MutableStateFlow(networkMonitor.isCurrentlyOnline())
    private val _highlightedLineupId = MutableStateFlow<String?>(null)

    private var analysisJob: Job? = null

    val recentLogs: StateFlow<List<TacticalBriefing>> = logDao.observeRecentLogs()
        .combine(MutableStateFlow(Unit)) { entities, _ ->
            entities.map { it.toDomain() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private data class CoreDraft(
        val ctx: BattlefieldContext,
        val input: String,
        val analysis: TacticalAnalysisResult,
        val briefing: TacticalBriefing?,
        val highlightedLineupId: String?
    )

    private data class VoiceNetworkDraft(
        val autoVoice: Boolean,
        val preferOffline: Boolean,
        val isOnline: Boolean,
        val listenState: VoiceListenState,
        val speaking: Boolean
    )

    val uiState: StateFlow<TacticalUiState> = combine(
        combine(
            _contextState,
            _intelInput,
            _analysisState,
            _latestBriefing,
            _highlightedLineupId,
            ::CoreDraft
        ),
        combine(
            _autoVoice,
            _preferOffline,
            _isDeviceOnline,
            voiceController.listenState,
            voiceController.isSpeaking,
            ::VoiceNetworkDraft
        )
    ) { core, vn ->
        TacticalUiState(
            context = core.ctx,
            currentMap = DeltaForceCatalog.findMap(core.ctx.mapId),
            intelInput = core.input,
            autoVoiceBroadcast = vn.autoVoice,
            preferOfflineMode = vn.preferOffline,
            isDeviceOnline = vn.isOnline,
            isFirebaseAvailable = isFirebaseAvailable,
            analysisState = core.analysis,
            latestBriefing = core.briefing,
            voiceListenState = vn.listenState,
            isSpeechServiceAvailable = voiceController.isRecognitionAvailable,
            isSpeaking = vn.speaking,
            highlightedLineupId = core.highlightedLineupId
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        TacticalUiState(isFirebaseAvailable = isFirebaseAvailable)
    )

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                val map = DeltaForceCatalog.findMap(prefs.mapId)
                _autoVoice.value = prefs.autoVoiceBroadcast
                _preferOffline.value = prefs.preferOfflineMode
                _contextState.update { current ->
                    current.copy(
                        mode = prefs.mode,
                        mapId = map.id,
                        mapName = map.name,
                        operator = prefs.operator
                    )
                }
            }
        }
        viewModelScope.launch {
            networkMonitor.isOnlineFlow.collect { online ->
                _isDeviceOnline.value = online
            }
        }
    }

    fun selectMode(mode: GameMode) {
        val mapsForMode = DeltaForceCatalog.mapsForMode(mode)
        val nextMap = mapsForMode.first()
        _contextState.update {
            it.copy(
                mode = mode,
                mapId = nextMap.id,
                mapName = nextMap.name,
                teamSector = null,
                enemySector = null
            )
        }
        viewModelScope.launch {
            prefsRepo.updateMode(mode)
            prefsRepo.updateMapId(nextMap.id)
        }
    }

    fun selectMap(map: TacticalMap) {
        _contextState.update {
            it.copy(
                mode = map.mode,
                mapId = map.id,
                mapName = map.name,
                teamSector = null,
                enemySector = null
            )
        }
        viewModelScope.launch {
            prefsRepo.updateMode(map.mode)
            prefsRepo.updateMapId(map.id)
        }
    }

    fun selectOperator(operator: OperatorRole) {
        _contextState.update { it.copy(operator = operator) }
        viewModelScope.launch { prefsRepo.updateOperator(operator) }
    }

    fun cycleSquadAlive() {
        _contextState.update {
            val next = if (it.squadAlive <= 1) 3 else it.squadAlive - 1
            it.copy(squadAlive = next)
        }
    }

    fun cycleSupplyStatus() {
        _contextState.update {
            val entries = SupplyStatus.entries
            val nextIndex = (entries.indexOf(it.supplyStatus) + 1) % entries.size
            it.copy(supplyStatus = entries[nextIndex])
        }
    }

    fun cycleLootTier() {
        val tiers = listOf("常规物资", "高价值(大红)", "满包待撤")
        _contextState.update {
            val idx = (tiers.indexOf(it.lootTier) + 1) % tiers.size
            it.copy(lootTier = tiers[idx])
        }
    }

    fun setTeamSector(sector: TacticalSector?) {
        _contextState.update { it.copy(teamSector = sector) }
    }

    fun setEnemySector(sector: TacticalSector?) {
        _contextState.update { it.copy(enemySector = sector) }
    }

    fun updateIntelInput(text: String) {
        _intelInput.value = text
    }

    fun toggleAutoVoiceBroadcast() {
        val next = !_autoVoice.value
        _autoVoice.value = next
        if (!next) {
            voiceController.stopSpeaking()
        }
        viewModelScope.launch { prefsRepo.updateAutoVoiceBroadcast(next) }
    }

    fun toggleOfflineMode() {
        val next = !_preferOffline.value
        _preferOffline.value = next
        viewModelScope.launch { prefsRepo.updatePreferOfflineMode(next) }
    }

    fun startVoiceRecognition() {
        voiceController.stopSpeaking()
        val preferOffline = !isFirebaseAvailable || _preferOffline.value || !_isDeviceOnline.value
        voiceController.startListening(preferOffline = preferOffline) { recognizedText ->
            _intelInput.value = recognizedText
            submitIntelReport(recognizedText)
        }
    }

    fun stopVoiceRecognition() {
        voiceController.stopListening()
    }

    fun clearVoiceError() {
        voiceController.clearError()
    }

    fun submitIntelReport(overrideText: String? = null) {
        val report = (overrideText ?: _intelInput.value).trim()
        if (report.isEmpty()) return

        _intelInput.value = report
        val useOfflineEngine = !isFirebaseAvailable || _preferOffline.value || !_isDeviceOnline.value
        val activeEngine = if (useOfflineEngine) localOfflineEngine else geminiRepository

        analysisJob?.cancel()
        analysisJob = viewModelScope.launch {
            activeEngine.analyzeBattlefield(_contextState.value, report).collect { result ->
                _analysisState.value = result
                if (result is TacticalAnalysisResult.Success) {
                    _latestBriefing.value = result.briefing
                    logDao.insertLog(TacticalLogEntity.fromDomain(result.briefing))
                    if (_autoVoice.value) {
                        voiceController.speak(result.briefing.voiceCallout)
                    }
                }
            }
        }
    }

    fun switchToOfflineAndRetry() {
        _preferOffline.value = true
        viewModelScope.launch { prefsRepo.updatePreferOfflineMode(true) }
        submitIntelReport()
    }

    fun requestSectorIntelAnalysis(sector: TacticalSector, asEnemy: Boolean) {
        if (asEnemy) {
            setEnemySector(sector)
        } else {
            setTeamSector(sector)
        }
        val intel = if (asEnemy) {
            "在${sector.name}（${sector.code}）发现敌方活动痕迹与脚步声，请求战术处置建议。"
        } else {
            "我方当前位于${sector.name}（${sector.code}），请求下一步推进或撤离路线建议。"
        }
        submitIntelReport(intel)
    }

    fun highlightLineup(lineupId: String?) {
        _highlightedLineupId.value = lineupId
    }

    fun speakCue(text: String) {
        voiceController.speak(text)
    }

    fun applyLineupToCommand(lineup: GadgetLineup) {
        val targetMap = DeltaForceCatalog.findMap(lineup.mapId)
        val matchedSector = targetMap.sectors.firstOrNull { it.id == lineup.sectorId }
        _contextState.update {
            it.copy(
                mode = targetMap.mode,
                mapId = targetMap.id,
                mapName = targetMap.name,
                operator = lineup.operator,
                teamSector = matchedSector ?: it.teamSector,
                enemySector = null
            )
        }
        _intelInput.value = "我在${lineup.sectorName}用${lineup.operator.displayName}卡「${lineup.title}」点位，听见近点脚步，下一步怎么打？"
        viewModelScope.launch {
            prefsRepo.updateMode(targetMap.mode)
            prefsRepo.updateMapId(targetMap.id)
            prefsRepo.updateOperator(lineup.operator)
        }
    }

    fun speakBriefing(briefing: TacticalBriefing) {
        voiceController.speak(briefing.voiceCallout)
    }

    fun stopSpeaking() {
        voiceController.stopSpeaking()
    }

    fun clearLogs() {
        viewModelScope.launch { logDao.clearAll() }
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
    }
}
