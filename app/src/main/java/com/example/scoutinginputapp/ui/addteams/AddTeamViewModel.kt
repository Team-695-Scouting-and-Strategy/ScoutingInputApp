package com.example.scoutinginputapp.ui.addteams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.scoutinginputapp.data.database.AppDatabase
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.data.repository.MatchScoutingRepository
import com.example.scoutinginputapp.data.repository.PitScoutingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddTeamUiState(
    val teamNumber: String = "",
    val teamName: String = "",
    val teamNumberError: String? = null,
    val showReplaceWarningDialog: Boolean = false,
    val teamToDelete: PitScoutingEntity? = null,
    val pendingTeamSave: PendingTeamSave? = null,
    val isSubmissionInProgress: Boolean = false
)

data class PendingTeamSave(
    val teamNumber: Int,
    val teamName: String
)

class AddTeamViewModel(
    private val pitScoutingRepository: PitScoutingRepository,
    private val matchScoutingRepository: MatchScoutingRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddTeamUiState())
    val uiState: StateFlow<AddTeamUiState> = _uiState.asStateFlow()

    val teams: StateFlow<List<PitScoutingEntity>> = pitScoutingRepository.allEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onTeamNumberChange(newNumber: String) {
        _uiState.update { currentState ->
            val error = validateTeamNumber(newNumber, isSubmitted = currentState.teamNumberError != null)
            currentState.copy(
                teamNumber = newNumber,
                teamNumberError = error
            )
        }
    }

    fun onTeamNameChange(newTeam: String) {
        _uiState.update { currentState ->
            currentState.copy(
                teamName = newTeam
            )
        }
    }

    fun onSaveTeam() {
        val currentState = _uiState.value
        if (currentState.isSubmissionInProgress || currentState.showReplaceWarningDialog) return

        val currentNumber = currentState.teamNumber

        val numberError = validateTeamNumber(currentNumber, isSubmitted = true)

        if (numberError != null) {
            _uiState.update { currentState ->
                currentState.copy(
                    teamNumberError = numberError
                )
            }
            return
        }

        val number = currentNumber.toInt()
        val submittedTeam = PendingTeamSave(
            teamNumber = number,
            teamName = currentState.teamName.trim()
        )

        _uiState.update { it.copy(isSubmissionInProgress = true) }

        viewModelScope.launch {
            val existingTeam = pitScoutingRepository.getTeam(submittedTeam.teamNumber)
            if (existingTeam != null) {
                _uiState.update { currentState ->
                    currentState.copy(
                        pendingTeamSave = submittedTeam,
                        isSubmissionInProgress = false,
                        showReplaceWarningDialog = true
                    )
                }
            } else {
                performSave(submittedTeam)
            }
        }
    }

    fun onConfirmReplace() {
        val submittedTeam = _uiState.value.pendingTeamSave ?: return
        if (_uiState.value.isSubmissionInProgress) return
        _uiState.update { it.copy(isSubmissionInProgress = true) }
        viewModelScope.launch {
            performSave(submittedTeam)
        }
    }

    fun onDismissDialog() {
        _uiState.update { currentState ->
            currentState.copy(
                showReplaceWarningDialog = false,
                pendingTeamSave = null,
                isSubmissionInProgress = false
            )
        }
    }

    fun onRequestDeleteTeam(team: PitScoutingEntity) {
        _uiState.update { currentState ->
            currentState.copy(teamToDelete = team)
        }
    }

    fun onConfirmDeleteTeam() {
        val team = _uiState.value.teamToDelete ?: return
        viewModelScope.launch {
            matchScoutingRepository.deleteMatchesForTeam(team.teamNumber)
            pitScoutingRepository.deleteTeam(team.teamNumber)
            _uiState.update { currentState ->
                currentState.copy(teamToDelete = null)
            }
        }
    }

    fun onDismissDeleteDialog() {
        _uiState.update { currentState ->
            currentState.copy(teamToDelete = null)
        }
    }

    private suspend fun performSave(submittedTeam: PendingTeamSave) {
        // Delete existing matches for this team if replaced
        matchScoutingRepository.deleteMatchesForTeam(submittedTeam.teamNumber)

        // Save initial team pit scouting record with default values
        pitScoutingRepository.createInitialTeam(
            teamNumber = submittedTeam.teamNumber,
            teamName = submittedTeam.teamName
        )
        _uiState.update {
            AddTeamUiState()
        }
    }

    private fun validateTeamNumber(numberStr: String, isSubmitted: Boolean): String? {
        if (numberStr.isBlank()) {
            return if (isSubmitted) "Team number cannot be empty." else null
        }
        val number = numberStr.toIntOrNull()
        if (number == null || number !in 1..32767) {
            return "Team number must be 1 to 32767."
        }
        return null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val database = AppDatabase.getDatabase(application)
                val pitRepository = PitScoutingRepository(database.pitScoutingDao())
                val matchRepository = MatchScoutingRepository(database.matchScoutingDao())
                AddTeamViewModel(pitRepository, matchRepository)
            }
        }
    }
}
