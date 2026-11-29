package com.example.scoutinginputapp

import com.example.scoutinginputapp.data.entity.DriveTrainOption
import com.example.scoutinginputapp.data.entity.ShooterOption
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityOptionsTest {

    @Test
    fun testDriveTrainOptionMapping() {
        assertEquals(DriveTrainOption.SWERVE, DriveTrainOption.fromValue(0))
        assertEquals(DriveTrainOption.TANK, DriveTrainOption.fromValue(1))
        assertEquals(DriveTrainOption.OTHER, DriveTrainOption.fromValue(2))
        assertEquals(DriveTrainOption.NONE, DriveTrainOption.fromValue(3))
        // Fallback for unknown values
        assertEquals(DriveTrainOption.OTHER, DriveTrainOption.fromValue(99))
        assertEquals(DriveTrainOption.OTHER, DriveTrainOption.fromValue(-1))
    }

    @Test
    fun testShooterOptionMapping() {
        assertEquals(ShooterOption.TURRET, ShooterOption.fromValue(0))
        assertEquals(ShooterOption.FIXED, ShooterOption.fromValue(1))
        assertEquals(ShooterOption.OTHER, ShooterOption.fromValue(2))
        assertEquals(ShooterOption.NONE, ShooterOption.fromValue(3))
        // Fallback for unknown values
        assertEquals(ShooterOption.OTHER, ShooterOption.fromValue(4))
        assertEquals(ShooterOption.OTHER, ShooterOption.fromValue(-5))
    }
}
