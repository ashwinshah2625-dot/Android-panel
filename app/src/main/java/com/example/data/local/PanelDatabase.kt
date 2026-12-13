package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.model.AimTrainingSession
import com.example.model.SensitivityProfile

@Database(
    entities = [SensitivityProfile::class, AimTrainingSession::class],
    version = 1,
    exportSchema = false
)
abstract class PanelDatabase : RoomDatabase() {
    abstract fun profileDao(): SensitivityProfileDao
    abstract fun aimTrainingDao(): AimTrainingDao

    companion object {
        @Volatile
        private var INSTANCE: PanelDatabase? = null

        fun getInstance(context: Context): PanelDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PanelDatabase::class.java,
                    "headshot_panel_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
