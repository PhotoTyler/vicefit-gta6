package com.vicefit.app.model

import androidx.annotation.DrawableRes
import java.time.LocalDate
import java.util.UUID

enum class WorkoutCategory {
    CARDIO, MUSCLE, FOCUS
}

enum class CardioPace(val label: String, val shortLabel: String, val metMultiplier: Double) {
    SLOW("Slow / Steady", "Steady", 0.8),
    MEDIUM("Medium / Tempo", "Tempo", 1.0),
    FAST("Fast / Sprint", "Sprint", 1.3),
    MIX("HIIT / Mixed Speed", "HIIT", 1.18)
}

enum class BuffType(val label: String) {
    PROTEIN("Protein Recovery"),
    COFFEE("Stamina & Focus"),
    WATER("Hydration"),
    MEAL("Nutrition")
}

data class ExerciseItem(
    val id: String,
    val name: String,
    val category: WorkoutCategory,
    val muscleGroup: String,
    val primaryMuscles: List<String>,
    val requiredEquipment: String,
    @DrawableRes val photoRes: Int,
    @DrawableRes val formSpriteSheetRes: Int? = null,
    val phaseLabels: List<String> = listOf("START", "DRIVE", "PEAK", "RETURN"),
    val baseMet: Double,
    val meterGain: Float,
    val defaultSets: Int = 3,
    val defaultReps: Int = 10,
    val defaultWeightKg: Double = 20.0,
    val tempoCue: String = "2-1-2 Controlled",
    val howToSteps: List<String>,
    val proTip: String
)

data class WorkoutLog(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String = LocalDate.now().toString(),
    val exerciseId: String = "",
    val exerciseName: String = "",
    val category: WorkoutCategory = WorkoutCategory.MUSCLE,
    val durationMinutes: Int = 20,
    val pace: CardioPace? = null,
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val sets: Int = 3,
    val caloriesBurned: Int = 0,
    val estimatedPostWeightKg: Double = 0.0,
    val timestampMs: Long = System.currentTimeMillis(),
    val meterGainEarned: Float = 0.34f,
    val isFullCompletion: Boolean = true
)

data class NutritionItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val calories: Int,
    val proteinGrams: Int,
    val buffType: BuffType,
    val effectLabel: String
)

data class NutritionLog(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String = LocalDate.now().toString(),
    val name: String = "",
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val buffType: BuffType = BuffType.MEAL,
    val timestampMs: Long = System.currentTimeMillis()
)

data class BodyShapeInfo(
    val shapeName: String,
    val muscleRating: String,
    val bodyFatRating: String,
    val calorieBalanceTitle: String,
    val calorieBalanceSubtitle: String,
    val netCalories: Int
)

data class UserProfile(
    val onboardingComplete: Boolean = false,
    val name: String = "",
    val weightKg: Double = 0.0,
    val heightCm: Int = 0,
    val age: Int = 0,
    val selectedGymPreset: String = "",
    val availableEquipment: Set<String> = emptySet(),
    val routineEnabled: Boolean = true,
    val strengthLevel: Int = 1,
    val strengthMeter: Float = 0f,
    val cardioLevel: Int = 1,
    val cardioMeter: Float = 0f,
    val focusLevel: Int = 1,
    val focusMeter: Float = 0f,
    val dailyCalorieTarget: Int = 0,
    val strengthWindowProgress: Float = 0f,
    val cardioWindowProgress: Float = 0f,
    val strengthRecoveryUntilMs: Long = 0L,
    val cardioRecoveryUntilMs: Long = 0L,
    val staminaBuffUntilMs: Long = 0L,
    val focusBuffUntilMs: Long = 0L,
    val healthBuffUntilMs: Long = 0L,
    val lastWorkoutDateIso: String = "",
    val streakDays: Int = 0,
    val isFatigued: Boolean = false
)

data class RoutineDay(
    val dayOfWeek: Int,
    val dayName: String,
    val title: String,
    val isRestDay: Boolean,
    val focusTag: String,
    val suggestedExerciseIds: List<String>
)

enum class HudNotificationKind {
    STRENGTH, CARDIO, FOCUS, BUFF, WARNING, LEVEL_UP
}

data class HudNotification(
    val id: Long = System.nanoTime(),
    val title: String,
    val subtitle: String,
    val badgeText: String? = null,
    val kind: HudNotificationKind = HudNotificationKind.STRENGTH
)
