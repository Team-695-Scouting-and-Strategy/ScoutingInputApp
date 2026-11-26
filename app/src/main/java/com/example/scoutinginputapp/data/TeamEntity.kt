package com.example.scoutinginputapp.data

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class TeamEntity(
    @PrimaryKey val uid: Int,
    @ColumnInfo(name = "team_number") val teamNumber: Int,
    @ColumnInfo(name = "team_name") val teamName: String
)
