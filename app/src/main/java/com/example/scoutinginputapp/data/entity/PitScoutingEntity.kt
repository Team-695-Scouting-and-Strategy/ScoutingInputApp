package com.example.scoutinginputapp.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

enum class DriveTrainOption(val value: Int, val displayName: String) {
    SWERVE(0, "Swerve"),
    TANK(1, "Tank"),
    OTHER(2, "Other"),
    NONE(3, "None");

    companion object {
        fun fromValue(value: Int): DriveTrainOption {
            return entries.firstOrNull { it.value == value } ?: OTHER
        }
    }
}

enum class ShooterOption(val value: Int, val displayName: String) {
    TURRET(0, "Turret"),
    FIXED(1, "Fixed"),
    OTHER(2, "Other"),
    NONE(3, "None");

    companion object {
        fun fromValue(value: Int): ShooterOption {
            return entries.firstOrNull { it.value == value } ?: OTHER
        }
    }
}

@Entity(tableName = "pit_scouting")
data class PitScoutingEntity(
    @PrimaryKey @ColumnInfo(name = "team_number") val teamNumber: Int,
    @ColumnInfo(name = "team_name") val teamName: String,
    @ColumnInfo(name = "can_climb") val canClimb: Boolean = false,
    @ColumnInfo(name = "robot_length") val robotLength: Float = 0f,
    @ColumnInfo(name = "robot_width") val robotWidth: Float = 0f,
    @ColumnInfo(name = "robot_height") val robotHeight: Float = 0f,
    @ColumnInfo(name = "drive_train") val driveTrain: Int = 0,
    @ColumnInfo(name = "shooter") val shooter: Int = 0,
    @ColumnInfo(name = "has_auto") val hasAuto: Boolean = false,
    @ColumnInfo(name = "score_while_moving") val scoreWhileMoving: Boolean = false,
    @ColumnInfo(name = "goes_over_bump") val goesOverBump: Boolean = false,
    @ColumnInfo(name = "goes_under_trench") val goesUnderTrench: Boolean = false,
    @ColumnInfo(name = "max_fuel") val maxFuel: Int = 0
)
