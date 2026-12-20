package com.vicefit.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.vicefit.app.ui.components.MachineThumbnail
import com.vicefit.app.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    logs: List<WorkoutLog>,
    onDeleteLog: (String) -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val currentMonth = YearMonth.from(selectedDate)
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
    val logsByDate = remember(logs) { logs.groupBy { it.dateIso } }
    val dayLogs = logsByDate[selectedDate.toString()].orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate = selectedDate.minusMonths(1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = GtaCardioMint)
                }
                Text(
                    text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()} ${currentMonth.year}",
                    color = GtaTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = 0.6.sp
                )
                IconButton(onClick = { selectedDate = selectedDate.plusMonths(1) }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = GtaCardioMint)
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                    Text(
                        text = day,
                        color = GtaTextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = currentMonth.atDay(dayNum)
                                val cellLogs = logsByDate[cellDate.toString()].orEmpty()
                                val hasStrength = cellLogs.any { it.category == WorkoutCategory.MUSCLE }
                                val hasCardio = cellLogs.any { it.category == WorkoutCategory.CARDIO }
                                val hasWorkouts = cellLogs.isNotEmpty()
                                val isSelected = cellDate == selectedDate
                                val isToday = cellDate == LocalDate.now()

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isSelected -> GtaStrengthPink
                                                hasWorkouts -> GtaCardElevated
                                                else -> GtaRowCardBg
                                            }
                                        )
                                        .border(
                                            width = if (isToday && !isSelected) 1.5.dp else 1.dp,
                                            color = when {
                                                isSelected -> GtaStrengthPink
                                                isToday -> GtaGoldAccent
                                                hasWorkouts -> GtaCardioMint.copy(alpha = 0.55f)
                                                else -> GtaCardBorder
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedDate = cellDate },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            color = if (isSelected) GtaAppBg else GtaTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (hasWorkouts) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                if (hasStrength) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) GtaAppBg else GtaStrengthPink)
                                                    )
                                                }
                                                if (hasCardio) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) GtaAppBg else GtaCardioMint)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Activity • $selectedDate",
                    color = GtaTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "${dayLogs.sumOf { it.caloriesBurned }} kcal burned",
                    color = GtaGoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        if (dayLogs.isEmpty()) {
            item {
                Surface(
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No workouts logged for this day.",
                        color = GtaTextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }

        items(dayLogs, key = { it.id }) { log ->
            val matchedExercise = FitnessCatalog.exercises.find { it.id == log.exerciseId }
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchedExercise != null) {
                        MachineThumbnail(
                            photoRes = matchedExercise.photoRes,
                            contentDescription = log.exerciseName,
                            category = log.category,
                            modifier = Modifier.size(56.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.exerciseName, color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        val detail = if (log.category == WorkoutCategory.CARDIO) {
                            "${log.durationMinutes} min • ${log.pace?.shortLabel ?: "Tempo"} • ${log.caloriesBurned} kcal"
                        } else {
                            "${log.weightKg} kg × ${log.reps} reps (${log.sets} sets) • ${log.caloriesBurned} kcal"
                        }
                        Text(detail, color = if (log.category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink, fontSize = 12.sp)
                        Text("Est. post-workout weight: ${log.estimatedPostWeightKg} kg", color = GtaTextSecondary, fontSize = 11.sp)
                    }
                    IconButton(onClick = { onDeleteLog(log.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = GtaTextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun RoutineScreen(
    profile: UserProfile,
    onToggleRoutine: (Boolean) -> Unit,
    onStartExercise: (ExerciseItem) -> Unit
) {
    val routine = remember(profile.availableEquipment) { FitnessCatalog.buildRoutine(profile.availableEquipment) }
    val todayDayOfWeek = LocalDate.now().dayOfWeek.value // 1=Mon..7=Sun

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GtaRowCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Personalised Weekly Split", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = if (profile.selectedGymPreset.isBlank()) "Matched to all gym equipment" else "Tailored to ${profile.selectedGymPreset}",
                        color = GtaTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = profile.routineEnabled,
                    onCheckedChange = onToggleRoutine,
                    colors = SwitchDefaults.colors(checkedThumbColor = GtaAppBg, checkedTrackColor = GtaStrengthPink)
                )
            }
        }

        if (profile.routineEnabled) {
            items(routine, key = { it.dayOfWeek }) { day ->
                val isToday = day.dayOfWeek == todayDayOfWeek
                val dayAccent = when {
                    day.isRestDay -> GtaCardioMint
                    day.focusTag == "CARDIO" -> GtaCardioMint
                    day.focusTag == "HYBRID" -> GtaGoldAccent
                    else -> GtaStrengthPink
                }

                Surface(
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (isToday) 1.5.dp else 1.dp,
                        color = if (isToday) dayAccent else GtaCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${day.dayName} — ${day.title}",
                                    color = if (day.isRestDay) GtaCardioMint else GtaTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                if (isToday) {
                                    Surface(color = dayAccent, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = "TODAY",
                                            color = GtaAppBg,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(day.focusTag, color = dayAccent, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        }

                        if (!day.isRestDay) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                day.suggestedExerciseIds.forEach { exId ->
                                    val ex = FitnessCatalog.exercises.find { it.id == exId }
                                    if (ex != null) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(GtaSubCardBg)
                                                .border(1.dp, GtaCardBorder, RoundedCornerShape(10.dp))
                                                .clickable { onStartExercise(ex) }
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            MachineThumbnail(
                                                photoRes = ex.photoRes,
                                                contentDescription = ex.name,
                                                category = ex.category,
                                                modifier = Modifier.size(width = 52.dp, height = 38.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(ex.name, color = GtaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                Text(ex.muscleGroup, color = GtaTextSecondary, fontSize = 10.sp)
                                            }
                                            Text(
                                                text = "START →",
                                                color = if (ex.category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Focus on protein, sleep & guided Focus breathing to lock in strength gains.",
                                color = GtaTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GymKitScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onUpdateProfile: (UserProfile) -> Unit
) {
    var customGymName by remember(profile.selectedGymPreset) { mutableStateOf(profile.selectedGymPreset) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp)
    ) {
        // Real Gym Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(16.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.photo_gym_hero),
                    contentDescription = "Gym & Equipment",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(GtaAppBg.copy(alpha = 0.2f), GtaAppBg.copy(alpha = 0.90f))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GtaAppBg.copy(alpha = 0.78f))
                        .border(1.dp, GtaCardBorderBright, CircleShape)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = GtaTextPrimary, modifier = Modifier.size(17.dp))
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text("Gym & Machine Inventory", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text(
                        text = if (profile.availableEquipment.isEmpty()) {
                            "No gym selected yet — pick a preset or enter your gym"
                        } else {
                            "${profile.selectedGymPreset.ifBlank { "Custom Gym" }} • ${profile.availableEquipment.size}/${FitnessCatalog.allEquipment.size} machines active"
                        },
                        color = GtaCardioMint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FitnessCatalog.gymPresets.keys.toList()) { gymName ->
                    val selected = profile.selectedGymPreset.equals(gymName, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            customGymName = gymName
                            val presetKit = FitnessCatalog.gymPresets[gymName] ?: emptySet()
                            onUpdateProfile(profile.copy(selectedGymPreset = gymName, availableEquipment = presetKit))
                        },
                        label = { Text(gymName, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GtaStrengthPink,
                            selectedLabelColor = GtaAppBg
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customGymName,
                    onValueChange = { customGymName = it },
                    label = { Text("Enter Your Gym Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val matchedKey = FitnessCatalog.gymPresets.keys.firstOrNull {
                            customGymName.contains(it, ignoreCase = true)
                        }
                        val autoKit = matchedKey?.let { FitnessCatalog.gymPresets[it] } ?: FitnessCatalog.gymPresets["PureGym"]!!
                        onUpdateProfile(
                            profile.copy(
                                selectedGymPreset = customGymName.ifBlank { "My Gym" },
                                availableEquipment = autoKit
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Auto-Fill", color = GtaAppBg, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(FitnessCatalog.allEquipment) { machine ->
            val enabled = profile.availableEquipment.contains(machine)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GtaRowCardBg)
                    .border(1.dp, if (enabled) GtaCardioMint.copy(alpha = 0.45f) else GtaCardBorder, RoundedCornerShape(12.dp))
                    .clickable {
                        val updated = if (enabled) profile.availableEquipment - machine else profile.availableEquipment + machine
                        onUpdateProfile(profile.copy(availableEquipment = updated))
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = machine,
                    color = if (enabled) GtaTextPrimary else GtaTextSecondary,
                    fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 14.sp
                )
                Checkbox(
                    checked = enabled,
                    onCheckedChange = { checked ->
                        val updated = if (checked) profile.availableEquipment + machine else profile.availableEquipment - machine
                        onUpdateProfile(profile.copy(availableEquipment = updated))
                    },
                    colors = CheckboxDefaults.colors(checkedColor = GtaCardioMint, checkmarkColor = GtaAppBg)
                )
            }
        }
    }
}

@Composable
fun BodyNutritionScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    nutritionLogs: List<NutritionLog>,
    onUpdateProfile: (UserProfile) -> Unit,
    onConsumeFuel: (NutritionItem) -> Unit,
    onResetRest: () -> Unit
) {
    var nameText by remember(profile.name) { mutableStateOf(profile.name) }
    var weightText by remember(profile.weightKg) { mutableStateOf(profile.weightKg.toString()) }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var targetCalText by remember(profile.dailyCalorieTarget) { mutableStateOf(profile.dailyCalorieTarget.toString()) }

    val todayStr = LocalDate.now().toString()
    val todayBurned = remember(logs, todayStr) { logs.filter { it.dateIso == todayStr }.sumOf { it.caloriesBurned } }
    val todayNutrition = remember(nutritionLogs, todayStr) { nutritionLogs.filter { it.dateIso == todayStr } }
    val todayIntake = todayNutrition.sumOf { it.calories }
    val todayProtein = todayNutrition.sumOf { it.proteinGrams }

    val bodyShape = remember(profile, todayBurned, todayIntake) {
        FitnessCatalog.computeBodyShape(profile, todayBurned, todayIntake)
    }
    val bmi = FitnessCatalog.calculateBmi(profile)
    val totalCalories = logs.sumOf { it.caloriesBurned }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 22.dp)
    ) {
        // AUTHENTIC GTA 6 BODY & NUTRITION PHYSIQUE CARD
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("BODY SHAPE", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            Text(bodyShape.shapeName, color = GtaTextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        }
                        Surface(
                            color = GtaHealthyGreen.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, GtaHealthyGreen.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "BMI $bmi",
                                color = GtaHealthyGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PhysiqueMetricBox(
                            label = "MUSCLE",
                            value = bodyShape.muscleRating,
                            accent = GtaStrengthPink,
                            modifier = Modifier.weight(1f)
                        )
                        PhysiqueMetricBox(
                            label = "BODY FAT",
                            value = bodyShape.bodyFatRating,
                            accent = GtaCardioMint,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Surface(
                        color = GtaSubCardBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GtaCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(bodyShape.calorieBalanceTitle, color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(bodyShape.calorieBalanceSubtitle, color = GtaTextSecondary, fontSize = 11.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("$todayIntake / ${profile.dailyCalorieTarget} kcal", color = GtaGoldAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${todayProtein}g protein • -$todayBurned burned", color = GtaTextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // GTA 6 QUICK FUEL & RECOVERY BUFFS
        item {
            Text(
                text = "Quick Fuel, Protein & Buffs",
                color = GtaTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "Log protein to cut recovery time by 50%, or espresso & meals to track Calorie Balance.",
                color = GtaTextSecondary,
                fontSize = 12.sp
            )
        }

        items(FitnessCatalog.quickFuelItems, key = { it.id }) { item ->
            val accent = when (item.buffType) {
                BuffType.PROTEIN -> GtaStrengthPink
                BuffType.COFFEE -> GtaGoldAccent
                BuffType.WATER -> GtaCardioMint
                BuffType.MEAL -> GtaCyanAccent
            }
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onConsumeFuel(item) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${item.subtitle} • ${item.calories} kcal", color = GtaTextSecondary, fontSize = 11.sp)
                        Text(item.effectLabel, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "+ LOG",
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // LIFETIME STATS SUMMARY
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
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SESSIONS", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${logs.size}", color = GtaStrengthPink, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL BURNED", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$totalCalories kcal", color = GtaGoldAccent, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("STREAK", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("${profile.streakDays}d", color = GtaCardioMint, fontSize = 19.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // PLAYER PROFILE & METRICS EDITOR
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PLAYER METRICS", color = GtaStrengthPink, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 0.8.sp)
                    OutlinedTextField(value = nameText, onValueChange = { nameText = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetCalText,
                            onValueChange = { targetCalText = it },
                            label = { Text("Daily kcal Goal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onUpdateProfile(
                                profile.copy(
                                    name = nameText.ifBlank { "Player" },
                                    weightKg = weightText.toDoubleOrNull() ?: profile.weightKg,
                                    heightCm = heightText.toIntOrNull() ?: profile.heightCm,
                                    age = ageText.toIntOrNull() ?: profile.age,
                                    dailyCalorieTarget = targetCalText.toIntOrNull()?.coerceIn(1200, 4500) ?: profile.dailyCalorieTarget
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("SAVE METRICS", color = GtaAppBg, fontWeight = FontWeight.Black)
                    }

                    OutlinedButton(
                        onClick = onResetRest,
                        border = BorderStroke(1.dp, GtaCardioMint.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(Icons.Default.Bedtime, contentDescription = null, tint = GtaCardioMint, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("SLEEP / REST • OPEN WORKOUT WINDOW", color = GtaCardioMint, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysiqueMetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GtaSubCardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, GtaCardBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, color = GtaTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
