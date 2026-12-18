package com.vicefit.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.vicefit.app.ui.components.ExerciseFormAnimation
import com.vicefit.app.ui.components.MachineArtwork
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

        completionBanner = "Workout complete • ${log.exerciseName} • -${log.caloriesBurned} kcal • Est. ${log.estimatedPostWeightKg} kg"
    }

    Scaffold(
        containerColor = GtaAppBg,
        topBar = {
            GtaFitnessHeader(
                profile = profile,
                todayCalories = logs.filter { it.dateIso == LocalDate.now().toString() }.sumOf { it.caloriesBurned },
                completionBanner = completionBanner,
                onDismissBanner = { completionBanner = null },
                onOpenGymKit = {
                    activeExercise = null
                    currentTab = MainTab.GYM_KIT
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = GtaSubCardBg,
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
                            selectedIconColor = GtaAppBg,
                            selectedTextColor = GtaCardioMint,
                            indicatorColor = GtaCardioMint,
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
fun GtaFitnessHeader(
    profile: UserProfile,
    todayCalories: Int,
    completionBanner: String?,
    onDismissBanner: () -> Unit,
    onOpenGymKit: () -> Unit
) {
    val conditionText = when {
        todayCalories >= 450 -> "Pumped"
        todayCalories > 0 -> "Active"
        else -> "Healthy"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GtaAppBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Exact GTA 6 Top Row: Name + "Healthy" on left, circular icon button on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = profile.name.ifBlank { "Player" },
                    color = GtaTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = conditionText,
                    color = GtaHealthyGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    modifier = Modifier.clickable { onOpenGymKit() },
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GtaCardBorder)
                ) {
                    Text(
                        text = if (profile.selectedGymPreset.isBlank()) "Set Gym" else profile.selectedGymPreset,
                        color = GtaTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GtaRowCardBg)
                        .border(1.dp, GtaCardBorder, CircleShape)
                        .clickable { onOpenGymKit() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "Gym & Kit",
                        tint = GtaTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Fitness",
            color = GtaTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (completionBanner != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = GtaCardioMint.copy(alpha = 0.16f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GtaCardioMint)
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
                        color = GtaCardioMint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(20.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = GtaCardioMint)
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
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 6.dp)
    ) {
        // 1. STRENGTH WORKOUT ROW + INLINE WORKOUT WINDOW BAR (Matches GTA 6 Screenshot)
        item {
            GtaRadialStatCard(
                title = "Strength Workout",
                levelText = "Level ${profile.strengthLevel}/4",
                ringProgress = if (strengthDoneToday) 1.0f else profile.strengthMeter,
                accentColor = GtaStrengthPink,
                icon = Icons.Default.Favorite,
                showWorkoutWindow = true,
                windowProgress = if (strengthDoneToday) 1.0f else profile.strengthMeter,
                isWindowComplete = strengthDoneToday,
                onClick = { onOpenCategory(WorkoutCategory.MUSCLE) }
            )
        }

        // 2. CARDIO WORKOUT ROW + INLINE WORKOUT WINDOW BAR (Matches GTA 6 Screenshot)
        item {
            GtaRadialStatCard(
                title = "Cardio Workout",
                levelText = "Level ${profile.cardioLevel}/4",
                ringProgress = if (cardioDoneToday) 1.0f else profile.cardioMeter,
                accentColor = GtaCardioMint,
                icon = Icons.Default.Bolt,
                showWorkoutWindow = true,
                windowProgress = if (cardioDoneToday) 1.0f else profile.cardioMeter,
                isWindowComplete = cardioDoneToday,
                onClick = { onOpenCategory(WorkoutCategory.CARDIO) }
            )
        }

        // 3. FOCUS ROW WITH CIRCULAR RADIAL PROGRESS RING (Matches GTA 6 Screenshot)
        item {
            GtaRadialStatCard(
                title = "Focus",
                levelText = "Level ${profile.focusLevel}/4",
                ringProgress = profile.focusMeter,
                accentColor = GtaFocusLavender,
                icon = Icons.Default.Adjust,
                showWorkoutWindow = false,
                windowProgress = 0f,
                isWindowComplete = false,
                onClick = { onOpenCategory(WorkoutCategory.MUSCLE) }
            )
        }

        // 4. BODY & NUTRITION COMPACT CARD (Matches GTA 6 Bottom Row)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenStats() },
                color = GtaRowCardBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GtaCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Body & Nutrition",
                            color = GtaTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Wt: ${profile.weightKg}kg → Est: ${latestPostWeight}kg • $todayCalories kcal",
                            color = GtaTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Open Body & Nutrition",
                        tint = GtaTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun GtaRadialStatCard(
    title: String,
    levelText: String,
    ringProgress: Float,
    accentColor: Color,
    icon: ImageVector,
    showWorkoutWindow: Boolean,
    windowProgress: Float,
    isWindowComplete: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = GtaRowCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GtaCardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        color = GtaTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = levelText,
                        color = GtaTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Exact GTA 6 Circular Radial Progress Gauge with Centered Icon
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 4.dp.toPx()
                        drawArc(
                            color = GtaRingTrack,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * ringProgress.coerceIn(0.06f, 1.0f),
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = GtaTextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (showWorkoutWindow) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = GtaSubCardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isWindowComplete) "Workout complete" else "Workout window",
                                color = if (isWindowComplete) accentColor else GtaTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = if (isWindowComplete) Icons.Default.CheckCircle else Icons.Default.HourglassBottom,
                                contentDescription = null,
                                tint = if (isWindowComplete) accentColor else GtaTextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Horizontal Workout Window Bar with White Vertical Threshold Marker
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(GtaRingTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(windowProgress.coerceIn(0.06f, 1.0f))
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
                                        .width(2.5.dp)
                                        .fillMaxHeight()
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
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
    var filterByGym by remember { mutableStateOf(profile.availableEquipment.isNotEmpty()) }

    val isCardio = selectedCategory == WorkoutCategory.CARDIO
    val accent = if (isCardio) GtaCardioMint else GtaStrengthPink

    val filteredExercises = FitnessCatalog.exercises.filter { ex ->
        ex.category == selectedCategory &&
            (!filterByGym || profile.availableEquipment.isEmpty() || profile.availableEquipment.contains(ex.requiredEquipment))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isCardio) "Cardio Workout" else "Strength Workout",
                        color = GtaTextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select a machine for form animation & instant log",
                        color = GtaTextSecondary,
                        fontSize = 12.sp
                    )
                }
                FilterChip(
                    selected = true,
                    onClick = {
                        selectedCategory = if (isCardio) WorkoutCategory.MUSCLE else WorkoutCategory.CARDIO
                    },
                    label = { Text(if (isCardio) "Switch: Strength" else "Switch: Cardio") }
                )
            }
        }

        if (profile.availableEquipment.isNotEmpty()) {
            item {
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
                    Text(
                        text = "Only ${profile.selectedGymPreset.ifBlank { "my gym" }} machines",
                        color = GtaTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Switch(
                        checked = filterByGym,
                        onCheckedChange = { filterByGym = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = GtaAppBg, checkedTrackColor = accent)
                    )
                }
            }
        }

        items(filteredExercises) { exercise ->
            val lastDone = logs.firstOrNull { it.exerciseId == exercise.id }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectExercise(exercise) },
                colors = CardDefaults.cardColors(containerColor = GtaRowCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MachineArtwork(
                        exerciseId = exercise.id,
                        category = exercise.category,
                        modifier = Modifier.size(62.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = exercise.name,
                            color = GtaTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${exercise.muscleGroup} • ${exercise.requiredEquipment}",
                            color = GtaTextSecondary,
                            fontSize = 11.sp
                        )
                        if (lastDone != null) {
                            val lastSummary = if (lastDone.category == WorkoutCategory.CARDIO) {
                                "Last: ${lastDone.durationMinutes} min (${lastDone.pace?.label ?: "Medium"})"
                            } else {
                                "Last: ${lastDone.weightKg} kg × ${lastDone.reps} reps (${lastDone.sets} sets)"
                            }
                            Text(lastSummary, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Surface(color = accent, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "GO",
                            color = GtaAppBg,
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

    val accent = if (exercise.category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink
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
        contentPadding = PaddingValues(vertical = 10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = accent)
                }
                MachineArtwork(
                    exerciseId = exercise.id,
                    category = exercise.category,
                    modifier = Modifier.size(50.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(exercise.name, color = GtaTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${exercise.muscleGroup} • ${exercise.requiredEquipment}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            ExerciseFormAnimation(exercise = exercise)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaRowCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("HOW TO DO IT PROPERLY", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    exercise.howToSteps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", color = GtaTextPrimary, fontSize = 13.sp, modifier = Modifier.padding(bottom = 5.dp))
                    }
                    Surface(color = GtaGoldAccent.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                        Text("PRO TIP: ${exercise.proTip}", color = GtaGoldAccent, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GtaRowCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("WORKOUT PARAMETERS", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp)

                    if (exercise.category == WorkoutCategory.CARDIO) {
                        Text("Duration: $durationMinutes mins", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = durationMinutes.toFloat(),
                            onValueChange = { durationMinutes = it.toInt().coerceAtLeast(5) },
                            valueRange = 5f..90f,
                            colors = SliderDefaults.colors(thumbColor = GtaCardioMint, activeTrackColor = GtaCardioMint)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            CardioPace.entries.forEach { pace ->
                                val isSel = selectedPace == pace
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clickable { selectedPace = pace },
                                    color = if (isSel) GtaCardioMint.copy(alpha = 0.18f) else GtaSubCardBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSel) GtaCardioMint else GtaCardBorder)
                                ) {
                                    Text(pace.label, color = if (isSel) GtaCardioMint else GtaTextPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp))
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
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Reps: $reps", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { if (reps > 1) reps-- }) { Text("-1") }
                                OutlinedButton(onClick = { reps++ }) { Text("+1") }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Sets: $sets", color = GtaTextPrimary, fontWeight = FontWeight.SemiBold)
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
                colors = CardDefaults.cardColors(containerColor = GtaRowCardBg),
                border = BorderStroke(1.dp, GtaCardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CALORIES BURNED", color = GtaTextSecondary, fontSize = 10.sp)
                        Text("$estimatedCalories kcal", color = GtaGoldAccent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("EST. POST-WORKOUT WT", color = GtaTextSecondary, fontSize = 10.sp)
                        Text("$postWorkoutWeight kg", color = GtaCardioMint, fontSize = 19.sp, fontWeight = FontWeight.Bold)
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
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GtaAppBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMPLETE WORKOUT",
                    color = GtaAppBg,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun CalendarScreen(logs: List<WorkoutLog>, onDeleteLog: (String) -> Unit) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    val currentMonth = YearMonth.from(selectedDate)
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
    val logsByDate = remember(logs) { logs.groupBy { it.dateIso } }
    val dayLogs = logsByDate[selectedDate.toString()].orEmpty()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedDate = selectedDate.minusMonths(1) }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = GtaCardioMint) }
                Text("${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault()).uppercase()} ${currentMonth.year}", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                IconButton(onClick = { selectedDate = selectedDate.plusMonths(1) }) { Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = GtaCardioMint) }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                    Text(day, color = GtaTextSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
        }
        item {
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until 7) {
                            val dayNum = r * 7 + c - firstDayOffset + 1
                            if (dayNum in 1..daysInMonth) {
                                val cellDate = currentMonth.atDay(dayNum)
                                val hasWorkouts = logsByDate.containsKey(cellDate.toString())
                                val isSelected = cellDate == selectedDate
                                Box(
                                    modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                                        .background(when { isSelected -> GtaStrengthPink; hasWorkouts -> GtaCardioMint.copy(alpha = 0.2f); else -> GtaRowCardBg })
                                        .border(1.dp, if (hasWorkouts) GtaCardioMint else GtaCardBorder, RoundedCornerShape(10.dp))
                                        .clickable { selectedDate = cellDate },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$dayNum", color = if (isSelected) GtaAppBg else GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (hasWorkouts) Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(if (isSelected) GtaAppBg else GtaCardioMint))
                                    }
                                }
                            } else Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { Text("Activity on $selectedDate (${dayLogs.sumOf { it.caloriesBurned }} kcal)", color = GtaStrengthPink, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        items(dayLogs) { log ->
            Card(colors = CardDefaults.cardColors(containerColor = GtaRowCardBg), border = BorderStroke(1.dp, GtaCardBorder), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.exerciseName, color = GtaTextPrimary, fontWeight = FontWeight.Bold)
                        val detail = if (log.category == WorkoutCategory.CARDIO) "${log.durationMinutes} min • ${log.pace?.label ?: "Medium"} • ${log.caloriesBurned} kcal"
                        else "${log.weightKg} kg × ${log.reps} reps (${log.sets} sets) • ${log.caloriesBurned} kcal"
                        Text(detail, color = GtaCardioMint, fontSize = 12.sp)
                        Text("Est. post-workout weight: ${log.estimatedPostWeightKg} kg", color = GtaGoldAccent, fontSize = 11.sp)
                    }
                    IconButton(onClick = { onDeleteLog(log.id) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = GtaTextSecondary) }
                }
            }
        }
    }
}

@Composable
fun RoutineScreen(profile: UserProfile, onToggleRoutine: (Boolean) -> Unit, onStartExercise: (ExerciseItem) -> Unit) {
    val routine = remember(profile.availableEquipment) { FitnessCatalog.buildRoutine(profile.availableEquipment) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(GtaRowCardBg).border(1.dp, GtaCardBorder, RoundedCornerShape(14.dp)).padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Personalised Routine", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Weekly split + rest days matched to your equipment.", color = GtaTextSecondary, fontSize = 12.sp)
                }
                Switch(checked = profile.routineEnabled, onCheckedChange = onToggleRoutine, colors = SwitchDefaults.colors(checkedThumbColor = GtaAppBg, checkedTrackColor = GtaStrengthPink))
            }
        }
        if (profile.routineEnabled) {
            items(routine) { day ->
                Card(colors = CardDefaults.cardColors(containerColor = GtaRowCardBg), border = BorderStroke(1.dp, if (day.isRestDay) GtaCardioMint.copy(alpha = 0.5f) else GtaCardBorder), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${day.dayName} — ${day.title}", color = if (day.isRestDay) GtaCardioMint else GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(day.focusTag, color = if (day.isRestDay) GtaCardioMint else GtaStrengthPink, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                        if (!day.isRestDay) {
                            Spacer(modifier = Modifier.height(8.dp))
                            day.suggestedExerciseIds.forEach { exId ->
                                val ex = FitnessCatalog.exercises.find { it.id == exId }
                                if (ex != null) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(8.dp)).background(GtaSubCardBg).clickable { onStartExercise(ex) }.padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(ex.name, color = GtaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        Text("START →", color = GtaCardioMint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
fun GymKitScreen(profile: UserProfile, onUpdateProfile: (UserProfile) -> Unit) {
    var customGymName by remember { mutableStateOf(profile.selectedGymPreset) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
        item {
            Text("Gym & Machine Inventory", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Select a gym preset or type your gym name, then uncheck machines you don't use.", color = GtaTextSecondary, fontSize = 12.sp)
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
                        label = { Text(gymName) }
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = customGymName, onValueChange = { customGymName = it }, label = { Text("Enter Your Gym Name") }, singleLine = true, modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        val matchedKey = FitnessCatalog.gymPresets.keys.firstOrNull { customGymName.contains(it, ignoreCase = true) }
                        val autoKit = matchedKey?.let { FitnessCatalog.gymPresets[it] } ?: FitnessCatalog.gymPresets["PureGym"]!!
                        onUpdateProfile(profile.copy(selectedGymPreset = customGymName.ifBlank { "My Gym" }, availableEquipment = autoKit))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink)
                ) { Text("Auto-Fill", color = GtaAppBg, fontWeight = FontWeight.Bold) }
            }
        }
        items(FitnessCatalog.allEquipment) { machine ->
            val enabled = profile.availableEquipment.contains(machine)
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(GtaRowCardBg).border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp))
                    .clickable {
                        val updated = if (enabled) profile.availableEquipment - machine else profile.availableEquipment + machine
                        onUpdateProfile(profile.copy(availableEquipment = updated))
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(machine, color = if (enabled) GtaTextPrimary else GtaTextSecondary, fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal)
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
fun ProfileSettingsScreen(profile: UserProfile, logs: List<WorkoutLog>, onUpdateProfile: (UserProfile) -> Unit) {
    var nameText by remember(profile.name) { mutableStateOf(profile.name) }
    var weightText by remember(profile.weightKg) { mutableStateOf(profile.weightKg.toString()) }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    val bmi = FitnessCatalog.calculateBmi(profile)
    val totalCalories = logs.sumOf { it.caloriesBurned }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
        item {
            Text("Body & Nutrition Settings", color = GtaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Set your name, weight, height, and age for calorie & post-workout estimates.", color = GtaTextSecondary, fontSize = 12.sp)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = GtaRowCardBg), border = BorderStroke(1.dp, GtaCardBorder), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameText, onValueChange = { nameText = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Current Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = heightText, onValueChange = { heightText = it }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age (years)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onUpdateProfile(profile.copy(
                                name = nameText.ifBlank { "Player" },
                                weightKg = weightText.toDoubleOrNull() ?: profile.weightKg,
                                heightCm = heightText.toIntOrNull() ?: profile.heightCm,
                                age = ageText.toIntOrNull() ?: profile.age
                            ))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GtaStrengthPink),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("SAVE METRICS", color = GtaAppBg, fontWeight = FontWeight.Black) }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = GtaRowCardBg), border = BorderStroke(1.dp, GtaCardBorder), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceAround) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("BMI", color = GtaTextSecondary, fontSize = 11.sp); Text("$bmi", color = GtaCardioMint, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("SESSIONS", color = GtaTextSecondary, fontSize = 11.sp); Text("${logs.size}", color = GtaStrengthPink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("TOTAL BURNED", color = GtaTextSecondary, fontSize = 11.sp); Text("$totalCalories kcal", color = GtaGoldAccent, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
