package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.SensitivityEngine
import com.example.model.CalculatorInput
import com.example.model.PlayStyle
import com.example.model.SensitivityProfile
import com.example.ui.PanelUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensitivitySliderRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonHighest
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.DarkCrimsonSurface
import com.example.ui.theme.MonoTelemetryMedium
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.TacticalMuted
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import com.example.ui.theme.TelemetryEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeadshotOptimizerScreen(
    uiState: PanelUiState,
    onSaveChanges: (SensitivityProfile) -> Unit,
    onSaveAsNewProfile: (SensitivityProfile) -> Unit,
    onApplyStyleRecommendation: (PlayStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = uiState.activeProfile ?: SensitivityEngine.defaultRedmiNote10Presets().first()

    var general by remember(active.id, active.updatedAt) { mutableIntStateOf(active.general) }
    var redDot by remember(active.id, active.updatedAt) { mutableIntStateOf(active.redDot) }
    var scope2x by remember(active.id, active.updatedAt) { mutableIntStateOf(active.scope2x) }
    var scope4x by remember(active.id, active.updatedAt) { mutableIntStateOf(active.scope4x) }
    var sniperScope by remember(active.id, active.updatedAt) { mutableIntStateOf(active.sniperScope) }
    var freeLook by remember(active.id, active.updatedAt) { mutableIntStateOf(active.freeLook) }
    var dpi by remember(active.id, active.updatedAt) { mutableIntStateOf(active.recommendedDpi) }
    var fireSize by remember(active.id, active.updatedAt) { mutableIntStateOf(active.fireButtonSize) }
    var selectedStyle by remember(active.id, active.updatedAt) {
        mutableStateOf(
            runCatching { PlayStyle.valueOf(active.playStyle) }.getOrDefault(PlayStyle.ONE_TAP)
        )
    }

    var showSaveAsDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }

    val recommendation = remember(selectedStyle, dpi, uiState.settings, uiState.deviceSnapshot) {
        val screenInches = if (uiState.settings.autoDetectDevice && uiState.deviceSnapshot != null) {
            uiState.deviceSnapshot.screenSizeInches
        } else {
            uiState.settings.customScreenInches
        }
        val refresh = if (uiState.settings.autoDetectDevice && uiState.deviceSnapshot != null) {
            uiState.deviceSnapshot.refreshRateHz.toInt()
        } else {
            uiState.settings.preferredRefreshRate
        }
        SensitivityEngine.calculateSensitivity(
            CalculatorInput(
                deviceName = active.deviceName,
                ramGb = active.ramGb,
                screenInches = screenInches,
                targetDpi = dpi,
                refreshRateHz = refresh,
                playStyle = selectedStyle
            )
        )
    }

    val hasUnsavedEdits = general != active.general ||
        redDot != active.redDot ||
        scope2x != active.scope2x ||
        scope4x != active.scope4x ||
        sniperScope != active.sniperScope ||
        freeLook != active.freeLook ||
        dpi != active.recommendedDpi ||
        fireSize != active.fireButtonSize ||
        selectedStyle.name != active.playStyle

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
                    title = "Headshot Optimizer",
                    subtitle = "Editing: ${active.name} (${active.deviceName})",
                    badge = if (hasUnsavedEdits) "UNSAVED" else "SAVED"
                )
            }

            // 1. PLAYSTYLE RECOMMENDATION SELECTOR
            item {
                TacticalCard(highlighted = true) {
                    Text(
                        text = "HEADSHOT CALIBRATION MODE",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayStyle.entries.forEach { style ->
                            val isSelected = selectedStyle == style
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStyle = style },
                                label = { Text(style.displayName) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Filled.Check, contentDescription = null) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    selectedLeadingIconColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                ),
                                modifier = Modifier.testTag("style_chip_${style.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = recommendation.dragGuidance,
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                general = recommendation.general
                                redDot = recommendation.redDot
                                scope2x = recommendation.scope2x
                                scope4x = recommendation.scope4x
                                sniperScope = recommendation.sniperScope
                                freeLook = recommendation.freeLook
                                dpi = recommendation.recommendedDpi
                                fireSize = recommendation.fireButtonSize
                            },
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("load_recommended_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = NeonRedGlow)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview Recommended", color = TacticalWhite)
                        }
                        Button(
                            onClick = { onApplyStyleRecommendation(selectedStyle) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("apply_recommended_btn")
                        ) {
                            Text("Auto-Apply & Save")
                        }
                    }
                }
            }

            // 2. SENSITIVITY SLIDERS (0..200)
            item {
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FREE FIRE MAX SENSITIVITY (0–200)",
                            style = MaterialTheme.typography.labelLarge,
                            color = TacticalWhite
                        )
                        StatusBadge(text = "RN10 TUNED", accentColor = TelemetryEmerald)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    SensitivitySliderRow(
                        label = "General Sensitivity",
                        hint = "Camera pan & 180° flick speed (Recommended: ${recommendation.general})",
                        value = general,
                        valueRange = 0..200,
                        testTagPrefix = "sens_general",
                        onValueChange = { general = it }
                    )
                    SensitivitySliderRow(
                        label = "Red Dot Sensitivity",
                        hint = "Close-range chest-to-head lock (Recommended: ${recommendation.redDot})",
                        value = redDot,
                        valueRange = 0..200,
                        testTagPrefix = "sens_red_dot",
                        onValueChange = { redDot = it }
                    )
                    SensitivitySliderRow(
                        label = "2X Scope Sensitivity",
                        hint = "Mid-range AR & SMG drag headshots (Recommended: ${recommendation.scope2x})",
                        value = scope2x,
                        valueRange = 0..200,
                        testTagPrefix = "sens_2x",
                        onValueChange = { scope2x = it }
                    )
                    SensitivitySliderRow(
                        label = "4X Scope Sensitivity",
                        hint = "Long-range tap & marksman stability (Recommended: ${recommendation.scope4x})",
                        value = scope4x,
                        valueRange = 0..200,
                        testTagPrefix = "sens_4x",
                        onValueChange = { scope4x = it }
                    )
                    SensitivitySliderRow(
                        label = "Sniper Scope Sensitivity",
                        hint = "AWM / M82B / Kar98K scope tracking (Recommended: ${recommendation.sniperScope})",
                        value = sniperScope,
                        valueRange = 0..200,
                        testTagPrefix = "sens_sniper",
                        onValueChange = { sniperScope = it }
                    )
                    SensitivitySliderRow(
                        label = "Free Look Sensitivity",
                        hint = "Eye-button sprint awareness (Recommended: ${recommendation.freeLook})",
                        value = freeLook,
                        valueRange = 0..200,
                        testTagPrefix = "sens_free_look",
                        onValueChange = { freeLook = it }
                    )
                }
            }

            // 3. CUSTOM DPI GUIDANCE & FIRE BUTTON SIZE
            item {
                TacticalCard {
                    Text(
                        text = "DPI & FIRE BUTTON ERGONOMICS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Redmi Note 10 stock Smallest Width is 392 dp. Raising Developer Options → Smallest Width to 520–600 dp boosts drag precision safely without root.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SensitivitySliderRow(
                        label = "Target DPI (Smallest Width)",
                        hint = "Recommended for ${selectedStyle.displayName}: ${recommendation.recommendedDpi} dp",
                        value = dpi,
                        valueRange = 360..800,
                        unitSuffix = " dp",
                        testTagPrefix = "sens_dpi",
                        onValueChange = { dpi = it }
                    )
                    SensitivitySliderRow(
                        label = "Fire Button Size",
                        hint = "Sweet spot for ${selectedStyle.displayName}: ${selectedStyle.fireSizeHint}",
                        value = fireSize,
                        valueRange = 20..85,
                        unitSuffix = "%",
                        testTagPrefix = "sens_fire_btn",
                        onValueChange = { fireSize = it }
                    )
                }
            }

            // 4. SAVE ACTIONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            onSaveChanges(
                                active.copy(
                                    playStyle = selectedStyle.name,
                                    general = general,
                                    redDot = redDot,
                                    scope2x = scope2x,
                                    scope4x = scope4x,
                                    sniperScope = sniperScope,
                                    freeLook = freeLook,
                                    recommendedDpi = dpi,
                                    fireButtonSize = fireSize
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("save_active_sens_btn")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Profile", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            newProfileName = "${selectedStyle.displayName.split(" ").first()} Custom"
                            showSaveAsDialog = true
                        },
                        border = BorderStroke(1.dp, CrimsonOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("save_as_new_profile_btn")
                    ) {
                        Icon(Icons.Filled.AddCircle, contentDescription = null, tint = TacticalWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save As New", style = MaterialTheme.typography.labelLarge, color = TacticalWhite)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showSaveAsDialog) {
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false },
            containerColor = DarkCrimsonSurface,
            title = {
                Text("Save As New Profile", style = MaterialTheme.typography.headlineMedium, color = TacticalWhite)
            },
            text = {
                Column {
                    Text(
                        "Store this sensitivity and DPI setup as a separate profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newProfileName,
                        onValueChange = { newProfileName = it.take(36) },
                        label = { Text("Profile Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonRed,
                            unfocusedBorderColor = CrimsonOutline,
                            focusedTextColor = TacticalWhite,
                            unfocusedTextColor = TacticalWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_as_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalName = newProfileName.trim().ifBlank { "Custom Profile" }
                        onSaveAsNewProfile(
                            active.copy(
                                id = 0,
                                name = finalName,
                                playStyle = selectedStyle.name,
                                general = general,
                                redDot = redDot,
                                scope2x = scope2x,
                                scope4x = scope4x,
                                sniperScope = sniperScope,
                                freeLook = freeLook,
                                recommendedDpi = dpi,
                                fireButtonSize = fireSize,
                                isPreset = false,
                                isActive = true
                            )
                        )
                        showSaveAsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                    modifier = Modifier.testTag("confirm_save_as_btn")
                ) {
                    Text("Create & Activate")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false }) {
                    Text("Cancel", color = TacticalSilver)
                }
            }
        )
    }
}
