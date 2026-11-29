package com.example.scoutinginputapp.fake

import com.example.scoutinginputapp.data.dao.MatchScoutingDao
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeMatchScoutingDao : MatchScoutingDao {
    private val matchesFlow = MutableStateFlow<List<MatchScoutingEntity>>(emptyList())

    private fun key(m: MatchScoutingEntity) = "${m.teamNumber}_${m.matchNumber}"

    override suspend fun insert(match: MatchScoutingEntity) {
        val current = matchesFlow.value.filterNot { key(it) == key(match) }
        matchesFlow.value = current + match
    }

    override suspend fun insertAll(matches: List<MatchScoutingEntity>) {
        val keysToInsert = matches.map { key(it) }.toSet()
        val current = matchesFlow.value.filterNot { key(it) in keysToInsert }
        matchesFlow.value = current + matches
    }

    override suspend fun update(match: MatchScoutingEntity) {
        insert(match)
    }

    override fun getAll(): Flow<List<MatchScoutingEntity>> {
        return matchesFlow
    }

    override fun getByTeamAndMatch(teamNumber: Int, matchNumber: Int): Flow<MatchScoutingEntity?> {
        return matchesFlow.map { list ->
            list.find { it.teamNumber == teamNumber && it.matchNumber == matchNumber }
        }
    }

    override fun getMatchesForTeam(teamNumber: Int): Flow<List<MatchScoutingEntity>> {
        return matchesFlow.map { list ->
            list.filter { it.teamNumber == teamNumber }
        }
    }

    override suspend fun deleteMatchesForTeam(teamNumber: Int) {
        matchesFlow.value = matchesFlow.value.filterNot { it.teamNumber == teamNumber }
    }

    override suspend fun deleteMatch(teamNumber: Int, matchNumber: Int) {
        matchesFlow.value = matchesFlow.value.filterNot {
            it.teamNumber == teamNumber && it.matchNumber == matchNumber
        }
    }
}
