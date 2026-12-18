package com.vicefit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.data.FitnessCatalog
import com.vicefit.app.data.LocalStorage
import com.vicefit.app.model.*
import com.vicefit.app.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ViceFitTheme {
                ViceFitApp()
            }
        }
    }
}

enum class MainTab(val title: String) {
    FITNESS("Fitness"),
    START_LANE("Start Lane"),
    CALENDAR("Calendar"),
    ROUTINE("Routine"),
    GYM_KIT("Gym & Kit"),
    STATS("Stats")
}

@Composable
fun ViceFitApp() {
    val context = LocalContext.current
    val storage = remember { LocalStorage(context) }

    var profile by remember { mutableStateOf(storage.loadProfile()) }
    var logs by remember { mutableStateOf(storage.loadLogs()) }
    var currentTab by remember { mutableStateOf(MainTab.FITNESS) }
    var preselectedCategory by remember { mutableStateOf(WorkoutCategory.MUSCLE) }
    var activeExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var completionBanner by remember { mutableStateOf<String?>(null) }

    fun updateProfile(updated: UserProfile) {
        profile = updated
        storage.saveProfile(updated)
    }

    fun completeWorkout(log: WorkoutLog, exercise: ExerciseItem) {
        val updatedLogs = listOf(log) + logs
        logs = updatedLogs
        storage.saveLogs(updatedLogs)

        var newProfile = profile
        if (exercise.category == WorkoutCategory.MUSCLE) {
            var meter = profile.strengthMeter + exercise.meterGain
            var lvl = profile.strengthLevel
            if (meter >= 1.0f) {
                if (lvl < 4) {
                    lvl += 1
                    meter -= 1.0f
                } else {
                    meter = 1.0f
                }
            }
            newProfile = newProfile.copy(strengthLevel = lvl, strengthMeter = meter)
        } else {
            var meter = profile.cardioMeter + exercise.meterGain
            var lvl = profile.cardioLevel
            if (meter >= 1.0f) {
                if (lvl < 4) {
                    lvl += 1
                    meter -= 1.0f
                } else {
                    meter = 1.0f
                }
            }
            newProfile = newProfile.copy(cardioLevel = lvl, cardioMeter = meter)
        }
        val newFocusMeter = (newProfile.focusMeter + 0.12f).coerceAtMost(1.0f)
        newProfile = newProfile.copy(focusMeter = newFocusMeter)
        updateProfile(newProfile)

        completionBanner = "WORKOUT COMPLETE • ${log.exerciseName} • -${log.caloriesBurned} kcal • Est. ${log.estimatedPostWeightKg} kg"
    }

    Scaffold(
        containerColor = GtaPhoneBg,
        topBar = {
            FitnessAppTopBar(
                completionBanner = completionBanner,
                onDismissBanner = { completionBanner = null }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = GtaCardBg,
                contentColor = GtaTextPrimary
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab && activeExercise == null
                    val icon = when (tab) {
                        MainTab.FITNESS -> Icons.Default.Favorite
                        MainTab.START_LANE -> Icons.Default.PlayArrow
                        MainTab.CALENDAR -> Icons.Default.CalendarMonth
                        MainTab.ROUTINE -> Icons.Default.EventRepeat
                        MainTab.GYM_KIT -> Icons.Default.FitnessCenter
                        MainTab.STATS -> Icons.Default.Person
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            activeExercise = null
                            currentTab = tab
                        },
                        icon = { Icon(icon, contentDescription = tab.title) },
                        label = { Text(tab.title, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GtaPhoneBg,
                            selectedTextColor = GtaCardioGreen,
                            indicatorColor = GtaCardioGreen,
                            unselectedIconColor = GtaTextSecondary,
                            unselectedTextColor = GtaTextSecondary
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val selectedEx = activeExercise
            if (selectedEx != null) {
                ExerciseActionScreen(
                    exercise = selectedEx,
                    profile = profile,
                    onBack = { activeExercise = null },
                    onCompleteWorkout = { newLog ->
                        completeWorkout(newLog, selectedEx)
                        activeExercise = null
                    }
                )
            } else {
                when (currentTab) {
                    MainTab.FITNESS -> GtaFitnessHomeScreen(
                        profile = profile,
                        logs = logs,
                        onOpenCategory = { cat ->
                            preselectedCategory = cat
                            currentTab = MainTab.START_LANE
                        },
                        onOpenGymKit = { currentTab = MainTab.GYM_KIT },
                        onOpenStats = { currentTab = MainTab.STATS }
                    )
                    MainTab.START_LANE -> StartLaneScreen(
                        profile = profile,
                        logs = logs,
                        initialCategory = preselectedCategory,
                        onSelectExercise = { activeExercise = it }
                    )
                    MainTab.CALENDAR -> CalendarScreen(
                        logs = logs,
                        onDeleteLog = { id ->
                            val updated = logs.filterNot { it.id == id }
                            logs = updated
                            storage.saveLogs(updated)
                        }
                    )
                    MainTab.ROUTINE -> RoutineScreen(
                        profile = profile,
                        onToggleRoutine = { enabled ->
                            updateProfile(profile.copy(routineEnabled = enabled))
                        },
                        onStartExercise = { activeExercise = it }
                    )
                    MainTab.GYM_KIT -> GymKitScreen(
                        profile = profile,
                        onUpdateProfile = { updateProfile(it) }
                    )
                    MainTab.STATS -> ProfileSettingsScreen(
                        profile = profile,
                        logs = logs,
                        onUpdateProfile = { updateProfile(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun FitnessAppTopBar(
    completionBanner: String?,
    onDismissBanner: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GtaPhoneBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GtaStrengthPink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = "Fitness",
                    color = GtaTextPrimary,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Surface(
                color = GtaCardElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, GtaCardBorder)
            ) {
                Text(
                    text = "WORKOUT WINDOW ACTIVE",
                    color = GtaCardioGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }

        if (completionBanner != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = GtaCardioGreen.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GtaCardioGreen)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = completionBanner,
                        color = GtaCardioGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = GtaCardioGreen)
                    }
                }
            }
        }
    }
}

@Composable
fun GtaFitnessHomeScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    onOpenCategory: (WorkoutCategory) -> Unit,
    onOpenGymKit: () -> Unit,
    onOpenStats: () -> Unit
) {
    val todayStr = LocalDate.now().toString()
    val todayLogs = logs.filter { it.dateIso == todayStr }
    val todayCalories = todayLogs.sumOf { it.caloriesBurned }
    val latestPostWeight = todayLogs.firstOrNull()?.estimatedPostWeightKg ?: profile.weightKg
    val strengthDoneToday = todayLogs.any { it.category == WorkoutCategory.MUSCLE }
    val cardioDoneToday = todayLogs.any { it.category == WorkoutCategory.CARDIO }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        // Active Gym Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGymKit() },
                color = GtaCardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GtaCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CURRENT GYM", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${profile.selectedGymPreset} (${profile.availableEquipment.size} machines active)",
                            color = GtaTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text("CHANGE →", color = GtaCardioGreen, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // CARD 1: STRENGTH
        item {
            GtaAttributeCard(
                title = "Strength",
                subtitle = "Max Health & Muscle Output",
                icon = Icons.Default.Favorite,
                accentColor = GtaStrengthPink,
                level = profile.strengthLevel,
                meterProgress = if (strengthDoneToday) 1.0f else profile.strengthMeter,
                windowStatus = if (strengthDoneToday) "WORKOUT COMPLETE • GAINS BANKED" else "WORKOUT WINDOW OPEN • TAP TO TRAIN",
                isComplete = strengthDoneToday,
                actionLabel = "TRAIN STRENGTH →",
                onClick = { onOpenCategory(WorkoutCategory.MUSCLE) }
            )
        }

        // CARD 2: CARDIO
        item {
            GtaAttributeCard(
                title = "Cardio",
                subtitle = "Max Stamina & Sprint Endurance",
                icon = Icons.Default.Bolt,
                accentColor = GtaCardioGreen,
                level = profile.cardioLevel,
                meterProgress = if (cardioDoneToday) 1.0f else profile.cardioMeter,
                windowStatus = if (cardioDoneToday) "WORKOUT COMPLETE • GAINS BANKED" else "WORKOUT WINDOW OPEN • TAP TO TRAIN",
                isComplete = cardioDoneToday,
                actionLabel = "TRAIN CARDIO →",
                onClick = { onOpenCategory(WorkoutCategory.CARDIO) }
            )
        }

        // CARD 3: FOCUS
        item {
            GtaAttributeCard(
                title = "Focus",
                subtitle = "Concentration & Form Precision",
                icon = Icons.Default.Visibility,
                accentColor = GtaFocusPurple,
                level = profile.focusLevel,
                meterProgress = profile.focusMeter,
                windowStatus = "PERMANENT STAT • NO DECAY",
                isComplete = false,
                actionLabel = "START LANE →",
                onClick = { onOpenCategory(WorkoutCategory.MUSCLE) }
            )
        }

        // CARD 4: BODY & NUTRITION
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenStats() },
                color = GtaCardBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GtaCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GtaNutritionGold.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = GtaNutritionGold, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Body & Nutrition", color = GtaTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Black)
                                Text("Body Composition & Calorie Balance", color = GtaTextSecondary, fontSize = 11.sp)
                            }
                        }
                        Text("EDIT STATS", color = GtaNutritionGold, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        BodyMetricBox(label = "START WT", value = "${profile.weightKg} kg", color = GtaTextPrimary)
                        BodyMetricBox(label = "POST-WORKOUT", value = "${latestPostWeight} kg", color = GtaCardioGreen)
                        BodyMetricBox(label = "BURNED TODAY", value = "$todayCalories kcal", color = GtaNutritionGold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val calorieState = when {
                        todayCalories >= 400 -> "ACTIVE CALORIE DEFICIT • LEANING OUT"
                        todayCalories > 0 -> "CALORIE BURN IN PROGRESS"
                        else -> "MAINTENANCE • COMPLETE A WORKOUT WINDOW"
                    }
                    Surface(
                        color = GtaPhoneBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = calorieState,
                            color = GtaNutritionGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BodyMetricBox(label: String, value: String, color: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(GtaPhoneBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = GtaTextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun GtaAttributeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    level: Int,
    meterProgress: Float,
    windowStatus: String,
    isComplete: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = GtaCardBg,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isComplete) accentColor else GtaCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(title, color = GtaTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text(subtitle, color = GtaTextSecondary, fontSize = 11.sp)
                    }
                }
                Text(
                    text = "LVL $level / 4",
                    color = accentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (seg in 1..4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (seg <= level) accentColor else GtaMeterTrack)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("WORKOUT METER", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isComplete) "COMPLETE" else "THRESHOLD: 75%",
                    color = if (isComplete) accentColor else GtaTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(GtaMeterTrack)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(meterProgress.coerceIn(0.05f, 1.0f))
                        .fillMaxHeight()
                        .background(accentColor)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight()
                            .background(Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = windowStatus,
                    color = if (isComplete) accentColor else GtaTextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = actionLabel,
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
fun StartLaneScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    initialCategory: WorkoutCategory,
    onSelectExercise: (ExerciseItem) -> Unit
) {
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var showOnlyAvailable by remember { mutableStateOf(true) }

    val filteredExercises = FitnessCatalog.exercises.filter { ex ->
        ex.category == selectedCategory &&
            (!showOnlyAvailable || profile.availableEquipment.isEmpty() || profile.availableEquipment.contains(ex.requiredEquipment))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Text(
                text = "START LANE",
                color = GtaTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Select Strength or Cardio, tap your machine to view proper form & auto-complete your workout.",
                color = GtaTextSecondary,
                fontSize = 12.sp
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryCard(
                    title = "STRENGTH",
                    subtitle = "Curls, Bench, Squats...",
                    selected = selectedCategory == WorkoutCategory.MUSCLE,
                    accent = GtaStrengthPink,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedCategory = WorkoutCategory.MUSCLE }
                )
                CategoryCard(
                    title = "CARDIO",
                    subtitle = "Treadmill, Bike, Rower...",
                    selected = selectedCategory == WorkoutCategory.CARDIO,
                    accent = GtaCardioGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedCategory = WorkoutCategory.CARDIO }
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GtaCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Filter by ${profile.selectedGymPreset} kit",
                        color = GtaTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (showOnlyAvailable) "Showing only enabled machines" else "Showing all exercises",
                        color = GtaTextSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = showOnlyAvailable,
                    onCheckedChange = { showOnlyAvailable = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = GtaPhoneBg, checkedTrackColor = GtaCardioGreen)
                )
            }
        }

        items(filteredExercises) { exercise ->
            val lastDone = logs.firstOrNull { it.exerciseId == exercise.id }
            val accent = if (exercise.category == WorkoutCategory.CARDIO) GtaCardioGreen else GtaStrengthPink

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectExercise(exercise) },
                colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.name,
                            color = GtaTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${exercise.muscleGroup} • ${exercise.requiredEquipment}",
                            color = GtaTextSecondary,
                            fontSize = 12.sp
                        )
                        if (lastDone != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val lastSummary = if (lastDone.category == WorkoutCategory.CARDIO) {
                                "Last: ${lastDone.durationMinutes} min (${lastDone.pace?.label ?: "Medium"})"
                            } else {
                                "Last: ${lastDone.weightKg} kg × ${lastDone.reps} reps (${lastDone.sets} sets)"
                            }
                            Text(
                                text = lastSummary,
                                color = accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "SELECT",
                            color = if (exercise.category == WorkoutCategory.CARDIO) GtaPhoneBg else Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = if (selected) accent.copy(alpha = 0.16f) else GtaCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else GtaCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = if (selected) accent else GtaTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, color = GtaTextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun ExerciseActionScreen(
    exercise: ExerciseItem,
    profile: UserProfile,
    onBack: () -> Unit,
    onCompleteWorkout: (WorkoutLog) -> Unit
) {
    var durationMinutes by remember { mutableIntStateOf(25) }
    var selectedPace by remember { mutableStateOf(CardioPace.MEDIUM) }
    var weightKgText by remember { mutableStateOf("12.5") }
    var reps by remember { mutableIntStateOf(12) }
    var sets by remember { mutableIntStateOf(3) }

    val accent = if (exercise.category == WorkoutCategory.CARDIO) GtaCardioGreen else GtaStrengthPink
    val parsedWeight = weightKgText.toDoubleOrNull() ?: 0.0
    val estimatedCalories = FitnessCatalog.estimateCalories(
        exercise = exercise,
        profile = profile,
        durationMinutes = durationMinutes,
        pace = selectedPace,
        weightKg = parsedWeight,
        reps = reps,
        sets = sets
    )
    val postWorkoutWeight = FitnessCatalog.estimatePostWorkoutWeight(
        profile = profile,
        caloriesBurned = estimatedCalories,
        durationMinutes = durationMinutes,
        isCardio = exercise.category == WorkoutCategory.CARDIO
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = accent)
                }
                Column {
                    Text(
                        text = exercise.name,
                        color = GtaTextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "${exercise.muscleGroup} • ${exercise.requiredEquipment}",
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "HOW TO DO IT PROPERLY",
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    exercise.howToSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            color = GtaTextPrimary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = GtaNutritionGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "PRO TIP: ${exercise.proTip}",
                            color = GtaNutritionGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "WORKOUT PARAMETERS",
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )

                    if (exercise.category == WorkoutCategory.CARDIO) {
                        Text("Duration: $durationMinutes mins", color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                        Slider(
                            value = durationMinutes.toFloat(),
                            onValueChange = { durationMinutes = it.toInt().coerceAtLeast(5) },
                            valueRange = 5f..90f,
                            colors = SliderDefaults.colors(thumbColor = GtaCardioGreen, activeTrackColor = GtaCardioGreen)
                        )

                        Text("Speed / Pace", color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            CardioPace.entries.forEach { pace ->
                                val isSel = selectedPace == pace
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPace = pace },
                                    color = if (isSel) GtaCardioGreen.copy(alpha = 0.18f) else GtaPhoneBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSel) GtaCardioGreen else GtaCardBorder)
                                ) {
                                    Text(
                                        text = pace.label,
                                        color = if (isSel) GtaCardioGreen else GtaTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = weightKgText,
                            onValueChange = { weightKgText = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Reps per set: $reps", color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { if (reps > 1) reps-- }) { Text("-1") }
                                OutlinedButton(onClick = { reps++ }) { Text("+1") }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sets: $sets", color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { if (sets > 1) sets-- }) { Text("-1") }
                                OutlinedButton(onClick = { sets++ }) { Text("+1") }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaCardElevated),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CALORIES BURNED", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$estimatedCalories kcal", color = GtaNutritionGold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("EST. POST-WORKOUT WT", color = GtaTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$postWorkoutWeight kg", color = GtaCardioGreen, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onCompleteWorkout(
                        WorkoutLog(
                            exerciseId = exercise.id,
                            exerciseName = exercise.name,
                            category = exercise.category,
                            durationMinutes = durationMinutes,
                            pace = if (exercise.category == WorkoutCategory.CARDIO) selectedPace else null,
                            weightKg = parsedWeight,
                            reps = reps,
                            sets = sets,
                            caloriesBurned = estimatedCalories,
                            estimatedPostWeightKg = postWorkoutWeight
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (exercise.category == WorkoutCategory.CARDIO) GtaPhoneBg else Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMPLETE WORKOUT & BANK GAINS",
                    color = if (exercise.category == WorkoutCategory.CARDIO) GtaPhoneBg else Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}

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
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate = selectedDate.minusMonths(1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Prev Month", tint = GtaCardioGreen)
                }
                Text(
                    text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()} ${currentMonth.year}",
                    color = GtaTextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
                IconButton(onClick = { selectedDate = selectedDate.plusMonths(1) }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = GtaCardioGreen)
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
                        fontSize = 12.sp,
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
                            val cellIndex = r * 7 + c
                            val dayNum = cellIndex - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = currentMonth.atDay(dayNum)
                                val hasWorkouts = logsByDate.containsKey(cellDate.toString())
                                val isSelected = cellDate == selectedDate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                isSelected -> GtaStrengthPink
                                                hasWorkouts -> GtaCardioGreen.copy(alpha = 0.2f)
                                                else -> GtaCardBg
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (hasWorkouts) GtaCardioGreen else GtaCardBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedDate = cellDate },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$dayNum",
                                            color = if (isSelected) Color.White else GtaTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (hasWorkouts) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else GtaCardioGreen)
                                            )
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
            Text(
                text = "ACTIVITY ON $selectedDate (${dayLogs.sumOf { it.caloriesBurned }} kcal)",
                color = GtaStrengthPink,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        }

        if (dayLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "No workouts recorded on this date.",
                        color = GtaTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dayLogs) { log ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.exerciseName, color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                            val detail = if (log.category == WorkoutCategory.CARDIO) {
                                "${log.durationMinutes} min • ${log.pace?.label ?: "Medium"} • ${log.caloriesBurned} kcal"
                            } else {
                                "${log.weightKg} kg × ${log.reps} reps (${log.sets} sets) • ${log.caloriesBurned} kcal"
                            }
                            Text(detail, color = GtaCardioGreen, fontSize = 12.sp)
                            Text("Est. post-workout weight: ${log.estimatedPostWeightKg} kg", color = GtaNutritionGold, fontSize = 11.sp)
                        }
                        IconButton(onClick = { onDeleteLog(log.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GtaTextSecondary)
                        }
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
    val routine = remember(profile.availableEquipment) {
        FitnessCatalog.buildRoutine(profile.availableEquipment)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GtaCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PERSONALISED ROUTINE",
                        color = GtaTextPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Weekly split + rest days matched to your ${profile.selectedGymPreset} kit.",
                        color = GtaTextSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = profile.routineEnabled,
                    onCheckedChange = onToggleRoutine,
                    colors = SwitchDefaults.colors(checkedThumbColor = GtaPhoneBg, checkedTrackColor = GtaStrengthPink)
                )
            }
        }

        if (!profile.routineEnabled) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Routine mode is toggled OFF. Train freestyle anytime from the Fitness or Start Lane screens, or toggle the switch above to enable your structured split + rest days.",
                        color = GtaTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(routine) { day ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                    border = BorderStroke(
                        1.dp,
                        if (day.isRestDay) GtaCardioGreen.copy(alpha = 0.5f) else GtaCardBorder
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${day.dayName.uppercase()} — ${day.title}",
                                color = if (day.isRestDay) GtaCardioGreen else GtaTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Surface(
                                color = if (day.isRestDay) GtaCardioGreen.copy(alpha = 0.18f) else GtaStrengthPink.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = day.focusTag,
                                    color = if (day.isRestDay) GtaCardioGreen else GtaStrengthPink,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (day.isRestDay) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Recovery window: rest muscles, hydrate, and hit your daily protein target.",
                                color = GtaTextSecondary,
                                fontSize = 12.sp
                            )
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            day.suggestedExerciseIds.forEach { exId ->
                                val ex = FitnessCatalog.exercises.find { it.id == exId }
                                if (ex != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GtaPhoneBg)
                                            .clickable { onStartExercise(ex) }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(ex.name, color = GtaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text("START →", color = GtaCardioGreen, fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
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
    onUpdateProfile: (UserProfile) -> Unit
) {
    var customGymName by remember { mutableStateOf(profile.selectedGymPreset) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Text(
                text = "GYM & MACHINE INVENTORY",
                color = GtaTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
            Text(
                text = "Select or enter your gym to auto-detect its standard machines, then uncheck any you don't want to use.",
                color = GtaTextSecondary,
                fontSize = 12.sp
            )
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
                            onUpdateProfile(
                                profile.copy(
                                    selectedGymPreset = gymName,
                                    availableEquipment = presetKit
                                )
                            )
                        },
                        label = { Text(gymName) }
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
                    label = { Text("Enter Your Gym (e.g. PureGym Leicester)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val matchedKey = FitnessCatalog.gymPresets.keys.firstOrNull {
                            customGymName.contains(it, ignoreCase = true)
                        }
                        val autoKit = matchedKey?.let { FitnessCatalog.gymPresets[it] }
                            ?: FitnessCatalog.gymPresets["PureGym"]!!
                        onUpdateProfile(
                            profile.copy(
                                selectedGymPreset = customGymName.ifBlank { "My Gym" },
                                availableEquipment = autoKit
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink)
                ) {
                    Text("Auto-Fill", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(FitnessCatalog.allEquipment) { machine ->
            val enabled = profile.availableEquipment.contains(machine)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(GtaCardBg)
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                    .clickable {
                        val updated = if (enabled) {
                            profile.availableEquipment - machine
                        } else {
                            profile.availableEquipment + machine
                        }
                        onUpdateProfile(profile.copy(availableEquipment = updated))
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = machine,
                    color = if (enabled) GtaTextPrimary else GtaTextSecondary,
                    fontWeight = if (enabled) FontWeight.Bold else FontWeight.Normal
                )
                Checkbox(
                    checked = enabled,
                    onCheckedChange = { checked ->
                        val updated = if (checked) {
                            profile.availableEquipment + machine
                        } else {
                            profile.availableEquipment - machine
                        }
                        onUpdateProfile(profile.copy(availableEquipment = updated))
                    },
                    colors = CheckboxDefaults.colors(checkedColor = GtaCardioGreen, checkmarkColor = GtaPhoneBg)
                )
            }
        }
    }
}

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    onUpdateProfile: (UserProfile) -> Unit
) {
    var weightText by remember(profile.weightKg) { mutableStateOf(profile.weightKg.toString()) }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }

    val bmi = FitnessCatalog.calculateBmi(profile)
    val totalCalories = logs.sumOf { it.caloriesBurned }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Text(
                text = "BODY METRICS & SETTINGS",
                color = GtaTextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp
            )
            Text(
                text = "Set your current weight, height, and age so the app calculates calorie burn and post-workout weight.",
                color = GtaTextSecondary,
                fontSize = 12.sp
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Current Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("Age (years)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onUpdateProfile(
                                profile.copy(
                                    weightKg = weightText.toDoubleOrNull() ?: profile.weightKg,
                                    heightCm = heightText.toIntOrNull() ?: profile.heightCm,
                                    age = ageText.toIntOrNull() ?: profile.age
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("SAVE BODY METRICS", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("BMI", color = GtaTextSecondary, fontSize = 11.sp)
                        Text("$bmi", color = GtaCardioGreen, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SESSIONS", color = GtaTextSecondary, fontSize = 11.sp)
                        Text("${logs.size}", color = GtaStrengthPink, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL BURNED", color = GtaTextSecondary, fontSize = 11.sp)
                        Text("$totalCalories kcal", color = GtaNutritionGold, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
