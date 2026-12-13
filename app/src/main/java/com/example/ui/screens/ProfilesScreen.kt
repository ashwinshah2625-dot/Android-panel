package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.SensitivityEngine
import com.example.model.CalculatorInput
import com.example.model.PlayStyle
import com.example.model.SensitivityProfile
import com.example.ui.PanelUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonHighest
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.DarkCrimsonSurface
import com.example.ui.theme.MonoTelemetrySmall
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import com.example.ui.theme.TelemetryEmerald
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilesScreen(
    uiState: PanelUiState,
    onActivateProfile: (Long) -> Unit,
    onCreateOrUpdateProfile: (SensitivityProfile, Boolean) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onResetAll: () -> Unit,
    onGenerateBackupJson: suspend () -> String,
    onImportBackupJson: (String, Boolean) -> Unit,
    onEditSensitivityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var editingProfile by remember { mutableStateOf<SensitivityProfile?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onGenerateBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file.")
                }.onSuccess {
                    statusMessage = "Backup exported successfully."
                }.onFailure { err ->
                    statusMessage = "Export failed: ${err.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader().readText()
                    } ?: error("Unable to read selected backup.")
                }.onSuccess { raw ->
                    onImportBackupJson(raw, false)
                    statusMessage = "Backup parsed and imported."
                }.onFailure { err ->
                    statusMessage = "Import failed: ${err.message}"
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = "Profile Vault & Backups",
                    subtitle = "Create, edit, switch, reset, export & import sensitivity configs",
                    badge = "${uiState.profiles.size} SAVED"
                )
            }

            // BACKUP & CREATE BAR
            item {
                TacticalCard(highlighted = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_profile_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Profile")
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, CrimsonOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reset_defaults_btn")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = TacticalWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset All", color = TacticalWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                exportLauncher.launch("headshot_panel_backup_${System.currentTimeMillis() / 1000}.json")
                            },
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("export_backup_btn")
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, tint = NeonRedGlow, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON", color = TacticalWhite)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("import_backup_btn")
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, tint = TelemetryEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import JSON", color = TacticalWhite)
                        }
                    }
                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = TelemetryEmerald
                        )
                    }
                }
            }

            // PROFILE LIST
            items(uiState.profiles, key = { it.id }) { profile ->
                val styleName = runCatching {
                    PlayStyle.valueOf(profile.playStyle).displayName
                }.getOrDefault(profile.playStyle)

                TacticalCard(highlighted = profile.isActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TacticalWhite
                                )
                                if (profile.isActive) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusBadge(text = "ACTIVE", accentColor = TelemetryEmerald)
                                }
                            }
                            Text(
                                text = "${profile.deviceName} (${profile.ramGb} GB) • $styleName",
                                style = MaterialTheme.typography.bodySmall,
                                color = TacticalSilver
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { editingProfile = profile },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("edit_profile_${profile.id}")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit ${profile.name}", tint = TacticalSilver)
                            }
                            if (uiState.profiles.size > 1) {
                                IconButton(
                                    onClick = { onDeleteProfile(profile.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_profile_${profile.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete ${profile.name}", tint = NeonRedGlow)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "GEN ${profile.general}  •  RED ${profile.redDot}  •  2X ${profile.scope2x}  •  4X ${profile.scope4x}  •  SNP ${profile.sniperScope}  •  FREE ${profile.freeLook}",
                        style = MonoTelemetrySmall,
                        color = TacticalWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "DPI ${profile.recommendedDpi} dp  •  Fire Button ${profile.fireButtonSize}%",
                        style = MonoTelemetrySmall,
                        color = NeonRedGlow
                    )
                    if (profile.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = profile.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = TacticalSilver
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!profile.isActive) {
                            Button(
                                onClick = { onActivateProfile(profile.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("activate_profile_${profile.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Activate")
                            }
                        } else {
                            Button(
                                onClick = onEditSensitivityClick,
                                colors = ButtonDefaults.buttonColors(containerColor = CarbonHighest),
                                border = BorderStroke(1.dp, NeonRed.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tune_active_profile_${profile.id}")
                            ) {
                                Text("Open in Optimizer", color = NeonRedGlow)
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showCreateDialog || editingProfile != null) {
        ProfileEditorDialog(
            initial = editingProfile,
            defaultDeviceName = uiState.deviceSnapshot?.hardwareDisplayName?.takeIf { uiState.settings.autoDetectDevice }
                ?: "Redmi Note 10",
            onDismiss = {
                showCreateDialog = false
                editingProfile = null
            },
            onConfirm = { saved ->
                onCreateOrUpdateProfile(saved, editingProfile?.isActive ?: true)
                showCreateDialog = false
                editingProfile = null
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = DarkCrimsonSurface,
            title = { Text("Reset All Profiles?", color = TacticalWhite) },
            text = {
                Text(
                    "This restores the 4 Redmi Note 10 factory presets and resets your custom HUD layout.",
                    color = TacticalSilver
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAll()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                    modifier = Modifier.testTag("confirm_reset_all_btn")
                ) {
                    Text("Restore Defaults")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = TacticalSilver)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileEditorDialog(
    initial: SensitivityProfile?,
    defaultDeviceName: String,
    onDismiss: () -> Unit,
    onConfirm: (SensitivityProfile) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var deviceName by remember { mutableStateOf(initial?.deviceName ?: defaultDeviceName) }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var selectedStyle by remember {
        mutableStateOf(
            initial?.let { runCatching { PlayStyle.valueOf(it.playStyle) }.getOrNull() }
                ?: PlayStyle.ONE_TAP
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkCrimsonSurface,
        title = {
            Text(
                text = if (initial == null) "Create Sensitivity Profile" else "Edit Profile",
                style = MaterialTheme.typography.headlineMedium,
                color = TacticalWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(36) },
                    label = { Text("Profile Name") },
                    placeholder = { Text("e.g. Rush Tournament 6GB") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = CrimsonOutline,
                        focusedTextColor = TacticalWhite,
                        unfocusedTextColor = TacticalWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_dialog_name_input")
                )
                OutlinedTextField(
                    value = deviceName,
                    onValueChange = { deviceName = it.take(32) },
                    label = { Text("Target Device") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = CrimsonOutline,
                        focusedTextColor = TacticalWhite,
                        unfocusedTextColor = TacticalWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Play Style", style = MaterialTheme.typography.labelMedium, color = TacticalSilver)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlayStyle.entries.forEach { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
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
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(120) },
                    label = { Text("Notes (optional)") },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = CrimsonOutline,
                        focusedTextColor = TacticalWhite,
                        unfocusedTextColor = TacticalWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim().ifBlank { "${selectedStyle.displayName} Profile" }
                    val cleanDevice = deviceName.trim().ifBlank { "Redmi Note 10" }
                    val finalProfile = if (initial != null) {
                        initial.copy(
                            name = cleanName,
                            deviceName = cleanDevice,
                            playStyle = selectedStyle.name,
                            notes = notes.trim()
                        )
                    } else {
                        val calc = SensitivityEngine.calculateSensitivity(
                            CalculatorInput(
                                deviceName = cleanDevice,
                                playStyle = selectedStyle
                            )
                        )
                        SensitivityProfile(
                            name = cleanName,
                            deviceName = cleanDevice,
                            ramGb = 6,
                            playStyle = selectedStyle.name,
                            general = calc.general,
                            redDot = calc.redDot,
                            scope2x = calc.scope2x,
                            scope4x = calc.scope4x,
                            sniperScope = calc.sniperScope,
                            freeLook = calc.freeLook,
                            recommendedDpi = calc.recommendedDpi,
                            fireButtonSize = calc.fireButtonSize,
                            notes = notes.trim(),
                            isActive = true
                        )
                    }
                    onConfirm(finalProfile)
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                modifier = Modifier.testTag("profile_dialog_confirm_btn")
            ) {
                Text(if (initial == null) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TacticalSilver)
            }
        }
    )
}
