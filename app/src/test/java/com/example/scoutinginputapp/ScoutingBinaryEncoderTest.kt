package com.example.scoutinginputapp

import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity
import com.example.scoutinginputapp.util.ScoutingBinaryEncoder
import org.junit.Assert.assertEquals
import org.junit.Test

class ScoutingBinaryEncoderTest {

    private val samplePit = PitScoutingEntity(
        teamNumber = 695,
        teamName = "Test Team",
        canClimb = false,
        driveTrain = 0,
        shooter = 1,
        hasAuto = true,
        scoreWhileMoving = true,
        goesOverBump = true,
        goesUnderTrench = false,
        maxFuel = 50,
        robotWidth = 10.5f,
        robotLength = 33.25f,
        robotHeight = 11.5f
    )

    private val sampleMatches = listOf(
        MatchScoutingEntity(teamNumber = 695, matchNumber = 1, allianceColor = 0, autonFuelScored = 5, teleopFuelScored = 18, noShow = false, robotDisabled = false, beached = false, stuckOnBump = false, otherProblem = false, climbed = true),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 5, allianceColor = 1, autonFuelScored = 0, teleopFuelScored = 7, noShow = false, robotDisabled = true, beached = false, stuckOnBump = true, otherProblem = false, climbed = true),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 13, allianceColor = 0, autonFuelScored = 0, teleopFuelScored = 0, noShow = true, robotDisabled = false, beached = false, stuckOnBump = false, otherProblem = false, climbed = false),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 25, allianceColor = 0, autonFuelScored = 3, teleopFuelScored = 12, noShow = false, robotDisabled = false, beached = false, stuckOnBump = false, otherProblem = false, climbed = true),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 34, allianceColor = 1, autonFuelScored = 8, teleopFuelScored = 24, noShow = false, robotDisabled = false, beached = true, stuckOnBump = false, otherProblem = false, climbed = false),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 55, allianceColor = 1, autonFuelScored = 1, teleopFuelScored = 4, noShow = false, robotDisabled = false, beached = false, stuckOnBump = true, otherProblem = true, climbed = false),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 64, allianceColor = 0, autonFuelScored = 6, teleopFuelScored = 31, noShow = false, robotDisabled = false, beached = false, stuckOnBump = false, otherProblem = false, climbed = false),
        MatchScoutingEntity(teamNumber = 695, matchNumber = 70, allianceColor = 1, autonFuelScored = 0, teleopFuelScored = 2, noShow = false, robotDisabled = true, beached = true, stuckOnBump = false, otherProblem = false, climbed = true)
    )

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    @Test
    fun testEncodingWithZeroMatches() {
        val encoded = ScoutingBinaryEncoder.encodeData(samplePit, emptyList())
        assertEquals(11, encoded.size)
        assertEquals("056e1e324940502849c000", encoded.toHex())
    }

    @Test
    fun testEncodingWithOneMatchPadding() {
        val encoded = ScoutingBinaryEncoder.encodeData(samplePit, sampleMatches.take(1))
        assertEquals(15, encoded.size)
        assertEquals("056e1e324940502849c00105090201", encoded.toHex())
    }

    @Test
    fun testEncodingWithThreeMatchesPadding() {
        val encoded = ScoutingBinaryEncoder.encodeData(samplePit, sampleMatches.take(3))
        assertEquals(23, encoded.size)
        assertEquals("056e1e324940502849c0010509020b0007543400010003", encoded.toHex())
    }

    @Test
    fun testEncodingWithEightMatches() {
        val encoded = ScoutingBinaryEncoder.encodeData(samplePit, sampleMatches)
        assertEquals(42, encoded.size)
        assertEquals("056e1e324940502849c0010509020b00075434000100c81830122880c106f02041900183e02340009908", encoded.toHex())
    }

    @Test
    fun testFloatToHalfRoundToNearestAndSubnormals() {
        assertEquals(0x491a, ScoutingBinaryEncoder.floatToHalf(10.2f))
        assertEquals(0x4940, ScoutingBinaryEncoder.floatToHalf(10.5f))
        assertEquals(0x49c0, ScoutingBinaryEncoder.floatToHalf(11.5f))
        assertEquals(0x5028, ScoutingBinaryEncoder.floatToHalf(33.25f))
        assertEquals(0xc540, ScoutingBinaryEncoder.floatToHalf(-5.25f))
        assertEquals(0x7bff, ScoutingBinaryEncoder.floatToHalf(65504.0f))
        assertEquals(0x7bff, ScoutingBinaryEncoder.floatToHalf(65510.0f)) // Rounds to 65504
        // 2^-15 = 0.000030517578125 -> Subnormal float16 0x0200
        assertEquals(0x0200, ScoutingBinaryEncoder.floatToHalf(0.000030517578125f))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testTeamNumberOverflowThrowsException() {
        val invalidPit = samplePit.copy(teamNumber = 40000) // Exceeds 15 bits (max 32767)
        ScoutingBinaryEncoder.encodeData(invalidPit, emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun testDriveTrainOverflowThrowsException() {
        val invalidPit = samplePit.copy(driveTrain = 5) // Exceeds 2 bits (max 3)
        ScoutingBinaryEncoder.encodeData(invalidPit, emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun testAllianceColorOverflowThrowsException() {
        val invalidMatch = sampleMatches.first().copy(allianceColor = 2)
        ScoutingBinaryEncoder.encodeData(samplePit, listOf(invalidMatch))
    }

    @Test(expected = IllegalArgumentException::class)
    fun testFloatOverflowThrowsException() {
        val invalidPit = samplePit.copy(robotWidth = 65520f) // Exceeds < 65520
        ScoutingBinaryEncoder.encodeData(invalidPit, emptyList())
    }

    @Test(expected = IllegalArgumentException::class)
    fun testMatchCountOverflowThrowsException() {
        val matches256 = List(256) { idx ->
            MatchScoutingEntity(teamNumber = 695, matchNumber = idx + 1)
        }
        ScoutingBinaryEncoder.encodeData(samplePit, matches256)
    }
}
