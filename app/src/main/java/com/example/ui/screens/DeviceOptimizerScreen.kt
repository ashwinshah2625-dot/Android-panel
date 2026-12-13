package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.PanelUiState
import com.example.ui.components.MetricBarRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonHighest
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.MonoTelemetryMedium
import com.example.ui.theme.MonoTelemetrySmall
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.TacticalMuted
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import com.example.ui.theme.TelemetryAmber
import com.example.ui.theme.TelemetryEmerald
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceOptimizerScreen(
    uiState: PanelUiState,
    onRefreshTelemetry: () -> Unit,
    onSelectGraphicsPreset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val snapshot = uiState.deviceSnapshot
    val gfxOptions = listOf(
        "Smooth + High FPS",
        "Standard + High FPS",
        "Ultra + High FPS (Thermal Watch)"
    )

    fun launchSystemSettings(action: String) {
        val intent = Intent(action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SectionHeader(
                    title = "Device & FPS Optimizer",
                    subtitle = "Legitimate telemetry, memory check, storage & thermal advisor",
                    badge = "SAFE"
                )
            }

            // 1. LIVE RAM & STORAGE TELEMETRY CARD
            item {
                TacticalCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snapshot?.hardwareDisplayName ?: "Redmi Note 10 (Target)",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TacticalWhite
                            )
                            Text(
                                text = if (snapshot != null) {
                                    "Android ${snapshot.androidVersion} • ${snapshot.cpuCores} Cores • ${snapshot.abi} • ${snapshot.refreshRateHz.roundToInt()}Hz"
                                } else {
                                    "Collecting live system telemetry..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TacticalSilver
                            )
                        }
                        Button(
                            onClick = onRefreshTelemetry,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("device_refresh_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh Telemetry", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scan")
                        }
                    }

                    if (snapshot != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        MetricBarRow(
                            label = "RAM Usage (${snapshot.usedRamMb} / ${snapshot.totalRamMb} MB)",
                            value = snapshot.ramUsagePercent,
                            maxValue = 100,
                            accentColor = if (snapshot.ramUsagePercent > 82) TelemetryAmber else TelemetryEmerald
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        MetricBarRow(
                            label = "Internal Storage (${String.format("%.1f", snapshot.freeStorageGb)} GB free of ${String.format("%.1f", snapshot.totalStorageGb)} GB)",
                            value = snapshot.storageUsagePercent,
                            maxValue = 100,
                            accentColor = if (snapshot.storageUsagePercent > 88) TelemetryAmber else NeonRed
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HardwareMetricChip(
                                icon = Icons.Filled.Memory,
                                label = "RAM FREE",
                                value = "${snapshot.availRamMb} MB",
                                modifier = Modifier.weight(1f)
                            )
                            HardwareMetricChip(
                                icon = Icons.Filled.BatteryChargingFull,
                                label = "THERMAL",
                                value = "${String.format("%.1f", snapshot.batteryTempC)}°C",
                                modifier = Modifier.weight(1f)
                            )
                            HardwareMetricChip(
                                icon = Icons.Filled.Speed,
                                label = "SW DPI",
                                value = "${snapshot.smallestWidthDp} dp",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. GRAPHICS & FPS STABILITY PRESET
            item {
                TacticalCard {
                    Text(
                        text = "FREE FIRE MAX GRAPHICS & FPS TARGET",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select your preferred graphics balance. For Redmi Note 10 (Snapdragon 678 / 6 GB RAM), Smooth + High FPS delivers the most consistent frame pacing in final zones.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        gfxOptions.forEach { preset ->
                            val selected = uiState.settings.graphicsPreset == preset
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectGraphicsPreset(preset) },
                                label = { Text(preset) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                ),
                                modifier = Modifier.testTag("gfx_preset_${preset.take(6).lowercase()}")
                            )
                        }
                    }
                }
            }

            // 3. SYSTEM SHORTCUT ACTIONS (LEGITIMATE ANDROID INTENTS)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { launchSystemSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) },
                        border = BorderStroke(1.dp, CrimsonOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_storage_settings_btn")
                    ) {
                        Icon(Icons.Filled.Storage, contentDescription = null, tint = TacticalWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Storage Cleanup", color = TacticalWhite)
                    }
                    OutlinedButton(
                        onClick = { launchSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS) },
                        border = BorderStroke(1.dp, CrimsonOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_battery_settings_btn")
                    ) {
                        Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = TacticalWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Battery Settings", color = TacticalWhite)
                    }
                }
            }

            // 4. RECOMMENDATIONS LIST
            item {
                SectionHeader(
                    title = "Optimization Checklist",
                    subtitle = "Actionable device hygiene without unsafe background kills"
                )
            }

            items(uiState.recommendations, key = { it.id }) { tip ->
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tip.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonRedGlow
                            )
                            Text(
                                text = tip.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TacticalWhite
                            )
                        }
                        StatusBadge(
                            text = tip.recommendedValue,
                            accentColor = when (tip.priority) {
                                "HIGH" -> TelemetryAmber
                                "OPTIMAL" -> TelemetryEmerald
                                else -> NeonRed
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = tip.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun HardwareMetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = CarbonElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = NeonRedGlow, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = TacticalMuted)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(value, style = MonoTelemetryMedium, color = TacticalWhite)
        }
    }
}
