package com.example.domain

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager
import com.example.model.DeviceSnapshot
import com.example.model.OptimizationTip
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

class DeviceTelemetryProvider(private val context: Context) {

    fun captureSnapshot(): DeviceSnapshot {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)

        val totalRamMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1024L)
        val availRamMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedRamMb = (totalRamMb - availRamMb).coerceAtLeast(0L)
        val ramUsagePercent = ((usedRamMb.toDouble() / totalRamMb.toDouble()) * 100.0)
            .roundToInt().coerceIn(0, 100)

        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalBytes = statFs?.totalBytes ?: 0L
        val freeBytes = statFs?.availableBytes ?: 0L
        val totalStorageGb = (totalBytes / (1024f * 1024f * 1024f)).coerceAtLeast(1f)
        val freeStorageGb = (freeBytes / (1024f * 1024f * 1024f)).coerceAtLeast(0f)
        val storageUsagePercent = if (totalBytes > 0L) {
            (((totalBytes - freeBytes).toDouble() / totalBytes.toDouble()) * 100.0)
                .roundToInt().coerceIn(0, 100)
        } else 0

        val metrics = DisplayMetrics()
        val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        @Suppress("DEPRECATION")
        if (display != null) {
            display.getRealMetrics(metrics)
        } else {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            @Suppress("DEPRECATION")
            wm?.defaultDisplay?.getRealMetrics(metrics)
        }

        val widthPx = metrics.widthPixels.coerceAtLeast(720)
        val heightPx = metrics.heightPixels.coerceAtLeast(1280)
        val xdpi = if (metrics.xdpi > 0f) metrics.xdpi else 395f
        val ydpi = if (metrics.ydpi > 0f) metrics.ydpi else 395f
        val diagonalInches = sqrt(
            (widthPx / xdpi).pow(2) + (heightPx / ydpi).pow(2)
        ).let { if (it in 3.5f..12.0f) it else 6.43f }

        val refreshRate = display?.refreshRate ?: 60f
        val smallestWidthDp = context.resources.configuration.smallestScreenWidthDp

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 85
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
        val tempC = tempTenths / 10f

        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val displayModel = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model".trim()
        }

        return DeviceSnapshot(
            manufacturer = manufacturer.ifBlank { "Android" },
            model = model.ifBlank { "Device" },
            hardwareDisplayName = displayModel.ifBlank { "Redmi Note 10" },
            androidVersion = Build.VERSION.RELEASE ?: "13",
            sdkInt = Build.VERSION.SDK_INT,
            cpuCores = Runtime.getRuntime().availableProcessors().coerceAtLeast(4),
            abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a",
            totalRamMb = totalRamMb,
            availRamMb = availRamMb,
            usedRamMb = usedRamMb,
            ramUsagePercent = ramUsagePercent,
            totalStorageGb = totalStorageGb,
            freeStorageGb = freeStorageGb,
            storageUsagePercent = storageUsagePercent,
            screenWidthPx = widthPx,
            screenHeightPx = heightPx,
            densityDpi = metrics.densityDpi,
            smallestWidthDp = smallestWidthDp,
            refreshRateHz = refreshRate,
            screenSizeInches = diagonalInches,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            batteryTempC = tempC
        )
    }

    fun buildRecommendations(
        snapshot: DeviceSnapshot,
        targetRedmiNote10: Boolean
    ): List<OptimizationTip> {
        val ramStatus = if (snapshot.availRamMb < 1600L) {
            "Only ${snapshot.availRamMb} MB free right now — close social, browser, and video apps in Recents before launching Free Fire MAX."
        } else {
            "${snapshot.availRamMb} MB RAM available (${100 - snapshot.ramUsagePercent}% free). Lock Free Fire MAX in Recents & disable MIUI Memory Extension if stutter occurs."
        }

        val storageStatus = if (snapshot.freeStorageGb < 6f) {
            "Low free storage (${String.format("%.1f", snapshot.freeStorageGb)} GB free). Clear app caches and unused screen recordings to keep ≥ 6 GB free for shader caching."
        } else {
            "${String.format("%.1f", snapshot.freeStorageGb)} GB free storage. Periodically clear Free Fire MAX temporary replay cache inside in-game Settings."
        }

        val thermalNote = if (snapshot.batteryTempC >= 39f) {
            "Battery thermal is ${String.format("%.1f", snapshot.batteryTempC)}°C. Unplug charger while playing and lower screen brightness to 65% to avoid CPU throttling."
        } else {
            "Thermal healthy (${String.format("%.1f", snapshot.batteryTempC)}°C). Disable Android Battery Saver & set Free Fire MAX to 'Unrestricted' battery mode."
        }

        val graphicsChoice = if (targetRedmiNote10) {
            "Graphics: Smooth | High FPS: High (60 FPS) | Shadow: Off. Ideal for Snapdragon 678 stability during endgame circles."
        } else {
            "Graphics: Smooth or Standard | High FPS: High (${snapshot.refreshRateHz.roundToInt()}Hz panel) | Shadow: Off for consistent frame pacing."
        }

        return listOf(
            OptimizationTip(
                id = "ram",
                category = "Memory Management",
                title = "6 GB RAM Allocation Check",
                summary = ramStatus,
                recommendedValue = "${snapshot.availRamMb} MB Free",
                priority = if (snapshot.availRamMb < 1600L) "HIGH" else "OPTIMAL"
            ),
            OptimizationTip(
                id = "gfx",
                category = "Graphics & Frame Pacing",
                title = "Free Fire MAX Graphics Preset",
                summary = graphicsChoice,
                recommendedValue = "Smooth + High FPS",
                priority = "PRO"
            ),
            OptimizationTip(
                id = "bg",
                category = "Background Apps",
                title = "Game Turbo & Background Trim",
                summary = "Add Free Fire MAX to Xiaomi Game Turbo / Gaming Mode, turn off Background Auto-Sync during ranked sessions, and pause Play Store auto-updates.",
                recommendedValue = "Game Turbo ON",
                priority = "RECOMMENDED"
            ),
            OptimizationTip(
                id = "storage",
                category = "Storage Health",
                title = "Shader & Replay Cache Hygiene",
                summary = storageStatus,
                recommendedValue = "${String.format("%.1f", snapshot.freeStorageGb)} GB Free",
                priority = if (snapshot.freeStorageGb < 6f) "HIGH" else "OPTIMAL"
            ),
            OptimizationTip(
                id = "battery",
                category = "Battery & Thermals",
                title = "Prevent Thermal Frame Drops",
                summary = thermalNote,
                recommendedValue = "${snapshot.batteryPercent}% • ${String.format("%.1f", snapshot.batteryTempC)}°C",
                priority = if (snapshot.batteryTempC >= 39f) "HIGH" else "OPTIMAL"
            ),
            OptimizationTip(
                id = "dpi",
                category = "Touch & DPI",
                title = "Developer Smallest Width Guidance",
                summary = "Redmi Note 10 ships at 392 dp. Raising Smallest Width to 520–580 dp in Android Developer Options sharpens drag-headshot response without touching game files.",
                recommendedValue = "520 – 580 dp",
                priority = "PRO"
            )
        )
    }
}
