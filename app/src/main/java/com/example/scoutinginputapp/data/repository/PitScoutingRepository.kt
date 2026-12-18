package com.example.scoutinginputapp.data.repository

import com.example.scoutinginputapp.data.dao.PitScoutingDao
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import kotlinx.coroutines.flow.Flow

class PitScoutingRepository(
    private val pitScoutingDao: PitScoutingDao,
) {
    val allEntries: Flow<List<PitScoutingEntity>> = pitScoutingDao.getAll()

    fun getPitScoutingByTeamNumber(teamNumber: Int): Flow<PitScoutingEntity?> {
        return pitScoutingDao.getByTeamNumber(teamNumber)
    }

    suspend fun getTeam(teamNumber: Int): PitScoutingEntity? {
        return pitScoutingDao.getTeam(teamNumber)
    }

    /**
     * Creates and saves a new team pit scouting record initialized with default scouting values.
     */
    suspend fun createInitialTeam(teamNumber: Int, teamName: String): PitScoutingEntity {
        val initialTeam = PitScoutingEntity(
            teamNumber = teamNumber,
            teamName = teamName,
        )
        pitScoutingDao.insert(initialTeam)
        return initialTeam
    }

    suspend fun updateTeam(team: PitScoutingEntity) {
        pitScoutingDao.update(team)
    }

    suspend fun saveTeams(teams: List<PitScoutingEntity>) {
        pitScoutingDao.insertAll(teams)
    }

    suspend fun updateTeams(teams: List<PitScoutingEntity>) {
        pitScoutingDao.updateAll(teams)
    }

    suspend fun deleteTeam(teamNumber: Int) {
        pitScoutingDao.deleteByTeamNumber(teamNumber)
    }
}

