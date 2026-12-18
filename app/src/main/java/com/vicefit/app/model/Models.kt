package com.vicefit.app.model

import java.time.LocalDate
import java.util.UUID

enum class WorkoutCategory {
    CARDIO, MUSCLE
}

enum class CardioPace(val label: String, val metMultiplier: Double) {
    SLOW("Slow / Steady", 0.8),
    MEDIUM("Medium / Tempo", 1.0),
    FAST("Fast / Sprint", 1.3),
    MIX("HIIT / Mixed Speed", 1.18)
}

data class ExerciseItem(
    val id: String,
    val name: String,
    val category: WorkoutCategory,
    val muscleGroup: String,
    val requiredEquipment: String,
    val baseMet: Double,
    val meterGain: Float,
    val howToSteps: List<String>,
    val proTip: String
)

data class WorkoutLog(
    val id: String = UUID.randomUUID().toString(),
    val dateIso: String = LocalDate.now().toString(),
    val exerciseId: String,
    val exerciseName: String,
    val category: WorkoutCategory,
    val durationMinutes: Int = 20,
    val pace: CardioPace? = null,
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val sets: Int = 3,
    val caloriesBurned: Int = 0,
    val estimatedPostWeightKg: Double = 0.0
)

data class UserProfile(
    val name: String = "Player",
    val weightKg: Double = 78.0,
    val heightCm: Int = 178,
    val age: Int = 25,
    val selectedGymPreset: String = "PureGym",
    val availableEquipment: Set<String> = emptySet(),
    val routineEnabled: Boolean = true,
    val strengthLevel: Int = 1,
    val strengthMeter: Float = 0.35f,
    val cardioLevel: Int = 1,
    val cardioMeter: Float = 0.30f,
    val focusLevel: Int = 1,
    val focusMeter: Float = 0.50f
)

data class RoutineDay(
    val dayOfWeek: Int,
    val dayName: String,
    val title: String,
    val isRestDay: Boolean,
    val focusTag: String,
    val suggestedExerciseIds: List<String>
)
