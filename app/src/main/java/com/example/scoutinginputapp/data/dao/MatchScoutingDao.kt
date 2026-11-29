package com.example.scoutinginputapp.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchScoutingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(match: MatchScoutingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(matches: List<MatchScoutingEntity>)

    @Update
    suspend fun update(match: MatchScoutingEntity)

    @Query("SELECT * FROM match_scouting")
    fun getAll(): Flow<List<MatchScoutingEntity>>

    @Query("SELECT * FROM match_scouting WHERE team_number = :teamNumber AND match_number = :matchNumber")
    fun getByTeamAndMatch(teamNumber: Int, matchNumber: Int): Flow<MatchScoutingEntity?>

    @Query("SELECT * FROM match_scouting WHERE team_number = :teamNumber")
    fun getMatchesForTeam(teamNumber: Int): Flow<List<MatchScoutingEntity>>

    @Query("DELETE FROM match_scouting WHERE team_number = :teamNumber")
    suspend fun deleteMatchesForTeam(teamNumber: Int)

    @Query("DELETE FROM match_scouting WHERE team_number = :teamNumber AND match_number = :matchNumber")
    suspend fun deleteMatch(teamNumber: Int, matchNumber: Int)
}

