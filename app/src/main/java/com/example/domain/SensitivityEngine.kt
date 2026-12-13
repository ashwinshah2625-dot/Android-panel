package com.example.domain

import com.example.model.AimTrainingSession
import com.example.model.CalculatorInput
import com.example.model.CalculatorResult
import com.example.model.HudButtonNode
import com.example.model.HudFingerMode
import com.example.model.PlayStyle
import com.example.model.SensitivityProfile
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

object SensitivityEngine {

    fun defaultRedmiNote10Presets(): List<SensitivityProfile> {
        val now = System.currentTimeMillis()
        return listOf(
            SensitivityProfile(
                name = "RN10 One-Tap Apex",
                deviceName = "Redmi Note 10",
                ramGb = 6,
                playStyle = PlayStyle.ONE_TAP.name,
                general = 192,
                redDot = 184,
                scope2x = 168,
                scope4x = 154,
                sniperScope = 116,
                freeLook = 148,
                recommendedDpi = 560,
                fireButtonSize = 46,
                hudMode = HudFingerMode.TWO_FINGER.name,
                isActive = true,
                isPreset = true,
                notes = "Calibrated for Redmi Note 10 (6GB / 6.43\" AMOLED). Snappy upward flicks with Desert Eagle & M1887.",
                updatedAt = now
            ),
            SensitivityProfile(
                name = "RN10 Drag Headshot",
                deviceName = "Redmi Note 10",
                ramGb = 6,
                playStyle = PlayStyle.DRAG_HEADSHOT.name,
                general = 186,
                redDot = 179,
                scope2x = 172,
                scope4x = 160,
                sniperScope = 122,
                freeLook = 142,
                recommendedDpi = 520,
                fireButtonSize = 52,
                hudMode = HudFingerMode.THREE_FINGER.name,
                isActive = false,
                isPreset = true,
                notes = "Controlled J-drag and C-drag curve for MP40, UMP, and SCAR sprays on 60Hz AMOLED.",
                updatedAt = now - 1000L
            ),
            SensitivityProfile(
                name = "RN10 4-Finger Rusher",
                deviceName = "Redmi Note 10",
                ramGb = 6,
                playStyle = PlayStyle.HYBRID_RUSHER.name,
                general = 198,
                redDot = 190,
                scope2x = 176,
                scope4x = 164,
                sniperScope = 128,
                freeLook = 166,
                recommendedDpi = 600,
                fireButtonSize = 48,
                hudMode = HudFingerMode.FOUR_FINGER.name,
                isActive = false,
                isPreset = true,
                notes = "Fast 360° gloo-wall placement and close-quarters tracking for Clash Squad rushers.",
                updatedAt = now - 2000L
            ),
            SensitivityProfile(
                name = "RN10 Sniper Precision",
                deviceName = "Redmi Note 10",
                ramGb = 6,
                playStyle = PlayStyle.SNIPER_PRECISION.name,
                general = 170,
                redDot = 162,
                scope2x = 150,
                scope4x = 140,
                sniperScope = 104,
                freeLook = 132,
                recommendedDpi = 480,
                fireButtonSize = 54,
                hudMode = HudFingerMode.THREE_FINGER.name,
                isActive = false,
                isPreset = true,
                notes = "Reduced micro-jitter for double AWM / M82B quick-switching and long-range head locks.",
                updatedAt = now - 3000L
            )
        )
    }

    private data class BaseSensValues(
        val general: Int,
        val redDot: Int,
        val scope2x: Int,
        val scope4x: Int,
        val sniper: Int,
        val freeLook: Int,
        val fireSize: Int
    )

