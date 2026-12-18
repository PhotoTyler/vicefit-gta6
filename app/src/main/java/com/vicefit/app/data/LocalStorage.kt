package com.vicefit.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vicefit.app.model.UserProfile
import com.vicefit.app.model.WorkoutLog

class LocalStorage(context: Context) {
    private val prefs = context.getSharedPreferences("vicefit_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadProfile(): UserProfile {
        val json = prefs.getString("user_profile", null)
        return if (json != null) {
            try {
                gson.fromJson(json, UserProfile::class.java)
            } catch (_: Exception) {
                defaultProfile()
            }
        } else {
            defaultProfile()
        }
    }

    private fun defaultProfile(): UserProfile {
        return UserProfile(
            availableEquipment = FitnessCatalog.gymPresets["PureGym"] ?: FitnessCatalog.allEquipment.toSet()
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
}
