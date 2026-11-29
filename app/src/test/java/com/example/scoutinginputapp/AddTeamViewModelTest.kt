package com.example.scoutinginputapp

import com.example.scoutinginputapp.data.repository.MatchScoutingRepository
import com.example.scoutinginputapp.data.repository.PitScoutingRepository
import com.example.scoutinginputapp.fake.FakeMatchScoutingDao
import com.example.scoutinginputapp.fake.FakePitScoutingDao
import com.example.scoutinginputapp.ui.addteams.AddTeamViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AddTeamViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var pitDao: FakePitScoutingDao
    private lateinit var matchDao: FakeMatchScoutingDao
    private lateinit var pitRepository: PitScoutingRepository
    private lateinit var matchRepository: MatchScoutingRepository
    private lateinit var viewModel: AddTeamViewModel

    @Before
    fun setUp() {
        pitDao = FakePitScoutingDao()
        matchDao = FakeMatchScoutingDao()
        pitRepository = PitScoutingRepository(pitDao)
        matchRepository = MatchScoutingRepository(matchDao)
        viewModel = AddTeamViewModel(pitRepository, matchRepository)
    }

    @Test
    fun testInitialState() {
        val state = viewModel.uiState.value
        assertEquals("", state.teamNumber)
        assertEquals("", state.teamName)
        assertNull(state.teamNumberError)
        assertEquals(false, state.showReplaceWarningDialog)
        assertNull(state.teamToDelete)
    }

    @Test
    fun testOnTeamNumberChange_updatesStateAndClearsError() {
        viewModel.onTeamNumberChange("254")
        assertEquals("254", viewModel.uiState.value.teamNumber)
        assertNull(viewModel.uiState.value.teamNumberError)
    }

    @Test
    fun testOnTeamNameChange_updatesState() {
        viewModel.onTeamNameChange("Cheesy Poofs")
        assertEquals("Cheesy Poofs", viewModel.uiState.value.teamName)
    }

    @Test
    fun testOnSaveTeam_blankTeamNumber_showsError() = runTest {
        viewModel.onSaveTeam()
        assertNotNull(viewModel.uiState.value.teamNumberError)
        assertTrue(pitDao.getAll().first().isEmpty())
    }

    @Test
    fun testOnSaveTeam_invalidTeamNumber_showsError() = runTest {
        viewModel.onTeamNumberChange("0")
        viewModel.onSaveTeam()
        assertNotNull(viewModel.uiState.value.teamNumberError)

        viewModel.onTeamNumberChange("-10")
        viewModel.onSaveTeam()
        assertNotNull(viewModel.uiState.value.teamNumberError)

        assertTrue(pitDao.getAll().first().isEmpty())
    }

    @Test
    fun testOnSaveTeam_validTeamNumberWithoutName_savesSuccessfully() = runTest {
        viewModel.onTeamNumberChange("254")
        viewModel.onTeamNameChange("")
        viewModel.onSaveTeam()

        val savedTeams = pitDao.getAll().first()
        assertEquals(1, savedTeams.size)
        assertEquals(254, savedTeams[0].teamNumber)
        assertEquals("", savedTeams[0].teamName)

        // Fields reset
        assertEquals("", viewModel.uiState.value.teamNumber)
        assertEquals("", viewModel.uiState.value.teamName)
    }

    @Test
    fun testOnSaveTeam_validTeamNumberWithName_savesSuccessfully() = runTest {
        viewModel.onTeamNumberChange("1678")
        viewModel.onTeamNameChange("Citrus Circuits")
        viewModel.onSaveTeam()

        val savedTeams = pitDao.getAll().first()
        assertEquals(1, savedTeams.size)
        assertEquals(1678, savedTeams[0].teamNumber)
        assertEquals("Citrus Circuits", savedTeams[0].teamName)
    }

    @Test
    fun testDeleteTeam_deletesTeamAndMatches() = runTest {
        viewModel.onTeamNumberChange("695")
        viewModel.onSaveTeam()

        val savedTeam = pitDao.getAll().first().first()
        viewModel.onRequestDeleteTeam(savedTeam)
        assertEquals(savedTeam, viewModel.uiState.value.teamToDelete)

        viewModel.onConfirmDeleteTeam()
        assertTrue(pitDao.getAll().first().isEmpty())
        assertNull(viewModel.uiState.value.teamToDelete)
    }
}
