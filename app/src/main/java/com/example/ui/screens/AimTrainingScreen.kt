package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.AimDrillType
import com.example.ui.PanelUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonHighest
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
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class ReflexPhase { IDLE, WAITING, GO }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AimTrainingScreen(
    uiState: PanelUiState,
    onSaveSession: (
        drillType: AimDrillType,
        hits: Int,
        attempts: Int,
        headshots: Int,
        avgReactionMs: Int,
        bestReactionMs: Int,
        score: Int
    ) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var selectedDrill by remember { mutableStateOf(AimDrillType.ONE_TAP) }
    var isRunning by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableIntStateOf(selectedDrill.targetDurationSec) }

    var hits by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var headshots by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    val reactionSamples = remember { mutableStateListOf<Int>() }
    var feedbackBanner by remember { mutableStateOf("Select a drill and press Start to calibrate aim.") }

    // Arena target coordinates normalized 0f..1f
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.42f) }
    var targetVelX by remember { mutableFloatStateOf(0.008f) }
    var targetVelY by remember { mutableFloatStateOf(0.004f) }
    var targetSpawnMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var arenaSize by remember { mutableStateOf(IntSize(1, 1)) }

    // Drag Aim specific state
    var dragOrigin by remember { mutableStateOf<Offset?>(null) }
    var dragCurrent by remember { mutableStateOf<Offset?>(null) }
    var dragStartedOnChest by remember { mutableStateOf(false) }

    // Reflex specific state
    var reflexPhase by remember { mutableStateOf(ReflexPhase.IDLE) }

    fun spawnTarget() {
        targetX = Random.nextFloat() * 0.68f + 0.16f
        targetY = if (selectedDrill == AimDrillType.DRAG_AIM) {
            Random.nextFloat() * 0.25f + 0.22f
        } else {
            Random.nextFloat() * 0.62f + 0.18f
        }
        targetVelX = (if (Random.nextBoolean()) 1f else -1f) * (0.007f + Random.nextFloat() * 0.007f)
        targetVelY = (if (Random.nextBoolean()) 1f else -1f) * (0.003f + Random.nextFloat() * 0.004f)
        targetSpawnMs = System.currentTimeMillis()
    }

    fun finishDrill() {
        if (!isRunning) return
        isRunning = false
        reflexPhase = ReflexPhase.IDLE
        val avgMs = if (reactionSamples.isNotEmpty()) reactionSamples.average().roundToInt() else 0
        val bestMs = reactionSamples.minOrNull() ?: 0
        if (attempts > 0) {
            onSaveSession(
                selectedDrill,
                hits,
                attempts,
                headshots,
                avgMs,
                bestMs,
                score
            )
            val acc = ((hits * 100f) / attempts).roundToInt()
            feedbackBanner = "Complete! $hits/$attempts hits ($acc% acc) • $headshots headshots • $score pts"
        } else {
            feedbackBanner = "Drill ended with 0 attempts."
        }
    }

    fun startDrill() {
        hits = 0
        attempts = 0
        headshots = 0
        score = 0
        reactionSamples.clear()
        timeRemaining = selectedDrill.targetDurationSec
        dragOrigin = null
        dragCurrent = null
        isRunning = true
        feedbackBanner = when (selectedDrill) {
            AimDrillType.ONE_TAP -> "Tap the red inner head-core fast!"
            AimDrillType.DRAG_AIM -> "Touch the chest circle and drag UP into the head target!"
            AimDrillType.MOVING_TARGET -> "Track the strafing target and tap the head!"
            AimDrillType.REACTION_TIME -> "Wait for CRIMSON FLASH, then tap immediately!"
        }
        if (selectedDrill == AimDrillType.REACTION_TIME) {
            reflexPhase = ReflexPhase.WAITING
        } else {
            spawnTarget()
        }
    }

    // Countdown timer
    LaunchedEffect(isRunning, selectedDrill) {
        if (isRunning) {
            while (timeRemaining > 0 && isRunning) {
                delay(1000L)
                timeRemaining -= 1
            }
            if (isRunning) {
                finishDrill()
            }
        }
    }

    // Moving target animation loop (~60fps)
    LaunchedEffect(isRunning, selectedDrill) {
        if (isRunning && selectedDrill == AimDrillType.MOVING_TARGET) {
            while (isRunning) {
                delay(16L)
                var nextX = targetX + targetVelX
                var nextY = targetY + targetVelY
                if (nextX < 0.14f || nextX > 0.86f) {
                    targetVelX = -targetVelX
                    nextX = nextX.coerceIn(0.14f, 0.86f)
                }
                if (nextY < 0.18f || nextY > 0.82f) {
                    targetVelY = -targetVelY
                    nextY = nextY.coerceIn(0.18f, 0.82f)
                }
                targetX = nextX
                targetY = nextY
            }
        }
    }

    // Reflex burst random trigger loop
    LaunchedEffect(isRunning, selectedDrill, reflexPhase) {
        if (isRunning && selectedDrill == AimDrillType.REACTION_TIME && reflexPhase == ReflexPhase.WAITING) {
            val waitMs = Random.nextLong(850L, 2200L)
            delay(waitMs)
            if (isRunning && reflexPhase == ReflexPhase.WAITING) {
                spawnTarget()
                reflexPhase = ReflexPhase.GO
            }
        }
    }

    val totalSessions = uiState.aimSessions.size
    val avgAccuracy = if (totalSessions > 0) {
        uiState.aimSessions.map { it.accuracyPercent }.average().roundToInt()
    } else 0
    val bestReaction = uiState.aimSessions.filter { it.bestReactionMs > 0 }.minOfOrNull { it.bestReactionMs } ?: 0
    val totalHeadshots = uiState.aimSessions.sumOf { it.headshots }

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
                    title = "Aim Training Lab",
                    subtitle = selectedDrill.description,
                    badge = if (isRunning) "${timeRemaining}S" else "READY"
                )
            }

            // 1. DRILL SELECTOR
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AimDrillType.entries.forEach { drill ->
                        val selected = selectedDrill == drill
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (!isRunning) {
                                    selectedDrill = drill
                                    timeRemaining = drill.targetDurationSec
                                    feedbackBanner = drill.description
                                }
                            },
                            label = { Text(drill.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonRed,
                                selectedLabelColor = TacticalWhite,
                                containerColor = CarbonHighest,
                                labelColor = TacticalSilver
                            ),
                            modifier = Modifier.testTag("drill_chip_${drill.name.lowercase()}")
                        )
                    }
                }
            }

            // 2. LIVE TELEMETRY BAR
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val liveAcc = if (attempts > 0) ((hits * 100f) / attempts).roundToInt() else 0
                    val liveAvgMs = if (reactionSamples.isNotEmpty()) reactionSamples.average().roundToInt() else 0
                    StatTile("SCORE", "$score", Modifier.weight(1f))
                    StatTile("ACCURACY", "$liveAcc%", Modifier.weight(1f))
                    StatTile("HEADSHOTS", "$headshots", Modifier.weight(1f))
                    StatTile("REACT", if (liveAvgMs > 0) "${liveAvgMs}ms" else "--", Modifier.weight(1f))
                }
            }

            // 3. INTERACTIVE TRAINING ARENA CANVAS
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.5.dp,
                        if (isRunning) NeonRed else CrimsonOutline
                    ),
                    color = ObsidianBlack,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(310.dp)
                                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(DarkCrimsonSurface.copy(alpha = 0.4f), ObsidianBlack)
                                    )
                                )
                                .onSizeChanged { arenaSize = it }
                                .pointerInput(isRunning, selectedDrill, targetX, targetY, reflexPhase) {
                                    if (!isRunning) return@pointerInput
                                    if (selectedDrill == AimDrillType.DRAG_AIM) {
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                dragOrigin = startOffset
                                                dragCurrent = startOffset
                                                val w = arenaSize.width.toFloat().coerceAtLeast(1f)
                                                val h = arenaSize.height.toFloat().coerceAtLeast(1f)
                                                val chestCenter = Offset(targetX * w, (targetY + 0.24f) * h)
                                                dragStartedOnChest = hypot(
                                                    startOffset.x - chestCenter.x,
                                                    startOffset.y - chestCenter.y
                                                ) <= 64.dp.toPx()
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                dragCurrent = change.position
                                            },
                                            onDragEnd = {
                                                val w = arenaSize.width.toFloat().coerceAtLeast(1f)
                                                val h = arenaSize.height.toFloat().coerceAtLeast(1f)
                                                val headCenter = Offset(targetX * w, targetY * h)
                                                val endPos = dragCurrent ?: dragOrigin
                                                attempts += 1
                                                if (endPos != null && dragStartedOnChest) {
                                                    val distToHead = hypot(
                                                        endPos.x - headCenter.x,
                                                        endPos.y - headCenter.y
                                                    )
                                                    val reaction = (System.currentTimeMillis() - targetSpawnMs).toInt().coerceAtLeast(60)
                                                    if (distToHead <= 46.dp.toPx()) {
                                                        hits += 1
                                                        headshots += 1
                                                        score += 180
                                                        reactionSamples.add(reaction)
                                                        if (uiState.settings.hapticFeedback) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        }
                                                        feedbackBanner = "DRAG HEADSHOT LOCK! (${reaction}ms)"
                                                        spawnTarget()
                                                    } else if (endPos.y < (dragOrigin?.y ?: endPos.y) - 30f && distToHead <= 82.dp.toPx()) {
                                                        hits += 1
                                                        score += 80
                                                        reactionSamples.add(reaction)
                                                        feedbackBanner = "Body/Neck Drag Hit (+80)"
                                                        spawnTarget()
                                                    } else {
                                                        feedbackBanner = "Overshot/Undershot — drag straight from chest to head!"
                                                    }
                                                } else {
                                                    feedbackBanner = "Start drag inside the lower CHEST anchor ring!"
                                                }
                                                dragOrigin = null
                                                dragCurrent = null
                                                dragStartedOnChest = false
                                            }
                                        )
                                    } else {
                                        detectTapGestures { tapOffset ->
                                            val w = arenaSize.width.toFloat().coerceAtLeast(1f)
                                            val h = arenaSize.height.toFloat().coerceAtLeast(1f)
                                            if (selectedDrill == AimDrillType.REACTION_TIME) {
                                                if (reflexPhase == ReflexPhase.WAITING) {
                                                    attempts += 1
                                                    feedbackBanner = "TOO EARLY! Wait for the red flash."
                                                    return@detectTapGestures
                                                } else if (reflexPhase == ReflexPhase.GO) {
                                                    val reaction = (System.currentTimeMillis() - targetSpawnMs).toInt().coerceAtLeast(50)
                                                    val headCenter = Offset(targetX * w, targetY * h)
                                                    val dist = hypot(tapOffset.x - headCenter.x, tapOffset.y - headCenter.y)
                                                    attempts += 1
                                                    if (dist <= 52.dp.toPx()) {
                                                        hits += 1
                                                        headshots += 1
                                                        score += (350 - (reaction / 4)).coerceIn(80, 300)
                                                        reactionSamples.add(reaction)
                                                        if (uiState.settings.hapticFeedback) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        }
                                                        feedbackBanner = "REFLEX HEADSHOT: ${reaction}ms!"
                                                    } else {
                                                        feedbackBanner = "Missed target (${reaction}ms) — aim at the crimson flash"
                                                    }
                                                    reflexPhase = ReflexPhase.WAITING
                                                    return@detectTapGestures
                                                }
                                            }

                                            // ONE_TAP or MOVING_TARGET
                                            val headCenter = Offset(targetX * w, targetY * h)
                                            val dist = hypot(tapOffset.x - headCenter.x, tapOffset.y - headCenter.y)
                                            val reaction = (System.currentTimeMillis() - targetSpawnMs).toInt().coerceAtLeast(50)
                                            attempts += 1
                                            val headRadiusPx = 22.dp.toPx()
                                            val outerRadiusPx = 44.dp.toPx()

                                            when {
                                                dist <= headRadiusPx -> {
                                                    hits += 1
                                                    headshots += 1
                                                    score += 150
                                                    reactionSamples.add(reaction)
                                                    if (uiState.settings.hapticFeedback) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    }
                                                    feedbackBanner = "ONE-TAP HEADSHOT! (${reaction}ms)"
                                                    spawnTarget()
                                                }
                                                dist <= outerRadiusPx -> {
                                                    hits += 1
                                                    score += 75
                                                    reactionSamples.add(reaction)
                                                    feedbackBanner = "Outer Ring Hit (+75) — tighten to center!"
                                                    spawnTarget()
                                                }
                                                else -> {
                                                    feedbackBanner = "Miss! Reset crosshair and tap the core."
                                                }
                                            }
                                        }
                                    }
                                }
                                .testTag("aim_arena_canvas")
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Tactical grid lines
                                val step = 44.dp.toPx()
                                var gx = step
                                while (gx < size.width) {
                                    drawLine(
                                        color = CrimsonOutline.copy(alpha = 0.28f),
                                        start = Offset(gx, 0f),
                                        end = Offset(gx, size.height),
                                        strokeWidth = 1f
                                    )
                                    gx += step
                                }
                                var gy = step
                                while (gy < size.height) {
                                    drawLine(
                                        color = CrimsonOutline.copy(alpha = 0.28f),
                                        start = Offset(0f, gy),
                                        end = Offset(size.width, gy),
                                        strokeWidth = 1f
                                    )
                                    gy += step
                                }

                                if (isRunning) {
                                    val showTarget = selectedDrill != AimDrillType.REACTION_TIME ||
                                        reflexPhase == ReflexPhase.GO

                                    if (showTarget) {
                                        val headCenter = Offset(targetX * size.width, targetY * size.height)

                                        if (selectedDrill == AimDrillType.DRAG_AIM) {
                                            val chestCenter = Offset(
                                                targetX * size.width,
                                                (targetY + 0.24f) * size.height
                                            )
                                            // Drag path guide
                                            drawLine(
                                                color = TacticalSilver.copy(alpha = 0.5f),
                                                start = chestCenter,
                                                end = headCenter,
                                                strokeWidth = 3f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                                            )
                                            // Chest anchor ring
                                            drawCircle(
                                                color = TelemetryAmber.copy(alpha = 0.25f),
                                                radius = 30.dp.toPx(),
                                                center = chestCenter
                                            )
                                            drawCircle(
                                                color = TelemetryAmber,
                                                radius = 30.dp.toPx(),
                                                center = chestCenter,
                                                style = Stroke(width = 3.dp.toPx())
                                            )
                                        }

                                        // Outer target zone
                                        drawCircle(
                                            color = NeonRed.copy(alpha = 0.16f),
                                            radius = 40.dp.toPx(),
                                            center = headCenter
                                        )
                                        drawCircle(
                                            color = TacticalWhite.copy(alpha = 0.65f),
                                            radius = 40.dp.toPx(),
                                            center = headCenter,
                                            style = Stroke(width = 2.dp.toPx())
                                        )
                                        // Inner crimson headshot core
                                        drawCircle(
                                            color = NeonRed,
                                            radius = 18.dp.toPx(),
                                            center = headCenter
                                        )
                                        drawCircle(
                                            color = TacticalWhite,
                                            radius = 5.dp.toPx(),
                                            center = headCenter
                                        )
                                    }

                                    // Live drag trace
                                    val orig = dragOrigin
                                    val curr = dragCurrent
                                    if (orig != null && curr != null) {
                                        drawLine(
                                            color = TelemetryEmerald,
                                            start = orig,
                                            end = curr,
                                            strokeWidth = 4.dp.toPx(),
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }

                            if (!isRunning) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = selectedDrill.displayName.uppercase(),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = TacticalWhite
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tap Start Drill below to begin ${selectedDrill.targetDurationSec}s session",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TacticalSilver
                                    )
                                }
                            } else if (selectedDrill == AimDrillType.REACTION_TIME && reflexPhase == ReflexPhase.WAITING) {
                                Text(
                                    text = "HOLD... WAIT FOR FLASH",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TelemetryAmber,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        // Feedback bar & Start/Stop controls
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CarbonElevated)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = feedbackBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = TacticalSilver,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { if (isRunning) finishDrill() else startDrill() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRunning) CarbonHighest else NeonRed
                                ),
                                border = if (isRunning) BorderStroke(1.dp, NeonRed) else null,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("aim_start_stop_btn")
                            ) {
                                Icon(
                                    imageVector = if (isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isRunning) "Stop" else "Start Drill")
                            }
                        }
                    }
                }
            }

            // 4. TRAINING STATISTICS & ACCURACY TREND CHART
            item {
                SectionHeader(
                    title = "Training Telemetry",
                    subtitle = "Personal accuracy & reaction progression"
                )
            }

            item {
                TacticalCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatTile("RUNS", "$totalSessions", Modifier.weight(1f))
                        StatTile("AVG ACC", "$avgAccuracy%", Modifier.weight(1f))
                        StatTile("HEADSHOTS", "$totalHeadshots", Modifier.weight(1f))
                        StatTile("BEST MS", if (bestReaction > 0) "${bestReaction}ms" else "--", Modifier.weight(1f))
                    }
                    if (uiState.aimSessions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACCURACY TREND (LAST ${uiState.aimSessions.take(10).size} DRILLS)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TacticalSilver
                            )
                            IconButton(
                                onClick = onClearHistory,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_aim_history_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = "Clear Aim History",
                                    tint = TacticalMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        AccuracyHistoryBarChart(
                            values = uiState.aimSessions.take(10).reversed().map { it.accuracyPercent }
                        )
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Complete your first aim drill above to unlock your accuracy trend chart and reaction benchmarks.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TacticalMuted
                        )
                    }
                }
            }

            // 5. IMPROVEMENT HISTORY LIST
            if (uiState.aimSessions.isNotEmpty()) {
                item {
                    Text(
                        text = "RECENT SESSIONS",
                        style = MaterialTheme.typography.labelLarge,
                        color = TacticalSilver
                    )
                }
                items(uiState.aimSessions.take(12), key = { it.id }) { session ->
                    val drillName = runCatching {
                        AimDrillType.valueOf(session.drillType).shortLabel
                    }.getOrDefault(session.drillType)
                    val dateStr = remember(session.timestamp) {
                        SimpleDateFormat("MMM d • HH:mm", Locale.getDefault()).format(Date(session.timestamp))
                    }
                    Surface(
                        color = CarbonElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = drillName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TacticalWhite
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusBadge(
                                        text = "${session.headshots} HS",
                                        accentColor = NeonRed
                                    )
                                }
                                Text(
                                    text = "$dateStr • ${session.hits}/${session.attempts} hits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TacticalMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${session.accuracyPercent.roundToInt()}% ACC",
                                    style = MonoTelemetryMedium,
                                    color = TelemetryEmerald
                                )
                                Text(
                                    text = if (session.avgReactionMs > 0) "${session.avgReactionMs} ms • ${session.score} pts" else "${session.score} pts",
                                    style = MonoTelemetrySmall,
                                    color = TacticalSilver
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
private fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = CarbonElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CrimsonOutline.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TacticalMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MonoTelemetryMedium.copy(fontWeight = FontWeight.Bold),
                color = TacticalWhite
            )
        }
    }
}

@Composable
private fun AccuracyHistoryBarChart(values: List<Float>) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(ObsidianBlack, RoundedCornerShape(12.dp))
            .border(1.dp, CrimsonOutline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        if (values.isEmpty()) return@Canvas
        val slotWidth = size.width / values.size.coerceAtLeast(1)
        val barWidth = (slotWidth * 0.58f).coerceAtMost(28.dp.toPx())
        values.forEachIndexed { idx, acc ->
            val ratio = (acc / 100f).coerceIn(0.06f, 1f)
            val barH = size.height * ratio
            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
            val top = size.height - barH
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(NeonRedGlow, Color(0xFF6B0917))),
                topLeft = Offset(left, top),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
    }
}