    /**
     * Computes Free Fire MAX (0..200 scale) sensitivity values and recommended DPI + fire button size
     * using screen diagonal, DPI density, refresh rate, RAM tier, and preferred play style.
     */
    fun calculateSensitivity(input: CalculatorInput): CalculatorResult {
        val base = when (input.playStyle) {
            PlayStyle.ONE_TAP -> BaseSensValues(192, 184, 168, 154, 116, 148, 46)
            PlayStyle.DRAG_HEADSHOT -> BaseSensValues(186, 178, 172, 160, 122, 142, 52)
            PlayStyle.HYBRID_RUSHER -> BaseSensValues(196, 188, 175, 164, 126, 162, 48)
            PlayStyle.SNIPER_PRECISION -> BaseSensValues(170, 162, 150, 140, 104, 132, 54)
        }
        val baseGen = base.general
        val baseRed = base.redDot
        val base2x = base.scope2x
        val base4x = base.scope4x
        val baseSniper = base.sniper
        val baseFree = base.freeLook
        val baseFire = base.fireSize

        // Larger screens (> 6.5") slightly benefit from higher sensitivity; smaller screens slightly lower
        val screenDelta = ((input.screenInches - 6.43f) * 6.5f)

        // Higher DPI reduces needed in-game sensitivity slightly to avoid overshooting heads
        val dpiCompensation = ((560 - input.targetDpi) / 25f)

        // Higher refresh rate (90/120Hz) gives smoother touch sampling -> slightly higher controllable sens
        val refreshBonus = when {
            input.refreshRateHz >= 120 -> 4f
            input.refreshRateHz >= 90 -> 2f
            else -> 0f
        }

        // RAM headroom adjustment (6GB is baseline)
        val ramFactor = if (input.ramGb <= 4) -3f else 0f

        val speedMult = input.dragSpeedFactor.coerceIn(0.80f, 1.20f)

        fun adjust(base: Int, weight: Float): Int {
            val raw = (base + (screenDelta + dpiCompensation + refreshBonus + ramFactor) * weight) * speedMult
            return raw.roundToInt().coerceIn(50, 200)
        }

        val recommendedDpi = when (input.playStyle) {
            PlayStyle.ONE_TAP -> if (input.screenInches >= 6.6f) 580 else 560
            PlayStyle.DRAG_HEADSHOT -> if (input.screenInches >= 6.6f) 540 else 520
            PlayStyle.HYBRID_RUSHER -> 600
            PlayStyle.SNIPER_PRECISION -> 480
        }

        val fireBtn = (baseFire + ((input.screenInches - 6.43f) * 4f)).roundToInt().coerceIn(36, 65)

        val guidance = when (input.playStyle) {
            PlayStyle.ONE_TAP ->
                "Use a short, crisp upward flick from chest level. Keep fire button around $fireBtn% with $recommendedDpi dp Smallest Width."
            PlayStyle.DRAG_HEADSHOT ->
                "Apply a steady J-curve drag when enemy strafes, or straight upward pull when stationary. Target fire button $fireBtn%."
            PlayStyle.HYBRID_RUSHER ->
                "High General (${adjust(baseGen, 1.0f)}) keeps 180° turns instant while Red Dot balances close SMG tracking."
            PlayStyle.SNIPER_PRECISION ->
                "Lower Sniper Scope (${adjust(baseSniper, 0.7f)}) prevents micro-shake during quick-scope headshots."
        }

        return CalculatorResult(
            general = adjust(baseGen, 1.0f),
            redDot = adjust(baseRed, 0.95f),
            scope2x = adjust(base2x, 0.90f),
            scope4x = adjust(base4x, 0.85f),
            sniperScope = adjust(baseSniper, 0.70f),
            freeLook = adjust(baseFree, 0.80f),
            recommendedDpi = recommendedDpi,
            fireButtonSize = fireBtn,
            dragGuidance = guidance
        )
    }

