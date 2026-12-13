package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.HudButtonNode
import com.example.model.HudFingerMode
import com.example.ui.PanelUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SensitivitySliderRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonHighest
import com.example.ui.theme.CrimsonOutline
import com.example.ui.theme.DarkCrimsonSurface
import com.example.ui.theme.MonoTelemetrySmall
import com.example.ui.theme.NeonRed
import com.example.ui.theme.NeonRedGlow
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TacticalMuted
import com.example.ui.theme.TacticalSilver
import com.example.ui.theme.TacticalWhite
import com.example.ui.theme.TelemetryEmerald
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HudOptimizerScreen(
    uiState: PanelUiState,
    onSelectHudMode: (HudFingerMode) -> Unit,
    onMoveHudNode: (nodeId: String, xFraction: Float, yFraction: Float) -> Unit,
    onFireSizeChange: (Int) -> Unit,
    onSaveCustomHud: () -> Unit,
    onResetHud: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMode = uiState.selectedHudMode
    val fireSize = uiState.hudNodes.firstOrNull { it.isPrimaryFire }?.sizePercent
        ?: uiState.activeProfile?.fireButtonSize
        ?: 46
    var selectedNodeId by remember { mutableStateOf("fire") }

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
                    title = "HUD Optimizer",
                    subtitle = "2-Finger, 3-Finger, 4-Finger presets & draggable custom layout",
                    badge = activeMode.badge
                )
            }

            // 1. HUD PRESET SELECTOR
            item {
                TacticalCard(highlighted = true) {
                    Text(
                        text = "CLAW & FINGER PRESETS",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HudFingerMode.entries.forEach { mode ->
                            val selected = activeMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectHudMode(mode) },
                                label = { Text(mode.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonRed,
                                    selectedLabelColor = TacticalWhite,
                                    containerColor = CarbonHighest,
                                    labelColor = TacticalSilver
                                ),
                                modifier = Modifier.testTag("hud_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeMode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TacticalSilver
                    )
                }
            }

            // 2. INTERACTIVE DRAGGABLE HUD SIMULATOR (20:9 LANDSCAPE)
            item {
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = NeonRedGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "INTERACTIVE HUD CANVAS (DRAG BUTTONS)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TacticalWhite
                            )
                        }
                        StatusBadge(text = "20:9 AMOLED", accentColor = TelemetryEmerald)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(ObsidianBlack, DarkCrimsonSurface.copy(alpha = 0.45f), ObsidianBlack)
                                )
                            )
                            .border(1.5.dp, CrimsonOutline, RoundedCornerShape(16.dp))
                            .testTag("hud_interactive_canvas")
                    ) {
                        val density = LocalDensity.current
                        val boxWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                        val boxHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                        // Center crosshair & drag headroom guide
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawLine(
                                color = CrimsonOutline.copy(alpha = 0.4f),
                                start = Offset(size.width / 2f, 0f),
                                end = Offset(size.width / 2f, size.height),
                                strokeWidth = 1.5f
                            )
                            drawLine(
                                color = CrimsonOutline.copy(alpha = 0.4f),
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = 1.5f
                            )
                            drawCircle(
                                color = NeonRed.copy(alpha = 0.45f),
                                radius = 12.dp.toPx(),
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                        }

                        uiState.hudNodes.forEach { node ->
                            val diameterDp = if (node.isPrimaryFire) {
                                (28 + (fireSize * 0.34f)).dp
                            } else {
                                (26 + (node.sizePercent * 0.25f)).dp
                            }
                            val diameterPx = with(density) { diameterDp.toPx() }
                            val centerX = (node.xFraction * boxWidthPx) - (diameterPx / 2f)
                            val centerY = (node.yFraction * boxHeightPx) - (diameterPx / 2f)
                            val isSelected = selectedNodeId == node.id

                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(centerX.roundToInt(), centerY.roundToInt())
                                    }
                                    .size(diameterDp)
                                    .clip(CircleShape)
                                    .background(
                                        if (node.isPrimaryFire) {
                                            NeonRed.copy(alpha = 0.36f)
                                        } else {
                                            CarbonElevated.copy(alpha = 0.85f)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected || node.isPrimaryFire) 2.dp else 1.dp,
                                        color = if (node.isPrimaryFire) NeonRedGlow else if (isSelected) TelemetryEmerald else TacticalSilver,
                                        shape = CircleShape
                                    )
                                    .pointerInput(node.id, boxWidthPx, boxHeightPx) {
                                        detectDragGestures(
                                            onDragStart = { selectedNodeId = node.id },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                val updatedX = node.xFraction + (dragAmount.x / boxWidthPx)
                                                val updatedY = node.yFraction + (dragAmount.y / boxHeightPx)
                                                onMoveHudNode(node.id, updatedX, updatedY)
                                            }
                                        )
                                    }
                                    .testTag("hud_node_${node.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = node.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TacticalWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val selectedNode = uiState.hudNodes.firstOrNull { it.id == selectedNodeId }
                    if (selectedNode != null) {
                        Text(
                            text = "Selected: ${selectedNode.label} (${selectedNode.fingerTag}) • X: ${(selectedNode.xFraction * 100).roundToInt()}%  Y: ${(selectedNode.yFraction * 100).roundToInt()}%",
                            style = MonoTelemetrySmall,
                            color = TelemetryEmerald
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSaveCustomHud,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_custom_hud_btn")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Layout")
                        }
                        OutlinedButton(
                            onClick = onResetHud,
                            border = BorderStroke(1.dp, CrimsonOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("reset_hud_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = TacticalWhite, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Reset", color = TacticalWhite)
                        }
                    }
                }
            }

            // 3. FIRE BUTTON SIZE & PLACEMENT GUIDANCE
            item {
                TacticalCard {
                    Text(
                        text = "FIRE BUTTON SIZE & PLACEMENT",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonRedGlow
                    )
                    SensitivitySliderRow(
                        label = "Primary Fire Button Size",
                        hint = "One-Tap: 42–48% • Drag Headshot: 48–56%",
                        value = fireSize,
                        valueRange = 30..80,
                        unitSuffix = "%",
                        testTagPrefix = "hud_fire_size",
                        onValueChange = onFireSizeChange
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GuidanceBullet(
                        title = "Upward Drag Headroom",
                        body = "Place the Fire button around 68%–75% vertically so your right thumb has at least 2.5 cm of clear vertical swipe space above it for clean headshots."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GuidanceBullet(
                        title = "Gloo Wall & Crouch Synergy",
                        body = "In 3-Finger/4-Finger Claw, assign Gloo Wall and Jump to your left index finger so your right thumb never leaves aiming/dragging during close-range peeks."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GuidanceBullet(
                        title = "Redmi Note 10 Screen Edge Margin",
                        body = "Keep corner buttons at least 10% inward from screen edges to prevent MIUI gesture-navigation edge rejection."
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun GuidanceBullet(title: String, body: String) {
    Surface(
        color = CarbonElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TacticalWhite)
            Spacer(modifier = Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = TacticalSilver)
        }
    }
}
