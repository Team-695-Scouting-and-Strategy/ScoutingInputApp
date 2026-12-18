package com.example.scoutinginputapp

import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.data.repository.MatchScoutingRepository
import com.example.scoutinginputapp.data.repository.PitScoutingRepository
import com.example.scoutinginputapp.fake.FakeMatchScoutingDao
import com.example.scoutinginputapp.fake.FakePitScoutingDao
import com.example.scoutinginputapp.ui.teamlist.TeamListViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TeamListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var pitDao: FakePitScoutingDao
    private lateinit var matchDao: FakeMatchScoutingDao
    private lateinit var pitRepository: PitScoutingRepository
    private lateinit var matchRepository: MatchScoutingRepository
    private lateinit var viewModel: TeamListViewModel

    private val sampleTeam = PitScoutingEntity(teamNumber = 254, teamName = "Cheesy Poofs")
    private val match1 = MatchScoutingEntity(teamNumber = 254, matchNumber = 1)
    private val match2 = MatchScoutingEntity(teamNumber = 254, matchNumber = 2)

    @Before
    fun setUp() {
        pitDao = FakePitScoutingDao()
        matchDao = FakeMatchScoutingDao()
        pitRepository = PitScoutingRepository(pitDao)
        matchRepository = MatchScoutingRepository(matchDao)
        viewModel = TeamListViewModel(pitRepository, matchRepository)
    }

    @Test
    fun testTeamsWithMatchesFlow() = runTest {
        pitRepository.createInitialTeam(sampleTeam.teamNumber, sampleTeam.teamName)
        matchRepository.saveMatch(match2)
        matchRepository.saveMatch(match1)

        val result = viewModel.teamsWithMatches.first()
        assertEquals(1, result.size)
        assertEquals(254, result[0].team.teamNumber)
        // Matches are sorted by matchNumber
        assertEquals(2, result[0].matches.size)
        assertEquals(1, result[0].matches[0].matchNumber)
        assertEquals(2, result[0].matches[1].matchNumber)
    }

    @Test
    fun testAddMatchDialogState() {
        viewModel.onOpenAddMatchDialog(sampleTeam)
        assertEquals(sampleTeam, viewModel.uiState.value.addMatchTeam)

        viewModel.onDismissAddMatchDialog()
        assertNull(viewModel.uiState.value.addMatchTeam)
    }

    @Test
    fun testEditPitScoutingStateAndSave() = runTest {
        pitRepository.createInitialTeam(sampleTeam.teamNumber, sampleTeam.teamName)
        viewModel.onOpenEditPitDialog(sampleTeam)
        assertEquals(sampleTeam, viewModel.uiState.value.editPitTeam)

        val updatedTeam = sampleTeam.copy(canClimb = true, maxFuel = 100)
        viewModel.onSavePitScouting(updatedTeam)

        assertNull(viewModel.uiState.value.editPitTeam)
        val saved = pitRepository.getTeam(254)
        assertEquals(true, saved?.canClimb)
        assertEquals(100, saved?.maxFuel)
    }

    @Test
    fun testDeleteMatchFlow() = runTest {
        matchRepository.saveMatch(match1)
        viewModel.onRequestDeleteMatch(match1)
        assertEquals(match1, viewModel.uiState.value.matchToDelete)

        viewModel.onConfirmDeleteMatch()
        assertNull(viewModel.uiState.value.matchToDelete)

        val remaining = matchDao.getAll().first()
        assertEquals(0, remaining.size)
    }
}
