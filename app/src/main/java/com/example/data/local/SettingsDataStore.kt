package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettingsState
import com.example.model.PlayStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.panelDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "headshot_panel_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val AUTO_DETECT_DEVICE = booleanPreferencesKey("auto_detect_device")
        val TARGET_DEVICE_PROFILE = stringPreferencesKey("target_device_profile")
        val CUSTOM_SCREEN_INCHES = floatPreferencesKey("custom_screen_inches")
        val PREFERRED_REFRESH_RATE = intPreferencesKey("preferred_refresh_rate")
        val PREFERRED_PLAY_STYLE = stringPreferencesKey("preferred_play_style")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SHOW_ANIMATED_SPLASH = booleanPreferencesKey("show_animated_splash")
        val GRAPHICS_PRESET = stringPreferencesKey("graphics_preset")
        val CUSTOM_HUD_JSON = stringPreferencesKey("custom_hud_json")
    }

    val settingsFlow: Flow<AppSettingsState> = context.panelDataStore.data.map { prefs ->
        val playStyleName = prefs[Keys.PREFERRED_PLAY_STYLE] ?: PlayStyle.ONE_TAP.name
        val parsedStyle = runCatching { PlayStyle.valueOf(playStyleName) }
            .getOrDefault(PlayStyle.ONE_TAP)

        AppSettingsState(
            autoDetectDevice = prefs[Keys.AUTO_DETECT_DEVICE] ?: true,
            targetDeviceProfile = prefs[Keys.TARGET_DEVICE_PROFILE] ?: "Redmi Note 10 (6 GB)",
            customScreenInches = prefs[Keys.CUSTOM_SCREEN_INCHES] ?: 6.43f,
            preferredRefreshRate = prefs[Keys.PREFERRED_REFRESH_RATE] ?: 60,
            preferredPlayStyle = parsedStyle,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            showAnimatedSplash = prefs[Keys.SHOW_ANIMATED_SPLASH] ?: true,
            graphicsPreset = prefs[Keys.GRAPHICS_PRESET] ?: "Smooth + High FPS",
            customHudJson = prefs[Keys.CUSTOM_HUD_JSON] ?: ""
        )
    }

    suspend fun updateSettings(transform: (AppSettingsState) -> AppSettingsState) {
        context.panelDataStore.edit { prefs ->
            val currentStyle = runCatching {
                PlayStyle.valueOf(prefs[Keys.PREFERRED_PLAY_STYLE] ?: PlayStyle.ONE_TAP.name)
            }.getOrDefault(PlayStyle.ONE_TAP)

            val current = AppSettingsState(
                autoDetectDevice = prefs[Keys.AUTO_DETECT_DEVICE] ?: true,
                targetDeviceProfile = prefs[Keys.TARGET_DEVICE_PROFILE] ?: "Redmi Note 10 (6 GB)",
                customScreenInches = prefs[Keys.CUSTOM_SCREEN_INCHES] ?: 6.43f,
                preferredRefreshRate = prefs[Keys.PREFERRED_REFRESH_RATE] ?: 60,
                preferredPlayStyle = currentStyle,
                hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
                showAnimatedSplash = prefs[Keys.SHOW_ANIMATED_SPLASH] ?: true,
                graphicsPreset = prefs[Keys.GRAPHICS_PRESET] ?: "Smooth + High FPS",
                customHudJson = prefs[Keys.CUSTOM_HUD_JSON] ?: ""
            )

            val updated = transform(current)
            prefs[Keys.AUTO_DETECT_DEVICE] = updated.autoDetectDevice
            prefs[Keys.TARGET_DEVICE_PROFILE] = updated.targetDeviceProfile
            prefs[Keys.CUSTOM_SCREEN_INCHES] = updated.customScreenInches
            prefs[Keys.PREFERRED_REFRESH_RATE] = updated.preferredRefreshRate
            prefs[Keys.PREFERRED_PLAY_STYLE] = updated.preferredPlayStyle.name
            prefs[Keys.HAPTIC_FEEDBACK] = updated.hapticFeedback
            prefs[Keys.SHOW_ANIMATED_SPLASH] = updated.showAnimatedSplash
            prefs[Keys.GRAPHICS_PRESET] = updated.graphicsPreset
            prefs[Keys.CUSTOM_HUD_JSON] = updated.customHudJson
        }
    }
}
