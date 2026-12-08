package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.DeltaForceCatalog
import com.example.data.catalog.LineupGuideCatalog
import com.example.data.local.TacticalPreferencesRepository
import com.example.data.model.GadgetLineup
import com.example.data.model.LineupDifficulty
import com.example.data.model.LineupPurpose
import com.example.data.model.OperatorRole
import com.example.data.model.TacticalMap
import com.example.data.model.TacticalSector
import com.example.voice.VoiceCommandController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LineupUiState(
    val selectedMapId: String = "zero_dam",
    val currentMap: TacticalMap = DeltaForceCatalog.findMap("zero_dam"),
    val selectedSectorName: String? = null,
    val selectedOperator: OperatorRole? = null,
    val selectedPurpose: LineupPurpose? = null,
    val selectedDifficulty: LineupDifficulty? = null,
    val favoritesOnly: Boolean = false,
    val searchQuery: String = "",
    val favoriteIds: Set<String> = emptySet(),
    val filteredLineups: List<GadgetLineup> = LineupGuideCatalog.lineupsForMap("zero_dam"),
    val expandedLineupId: String? = null,
    val focusedMapSectorId: String? = null,
    val isSpeaking: Boolean = false
)

class LineupViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = TacticalPreferencesRepository(application)
    private val ttsController = VoiceCommandController(application)

    private val _selectedMapId = MutableStateFlow("zero_dam")
    private val _selectedSectorName = MutableStateFlow<String?>(null)
    private val _selectedOperator = MutableStateFlow<OperatorRole?>(null)
    private val _selectedPurpose = MutableStateFlow<LineupPurpose?>(null)
    private val _selectedDifficulty = MutableStateFlow<LineupDifficulty?>(null)
    private val _favoritesOnly = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    private val _expandedLineupId = MutableStateFlow<String?>(null)
    private val _focusedMapSectorId = MutableStateFlow<String?>(null)

    private data class FilterDraft(
        val mapId: String,
        val sectorName: String?,
        val operator: OperatorRole?,
        val purpose: LineupPurpose?,
        val difficulty: LineupDifficulty?
    )

    private data class SearchFavoriteDraft(
        val favoritesOnly: Boolean,
        val query: String,
        val favorites: Set<String>,
        val expandedId: String?,
        val focusedSectorId: String?
    )

    val uiState: StateFlow<LineupUiState> = combine(
        combine(
            _selectedMapId,
            _selectedSectorName,
            _selectedOperator,
            _selectedPurpose,
            _selectedDifficulty,
            ::FilterDraft
        ),
        combine(
            _favoritesOnly,
            _searchQuery,
            _favoriteIds,
            _expandedLineupId,
            _focusedMapSectorId,
            ::SearchFavoriteDraft
        ),
        ttsController.isSpeaking
    ) { filters, sf, speaking ->
        val map = DeltaForceCatalog.findMap(filters.mapId)
        val filtered = LineupGuideCatalog.filterLineups(
            mapId = filters.mapId,
            sectorName = filters.sectorName,
            operator = filters.operator,
            purpose = filters.purpose,
            difficulty = filters.difficulty,
            favoritesOnly = sf.favoritesOnly,
            favoriteIds = sf.favorites,
            searchQuery = sf.query
        )
        LineupUiState(
            selectedMapId = map.id,
            currentMap = map,
            selectedSectorName = filters.sectorName,
            selectedOperator = filters.operator,
            selectedPurpose = filters.purpose,
            selectedDifficulty = filters.difficulty,
            favoritesOnly = sf.favoritesOnly,
            searchQuery = sf.query,
            favoriteIds = sf.favorites,
            filteredLineups = filtered,
            expandedLineupId = sf.expandedId,
            focusedMapSectorId = sf.focusedSectorId,
            isSpeaking = speaking
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LineupUiState()
    )

    init {
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { prefs ->
                _selectedMapId.value = DeltaForceCatalog.findMap(prefs.mapId).id
                _favoriteIds.value = prefs.favoriteLineupIds
            }
        }
    }

    fun selectMap(mapId: String) {
        val resolved = DeltaForceCatalog.findMap(mapId)
        _selectedMapId.value = resolved.id
        _selectedSectorName.value = null
        _focusedMapSectorId.value = resolved.sectors.firstOrNull()?.id
        viewModelScope.launch {
            prefsRepo.updateMapId(resolved.id)
        }
    }

    fun applyPreset(mapId: String, operator: OperatorRole?) {
        val resolved = DeltaForceCatalog.findMap(mapId)
        _selectedMapId.value = resolved.id
        _selectedSectorName.value = null
        _selectedOperator.value = operator
        _selectedPurpose.value = null
        _selectedDifficulty.value = null
        _favoritesOnly.value = false
        _searchQuery.value = ""
        _expandedLineupId.value = null
        _focusedMapSectorId.value = resolved.sectors.firstOrNull()?.id
        viewModelScope.launch {
            prefsRepo.updateMapId(resolved.id)
        }
    }

    fun selectSectorFilter(sectorName: String?) {
        _selectedSectorName.value = if (_selectedSectorName.value == sectorName) null else sectorName
    }

    fun selectOperatorFilter(operator: OperatorRole?) {
        _selectedOperator.value = if (_selectedOperator.value == operator) null else operator
    }

    fun selectPurposeFilter(purpose: LineupPurpose?) {
        _selectedPurpose.value = if (_selectedPurpose.value == purpose) null else purpose
    }

    fun selectDifficultyFilter(difficulty: LineupDifficulty?) {
        _selectedDifficulty.value = if (_selectedDifficulty.value == difficulty) null else difficulty
    }

    fun toggleFavoritesOnly() {
        _favoritesOnly.value = !_favoritesOnly.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun resetFilters() {
        _selectedSectorName.value = null
        _selectedOperator.value = null
        _selectedPurpose.value = null
        _selectedDifficulty.value = null
        _favoritesOnly.value = false
        _searchQuery.value = ""
    }

    fun toggleExpandLineup(lineupId: String) {
        _expandedLineupId.value = if (_expandedLineupId.value == lineupId) null else lineupId
    }

    fun toggleFavorite(lineupId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavorite(lineupId)
        }
    }

    fun focusSectorOnMap(sector: TacticalSector) {
        _focusedMapSectorId.value = sector.id
    }

    fun openLineupFromMap(lineup: GadgetLineup) {
        _selectedMapId.value = lineup.mapId
        _selectedSectorName.value = lineup.sectorName
        _selectedOperator.value = null
        _selectedPurpose.value = null
        _selectedDifficulty.value = null
        _favoritesOnly.value = false
        _searchQuery.value = ""
        _expandedLineupId.value = lineup.id
        viewModelScope.launch {
            prefsRepo.updateMapId(lineup.mapId)
        }
    }

    fun openMapSectorFromLineup(lineup: GadgetLineup) {
        _selectedMapId.value = lineup.mapId
        _focusedMapSectorId.value = lineup.sectorId
        viewModelScope.launch {
            prefsRepo.updateMapId(lineup.mapId)
        }
    }

    fun openOperatorLineups(operator: OperatorRole) {
        _selectedOperator.value = operator
        _selectedSectorName.value = null
        _selectedPurpose.value = null
        _selectedDifficulty.value = null
        _favoritesOnly.value = false
        _searchQuery.value = ""
    }

    fun speakLineupSteps(lineup: GadgetLineup) {
        val text = buildString {
            append("${lineup.mapName}${lineup.sectorName}，${lineup.operator.displayName}${lineup.gadgetName}。")
            append("站位：${lineup.standPoint}。")
            append("描点：${lineup.aimCue}。")
            append("出手时机：${lineup.timingTip}")
        }
        ttsController.speak(text)
    }

    fun stopSpeaking() {
        ttsController.stopSpeaking()
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.release()
    }
}
