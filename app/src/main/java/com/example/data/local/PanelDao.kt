package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.model.AimTrainingSession
import com.example.model.SensitivityProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface SensitivityProfileDao {
    @Query("SELECT * FROM sensitivity_profiles ORDER BY isActive DESC, updatedAt DESC")
    fun observeAllProfiles(): Flow<List<SensitivityProfile>>

    @Query("SELECT * FROM sensitivity_profiles ORDER BY isActive DESC, updatedAt DESC")
    suspend fun getAllProfilesOnce(): List<SensitivityProfile>

    @Query("SELECT * FROM sensitivity_profiles WHERE isActive = 1 LIMIT 1")
    fun observeActiveProfile(): Flow<SensitivityProfile?>

    @Query("SELECT COUNT(*) FROM sensitivity_profiles")
    suspend fun countProfiles(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SensitivityProfile): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<SensitivityProfile>)

    @Update
    suspend fun updateProfile(profile: SensitivityProfile)

    @Query("UPDATE sensitivity_profiles SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE sensitivity_profiles SET isActive = 1, updatedAt = :timestamp WHERE id = :profileId")
    suspend fun markProfileActive(profileId: Long, timestamp: Long = System.currentTimeMillis())

    @Transaction
    suspend fun setActiveProfile(profileId: Long) {
        clearActiveFlags()
        markProfileActive(profileId)
    }

    @Query("DELETE FROM sensitivity_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: Long)

    @Query("DELETE FROM sensitivity_profiles")
    suspend fun deleteAllProfiles()
}

@Dao
interface AimTrainingDao {
    @Query("SELECT * FROM aim_training_sessions ORDER BY timestamp DESC LIMIT 50")
    fun observeRecentSessions(): Flow<List<AimTrainingSession>>

    @Query("SELECT * FROM aim_training_sessions ORDER BY timestamp DESC")
    suspend fun getAllSessionsOnce(): List<AimTrainingSession>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AimTrainingSession): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<AimTrainingSession>)

    @Query("DELETE FROM aim_training_sessions")
    suspend fun clearAllSessions()
}
