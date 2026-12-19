package com.vicefit.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.R
import com.vicefit.app.data.FitnessCatalog
import com.vicefit.app.model.*
import com.vicefit.app.ui.components.ExerciseFormAnimation
import com.vicefit.app.ui.components.ExercisePhotoHero
import com.vicefit.app.ui.components.GtaStaminaBar
import com.vicefit.app.ui.components.MachineThumbnail
import com.vicefit.app.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun StartLaneScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    initialCategory: WorkoutCategory,
    onSelectExercise: (ExerciseItem) -> Unit,
    onOpenFocus: () -> Unit,
    onOpenGymKit: () -> Unit
) {
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(if (initialCategory == WorkoutCategory.FOCUS) WorkoutCategory.MUSCLE else initialCategory)
    }
    var filterByGym by remember { mutableStateOf(profile.availableEquipment.isNotEmpty()) }

    val todayStr = LocalDate.now().toString()
    val todayIds = remember(logs, todayStr) { logs.filter { it.dateIso == todayStr }.map { it.exerciseId }.toSet() }

    val isCardio = selectedCategory == WorkoutCategory.CARDIO
    val accent = if (isCardio) GtaCardioMint else GtaStrengthPink

    val filteredExercises = remember(selectedCategory, filterByGym, profile.availableEquipment) {
        FitnessCatalog.exercises.filter { ex ->
            ex.category == selectedCategory &&
                (!filterByGym || profile.availableEquipment.isEmpty() || profile.availableEquipment.contains(ex.requiredEquipment))
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp)
    ) {
        // Segmented GTA 6 Mode Selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GtaSubCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CategoryTabPill(
                    label = "Strength",
                    selected = selectedCategory == WorkoutCategory.MUSCLE,
                    accent = GtaStrengthPink,
                    onClick = { selectedCategory = WorkoutCategory.MUSCLE },
                    modifier = Modifier.weight(1f)
                )
                CategoryTabPill(
                    label = "Cardio",
                    selected = selectedCategory == WorkoutCategory.CARDIO,
                    accent = GtaCardioMint,
                    onClick = { selectedCategory = WorkoutCategory.CARDIO },
                    modifier = Modifier.weight(1f)
                )
                CategoryTabPill(
                    label = "Focus",
                    selected = false,
                    accent = GtaFocusLavender,
                    onClick = onOpenFocus,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }

        // Gym filter toggle or prompt to configure Gym & Kit
        item {
            if (profile.availableEquipment.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GtaRowCardBg)
                        .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Only ${profile.selectedGymPreset.ifBlank { "my gym" }} equipment",
                            color = GtaTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${filteredExercises.size} machines ready",
                            color = GtaTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = filterByGym,
                        onCheckedChange = { filterByGym = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GtaAppBg,
                            checkedTrackColor = accent
                        )
                    )
                }
            } else {
                Surface(
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenGymKit() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Select your gym to filter available machines",
                                color = GtaTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = GtaTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Photographic Exercise Cards
        items(filteredExercises, key = { it.id }) { exercise ->
            val lastDone = remember(logs, exercise.id) { logs.firstOrNull { it.exerciseId == exercise.id } }
            val doneToday = todayIds.contains(exercise.id)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectExercise(exercise) },
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (doneToday) accent.copy(alpha = 0.5f) else GtaCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MachineThumbnail(
                        photoRes = exercise.photoRes,
                        contentDescription = exercise.name,
                        category = exercise.category,
                        completedToday = doneToday,
                        modifier = Modifier.size(width = 92.dp, height = 68.dp)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.name,
                            color = GtaTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = exercise.muscleGroup,
                            color = GtaTextSecondary,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        if (lastDone != null) {
                            val lastSummary = if (lastDone.category == WorkoutCategory.CARDIO) {
                                "Last: ${lastDone.durationMinutes}m • ${lastDone.pace?.shortLabel ?: "Tempo"}"
                            } else {
                                "Last: ${lastDone.weightKg}kg × ${lastDone.reps} (${lastDone.sets} sets)"
                            }
                            Text(
                                text = lastSummary,
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "+${(exercise.meterGain * 100).roundToInt()}% ${if (isCardio) "Cardio" else "Strength"} • ${exercise.requiredEquipment}",
                                color = GtaTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "TRAIN",
                            color = GtaAppBg,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTabPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) accent else Color.Transparent,
        shape = RoundedCornerShape(9.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (selected) GtaAppBg else GtaTextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 9.dp)
        )
    }
}

/**
 * Interactive GTA 6 Exercise Screen:
 * - Full-bleed studio gym photograph hero
 * - Interactive Biomechanical Pro Form Visualizer (play/pause + 0.5x/1x/1.5x)
 * - Live Set / Stamina / Rest Timer mode (just like GTA 6's 3-set gym loop!) OR Quick Log mode
 * - Step-by-step form guide & Pro Tip
 */
@Composable
fun ExerciseActionScreen(
    exercise: ExerciseItem,
    profile: UserProfile,
    lastLog: WorkoutLog?,
    onBack: () -> Unit,
    onSetCompletedToast: (Int, Int, Int) -> Unit,
    onCompleteWorkout: (WorkoutLog) -> Unit
) {
    val isCardio = exercise.category == WorkoutCategory.CARDIO
    val accent = if (isCardio) GtaCardioMint else GtaStrengthPink

    var isLiveMode by remember(exercise.id) { mutableStateOf(true) }
    var durationMinutes by remember(exercise.id) { mutableIntStateOf(lastLog?.durationMinutes ?: 20) }
    var selectedPace by remember(exercise.id) { mutableStateOf(lastLog?.pace ?: CardioPace.MEDIUM) }
    var weightKgText by remember(exercise.id) {
        val initW = lastLog?.weightKg?.takeIf { it > 0 } ?: exercise.defaultWeightKg
        mutableStateOf(if (initW == 0.0) "0" else initW.toString().removeSuffix(".0"))
    }
    var reps by remember(exercise.id) { mutableIntStateOf(lastLog?.reps?.takeIf { it > 0 } ?: exercise.defaultReps) }
    var sets by remember(exercise.id) { mutableIntStateOf(lastLog?.sets?.takeIf { it > 0 } ?: exercise.defaultSets) }

    // Live interactive GTA 6 session state
    var completedSets by remember(exercise.id) { mutableIntStateOf(0) }
    var stamina by remember(exercise.id) { mutableFloatStateOf(1.0f) }
    var restSecondsLeft by remember(exercise.id) { mutableIntStateOf(0) }
    var cardioActive by remember(exercise.id) { mutableStateOf(false) }
    var cardioElapsedSec by remember(exercise.id) { mutableIntStateOf(0) }

    // Rest timer & stamina recovery loop
    LaunchedEffect(restSecondsLeft) {
        if (restSecondsLeft > 0) {
            delay(1000L)
            restSecondsLeft -= 1
            stamina = (stamina + 0.035f).coerceAtMost(1.0f)
        }
    }

    // Live cardio stopwatch & gentle stamina drain loop
    LaunchedEffect(cardioActive) {
        while (cardioActive) {
            delay(1000L)
            cardioElapsedSec += 1
            stamina = (stamina - 0.004f).coerceAtLeast(0.18f)
        }
    }

    val parsedWeight = weightKgText.toDoubleOrNull() ?: 0.0
    val effectiveDuration = if (isCardio && cardioElapsedSec >= 60) {
        (cardioElapsedSec / 60).coerceAtLeast(1)
    } else {
        durationMinutes
    }
    val estimatedCalories = FitnessCatalog.estimateCalories(
        exercise = exercise,
        profile = profile,
        durationMinutes = effectiveDuration,
        pace = selectedPace,
        weightKg = parsedWeight,
        reps = reps,
        sets = sets
    )
    val postWorkoutWeight = FitnessCatalog.estimatePostWorkoutWeight(
        profile = profile,
        caloriesBurned = estimatedCalories,
        durationMinutes = effectiveDuration,
        isCardio = isCardio
    )

    fun submitLog(isFull: Boolean, actualSets: Int = sets) {
        val ratio = if (isFull || sets <= 0) 1f else (actualSets.toFloat() / sets.toFloat()).coerceIn(0.25f, 0.9f)
        val cal = (estimatedCalories * ratio).roundToInt().coerceAtLeast(5)
        onCompleteWorkout(
            WorkoutLog(
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                category = exercise.category,
                durationMinutes = effectiveDuration,
                pace = if (isCardio) selectedPace else null,
                weightKg = parsedWeight,
                reps = reps,
                sets = actualSets,
                caloriesBurned = cal,
                estimatedPostWeightKg = FitnessCatalog.estimatePostWorkoutWeight(profile, cal, effectiveDuration, isCardio),
                meterGainEarned = exercise.meterGain * ratio,
                isFullCompletion = isFull
            )
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 22.dp)
    ) {
        // Real Full-Bleed Photographic Hero with Back Button
        item {
            Box {
                ExercisePhotoHero(
                    photoRes = exercise.photoRes,
                    title = exercise.name,
                    subtitle = "${exercise.muscleGroup} • ${exercise.requiredEquipment}",
                    badgeText = if (isCardio) "CARDIO" else "STRENGTH",
                    accentColor = accent
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GtaAppBg.copy(alpha = 0.78f))
                        .border(1.dp, GtaCardBorderBright, CircleShape)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GtaTextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Biomechanical Form Animation
        item {
            ExerciseFormAnimation(exercise = exercise)
        }

        // Mode Switcher: Live Session vs Quick Log
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GtaSubCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CategoryTabPill(
                    label = if (isCardio) "Live Timer Mode" else "Live Set Mode",
                    selected = isLiveMode,
                    accent = accent,
                    onClick = { isLiveMode = true },
                    modifier = Modifier.weight(1f)
                )
                CategoryTabPill(
                    label = "Quick Instant Log",
                    selected = !isLiveMode,
                    accent = accent,
                    onClick = { isLiveMode = false },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // LIVE INTERACTIVE GTA 6 SESSION PANEL
        if (isLiveMode) {
            item {
                Surface(
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GtaStaminaBar(stamina = stamina)

                        if (!isCardio) {
                            // Strength Interactive Set Ring (GTA 6 3-set gym loop!)
                            val setProgress = (completedSets.toFloat() / sets.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                            val animSetSweep by animateFloatAsState(
                                targetValue = setProgress,
                                animationSpec = tween(550, easing = FastOutSlowInEasing),
                                label = "live_set_ring"
                            )

                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = restSecondsLeft == 0) {
                                        val nextSet = completedSets + 1
                                        completedSets = nextSet
                                        stamina = (stamina - 0.30f).coerceAtLeast(0.15f)
                                        val pctPerSet = ((exercise.meterGain * 100f) / sets.coerceAtLeast(1)).roundToInt().coerceAtLeast(8)
                                        onSetCompletedToast(nextSet, sets, pctPerSet)
                                        if (nextSet >= sets) {
                                            submitLog(isFull = true, actualSets = sets)
                                        } else {
                                            restSecondsLeft = 45
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                    val stroke = 9.dp.toPx()
                                    drawArc(
                                        color = GtaRingTrack,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = if (restSecondsLeft > 0) GtaGoldAccent else accent,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animSetSweep.coerceAtLeast(0.06f),
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (restSecondsLeft > 0) {
                                        Text("REST", color = GtaGoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        Text("${restSecondsLeft}s", color = GtaTextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Black)
                                        Text("Refilling stamina", color = GtaTextSecondary, fontSize = 10.sp)
                                    } else {
                                        Text("SET ${completedSets + 1} / $sets", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                        Text("TAP DONE", color = GtaTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                        Text("$reps reps • ${weightKgText.ifBlank { "0" }}kg", color = GtaTextSecondary, fontSize = 11.sp)
                                    }
                                }
                            }

                            if (restSecondsLeft > 0) {
                                OutlinedButton(
                                    onClick = {
                                        restSecondsLeft = 0
                                        stamina = 1.0f
                                    },
                                    border = BorderStroke(1.dp, GtaGoldAccent.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("SKIP REST & REFILL STAMINA", color = GtaGoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (completedSets > 0 && completedSets < sets) {
                                TextButton(onClick = { submitLog(isFull = false, actualSets = completedSets) }) {
                                    Text(
                                        text = "Finish early ($completedSets/$sets sets — partial gains)",
                                        color = GtaTiredRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        } else {
                            // Live Cardio Program Ring (GTA 6 Cardio Program % Meter)
                            val targetSec = (durationMinutes * 60).coerceAtLeast(60)
                            val prog = (cardioElapsedSec.toFloat() / targetSec.toFloat()).coerceIn(0f, 1f)
                            val mins = cardioElapsedSec / 60
                            val secs = cardioElapsedSec % 60

                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(CircleShape)
                                    .clickable { cardioActive = !cardioActive },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                    val stroke = 9.dp.toPx()
                                    drawArc(
                                        color = GtaRingTrack,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = GtaCardioMint,
                                        startAngle = -90f,
                                        sweepAngle = 360f * prog.coerceAtLeast(0.05f),
                                        useCenter = false,
                                        style = Stroke(stroke, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (cardioActive) "RUNNING" else "TAP START",
                                        color = GtaCardioMint,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = String.format("%02d:%02d", mins, secs),
                                        color = GtaTextPrimary,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        text = "Program ${(prog * 100).toInt()}%",
                                        color = GtaTextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { cardioActive = !cardioActive },
                                    border = BorderStroke(1.dp, GtaCardioMint),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (cardioActive) "PAUSE" else "START", color = GtaCardioMint, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        cardioActive = false
                                        submitLog(isFull = true)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GtaCardioMint),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("FINISH", color = GtaAppBg, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }
        }

        // WORKOUT PARAMETERS CARD
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "WORKOUT PARAMETERS",
                        color = accent,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    )

                    if (isCardio) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Target Duration", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("$durationMinutes mins", color = GtaCardioMint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Slider(
                            value = durationMinutes.toFloat(),
                            onValueChange = { durationMinutes = it.toInt().coerceAtLeast(5) },
                            valueRange = 5f..90f,
                            colors = SliderDefaults.colors(thumbColor = GtaCardioMint, activeTrackColor = GtaCardioMint)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CardioPace.entries.forEach { pace ->
                                val isSel = selectedPace == pace
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedPace = pace },
                                    color = if (isSel) GtaCardioMint.copy(alpha = 0.18f) else GtaSubCardBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSel) GtaCardioMint else GtaCardBorder)
                                ) {
                                    Text(
                                        text = pace.shortLabel,
                                        color = if (isSel) GtaCardioMint else GtaTextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = weightKgText,
                            onValueChange = { weightKgText = it },
                            label = { Text("Load Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Reps per set: $reps", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StepAdjustButton("-1") { if (reps > 1) reps-- }
                                StepAdjustButton("+1") { reps++ }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Target sets: $sets", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StepAdjustButton("-1") { if (sets > 1) sets-- }
                                StepAdjustButton("+1") { sets++ }
                            }
                        }
                    }
                }
            }
        }

        // LIVE CALORIE & POST-WORKOUT WEIGHT PROJECTION
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("EST. CALORIES", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$estimatedCalories kcal", color = GtaGoldAccent, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("POST-WORKOUT WT", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$postWorkoutWeight kg", color = GtaCardioMint, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // INSTANT COMPLETE CTA (Always accessible for fast gym logging)
        item {
            Button(
                onClick = { submitLog(isFull = true, actualSets = sets) },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GtaAppBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMPLETE WORKOUT",
                    color = GtaAppBg,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    letterSpacing = 0.6.sp
                )
            }
        }

        // FORM STEPS & PRO TIP
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "HOW TO DO IT PROPERLY",
                        color = accent,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    exercise.howToSteps.forEachIndexed { idx, step ->
                        Row(
                            modifier = Modifier.padding(bottom = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${idx + 1}.",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = step,
                                color = GtaTextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = GtaGoldAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GtaGoldAccent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "PRO TIP: ${exercise.proTip}",
                            color = GtaGoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepAdjustButton(label: String, onClick: () -> Unit) {
    Surface(
        color = GtaSubCardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GtaCardBorderBright),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = label,
            color = GtaTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

/**
 * Authentic GTA 6 Solo Meditation & Focus Training Screen with twilight Miami backdrop
 * and animated concentric 4-4-4-4 box-breathing orb.
 */
@Composable
fun FocusSessionScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onCompleteFocus: (Int) -> Unit
) {
    var selectedMinutes by remember { mutableIntStateOf(3) }
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }

    val totalSec = selectedMinutes * 60

    LaunchedEffect(isRunning) {
        while (isRunning && elapsedSec < totalSec) {
            delay(1000L)
            elapsedSec += 1
        }
        if (isRunning && elapsedSec >= totalSec) {
            isRunning = false
            onCompleteFocus(selectedMinutes)
        }
    }

    // 16-second Box Breathing cycle: 4s inhale, 4s hold, 4s exhale, 4s hold
    val cycleSec = elapsedSec % 16
    val (breathLabel, targetScale) = when {
        !isRunning -> "READY TO FOCUS" to 0.62f
        cycleSec < 4 -> "INHALE SLOWLY" to 1.0f
        cycleSec < 8 -> "HOLD BREATH" to 1.0f
        cycleSec < 12 -> "EXHALE SMOOTHLY" to 0.56f
        else -> "HOLD EMPTY" to 0.56f
    }

    val animOrbScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = if (isRunning) 3500 else 600, easing = FastOutSlowInEasing),
        label = "breath_orb"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Real twilight Vice City ocean-palm dusk atmosphere
        Image(
            painter = painterResource(id = R.drawable.photo_focus_calm),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(GtaAppBg.copy(alpha = 0.65f), GtaAppBg.copy(alpha = 0.92f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GtaFocusLavender)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Focus & Meditation", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Level ${profile.focusLevel}/4 • Box Breathing", color = GtaFocusLavender, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            // Animated Breathing Concentric Orb
            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxR = size.minDimension / 2f
                    drawCircle(
                        color = GtaFocusLavender.copy(alpha = 0.10f),
                        radius = maxR * animOrbScale
                    )
                    drawCircle(
                        color = GtaFocusLavender.copy(alpha = 0.20f),
                        radius = maxR * animOrbScale * 0.78f
                    )
                    drawCircle(
                        color = GtaFocusLavender.copy(alpha = 0.85f),
                        radius = maxR * animOrbScale * 0.62f,
                        style = Stroke(width = 4.dp.toPx())
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = breathLabel,
                        color = GtaFocusLavender,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val rem = (totalSec - elapsedSec).coerceAtLeast(0)
                    Text(
                        text = String.format("%02d:%02d", rem / 60, rem % 60),
                        color = GtaTextPrimary,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Duration selector
            AnimatedVisibility(visible = !isRunning) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    listOf(1, 3, 5).forEach { m ->
                        val sel = selectedMinutes == m
                        Surface(
                            color = if (sel) GtaFocusLavender else GtaRowCardBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (sel) GtaFocusLavender else GtaCardBorder),
                            modifier = Modifier.clickable {
                                selectedMinutes = m
                                elapsedSec = 0
                            }
                        ) {
                            Text(
                                text = "$m MIN",
                                color = if (sel) GtaAppBg else GtaTextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { isRunning = !isRunning },
                colors = ButtonDefaults.buttonColors(containerColor = GtaFocusLavender),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.SelfImprovement,
                    contentDescription = null,
                    tint = GtaAppBg
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRunning) "PAUSE SESSION" else "START FOCUS SESSION",
                    color = GtaAppBg,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = { onCompleteFocus(selectedMinutes) }) {
                Text(
                    text = "Complete & Claim Focus XP Now",
                    color = GtaTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
