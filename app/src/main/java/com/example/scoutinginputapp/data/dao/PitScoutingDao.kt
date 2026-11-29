package com.example.scoutinginputapp.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PitScoutingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(team: PitScoutingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(teams: List<PitScoutingEntity>)

    @Update
    suspend fun update(team: PitScoutingEntity)

    @Query("SELECT * FROM pit_scouting")
    fun getAll(): Flow<List<PitScoutingEntity>>

    @Query("SELECT * FROM pit_scouting WHERE team_number = :teamNumber")
    fun getByTeamNumber(teamNumber: Int): Flow<PitScoutingEntity?>

    @Query("SELECT * FROM pit_scouting WHERE team_number = :teamNumber LIMIT 1")
    suspend fun getTeam(teamNumber: Int): PitScoutingEntity?

    @Query("DELETE FROM pit_scouting WHERE team_number = :teamNumber")
    suspend fun deleteByTeamNumber(teamNumber: Int)
}