    fun getHudPreset(mode: HudFingerMode, customJson: String = ""): List<HudButtonNode> {
        if (mode == HudFingerMode.CUSTOM && customJson.isNotBlank()) {
            val parsed = parseHudJson(customJson)
            if (parsed.isNotEmpty()) return parsed
        }
        return when (mode) {
            HudFingerMode.TWO_FINGER -> listOf(
                HudButtonNode("fire", "FIRE", 0.86f, 0.72f, 48, 95, "R-Thumb", isPrimaryFire = true),
                HudButtonNode("scope", "SCOPE", 0.91f, 0.45f, 44, 85, "R-Thumb"),
                HudButtonNode("jump", "JUMP", 0.91f, 0.28f, 44, 85, "R-Thumb"),
                HudButtonNode("crouch", "CROUCH", 0.77f, 0.84f, 42, 85, "R-Thumb"),
                HudButtonNode("gloo", "GLOO", 0.14f, 0.76f, 48, 90, "L-Thumb"),
                HudButtonNode("sprint", "SPRINT", 0.13f, 0.30f, 42, 80, "L-Thumb"),
                HudButtonNode("reload", "RELOAD", 0.74f, 0.20f, 40, 80, "R-Thumb"),
                HudButtonNode("switch", "SWITCH", 0.82f, 0.14f, 44, 85, "R-Thumb")
            )
            HudFingerMode.THREE_FINGER -> listOf(
                HudButtonNode("fire", "FIRE", 0.86f, 0.70f, 46, 95, "R-Thumb", isPrimaryFire = true),
                HudButtonNode("scope", "SCOPE", 0.91f, 0.44f, 44, 85, "R-Thumb"),
                HudButtonNode("jump", "JUMP", 0.16f, 0.22f, 46, 90, "L-Index"),
                HudButtonNode("crouch", "CROUCH", 0.77f, 0.82f, 44, 85, "R-Thumb"),
                HudButtonNode("gloo", "GLOO", 0.26f, 0.24f, 48, 90, "L-Index"),
                HudButtonNode("sprint", "SPRINT", 0.12f, 0.42f, 40, 80, "L-Thumb"),
                HudButtonNode("reload", "RELOAD", 0.74f, 0.22f, 40, 80, "R-Thumb"),
                HudButtonNode("switch", "SWITCH", 0.84f, 0.15f, 46, 85, "R-Thumb")
            )
            HudFingerMode.FOUR_FINGER, HudFingerMode.CUSTOM -> listOf(
                HudButtonNode("fire", "FIRE", 0.15f, 0.20f, 48, 95, "L-Index", isPrimaryFire = true),
                HudButtonNode("scope", "SCOPE", 0.85f, 0.20f, 46, 90, "R-Index"),
                HudButtonNode("jump", "JUMP", 0.89f, 0.42f, 44, 85, "R-Thumb"),
                HudButtonNode("crouch", "CROUCH", 0.78f, 0.74f, 46, 90, "R-Thumb"),
                HudButtonNode("gloo", "GLOO", 0.24f, 0.34f, 48, 90, "L-Index"),
                HudButtonNode("sprint", "SPRINT", 0.11f, 0.46f, 40, 80, "L-Thumb"),
                HudButtonNode("reload", "RELOAD", 0.72f, 0.24f, 40, 80, "R-Index"),
                HudButtonNode("switch", "SWITCH", 0.87f, 0.68f, 48, 90, "R-Thumb")
            )
        }
    }

    fun serializeHudNodes(nodes: List<HudButtonNode>): String {
        val arr = JSONArray()
        nodes.forEach { node ->
            arr.put(JSONObject().apply {
                put("id", node.id)
                put("label", node.label)
                put("x", node.xFraction.toDouble())
                put("y", node.yFraction.toDouble())
                put("size", node.sizePercent)
                put("opacity", node.opacityPercent)
                put("finger", node.fingerTag)
                put("isPrimaryFire", node.isPrimaryFire)
            })
        }
        return arr.toString()
    }

