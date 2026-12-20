package com.vicefit.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vicefit.app.model.NutritionLog
import com.vicefit.app.model.UserProfile
import com.vicefit.app.model.WorkoutLog

class LocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("vicefit_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadProfile(): UserProfile {
        val json = prefs.getString("user_profile", null)
        return if (json != null) {
            try {
                val parsed = gson.fromJson(json, UserProfile::class.java)
                val hasEnteredStats = parsed.name.isNotBlank() &&
                    parsed.weightKg >= 30.0 &&
                    parsed.heightCm >= 120 &&
                    parsed.age >= 13
                parsed.copy(
                    onboardingComplete = parsed.onboardingComplete && hasEnteredStats,
                    name = parsed.name ?: "",
                    selectedGymPreset = parsed.selectedGymPreset ?: "",
                    availableEquipment = parsed.availableEquipment ?: emptySet(),
                    strengthLevel = parsed.strengthLevel.coerceIn(1, 4),
                    cardioLevel = parsed.cardioLevel.coerceIn(1, 4),
                    focusLevel = parsed.focusLevel.coerceIn(1, 4),
                    lastWorkoutDateIso = parsed.lastWorkoutDateIso ?: ""
                )
            } catch (_: Exception) {
                defaultProfile()
            }
        } else {
            defaultProfile()
        }
    }

    private fun defaultProfile(): UserProfile {
        return UserProfile(
            onboardingComplete = false,
            name = "",
            weightKg = 0.0,
            heightCm = 0,
            age = 0,
            dailyCalorieTarget = 0,
            selectedGymPreset = "",
            availableEquipment = emptySet(),
            strengthMeter = 0f,
            cardioMeter = 0f,
            focusMeter = 0f,
            strengthWindowProgress = 0f,
            cardioWindowProgress = 0f
        )
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit().putString("user_profile", gson.toJson(profile)).apply()
    }

    fun loadLogs(): List<WorkoutLog> {
        val json = prefs.getString("workout_logs", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<WorkoutLog>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveLogs(logs: List<WorkoutLog>) {
        prefs.edit().putString("workout_logs", gson.toJson(logs)).apply()
    }

    fun loadNutritionLogs(): List<NutritionLog> {
        val json = prefs.getString("nutrition_logs", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<NutritionLog>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveNutritionLogs(logs: List<NutritionLog>) {
        prefs.edit().putString("nutrition_logs", gson.toJson(logs)).apply()
    }
}
