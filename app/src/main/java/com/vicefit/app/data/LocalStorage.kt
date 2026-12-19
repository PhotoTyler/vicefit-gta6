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
                // Guard against legacy JSON missing newer fields
                parsed.copy(
                    name = parsed.name.ifBlank { "Player" },
                    selectedGymPreset = parsed.selectedGymPreset ?: "",
                    availableEquipment = parsed.availableEquipment ?: emptySet(),
                    strengthLevel = parsed.strengthLevel.coerceIn(1, 4),
                    cardioLevel = parsed.cardioLevel.coerceIn(1, 4),
                    focusLevel = parsed.focusLevel.coerceIn(1, 4),
                    dailyCalorieTarget = if (parsed.dailyCalorieTarget <= 0) 2200 else parsed.dailyCalorieTarget,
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
            selectedGymPreset = "",
            availableEquipment = emptySet()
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
