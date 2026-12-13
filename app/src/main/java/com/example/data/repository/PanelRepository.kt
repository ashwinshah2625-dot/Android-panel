package com.example.data.repository

import android.content.Context
import com.example.data.local.PanelDatabase
import com.example.data.local.SettingsDataStore
import com.example.domain.DeviceTelemetryProvider
import com.example.domain.SensitivityEngine
import com.example.model.AimTrainingSession
import com.example.model.AppSettingsState
import com.example.model.DeviceSnapshot
import com.example.model.SensitivityProfile
import kotlinx.coroutines.flow.Flow

class PanelRepository(context: Context) {

    private val database = PanelDatabase.getInstance(context)
    private val profileDao = database.profileDao()
    private val aimDao = database.aimTrainingDao()
    private val settingsStore = SettingsDataStore(context)
    private val telemetryProvider = DeviceTelemetryProvider(context)

    val profilesFlow: Flow<List<SensitivityProfile>> = profileDao.observeAllProfiles()
    val activeProfileFlow: Flow<SensitivityProfile?> = profileDao.observeActiveProfile()
    val aimSessionsFlow: Flow<List<AimTrainingSession>> = aimDao.observeRecentSessions()
    val settingsFlow: Flow<AppSettingsState> = settingsStore.settingsFlow

    suspend fun ensureInitialSeed() {
        if (profileDao.countProfiles() == 0) {
            profileDao.insertProfiles(SensitivityEngine.defaultRedmiNote10Presets())
        }
    }

    suspend fun saveProfile(profile: SensitivityProfile, activate: Boolean = false): Long {
        val withTimestamp = profile.copy(updatedAt = System.currentTimeMillis())
        val insertedId = profileDao.insertProfile(withTimestamp)
        val effectiveId = if (profile.id > 0L) profile.id else insertedId
        if (activate) {
            profileDao.setActiveProfile(effectiveId)
        }
        return effectiveId
    }

    suspend fun activateProfile(profileId: Long) {
        profileDao.setActiveProfile(profileId)
    }

    suspend fun deleteProfile(profileId: Long) {
        profileDao.deleteProfileById(profileId)
        val remaining = profileDao.getAllProfilesOnce()
        if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            profileDao.setActiveProfile(remaining.first().id)
        } else if (remaining.isEmpty()) {
            profileDao.insertProfiles(SensitivityEngine.defaultRedmiNote10Presets())
        }
    }

    suspend fun resetToFactoryPresets() {
        profileDao.deleteAllProfiles()
        profileDao.insertProfiles(SensitivityEngine.defaultRedmiNote10Presets())
        settingsStore.updateSettings {
            it.copy(customHudJson = "")
        }
    }

    suspend fun saveAimSession(session: AimTrainingSession) {
        aimDao.insertSession(session)
    }

    suspend fun clearAimHistory() {
        aimDao.clearAllSessions()
    }

    suspend fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        settingsStore.updateSettings(transform)
    }

    fun captureDeviceSnapshot(): DeviceSnapshot = telemetryProvider.captureSnapshot()

    suspend fun exportBackupJson(customHudJson: String): String {
        val profiles = profileDao.getAllProfilesOnce()
        val sessions = aimDao.getAllSessionsOnce()
        return SensitivityEngine.exportBackupJson(profiles, sessions, customHudJson)
    }

    suspend fun importBackupJson(rawJson: String, replaceExisting: Boolean): Result<Int> {
        val parsed = SensitivityEngine.importBackupJson(rawJson)
        return parsed.map { backup ->
            if (replaceExisting) {
                profileDao.deleteAllProfiles()
            }
            profileDao.insertProfiles(backup.profiles)
            if (backup.sessions.isNotEmpty()) {
                aimDao.insertSessions(backup.sessions)
            }
            if (backup.customHudJson.isNotBlank()) {
                settingsStore.updateSettings { it.copy(customHudJson = backup.customHudJson) }
            }
            val all = profileDao.getAllProfilesOnce()
            if (all.isNotEmpty() && all.none { it.isActive }) {
                profileDao.setActiveProfile(all.first().id)
            }
            backup.profiles.size
        }
    }
}
