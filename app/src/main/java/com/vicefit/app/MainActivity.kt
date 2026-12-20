package com.vicefit.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.data.FitnessCatalog
import com.vicefit.app.data.LocalStorage
import com.vicefit.app.model.*
import com.vicefit.app.ui.components.GtaHudToastBanner
import com.vicefit.app.ui.components.WorkoutCompleteOverlay
import com.vicefit.app.ui.screens.*
import com.vicefit.app.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            ViceFitTheme {
                ViceFitApp()
            }
        }
    }
}

enum class MainTab(val title: String) {
    FITNESS("Fitness"),
    TRAIN("Train"),
    ROUTINE("Routine"),
    CALENDAR("Calendar"),
    BODY("Body")
}

private data class CompletionSummary(
    val exerciseName: String,
    val categoryLabel: String,
    val category: WorkoutCategory,
    val xpPercent: Int,
    val caloriesBurned: Int,
    val estimatedWeightKg: Double,
    val leveledUpTo: Int?
)

@Composable
fun ViceFitApp() {
    val context = LocalContext.current
    val storage = remember { LocalStorage(context) }

    var profile by remember { mutableStateOf(storage.loadProfile()) }
    var logs by remember { mutableStateOf(storage.loadLogs()) }
    var nutritionLogs by remember { mutableStateOf(storage.loadNutritionLogs()) }

    var currentTab by remember { mutableStateOf(MainTab.FITNESS) }
    var preselectedCategory by remember { mutableStateOf(WorkoutCategory.MUSCLE) }
    var activeExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var showFocusSession by remember { mutableStateOf(false) }
    var showGymKit by remember { mutableStateOf(false) }

    var hudNotification by remember { mutableStateOf<HudNotification?>(null) }
    var completionOverlay by remember { mutableStateOf<CompletionSummary?>(null) }

    // Auto-dismiss HUD toast after 3.4s
    LaunchedEffect(hudNotification?.id) {
        if (hudNotification != null) {
            delay(3400L)
            hudNotification = null
        }
    }

    fun showHud(title: String, subtitle: String, badge: String? = null, kind: HudNotificationKind) {
        hudNotification = HudNotification(
            title = title,
            subtitle = subtitle,
            badgeText = badge,
            kind = kind
        )
    }

    fun updateProfile(updated: UserProfile) {
        profile = updated
        storage.saveProfile(updated)
    }

    fun applyProteinRecovery(proteinName: String = "Vice Protein Shake", calories: Int = 190, proteinGrams: Int = 32) {
        val now = System.currentTimeMillis()
        val log = NutritionLog(
            name = proteinName,
            calories = calories,
            proteinGrams = proteinGrams,
            buffType = BuffType.PROTEIN
        )
        val updatedNutr = listOf(log) + nutritionLogs
        nutritionLogs = updatedNutr
        storage.saveNutritionLogs(updatedNutr)

        // Authentic GTA 6 mechanic: Protein reduces remaining recovery time by 50% & buffs Health!
        val newStrRec = if (profile.strengthRecoveryUntilMs > now) {
            now + ((profile.strengthRecoveryUntilMs - now) / 2L)
        } else {
            profile.strengthRecoveryUntilMs
        }
        val newCardioRec = if (profile.cardioRecoveryUntilMs > now) {
            now + ((profile.cardioRecoveryUntilMs - now) / 2L)
        } else {
            profile.cardioRecoveryUntilMs
        }

        updateProfile(
            profile.copy(
                strengthRecoveryUntilMs = newStrRec,
                cardioRecoveryUntilMs = newCardioRec,
                healthBuffUntilMs = now + 2 * 60 * 60 * 1000L
            )
        )
        showHud(
            title = "Fitness",
            subtitle = "Protein reduced your recovery time • Health buffed",
            badge = "-50%",
            kind = HudNotificationKind.BUFF
        )
    }

    fun applyFuelItem(item: NutritionItem) {
        val now = System.currentTimeMillis()
        when (item.buffType) {
            BuffType.PROTEIN -> applyProteinRecovery(item.name, item.calories, item.proteinGrams)
            BuffType.COFFEE -> {
                val updatedNutr = listOf(
                    NutritionLog(name = item.name, calories = item.calories, proteinGrams = item.proteinGrams, buffType = item.buffType)
                ) + nutritionLogs
                nutritionLogs = updatedNutr
                storage.saveNutritionLogs(updatedNutr)
                updateProfile(
                    profile.copy(
                        staminaBuffUntilMs = now + 90 * 60 * 1000L,
                        focusBuffUntilMs = now + 90 * 60 * 1000L,
                        isFatigued = false
                    )
                )
                showHud(
                    title = item.name,
                    subtitle = "Stamina buffed • Focus buffed",
                    badge = "BUFF",
                    kind = HudNotificationKind.BUFF
                )
            }
            BuffType.WATER -> {
                val updatedNutr = listOf(
                    NutritionLog(name = item.name, calories = 0, proteinGrams = 0, buffType = item.buffType)
                ) + nutritionLogs
                nutritionLogs = updatedNutr
                storage.saveNutritionLogs(updatedNutr)
                updateProfile(
                    profile.copy(
                        staminaBuffUntilMs = now + 45 * 60 * 1000L,
                        focusBuffUntilMs = now + 45 * 60 * 1000L
                    )
                )
                showHud(
                    title = "Hydrated",
                    subtitle = "Stamina & Focus refreshed",
                    badge = "+H2O",
                    kind = HudNotificationKind.CARDIO
                )
            }
            BuffType.MEAL -> {
                val updatedNutr = listOf(
                    NutritionLog(name = item.name, calories = item.calories, proteinGrams = item.proteinGrams, buffType = item.buffType)
                ) + nutritionLogs
                nutritionLogs = updatedNutr
                storage.saveNutritionLogs(updatedNutr)
                updateProfile(profile.copy(healthBuffUntilMs = now + 60 * 60 * 1000L))
                showHud(
                    title = item.name,
                    subtitle = "+${item.calories} kcal • ${item.proteinGrams}g protein logged",
                    badge = "+FUEL",
                    kind = HudNotificationKind.BUFF
                )
            }
        }
    }

    fun applySleepAndResetWindow() {
        updateProfile(
            profile.copy(
                isFatigued = false,
                strengthRecoveryUntilMs = 0L,
                cardioRecoveryUntilMs = 0L,
                strengthWindowProgress = 0f,
                cardioWindowProgress = 0f
            )
        )
        showHud(
            title = "Workout window open!",
            subtitle = "Well Rested • Full stamina restored",
            badge = "OPEN",
            kind = HudNotificationKind.CARDIO
        )
    }

    fun completeWorkout(log: WorkoutLog, exercise: ExerciseItem) {
        val updatedLogs = listOf(log) + logs
        logs = updatedLogs
        storage.saveLogs(updatedLogs)

        val todayStr = LocalDate.now().toString()
        val yesterdayStr = LocalDate.now().minusDays(1).toString()
        val nextStreak = when (profile.lastWorkoutDateIso) {
            todayStr -> profile.streakDays.coerceAtLeast(1)
            yesterdayStr -> profile.streakDays + 1
            else -> 1
        }

        val now = System.currentTimeMillis()
        val recoveryDurationMs = 8 * 60 * 60 * 1000L // 8h recovery window (4h with protein!)
        val gain = log.meterGainEarned
        var newProfile = profile.copy(
            lastWorkoutDateIso = todayStr,
            streakDays = nextStreak
        )
        var leveledUpTo: Int? = null

        if (exercise.category == WorkoutCategory.MUSCLE) {
            var meter = profile.strengthMeter + gain
            var lvl = profile.strengthLevel
            if (meter >= 1.0f) {
                if (lvl < 4) {
                    lvl += 1
                    meter -= 1.0f
                    leveledUpTo = lvl
                } else {
                    meter = 1.0f
                }
            }
            newProfile = newProfile.copy(
                strengthLevel = lvl,
                strengthMeter = meter,
                strengthWindowProgress = 1.0f,
                strengthRecoveryUntilMs = now + recoveryDurationMs
            )
        } else {
            var meter = profile.cardioMeter + gain
            var lvl = profile.cardioLevel
            if (meter >= 1.0f) {
                if (lvl < 4) {
                    lvl += 1
                    meter -= 1.0f
                    leveledUpTo = lvl
                } else {
                    meter = 1.0f
                }
            }
            newProfile = newProfile.copy(
                cardioLevel = lvl,
                cardioMeter = meter,
                cardioWindowProgress = 1.0f,
                cardioRecoveryUntilMs = now + recoveryDurationMs
            )
        }

        val newFocusMeter = (newProfile.focusMeter + 0.10f).coerceAtMost(1.0f)
        newProfile = newProfile.copy(focusMeter = newFocusMeter)
        updateProfile(newProfile)

        completionOverlay = CompletionSummary(
            exerciseName = log.exerciseName,
            categoryLabel = if (exercise.category == WorkoutCategory.CARDIO) "Cardio" else "Strength",
            category = exercise.category,
            xpPercent = (gain * 100).roundToInt(),
            caloriesBurned = log.caloriesBurned,
            estimatedWeightKg = log.estimatedPostWeightKg,
            leveledUpTo = leveledUpTo
        )
    }

    fun completeFocusSession(minutes: Int) {
        val now = System.currentTimeMillis()
        val gain = (0.18f + minutes * 0.06f).coerceAtMost(0.50f)
        var meter = profile.focusMeter + gain
        var lvl = profile.focusLevel
        var leveled = false
        if (meter >= 1.0f) {
            if (lvl < 4) {
                lvl += 1
                meter -= 1.0f
                leveled = true
            } else {
                meter = 1.0f
            }
        }
        updateProfile(
            profile.copy(
                focusLevel = lvl,
                focusMeter = meter,
                focusBuffUntilMs = now + 2 * 60 * 60 * 1000L,
                isFatigued = false
            )
        )
        showFocusSession = false
        showHud(
            title = if (leveled) "Focus Level $lvl/4!" else "Focus Meditation Complete",
            subtitle = "+${(gain * 100).roundToInt()}% Focus • Focus buffed",
            badge = if (leveled) "LVL $lvl" else "+${(gain * 100).roundToInt()}%",
            kind = if (leveled) HudNotificationKind.LEVEL_UP else HudNotificationKind.FOCUS
        )
    }

    if (!profile.onboardingComplete) {
        OnboardingScreen(
            onCompleteSetup = { newProfile ->
                updateProfile(newProfile)
                showHud(
                    title = "Welcome, ${newProfile.name}",
                    subtitle = "Profile ready • Workout windows open!",
                    badge = "LVL 1",
                    kind = HudNotificationKind.CARDIO
                )
            }
        )
        return
    }

    val todayStr = LocalDate.now().toString()
    val todayCalories = remember(logs, todayStr) {
        logs.filter { it.dateIso == todayStr }.sumOf { it.caloriesBurned }
    }

    Box(modifier = Modifier.fillMaxSize().background(GtaAppBg)) {
        Scaffold(
            containerColor = GtaAppBg,
            topBar = {
                val sectionLabel = when {
                    activeExercise != null -> activeExercise!!.name
                    showFocusSession -> "Focus"
                    showGymKit -> "Gym & Kit"
                    currentTab == MainTab.FITNESS -> "Fitness"
                    currentTab == MainTab.TRAIN -> "Workouts"
                    currentTab == MainTab.ROUTINE -> "Routine"
                    currentTab == MainTab.CALENDAR -> "Activity Log"
                    else -> "Body & Nutrition"
                }
                GtaFitnessHeader(
                    profile = profile,
                    todayCalories = todayCalories,
                    sectionLabel = sectionLabel,
                    onOpenGymKit = {
                        activeExercise = null
                        showFocusSession = false
                        showGymKit = true
                    },
                    onOpenProfile = {
                        activeExercise = null
                        showFocusSession = false
                        showGymKit = false
                        currentTab = MainTab.BODY
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = GtaHeaderBg,
                    contentColor = GtaTextPrimary,
                    tonalElevation = 0.dp
                ) {
                    MainTab.entries.forEach { tab ->
                        val selected = currentTab == tab && activeExercise == null && !showFocusSession && !showGymKit
                        val icon = when (tab) {
                            MainTab.FITNESS -> Icons.Default.Favorite
                            MainTab.TRAIN -> Icons.Default.FitnessCenter
                            MainTab.ROUTINE -> Icons.Default.EventRepeat
                            MainTab.CALENDAR -> Icons.Default.CalendarMonth
                            MainTab.BODY -> Icons.Default.Person
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                activeExercise = null
                                showFocusSession = false
                                showGymKit = false
                                currentTab = tab
                            },
                            icon = { Icon(icon, contentDescription = tab.title, modifier = Modifier.size(21.dp)) },
                            label = { Text(tab.title, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) },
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
            val routeKey: Any = activeExercise?.id ?: when {
                showFocusSession -> "focus"
                showGymKit -> "gym_kit"
                else -> currentTab
            }

            AnimatedContent(
                targetState = routeKey,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 18 })
                        .togetherWith(fadeOut(tween(170)))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                label = "screen_transition"
            ) { _ ->
                val selectedEx = activeExercise
                when {
                    selectedEx != null -> {
                        val lastLog = logs.firstOrNull { it.exerciseId == selectedEx.id }
                        ExerciseActionScreen(
                            exercise = selectedEx,
                            profile = profile,
                            lastLog = lastLog,
                            onBack = { activeExercise = null },
                            onSetCompletedToast = { setNum, totalSets, pct ->
                                showHud(
                                    title = "Strength Workout",
                                    subtitle = "Set $setNum/$totalSets complete • Rest & refill stamina",
                                    badge = "+$pct%",
                                    kind = HudNotificationKind.STRENGTH
                                )
                            },
                            onCompleteWorkout = { newLog ->
                                completeWorkout(newLog, selectedEx)
                                activeExercise = null
                            }
                        )
                    }
                    showFocusSession -> {
                        FocusSessionScreen(
                            profile = profile,
                            onBack = { showFocusSession = false },
                            onCompleteFocus = { mins -> completeFocusSession(mins) }
                        )
                    }
                    showGymKit -> {
                        GymKitScreen(
                            profile = profile,
                            onBack = { showGymKit = false },
                            onUpdateProfile = {
                                updateProfile(it)
                            }
                        )
                    }
                    else -> {
                        when (currentTab) {
                            MainTab.FITNESS -> GtaFitnessHomeScreen(
                                profile = profile,
                                logs = logs,
                                nutritionLogs = nutritionLogs,
                                onOpenCategory = { cat ->
                                    preselectedCategory = cat
                                    currentTab = MainTab.TRAIN
                                },
                                onOpenFocus = { showFocusSession = true },
                                onOpenBodyNutrition = { currentTab = MainTab.BODY },
                                onQuickProtein = { applyProteinRecovery() },
                                onQuickCoffee = {
                                    applyFuelItem(FitnessCatalog.quickFuelItems.first { it.id == "espresso" })
                                },
                                onQuickRest = { applySleepAndResetWindow() }
                            )
                            MainTab.TRAIN -> StartLaneScreen(
                                profile = profile,
                                logs = logs,
                                initialCategory = preselectedCategory,
                                onSelectExercise = { activeExercise = it },
                                onOpenFocus = { showFocusSession = true },
                                onOpenGymKit = { showGymKit = true }
                            )
                            MainTab.ROUTINE -> RoutineScreen(
                                profile = profile,
                                onToggleRoutine = { enabled ->
                                    updateProfile(profile.copy(routineEnabled = enabled))
                                },
                                onStartExercise = { activeExercise = it }
                            )
                            MainTab.CALENDAR -> CalendarScreen(
                                logs = logs,
                                onDeleteLog = { id ->
                                    val updated = logs.filterNot { it.id == id }
                                    logs = updated
                                    storage.saveLogs(updated)
                                }
                            )
                            MainTab.BODY -> BodyNutritionScreen(
                                profile = profile,
                                logs = logs,
                                nutritionLogs = nutritionLogs,
                                onUpdateProfile = {
                                    updateProfile(it)
                                    showHud(
                                        title = "Metrics Saved",
                                        subtitle = "${it.name} • ${it.weightKg}kg • ${it.heightCm}cm",
                                        badge = "OK",
                                        kind = HudNotificationKind.CARDIO
                                    )
                                },
                                onConsumeFuel = { applyFuelItem(it) },
                                onResetRest = { applySleepAndResetWindow() }
                            )
                        }
                    }
                }
            }
        }

        // Floating GTA 6 HUD Toast Notification (top overlay)
        GtaHudToastBanner(
            notification = hudNotification,
            onDismiss = { hudNotification = null },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        // Full-Screen GTA 6 Workout Complete / Level Up Celebration Overlay
        completionOverlay?.let { summary ->
            val accent = if (summary.category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink
            val icon = if (summary.category == WorkoutCategory.CARDIO) Icons.Default.Bolt else Icons.Default.Favorite
            WorkoutCompleteOverlay(
                exerciseName = summary.exerciseName,
                categoryLabel = summary.categoryLabel,
                accentColor = accent,
                icon = icon,
                xpPercentEarned = summary.xpPercent,
                caloriesBurned = summary.caloriesBurned,
                estimatedWeightKg = summary.estimatedWeightKg,
                leveledUpTo = summary.leveledUpTo,
                onTakeProtein = {
                    applyProteinRecovery()
                    completionOverlay = null
                },
                onContinue = {
                    completionOverlay = null
                }
            )
        }
    }
}

@Composable
fun GtaFitnessHeader(
    profile: UserProfile,
    todayCalories: Int,
    sectionLabel: String,
    onOpenGymKit: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val (conditionText, conditionColor) = when {
        profile.isFatigued -> "Tired" to GtaTiredRed
        todayCalories >= 450 -> "Pumped" to GtaStrengthPink
        todayCalories > 0 -> "Active" to GtaCardioMint
        profile.strengthRecoveryUntilMs == 0L && profile.cardioRecoveryUntilMs == 0L -> "Well Rested" to GtaHealthyGreen
        else -> "Healthy" to GtaHealthyGreen
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GtaAppBg)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Authentic GTA 6 Top Bar: Player Name + Condition on left, Gym Pill + Profile/Gym icon on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.clickable { onOpenProfile() }) {
                Text(
                    text = profile.name.ifBlank { "Player" },
                    color = GtaTextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(conditionColor)
                    )
                    Text(
                        text = conditionText,
                        color = conditionColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.clickable { onOpenGymKit() },
                    color = GtaRowCardBg,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        if (profile.selectedGymPreset.isBlank()) GtaStrengthPink.copy(alpha = 0.5f) else GtaCardBorder
                    )
                ) {
                    Text(
                        text = if (profile.selectedGymPreset.isBlank()) "Set Gym" else profile.selectedGymPreset,
                        color = if (profile.selectedGymPreset.isBlank()) GtaStrengthPink else GtaTextSecondary,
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
            text = sectionLabel,
            color = GtaTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
