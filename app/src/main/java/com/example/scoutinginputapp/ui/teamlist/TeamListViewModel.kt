package com.example.scoutinginputapp.ui.teamlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.scoutinginputapp.data.database.AppDatabase
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.data.repository.MatchScoutingRepository
import com.example.scoutinginputapp.data.repository.PitScoutingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeamWithMatches(
    val team: PitScoutingEntity,
    val matches: List<MatchScoutingEntity>
)

data class TeamListUiState(
    val addMatchTeam: PitScoutingEntity? = null,
    val editPitTeam: PitScoutingEntity? = null,
    val editMatch: MatchScoutingEntity? = null,
    val matchToDelete: MatchScoutingEntity? = null,
    val matchToReplace: MatchScoutingEntity? = null
)

class TeamListViewModel(
    private val pitScoutingRepository: PitScoutingRepository,
    private val matchScoutingRepository: MatchScoutingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamListUiState())
    val uiState: StateFlow<TeamListUiState> = _uiState.asStateFlow()

    val teamsWithMatches: StateFlow<List<TeamWithMatches>> = combine(
        pitScoutingRepository.allEntries,
        matchScoutingRepository.allEntries
    ) { teams, matches ->
        val matchesByTeam = matches.groupBy { it.teamNumber }
        teams.map { team ->
            TeamWithMatches(
                team = team,
                matches = matchesByTeam[team.teamNumber]?.sortedBy { it.matchNumber } ?: emptyList()
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onOpenAddMatchDialog(team: PitScoutingEntity) {
        _uiState.update { it.copy(addMatchTeam = team) }
    }

    fun onDismissAddMatchDialog() {
        _uiState.update { it.copy(addMatchTeam = null, matchToReplace = null) }
    }

    fun onOpenEditPitDialog(team: PitScoutingEntity) {
        _uiState.update { it.copy(editPitTeam = team) }
    }

    fun onDismissEditPitDialog() {
        _uiState.update { it.copy(editPitTeam = null) }
    }

    fun onSavePitScouting(updatedTeam: PitScoutingEntity) {
        viewModelScope.launch {
            pitScoutingRepository.updateTeam(updatedTeam)
            _uiState.update { it.copy(editPitTeam = null) }
        }
    }

    fun onOpenEditMatchDialog(match: MatchScoutingEntity) {
        _uiState.update { it.copy(editMatch = match) }
    }

    fun onDismissEditMatchDialog() {
        _uiState.update { it.copy(editMatch = null) }
    }

    fun onSaveMatch(match: MatchScoutingEntity) {
        viewModelScope.launch {
            val isAdding = _uiState.value.addMatchTeam != null
            val existingMatch = if (isAdding) {
                matchScoutingRepository.getMatch(match.teamNumber, match.matchNumber).first()
            } else {
                null
            }

            if (existingMatch != null) {
                _uiState.update { it.copy(matchToReplace = match) }
            } else {
                matchScoutingRepository.saveMatch(match)
                _uiState.update { it.copy(addMatchTeam = null, editMatch = null) }
            }
        }
    }

    fun onConfirmReplaceMatch() {
        val match = _uiState.value.matchToReplace ?: return
        viewModelScope.launch {
            matchScoutingRepository.saveMatch(match)
            _uiState.update { it.copy(addMatchTeam = null, editMatch = null, matchToReplace = null) }
        }
    }

    fun onDismissReplaceMatchDialog() {
        _uiState.update { it.copy(matchToReplace = null) }
    }

    fun onRequestDeleteMatch(match: MatchScoutingEntity) {
        _uiState.update { it.copy(matchToDelete = match) }
    }

    fun onDismissDeleteMatchDialog() {
        _uiState.update { it.copy(matchToDelete = null) }
    }

    fun onConfirmDeleteMatch() {
        val match = _uiState.value.matchToDelete ?: return
        viewModelScope.launch {
            matchScoutingRepository.deleteMatch(match.teamNumber, match.matchNumber)
            _uiState.update { it.copy(matchToDelete = null) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val database = AppDatabase.getDatabase(application)
                val pitRepository = PitScoutingRepository(database.pitScoutingDao())
                val matchRepository = MatchScoutingRepository(database.matchScoutingDao())
                TeamListViewModel(pitRepository, matchRepository)
            }
        }
    }
}
