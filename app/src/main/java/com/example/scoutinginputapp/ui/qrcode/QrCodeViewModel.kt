package com.example.scoutinginputapp.ui.qrcode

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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class QrCodeUiState(
    val selectedTeamForQrCode: PitScoutingEntity? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class QrCodeViewModel(
    private val pitScoutingRepository: PitScoutingRepository,
    private val matchScoutingRepository: MatchScoutingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(QrCodeUiState())
    val uiState: StateFlow<QrCodeUiState> = _uiState.asStateFlow()

    val teams: StateFlow<List<PitScoutingEntity>> = pitScoutingRepository.allEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedTeamMatches: StateFlow<List<MatchScoutingEntity>> = uiState
        .flatMapLatest { state ->
            val teamNumber = state.selectedTeamForQrCode?.teamNumber
            if (teamNumber != null) {
                matchScoutingRepository.getMatchesForTeam(teamNumber)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSelectTeamForQrCode(team: PitScoutingEntity) {
        _uiState.update { it.copy(selectedTeamForQrCode = team) }
    }

    fun onDismissQrCodeDialog() {
        _uiState.update { it.copy(selectedTeamForQrCode = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val database = AppDatabase.getDatabase(application)
                val pitRepository = PitScoutingRepository(database.pitScoutingDao())
                val matchRepository = MatchScoutingRepository(database.matchScoutingDao())
                QrCodeViewModel(pitRepository, matchRepository)
            }
        }
    }
}
