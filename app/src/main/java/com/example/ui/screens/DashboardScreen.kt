package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HudFingerMode
import com.example.model.PlayStyle
import com.example.ui.PanelUiState
import com.example.ui.components.MetricBarRow
import com.example.ui.components.QuickActionTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.DarkCrimsonSurface
import com.example.ui.theme.MonoTelemetryMedium
import com.example.ui.theme.MonoTelemetrySmall
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TacticalMuted
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TelemetryEmerald
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    uiState: PanelUiState,
    onNavigateOptimizer: () -> Unit,
    onNavigateAimLab: () -> Unit,
    onNavigateHud: () -> Unit,
    onNavigateDevice: () -> Unit,
    onNavigateProfiles: () -> Unit,
    onNavigateSettings: () -> Unit,
    onRefreshTelemetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = uiState.activeProfile
    val snapshot = uiState.deviceSnapshot
    val displayDeviceName = if (uiState.settings.autoDetectDevice && snapshot != null) {
        "${snapshot.hardwareDisplayName} • ${(snapshot.totalRamMb / 1024f).roundToInt()} GB"
    } else {
        uiState.settings.targetDeviceProfile
    }

    val playStyle = active?.let {
        runCatching { PlayStyle.valueOf(it.playStyle) }.getOrDefault(PlayStyle.ONE_TAP)
    } ?: PlayStyle.ONE_TAP

    val hudMode = active?.let {
        runCatching { HudFingerMode.valueOf(it.hudMode) }.getOrDefault(HudFingerMode.TWO_FINGER)
    } ?: HudFingerMode.TWO_FINGER

    val bestAimAcc = uiState.aimSessions.maxOfOrNull { it.accuracyPercent.roundToInt() }
    val bestReaction = uiState.aimSessions.filter { it.bestReactionMs > 0 }.minOfOrNull { it.bestReactionMs }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. HERO BANNER + DEVICE & TARGET GAME
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.55f)),
                    color = CarbonSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.tactical_hero_banner_1797132219956),
                            contentDescription = "Tactical Gaming Banner",
                            contentScale = ContentScale.Crop,
                            alpha = 0.42f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(196.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianBlack.copy(alpha = 0.25f),
                                            ObsidianBlack.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(text = "FREE FIRE MAX • LIVE", accentColor = NeonRed)
                                StatusBadge(text = "OFFLINE READY", accentColor = TelemetryEmerald)
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "ULTIMATE HEADSHOT PANEL",
                                style = MaterialTheme.typography.displayMedium,
                                color = TacticalWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Device: $displayDeviceName",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TacticalSilver
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TelemetryMiniChip(
                                    label = "RAM FREE",
                                    value = if (snapshot != null) "${snapshot.availRamMb} MB" else "6 GB",
                                    modifier = Modifier.weight(1f)
                                )
                                TelemetryMiniChip(
                                    label = "DISPLAY",
                                    value = if (snapshot != null) "${snapshot.refreshRateHz.roundToInt()} Hz" else "60 Hz",
                                    modifier = Modifier.weight(1f)
                                )
                                TelemetryMiniChip(
                                    label = "TARGET DPI",
                                    value = "${active?.recommendedDpi ?: 560} dp",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 2. ACTIVE PROFILE & SENSITIVITY SNAPSHOT
            item {
                TacticalCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE PROFILE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonRedGlow
                            )
                            Text(
                                text = active?.name ?: "RN10 One-Tap Apex",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TacticalWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${playStyle.displayName} • ${hudMode.displayName} • Fire ${active?.fireButtonSize ?: 46}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = TacticalSilver
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(text = "0–200 SCALE", accentColor = NeonRed)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBarRow("General", active?.general ?: 192)
                            MetricBarRow("Red Dot", active?.redDot ?: 184)
                            MetricBarRow("2X Scope", active?.scope2x ?: 168)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBarRow("4X Scope", active?.scope4x ?: 154)
                            MetricBarRow("Sniper", active?.sniperScope ?: 116)
                            MetricBarRow("Free Look", active?.freeLook ?: 148)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onNavigateOptimizer,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_tune_sens_btn")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tune Sensitivity", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onNavigateProfiles,
                            border = BorderStroke(1.dp, CrimsonOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_switch_profile_btn")
                        ) {
                            Icon(
                                Icons.Filled.FolderSpecial,
                                contentDescription = null,
                                tint = TacticalWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Profiles (${uiState.profiles.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = TacticalWhite
                            )
                        }
                    }
                }
            }

            // 3. QUICK-ACCESS COMMAND MATRIX
            item {
                SectionHeader(
                    title = "Command Modules",
                    subtitle = "Tap any module for full calibration & drills"
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            title = "Headshot Optimizer",
                            subtitle = "One-Tap, Drag & 0–200 scopes + DPI",
                            icon = Icons.Filled.Tune,
                            badge = "${active?.general ?: 192} GEN",
                            testTag = "qa_headshot_optimizer",
                            onClick = onNavigateOptimizer,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Aim Training Lab",
                            subtitle = if (bestAimAcc != null) {
                                "Best $bestAimAcc%${bestReaction?.let { " • ${it}ms" } ?: ""}"
                            } else {
                                "One-Tap, Drag, Moving & Reflex"
                            },
                            icon = Icons.Filled.GpsFixed,
                            badge = "${uiState.aimSessions.size} RUNS",
                            testTag = "qa_aim_trainer",
                            onClick = onNavigateAimLab,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            title = "HUD Optimizer",
                            subtitle = "${hudMode.displayName} • Fire ${active?.fireButtonSize ?: 46}%",
                            icon = Icons.Filled.Gamepad,
                            badge = hudMode.badge,
                            testTag = "qa_hud_optimizer",
                            onClick = onNavigateHud,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Device & FPS",
                            subtitle = if (snapshot != null) {
                                "RAM ${snapshot.ramUsagePercent}% • ${String.format("%.1f", snapshot.batteryTempC)}°C"
                            } else {
                                "Snapdragon 678 FPS tuning"
                            },
                            icon = Icons.Filled.Memory,
                            badge = "6 GB",
                            testTag = "qa_device_optimizer",
                            onClick = onNavigateDevice,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            title = "Profile Vault",
                            subtitle = "Save, edit, export & restore JSON backups",
                            icon = Icons.Filled.FolderSpecial,
                            testTag = "qa_profiles",
                            onClick = onNavigateProfiles,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionTile(
                            title = "Advanced Settings",
                            subtitle = "Sensitivity calculator & auto-detect",
                            icon = Icons.Filled.Settings,
                            testTag = "qa_settings",
                            onClick = onNavigateSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. PERFORMANCE RECOMMENDATIONS PREVIEW
            item {
                SectionHeader(
                    title = "Performance Advisor",
                    subtitle = "Legitimate optimization checks for smooth 60 FPS",
                    badge = "SAFE"
                )
            }

            item {
                TacticalCard {
                    val topTips = uiState.recommendations.take(3)
                    if (topTips.isEmpty()) {
                        Text(
                            text = "Scanning device memory & thermal telemetry...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TacticalSilver
                        )
                    } else {
                        topTips.forEachIndexed { idx, tip ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (tip.priority == "HIGH") Icons.Filled.Bolt else Icons.Filled.Speed,
                                        contentDescription = null,
                                        tint = if (tip.priority == "HIGH") TelemetryAmber else TelemetryEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tip.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TacticalWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = tip.recommendedValue,
                                    style = MonoTelemetrySmall,
                                    color = NeonRedGlow
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tip.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TacticalSilver
                            )
                            if (idx < topTips.lastIndex) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(CrimsonOutline.copy(alpha = 0.4f))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRefreshTelemetry,
                            border = BorderStroke(1.dp, CrimsonOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_refresh_telemetry_btn")
                        ) {
                            Text("Refresh Scan", style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                        }
                        Button(
                            onClick = onNavigateDevice,
                            colors = ButtonDefaults.buttonColors(containerColor = CarbonElevated),
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("dashboard_open_device_optimizer_btn")
                        ) {
                            Text("Full Advisor", style = MaterialTheme.typography.labelLarge, color = NeonRedGlow)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun TelemetryMiniChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = DarkCrimsonSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CrimsonOutline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TacticalMuted
            )
            Text(
                text = value,
                style = MonoTelemetryMedium.copy(fontWeight = FontWeight.Bold),
                color = TacticalWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
