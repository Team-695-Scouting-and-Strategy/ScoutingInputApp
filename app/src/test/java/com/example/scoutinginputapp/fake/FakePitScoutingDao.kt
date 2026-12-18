package com.example.scoutinginputapp.fake

import com.example.scoutinginputapp.data.dao.PitScoutingDao
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakePitScoutingDao : PitScoutingDao {
    private val teamsFlow = MutableStateFlow<Map<Int, PitScoutingEntity>>(emptyMap())

    override suspend fun insert(team: PitScoutingEntity) {
        teamsFlow.value = teamsFlow.value + (team.teamNumber to team)
    }

    override suspend fun insertAll(teams: List<PitScoutingEntity>) {
        teamsFlow.value = teamsFlow.value + teams.associateBy { it.teamNumber }
    }

    override suspend fun update(team: PitScoutingEntity) {
        teamsFlow.value = teamsFlow.value + (team.teamNumber to team)
    }

    override suspend fun updateAll(teams: List<PitScoutingEntity>) {
        teamsFlow.value = teamsFlow.value + teams.associateBy { it.teamNumber }
    }

    override fun getAll(): Flow<List<PitScoutingEntity>> {
        return teamsFlow.map { it.values.toList().sortedBy { team -> team.teamNumber } }
    }

    override fun getByTeamNumber(teamNumber: Int): Flow<PitScoutingEntity?> {
        return teamsFlow.map { it[teamNumber] }
    }

    override suspend fun getTeam(teamNumber: Int): PitScoutingEntity? {
        return teamsFlow.value[teamNumber]
    }

    override suspend fun deleteByTeamNumber(teamNumber: Int) {
        teamsFlow.value = teamsFlow.value - teamNumber
    }
}
