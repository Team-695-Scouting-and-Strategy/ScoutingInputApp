package com.example.scoutinginputapp.ui.addteams

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddTeamUiState(
    val teamNumber: String = "",
    val teamName: String = ""
)

class AddTeamViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AddTeamUiState())
    val uiState: StateFlow<AddTeamUiState> = _uiState.asStateFlow()

    fun onTeamNumberChange(newNumber: String) {
        _uiState.update { currentState ->
            currentState.copy(teamNumber = newNumber)
        }
    }

    fun onTeamNameChange(newTeam: String) {
        _uiState.update { currentState ->
            currentState.copy(teamName = newTeam)
        }
    }

    fun onSaveTeam() {
        _uiState.update { currentState ->
            currentState.copy(
                teamNumber = "",
                teamName = ""
            )
        }
    }
}