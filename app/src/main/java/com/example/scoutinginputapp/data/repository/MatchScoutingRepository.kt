package com.example.scoutinginputapp.data.repository

import com.example.scoutinginputapp.data.dao.MatchScoutingDao
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import kotlinx.coroutines.flow.Flow

class MatchScoutingRepository(
    private val matchScoutingDao: MatchScoutingDao,
) {
    val allEntries: Flow<List<MatchScoutingEntity>> = matchScoutingDao.getAll()

    fun getMatch(teamNumber: Int, matchNumber: Int): Flow<MatchScoutingEntity?> {
        return matchScoutingDao.getByTeamAndMatch(teamNumber, matchNumber)
    }

    fun getMatchesForTeam(teamNumber: Int): Flow<List<MatchScoutingEntity>> {
        return matchScoutingDao.getMatchesForTeam(teamNumber)
    }

    suspend fun saveMatch(match: MatchScoutingEntity) {
        matchScoutingDao.insert(match)
    }

    /**
     * Creates and saves an initial match scouting record initialized with default values.
     */
    suspend fun createInitialMatch(teamNumber: Int, matchNumber: Int): MatchScoutingEntity {
        val initialMatch = MatchScoutingEntity(
            teamNumber = teamNumber,
            matchNumber = matchNumber,
        )
        matchScoutingDao.insert(initialMatch)
        return initialMatch
    }

    suspend fun updateMatch(match: MatchScoutingEntity) {
        matchScoutingDao.update(match)
    }

    suspend fun saveMatches(matches: List<MatchScoutingEntity>) {
        matchScoutingDao.insertAll(matches)
    }

    suspend fun deleteMatchesForTeam(teamNumber: Int) {
        matchScoutingDao.deleteMatchesForTeam(teamNumber)
    }

    suspend fun deleteMatch(teamNumber: Int, matchNumber: Int) {
        matchScoutingDao.deleteMatch(teamNumber, matchNumber)
    }
}

