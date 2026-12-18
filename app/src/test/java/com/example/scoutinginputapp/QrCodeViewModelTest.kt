package com.example.scoutinginputapp

import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.data.repository.MatchScoutingRepository
import com.example.scoutinginputapp.data.repository.PitScoutingRepository
import com.example.scoutinginputapp.fake.FakeMatchScoutingDao
import com.example.scoutinginputapp.fake.FakePitScoutingDao
import com.example.scoutinginputapp.ui.qrcode.QrCodeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class QrCodeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var pitDao: FakePitScoutingDao
    private lateinit var matchDao: FakeMatchScoutingDao
    private lateinit var pitRepository: PitScoutingRepository
    private lateinit var matchRepository: MatchScoutingRepository
    private lateinit var viewModel: QrCodeViewModel

    private val sampleTeam1 = PitScoutingEntity(teamNumber = 254, teamName = "Cheesy Poofs")
    private val sampleTeam2 = PitScoutingEntity(teamNumber = 1678, teamName = "Citrus Circuits")
    private val match1 = MatchScoutingEntity(teamNumber = 254, matchNumber = 1)
    private val match2 = MatchScoutingEntity(teamNumber = 1678, matchNumber = 1)

    @Before
    fun setUp() {
        pitDao = FakePitScoutingDao()
        matchDao = FakeMatchScoutingDao()
        pitRepository = PitScoutingRepository(pitDao)
        matchRepository = MatchScoutingRepository(matchDao)
        viewModel = QrCodeViewModel(pitRepository, matchRepository)
    }

    @Test
    fun testInitialState() = runTest {
        assertNull(viewModel.uiState.value.selectedTeamForQrCode)
        assertEquals(0, viewModel.teams.first().size)
    }

    @Test
    fun testSelectTeamForQrCode_updatesStateAndMatches() = runTest {
        pitRepository.createInitialTeam(sampleTeam1.teamNumber, sampleTeam1.teamName)
        pitRepository.createInitialTeam(sampleTeam2.teamNumber, sampleTeam2.teamName)
        matchRepository.saveMatch(match1)
        matchRepository.saveMatch(match2)

        viewModel.onSelectTeamForQrCode(sampleTeam1)
        assertEquals(sampleTeam1, viewModel.uiState.value.selectedTeamForQrCode)

        val selectedMatches = viewModel.selectedTeamMatches.first()
        assertEquals(1, selectedMatches.size)
        assertEquals(254, selectedMatches[0].teamNumber)
    }

    @Test
    fun testDismissQrCodeDialog_clearsSelection() = runTest {
        viewModel.onSelectTeamForQrCode(sampleTeam1)
        assertEquals(sampleTeam1, viewModel.uiState.value.selectedTeamForQrCode)

        viewModel.onDismissQrCodeDialog()
        assertNull(viewModel.uiState.value.selectedTeamForQrCode)
    }
}
