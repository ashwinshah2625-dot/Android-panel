package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.DeviceTelemetryProvider
import com.example.domain.SensitivityEngine
import com.example.model.AimTrainingSession
import com.example.model.CalculatorInput
import com.example.model.HudFingerMode
import com.example.model.PlayStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Headshot Panel`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Headshot Panel", appName)
    }

    @Test
    fun `sensitivity calculator clamps values within Free Fire MAX 0 to 200 scale`() {
        PlayStyle.entries.forEach { style ->
            val result = SensitivityEngine.calculateSensitivity(
                CalculatorInput(
                    deviceName = "Redmi Note 10",
                    ramGb = 6,
                    screenInches = 6.43f,
                    targetDpi = 560,
                    refreshRateHz = 60,
                    playStyle = style,
                    dragSpeedFactor = 1.15f
                )
            )
            assertTrue(result.general in 50..200)
            assertTrue(result.redDot in 50..200)
            assertTrue(result.scope2x in 50..200)
            assertTrue(result.scope4x in 50..200)
            assertTrue(result.sniperScope in 50..200)
            assertTrue(result.freeLook in 50..200)
            assertTrue(result.fireButtonSize in 36..65)
        }
    }

    @Test
    fun `backup export and import round-trip preserves profiles and sessions`() {
        val presets = SensitivityEngine.defaultRedmiNote10Presets()
        val hudJson = SensitivityEngine.serializeHudNodes(
            SensitivityEngine.getHudPreset(HudFingerMode.FOUR_FINGER)
        )
        val sessions = listOf(
            AimTrainingSession(
                drillType = "ONE_TAP",
                hits = 18,
                attempts = 20,
                headshots = 15,
                accuracyPercent = 90f,
                avgReactionMs = 240,
                bestReactionMs = 175,
                score = 2450
            )
        )

        val exported = SensitivityEngine.exportBackupJson(presets, sessions, hudJson)
        val imported = SensitivityEngine.importBackupJson(exported)

        assertTrue(imported.isSuccess)
        val backup = imported.getOrThrow()
        assertEquals(presets.size, backup.profiles.size)
        assertEquals(1, backup.sessions.size)
        assertEquals(presets.first().name, backup.profiles.first().name)
        assertEquals(8, SensitivityEngine.parseHudJson(backup.customHudJson).size)
    }

    @Test
    fun `device telemetry provider returns valid snapshot and recommendations`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val provider = DeviceTelemetryProvider(context)
        val snapshot = provider.captureSnapshot()
        val tips = provider.buildRecommendations(snapshot, targetRedmiNote10 = true)

        assertTrue(snapshot.totalRamMb >= 1024L)
        assertTrue(tips.size >= 5)
    }
}
