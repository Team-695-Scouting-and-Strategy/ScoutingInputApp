package com.example.scoutinginputapp.util

import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import java.math.BigInteger
import kotlin.math.abs

object ScoutingBinaryEncoder {

    /**
     * Converts a 32-bit Float into a 16-bit IEEE 754 half-precision float bit pattern,
     * using round-to-nearest, ties to even (matching Python's struct.pack(">e", value)).
     */
    fun floatToHalf(value: Float): Int {
        val fbits = java.lang.Float.floatToIntBits(value)
        val sign = (fbits ushr 16) and 0x8000
        val valInt = fbits and 0x7FFFFFFF

        if (java.lang.Float.isNaN(value)) {
            return sign or 0x7E00
        }
        if (valInt >= 0x477FF000) { // Rounds to infinity (>= 65520)
            return sign or 0x7C00
        }
        if (valInt < 0x38800000) { // Subnormal or underflow (< 2^-14)
            if (valInt < 0x33000000) return sign // Underflow to zero (< 2^-25)
            val mantissaBits = (valInt and 0x7FFFFF) or 0x800000
            val shift = 126 - (valInt ushr 23)
            val lsb = 1 shl shift
            val half = lsb ushr 1
            val result = (mantissaBits + half - (if ((mantissaBits and lsb) == 0) 1 else 0)) ushr shift
            return sign or result
        }

        // Round to nearest, ties to even
        val roundedBits = valInt + 0x00000FFF + ((valInt ushr 13) and 1)
        val exp = ((roundedBits ushr 23) and 0xFF) - 112
        val mantissa = (roundedBits ushr 13) and 0x3FF
        return sign or (exp shl 10) or mantissa
    }

    private fun bigIntegerToFixedBytes(bigInt: BigInteger, targetLength: Int): ByteArray {
        val rawBytes = bigInt.toByteArray()
        val result = ByteArray(targetLength)
        if (rawBytes.size == targetLength) {
            return rawBytes
        } else if (rawBytes.size > targetLength) {
            System.arraycopy(rawBytes, rawBytes.size - targetLength, result, 0, targetLength)
        } else {
            System.arraycopy(rawBytes, 0, result, targetLength - rawBytes.size, rawBytes.size)
        }
        return result
    }

    fun encodeData(
        pit: PitScoutingEntity,
        matches: List<MatchScoutingEntity>
    ): ByteArray {
        require(matches.size <= 255) { "Match count (${matches.size}) exceeds maximum of 255" }

        var payload = BigInteger.ZERO
        var totalBits = 0

        fun appendBits(value: Long, numBits: Int) {
            val maxVal = (1L shl numBits) - 1L
            require(value in 0L..maxVal) { "Value $value doesn't fit in $numBits bits (0..$maxVal)" }
            totalBits += numBits
            payload = payload.shiftLeft(numBits).or(BigInteger.valueOf(value))
        }

        fun appendFloat(value: Float, fieldName: String) {
            require(value.isFinite() && abs(value) < 65520f) {
                "$fieldName=$value exceeds 16-bit half float range (must be < 65520)"
            }
            appendBits(floatToHalf(value).toLong(), 16)
        }

        // Pit Scouting Schema (12 fields, 80 bits total)
        // ("team_number", "uint", 15)
        appendBits(pit.teamNumber.toLong(), 15)
        // ("can_climb", "bool", 1)
        appendBits(if (pit.canClimb) 1L else 0L, 1)
        // ("drive_train", "uint", 2)
        appendBits(pit.driveTrain.toLong(), 2)
        // ("shooter", "uint", 2)
        appendBits(pit.shooter.toLong(), 2)
        // ("has_auto", "bool", 1)
        appendBits(if (pit.hasAuto) 1L else 0L, 1)
        // ("score_while_moving", "bool", 1)
        appendBits(if (pit.scoreWhileMoving) 1L else 0L, 1)
        // ("navigates_bump", "bool", 1)
        appendBits(if (pit.goesOverBump) 1L else 0L, 1)
        // ("navigates_trench", "bool", 1)
        appendBits(if (pit.goesUnderTrench) 1L else 0L, 1)
        // ("max_fuel_capacity", "uint", 8)
        appendBits(pit.maxFuel.toLong(), 8)
        // ("robot_width", "float", 16)
        appendFloat(pit.robotWidth, "robot_width")
        // ("robot_length", "float", 16)
        appendFloat(pit.robotLength, "robot_length")
        // ("robot_height", "float", 16)
        appendFloat(pit.robotHeight, "robot_height")

        // Match Scouting Schema (10 fields, 31 bits per match)
        for (match in matches) {
            // ("match_number", "uint", 8)
            appendBits(match.matchNumber.toLong(), 8)
            // ("alliance_color", "uint", 1) (red=0, blue=1)
            appendBits(match.allianceColor.toLong(), 1)
            // ("auton_fuel_scored", "uint", 7)
            appendBits(match.autonFuelScored.toLong(), 7)
            // ("teleop_fuel_scored", "uint", 9)
            appendBits(match.teleopFuelScored.toLong(), 9)
            // ("no_show", "bool", 1)
            appendBits(if (match.noShow) 1L else 0L, 1)
            // ("robot_disabled", "bool", 1)
            appendBits(if (match.robotDisabled) 1L else 0L, 1)
            // ("beached", "bool", 1)
            appendBits(if (match.beached) 1L else 0L, 1)
            // ("stuck_on_bump", "bool", 1)
            appendBits(if (match.stuckOnBump) 1L else 0L, 1)
            // ("other_problem", "bool", 1)
            appendBits(if (match.otherProblem) 1L else 0L, 1)
            // ("climbed", "bool", 1)
            appendBits(if (match.climbed) 1L else 0L, 1)
        }

        val totalBytes = (totalBits + 7) / 8
        val bitsRemaining = (8 * totalBytes) - totalBits
        payload = payload.shiftLeft(bitsRemaining)

        val numMatches = matches.size
        payload = payload.shiftLeft(8).or(BigInteger.valueOf(numMatches.toLong()))

        return bigIntegerToFixedBytes(payload, totalBytes + 1)
    }
}
