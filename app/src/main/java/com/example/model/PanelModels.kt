package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PlayStyle(
    val displayName: String,
    val subtitle: String,
    val fireSizeHint: String
) {
    ONE_TAP(
        displayName = "One-Tap Headshot",
        subtitle = "Crisp flicks for Desert Eagle, M1887 & Woodpecker",
        fireSizeHint = "42% – 48%"
    ),
    DRAG_HEADSHOT(
        displayName = "Drag Headshot",
        subtitle = "Smooth upward J-drag & C-drag for SMG & AR sprays",
        fireSizeHint = "48% – 56%"
    ),
    HYBRID_RUSHER(
        displayName = "Hybrid Rusher",
        subtitle = "Balanced close-range 360° mobility + mid-range locks",
        fireSizeHint = "45% – 52%"
    ),
    SNIPER_PRECISION(
        displayName = "Sniper Precision",
        subtitle = "Steady AWM/M82B quick-scope & micro-tracking",
        fireSizeHint = "50% – 58%"
    )
}

enum class HudFingerMode(
    val displayName: String,
    val badge: String,
    val description: String
) {
    TWO_FINGER(
        displayName = "2-Finger Classic",
        badge = "2F",
        description = "Thumb-dominant ergonomics ideal for Redmi Note 10 6.43\" AMOLED."
    ),
    THREE_FINGER(
        displayName = "3-Finger Claw",
        badge = "3F",
        description = "Left index handles Gloo Wall & Jump while right thumb drags."
    ),
    FOUR_FINGER(
        displayName = "4-Finger Pro Claw",
        badge = "4F",
        description = "Dedicated top triggers for Scope, Fire, Crouch & Quick Switch."
    ),
    CUSTOM(
        displayName = "Custom Layout",
        badge = "CUSTOM",
        description = "Your personalized draggable HUD button coordinates."
    )
}

enum class AimDrillType(
    val displayName: String,
    val shortLabel: String,
    val description: String,
    val targetDurationSec: Int
) {
    ONE_TAP(
        displayName = "One-Tap Precision",
        shortLabel = "One-Tap",
        description = "Hit the glowing head-zone core before the target decays.",
        targetDurationSec = 30
    ),
    DRAG_AIM(
        displayName = "Upward Drag Lock",
        shortLabel = "Drag Aim",
        description = "Press the chest anchor and drag upward into the head hitbox.",
        targetDurationSec = 30
    ),
    MOVING_TARGET(
        displayName = "Strafe Tracking",
        shortLabel = "Moving",
        description = "Track fast lateral strafing targets and tap the head reticle.",
        targetDurationSec = 30
    ),
    REACTION_TIME(
        displayName = "Reflex Burst",
        shortLabel = "Reflex",
        description = "Wait for the crimson flash signal and tap as fast as possible.",
        targetDurationSec = 25
    )
}

@Entity(tableName = "sensitivity_profiles")
data class SensitivityProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val deviceName: String = "Redmi Note 10",
    val ramGb: Int = 6,
    val playStyle: String = PlayStyle.ONE_TAP.name,
    val general: Int = 186,
    val redDot: Int = 178,
    val scope2x: Int = 165,
    val scope4x: Int = 152,
    val sniperScope: Int = 118,
    val freeLook: Int = 140,
    val recommendedDpi: Int = 560,
    val fireButtonSize: Int = 46,
    val hudMode: String = HudFingerMode.TWO_FINGER.name,
    val isActive: Boolean = false,
    val isPreset: Boolean = false,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "aim_training_sessions")
data class AimTrainingSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drillType: String,
    val hits: Int,
    val attempts: Int,
    val headshots: Int,
    val accuracyPercent: Float,
    val avgReactionMs: Int,
    val bestReactionMs: Int,
    val score: Int,
    val timestamp: Long = System.currentTimeMillis()
)

data class HudButtonNode(
    val id: String,
    val label: String,
    val xFraction: Float, // 0f..1f
    val yFraction: Float, // 0f..1f
    val sizePercent: Int, // 30..100
    val opacityPercent: Int, // 30..100
    val fingerTag: String,
    val isPrimaryFire: Boolean = false
)

data class DeviceSnapshot(
    val manufacturer: String,
    val model: String,
    val hardwareDisplayName: String,
    val androidVersion: String,
    val sdkInt: Int,
    val cpuCores: Int,
    val abi: String,
    val totalRamMb: Long,
    val availRamMb: Long,
    val usedRamMb: Long,
    val ramUsagePercent: Int,
    val totalStorageGb: Float,
    val freeStorageGb: Float,
    val storageUsagePercent: Int,
    val screenWidthPx: Int,
    val screenHeightPx: Int,
    val densityDpi: Int,
    val smallestWidthDp: Int,
    val refreshRateHz: Float,
    val screenSizeInches: Float,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempC: Float
)

data class OptimizationTip(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val recommendedValue: String,
    val priority: String
)

data class CalculatorInput(
    val deviceName: String = "Redmi Note 10",
    val ramGb: Int = 6,
    val screenInches: Float = 6.43f,
    val targetDpi: Int = 560,
    val refreshRateHz: Int = 60,
    val playStyle: PlayStyle = PlayStyle.ONE_TAP,
    val dragSpeedFactor: Float = 1.0f // 0.85 slow .. 1.15 fast
)

data class CalculatorResult(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val recommendedDpi: Int,
    val fireButtonSize: Int,
    val dragGuidance: String
)

data class AppSettingsState(
    val autoDetectDevice: Boolean = true,
    val targetDeviceProfile: String = "Redmi Note 10 (6 GB)",
    val customScreenInches: Float = 6.43f,
    val preferredRefreshRate: Int = 60,
    val preferredPlayStyle: PlayStyle = PlayStyle.ONE_TAP,
    val hapticFeedback: Boolean = true,
    val showAnimatedSplash: Boolean = true,
    val graphicsPreset: String = "Smooth + High FPS",
    val customHudJson: String = ""
)
