package com.example.scoutinginputapp.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey

enum class AllianceColorOption(val value: Int, val displayName: String) {
    RED(0, "Red"),
    BLUE(1, "Blue");

    companion object {
        fun fromValue(value: Int): AllianceColorOption = entries.firstOrNull { it.value == value } ?: RED
    }
}

@Entity(
    tableName = "match_scouting",
    primaryKeys = ["team_number", "match_number"],
    foreignKeys = [
        ForeignKey(
            entity = PitScoutingEntity::class,
            parentColumns = ["team_number"],
            childColumns = ["team_number"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MatchScoutingEntity(
    @ColumnInfo(name = "team_number") val teamNumber: Int,
    @ColumnInfo(name = "match_number") val matchNumber: Int,
    @ColumnInfo(name = "alliance_color", defaultValue = "0") val allianceColor: Int = 0,
    @ColumnInfo(name = "auton_fuel_scored") val autonFuelScored: Int = 0,
    @ColumnInfo(name = "teleop_fuel_scored") val teleopFuelScored: Int = 0,
    @ColumnInfo(name = "climbed") val climbed: Boolean = false,
    @ColumnInfo(name = "no_show") val noShow: Boolean = false,
    @ColumnInfo(name = "robot_disabled") val robotDisabled: Boolean = false,
    @ColumnInfo(name = "beached") val beached: Boolean = false,
    @ColumnInfo(name = "stuck_on_bump") val stuckOnBump: Boolean = false,
    @ColumnInfo(name = "other_problem") val otherProblem: Boolean = false,
)
