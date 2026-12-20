package com.vicefit.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.R
import com.vicefit.app.data.FitnessCatalog
import com.vicefit.app.model.UserProfile
import com.vicefit.app.ui.theme.*
import kotlin.math.roundToInt

/**
 * Authentic GTA 6 First-Launch Player Setup Screen.
 * All fields start completely blank — zero auto-filled player stats or pre-selected gym.
 */
@Composable
fun OnboardingScreen(
    onCompleteSetup: (UserProfile) -> Unit
) {
    var nameText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var calorieGoalText by remember { mutableStateOf("") }
    var selectedGym by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val parsedWeight = weightText.trim().toDoubleOrNull()
    val parsedHeight = heightText.trim().toIntOrNull()
    val parsedAge = ageText.trim().toIntOrNull()
    val parsedCalGoal = calorieGoalText.trim().toIntOrNull()

    // Live optional maintenance estimate once user types their own weight, height & age
    val suggestedMaintenanceKcal: Int? = remember(parsedWeight, parsedHeight, parsedAge) {
        if (parsedWeight != null && parsedWeight in 30.0..250.0 &&
            parsedHeight != null && parsedHeight in 120..240 &&
            parsedAge != null && parsedAge in 13..100
        ) {
            val bmr = 10.0 * parsedWeight + 6.25 * parsedHeight - 5.0 * parsedAge + 5.0
            (((bmr * 1.45) / 50.0).roundToInt() * 50).coerceIn(1300, 4200)
        } else {
            null
        }
    }

    val isFormValid = nameText.trim().isNotEmpty() &&
        parsedWeight != null && parsedWeight in 30.0..250.0 &&
        parsedHeight != null && parsedHeight in 120..240 &&
        parsedAge != null && parsedAge in 13..100

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaAppBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
    ) {
        // Atmospheric GTA 6 Fitness Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, GtaCardBorder, RoundedCornerShape(18.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.photo_gym_hero),
                    contentDescription = "ViceFit Setup",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    GtaAppBg.copy(alpha = 0.25f),
                                    GtaAppBg.copy(alpha = 0.72f),
                                    GtaAppBg.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                // GTA 6 tri-stat badge top-left
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatDotBadge(Icons.Default.Favorite, GtaStrengthPink)
                    StatDotBadge(Icons.Default.Bolt, GtaCardioMint)
                    StatDotBadge(Icons.Default.Adjust, GtaFocusLavender)
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "FITNESS PROFILE SETUP",
                        color = GtaCardioMint,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Create Your Player Stats",
                        color = GtaTextPrimary,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Enter your real metrics for accurate calorie burn, Body & Nutrition shape, and workout windows.",
                        color = GtaTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Player Metrics Input Card (100% blank until entered by player)
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "YOUR METRICS",
                        color = GtaStrengthPink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.9.sp
                    )

                    OutlinedTextField(
                        value = nameText,
                        onValueChange = {
                            nameText = it
                            errorMessage = null
                        },
                        label = { Text("Player Name") },
                        placeholder = { Text("Enter your name", color = GtaTextMuted) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = {
                                weightText = it
                                errorMessage = null
                            },
                            label = { Text("Weight (kg)") },
                            placeholder = { Text("e.g. 75", color = GtaTextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = {
                                heightText = it
                                errorMessage = null
                            },
                            label = { Text("Height (cm)") },
                            placeholder = { Text("e.g. 178", color = GtaTextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = {
                                ageText = it
                                errorMessage = null
                            },
                            label = { Text("Age") },
                            placeholder = { Text("e.g. 24", color = GtaTextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = calorieGoalText,
                            onValueChange = {
                                calorieGoalText = it
                                errorMessage = null
                            },
                            label = { Text("Daily kcal (optional)") },
                            placeholder = { Text("Auto or custom", color = GtaTextMuted) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.35f)
                        )
                    }

                    AnimatedVisibility(visible = suggestedMaintenanceKcal != null, enter = fadeIn()) {
                        suggestedMaintenanceKcal?.let { est ->
                            Surface(
                                color = GtaCardioMint.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GtaCardioMint.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { calorieGoalText = est.toString() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Est. daily maintenance: $est kcal",
                                        color = GtaCardioMint,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "USE",
                                        color = GtaCardioMint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Optional Gym Selection (starts unselected / blank!)
        item {
            Surface(
                color = GtaRowCardBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "YOUR GYM (OPTIONAL)",
                            color = GtaCardioMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.9.sp
                        )
                        if (selectedGym.isNotEmpty()) {
                            Text(
                                text = "Clear",
                                color = GtaTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { selectedGym = "" }
                            )
                        }
                    }
                    Text(
                        text = "Leave blank to choose later in Gym & Kit, or tap your gym below.",
                        color = GtaTextSecondary,
                        fontSize = 12.sp
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FitnessCatalog.gymPresets.keys.toList()) { gymName ->
                            val isSel = selectedGym == gymName
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedGym = if (isSel) "" else gymName },
                                label = { Text(gymName, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GtaCardioMint,
                                    selectedLabelColor = GtaAppBg
                                )
                            )
                        }
                    }
                }
            }
        }

        if (errorMessage != null) {
            item {
                Surface(
                    color = GtaTiredRed.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GtaTiredRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage!!,
                        color = GtaTiredRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Launch Button
        item {
            Button(
                onClick = {
                    val trimmedName = nameText.trim()
                    when {
                        trimmedName.isEmpty() -> errorMessage = "Please enter your player name."
                        parsedWeight == null || parsedWeight !in 30.0..250.0 -> errorMessage = "Please enter a valid weight between 30 and 250 kg."
                        parsedHeight == null || parsedHeight !in 120..240 -> errorMessage = "Please enter a valid height between 120 and 240 cm."
                        parsedAge == null || parsedAge !in 13..100 -> errorMessage = "Please enter a valid age between 13 and 100."
                        else -> {
                            val finalCalGoal = parsedCalGoal?.coerceIn(1200, 4500)
                                ?: suggestedMaintenanceKcal
                                ?: 2200
                            val gymKit = if (selectedGym.isNotEmpty()) {
                                FitnessCatalog.gymPresets[selectedGym] ?: emptySet()
                            } else {
                                emptySet()
                            }
                            onCompleteSetup(
                                UserProfile(
                                    onboardingComplete = true,
                                    name = trimmedName,
                                    weightKg = parsedWeight,
                                    heightCm = parsedHeight,
                                    age = parsedAge,
                                    dailyCalorieTarget = finalCalGoal,
                                    selectedGymPreset = selectedGym,
                                    availableEquipment = gymKit,
                                    strengthLevel = 1,
                                    strengthMeter = 0f,
                                    cardioLevel = 1,
                                    cardioMeter = 0f,
                                    focusLevel = 1,
                                    focusMeter = 0f,
                                    strengthWindowProgress = 0f,
                                    cardioWindowProgress = 0f
                                )
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFormValid) GtaStrengthPink else GtaCardElevated
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "START FITNESS PROFILE",
                    color = if (isFormValid) GtaAppBg else GtaTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
private fun StatDotBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(GtaAppBg.copy(alpha = 0.8f))
            .border(1.5.dp, color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
    }
}
