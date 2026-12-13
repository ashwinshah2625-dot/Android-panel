package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AppSettingsState
import com.example.model.CalculatorInput
import com.example.model.CalculatorResult
import com.example.model.PlayStyle
import com.example.ui.PanelUiState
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
import com.example.ui.theme.TelemetryEmerald
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedSettingsScreen(
    uiState: PanelUiState,
    calculatorResult: CalculatorResult?,
    onUpdateSettings: ((AppSettingsState) -> AppSettingsState) -> Unit,
    onRunCalculator: (CalculatorInput) -> Unit,
    onApplyCalculatorResult: (CalculatorResult, PlayStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val snap = uiState.deviceSnapshot

    var calcScreenInches by remember(settings.customScreenInches, snap?.screenSizeInches, settings.autoDetectDevice) {
        mutableFloatStateOf(
            if (settings.autoDetectDevice && snap != null) snap.screenSizeInches else settings.customScreenInches
        )
    }
    var calcTargetDpi by remember { mutableIntStateOf(uiState.activeProfile?.recommendedDpi ?: 560) }
    var calcRefreshHz by remember { mutableIntStateOf(settings.preferredRefreshRate) }
    var calcRamGb by remember { mutableIntStateOf(6) }
    var calcStyle by remember { mutableStateOf(settings.preferredPlayStyle) }
    var calcDragSpeed by remember { mutableFloatStateOf(1.0f) }

    val deviceTargets = listOf(
        "Redmi Note 10 (6 GB)",
        "Redmi Note 10 Pro (8 GB)",
        "POCO X3 Pro (6 GB)",
        "Generic 4 GB Android",
        "Generic 8+ GB 120Hz"
    )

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
                    title = "Advanced Calibration",
                    subtitle = "Auto device detection, custom sensitivity calculator & offline storage",
                    badge = "OFFLINE"
                )
            }

            // 1. DEVICE DETECTION & TARGET PROFILE
            item {
                TacticalCard(highlighted = true) {
                    Text(
                        text = "DEVICE DETECTION & SCREEN AWARENESS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Auto-Detect Hardware Telemetry",
                        subtitle = if (snap != null) {
                            "Detected: ${snap.hardwareDisplayName} • ${String.format("%.2f", snap.screenSizeInches)}\" • ${snap.refreshRateHz.roundToInt()}Hz"
                        } else {
                            "Reads Android DisplayMetrics & RAM safely"
                        },
                        checked = settings.autoDetectDevice,
                        testTag = "switch_auto_detect",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(autoDetectDevice = enabled) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Target Device Calibration Profile",
                        style = MaterialTheme.typography.labelMedium,
                        color = TacticalSilver
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        deviceTargets.forEach { target ->
                            val selected = settings.targetDeviceProfile == target
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onUpdateSettings { it.copy(targetDeviceProfile = target) }
                                },
                                label = { Text(target) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                )
                            )
                        }
                    }
                }
            }

            // 2. CUSTOM SENSITIVITY CALCULATOR
            item {
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Calculate, contentDescription = null, tint = NeonRedGlow)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CUSTOM SENSITIVITY CALCULATOR",
                                style = MaterialTheme.typography.labelLarge,
                                color = TacticalWhite
                            )
                        }
                        StatusBadge(text = "SCREEN-AWARE", accentColor = TelemetryEmerald)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Screen Size Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Screen Diagonal", style = MaterialTheme.typography.bodyMedium, color = TacticalSilver)
                        Text("${String.format("%.2f", calcScreenInches)}\"", style = MonoTelemetrySmall, color = NeonRedGlow)
                    }
                    Slider(
                        value = calcScreenInches,
                        onValueChange = { calcScreenInches = it },
                        valueRange = 5.4f..7.2f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonRed,
                            activeTrackColor = NeonRed,
                            inactiveTrackColor = CarbonHighest
                        ),
                        modifier = Modifier.testTag("calc_screen_slider")
                    )

                    // Target DPI Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Smallest Width DPI", style = MaterialTheme.typography.bodyMedium, color = TacticalSilver)
                        Text("$calcTargetDpi dp", style = MonoTelemetrySmall, color = NeonRedGlow)
                    }
                    Slider(
                        value = calcTargetDpi.toFloat(),
                        onValueChange = { calcTargetDpi = it.roundToInt() },
                        valueRange = 392f..800f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonRed,
                            activeTrackColor = NeonRed,
                            inactiveTrackColor = CarbonHighest
                        ),
                        modifier = Modifier.testTag("calc_dpi_slider")
                    )

                    // Drag Speed Multiplier Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Personal Thumb Speed", style = MaterialTheme.typography.bodyMedium, color = TacticalSilver)
                        Text("${String.format("%.2f", calcDragSpeed)}x", style = MonoTelemetrySmall, color = NeonRedGlow)
                    }
                    Slider(
                        value = calcDragSpeed,
                        onValueChange = { calcDragSpeed = it },
                        valueRange = 0.85f..1.15f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonRed,
                            activeTrackColor = NeonRed,
                            inactiveTrackColor = CarbonHighest
                        )
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Refresh Rate & RAM Tier", style = MaterialTheme.typography.labelMedium, color = TacticalSilver)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(60, 90, 120).forEach { hz ->
                            FilterChip(
                                selected = calcRefreshHz == hz,
                                onClick = { calcRefreshHz = hz },
                                label = { Text("${hz}Hz") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                )
                            )
                        }
                        listOf(4, 6, 8).forEach { ram ->
                            FilterChip(
                                selected = calcRamGb == ram,
                                onClick = { calcRamGb = ram },
                                label = { Text("$ram GB") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayStyle.entries.forEach { style ->
                            FilterChip(
                                selected = calcStyle == style,
                                onClick = { calcStyle = style },
                                label = { Text(style.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onRunCalculator(
                                CalculatorInput(
                                    deviceName = settings.targetDeviceProfile,
                                    ramGb = calcRamGb,
                                    screenInches = calcScreenInches,
                                    targetDpi = calcTargetDpi,
                                    refreshRateHz = calcRefreshHz,
                                    playStyle = calcStyle,
                                    dragSpeedFactor = calcDragSpeed
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_calculator_btn")
                    ) {
                        Text("Calculate Optimal Sensitivity", style = MaterialTheme.typography.labelLarge)
                    }

                    if (calculatorResult != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = CarbonElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TelemetryEmerald.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "COMPUTED MATRIX (0–200 SCALE)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TelemetryEmerald
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "General ${calculatorResult.general}  •  Red Dot ${calculatorResult.redDot}  •  2X ${calculatorResult.scope2x}\n4X ${calculatorResult.scope4x}  •  Sniper ${calculatorResult.sniperScope}  •  Free Look ${calculatorResult.freeLook}",
                                    style = MonoTelemetryMedium,
                                    color = TacticalWhite
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Recommended DPI: ${calculatorResult.recommendedDpi} dp  •  Fire Button: ${calculatorResult.fireButtonSize}%",
                                    style = MonoTelemetrySmall,
                                    color = NeonRedGlow
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = calculatorResult.dragGuidance,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TacticalSilver
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onApplyCalculatorResult(calculatorResult, calcStyle) },
                                    colors = ButtonDefaults.buttonColors(containerColor = TelemetryEmerald),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("apply_calculator_btn")
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = com.example.ui.theme.ObsidianBlack)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Apply to Active Profile",
                                        color = com.example.ui.theme.ObsidianBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. EXPERIENCE & OFFLINE STORAGE
            item {
                TacticalCard {
                    Text(
                        text = "PANEL EXPERIENCE & OFFLINE VAULT",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSwitchRow(
                        title = "Tactical Haptic Feedback",
                        subtitle = "Vibrate on headshot hits in Aim Training Lab",
                        checked = settings.hapticFeedback,
                        testTag = "switch_haptics",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(hapticFeedback = enabled) }
                        }
                    )
                    SettingSwitchRow(
                        title = "Animated Tactical Splash",
                        subtitle = "Show radar crosshair startup sequence on launch",
                        checked = settings.showAnimatedSplash,
                        testTag = "switch_splash",
                        onCheckedChange = { enabled ->
                            onUpdateSettings { it.copy(showAnimatedSplash = enabled) }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = CarbonElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = TelemetryEmerald)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "100% Offline Local Storage Active",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TacticalWhite
                                )
                                Text(
                                    text = "All sensitivity profiles, aim history, and custom HUD layouts are stored locally via Room SQLite + DataStore. No game files or memory are modified.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TacticalMuted
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TacticalSilver)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TacticalWhite,
                checkedTrackColor = NeonRed,
                uncheckedThumbColor = TacticalSilver,
                uncheckedTrackColor = CarbonHighest
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
