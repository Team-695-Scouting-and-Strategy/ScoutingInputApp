package com.example.scoutinginputapp.data.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.scoutinginputapp.data.dao.MatchScoutingDao
import com.example.scoutinginputapp.data.dao.PitScoutingDao
import com.example.scoutinginputapp.data.entity.MatchScoutingEntity
import com.example.scoutinginputapp.data.entity.PitScoutingEntity

@Database(
    entities = [
        PitScoutingEntity::class,
        MatchScoutingEntity::class
    ],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun pitScoutingDao(): PitScoutingDao
    abstract fun matchScoutingDao(): MatchScoutingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder<AppDatabase>(
                    context = context.applicationContext,
                    name = "app_database.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