    fun parseHudJson(json: String): List<HudButtonNode> {
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HudButtonNode(
                            id = obj.getString("id"),
                            label = obj.getString("label"),
                            xFraction = obj.getDouble("x").toFloat().coerceIn(0.08f, 0.92f),
                            yFraction = obj.getDouble("y").toFloat().coerceIn(0.10f, 0.90f),
                            sizePercent = obj.optInt("size", 46).coerceIn(30, 80),
                            opacityPercent = obj.optInt("opacity", 85).coerceIn(30, 100),
                            fingerTag = obj.optString("finger", "Thumb"),
                            isPrimaryFire = obj.optBoolean("isPrimaryFire", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun exportBackupJson(
        profiles: List<SensitivityProfile>,
        sessions: List<AimTrainingSession>,
        customHudJson: String
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", 1)
        root.put("app", "Ultimate Headshot Panel")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("customHudJson", customHudJson)

        val profilesArr = JSONArray()
        profiles.forEach { p ->
            profilesArr.put(JSONObject().apply {
                put("name", p.name)
                put("deviceName", p.deviceName)
                put("ramGb", p.ramGb)
                put("playStyle", p.playStyle)
                put("general", p.general)
                put("redDot", p.redDot)
                put("scope2x", p.scope2x)
                put("scope4x", p.scope4x)
                put("sniperScope", p.sniperScope)
                put("freeLook", p.freeLook)
                put("recommendedDpi", p.recommendedDpi)
                put("fireButtonSize", p.fireButtonSize)
                put("hudMode", p.hudMode)
                put("isActive", p.isActive)
                put("isPreset", p.isPreset)
                put("notes", p.notes)
                put("updatedAt", p.updatedAt)
            })
        }
        root.put("profiles", profilesArr)

        val sessionsArr = JSONArray()
        sessions.forEach { s ->
            sessionsArr.put(JSONObject().apply {
                put("drillType", s.drillType)
                put("hits", s.hits)
                put("attempts", s.attempts)
                put("headshots", s.headshots)
                put("accuracyPercent", s.accuracyPercent.toDouble())
                put("avgReactionMs", s.avgReactionMs)
                put("bestReactionMs", s.bestReactionMs)
                put("score", s.score)
                put("timestamp", s.timestamp)
            })
        }
        root.put("sessions", sessionsArr)
        return root.toString(2)
    }

    data class ImportedBackup(
        val profiles: List<SensitivityProfile>,
        val sessions: List<AimTrainingSession>,
        val customHudJson: String
    )

    fun importBackupJson(rawJson: String): Result<ImportedBackup> = runCatching {
        val root = JSONObject(rawJson)
        val profilesArr = root.optJSONArray("profiles")
            ?: throw IllegalArgumentException("Backup file is missing 'profiles' array.")
        val profiles = buildList {
            for (i in 0 until profilesArr.length()) {
                val obj = profilesArr.getJSONObject(i)
                add(
                    SensitivityProfile(
                        id = 0,
                        name = obj.optString("name", "Imported Profile ${i + 1}").take(40),
                        deviceName = obj.optString("deviceName", "Redmi Note 10"),
                        ramGb = obj.optInt("ramGb", 6).coerceIn(2, 24),
                        playStyle = obj.optString("playStyle", PlayStyle.ONE_TAP.name),
                        general = obj.optInt("general", 185).coerceIn(0, 200),
                        redDot = obj.optInt("redDot", 178).coerceIn(0, 200),
                        scope2x = obj.optInt("scope2x", 165).coerceIn(0, 200),
                        scope4x = obj.optInt("scope4x", 152).coerceIn(0, 200),
                        sniperScope = obj.optInt("sniperScope", 118).coerceIn(0, 200),
                        freeLook = obj.optInt("freeLook", 140).coerceIn(0, 200),
                        recommendedDpi = obj.optInt("recommendedDpi", 560).coerceIn(320, 960),
                        fireButtonSize = obj.optInt("fireButtonSize", 48).coerceIn(10, 100),
                        hudMode = obj.optString("hudMode", HudFingerMode.TWO_FINGER.name),
                        isActive = obj.optBoolean("isActive", i == 0),
                        isPreset = obj.optBoolean("isPreset", false),
                        notes = obj.optString("notes", ""),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
        if (profiles.isEmpty()) {
            throw IllegalArgumentException("Backup contains no profiles.")
        }

        val sessionsArr = root.optJSONArray("sessions") ?: JSONArray()
        val sessions = buildList {
            for (i in 0 until sessionsArr.length()) {
                val obj = sessionsArr.getJSONObject(i)
                add(
                    AimTrainingSession(
                        id = 0,
                        drillType = obj.optString("drillType", "ONE_TAP"),
                        hits = obj.optInt("hits", 0),
                        attempts = obj.optInt("attempts", 0),
                        headshots = obj.optInt("headshots", 0),
                        accuracyPercent = obj.optDouble("accuracyPercent", 0.0).toFloat(),
                        avgReactionMs = obj.optInt("avgReactionMs", 0),
                        bestReactionMs = obj.optInt("bestReactionMs", 0),
                        score = obj.optInt("score", 0),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }

        ImportedBackup(
            profiles = profiles,
            sessions = sessions,
            customHudJson = root.optString("customHudJson", "")
        )
    }
}
