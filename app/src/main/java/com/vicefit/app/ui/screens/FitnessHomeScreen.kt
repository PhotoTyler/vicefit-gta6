package com.vicefit.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.data.FitnessCatalog
import com.vicefit.app.model.*
import com.vicefit.app.ui.components.AnimatedRadialStatRing
import com.vicefit.app.ui.components.AnimatedWorkoutWindowBar
import com.vicefit.app.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun GtaFitnessHomeScreen(
    profile: UserProfile,
    logs: List<WorkoutLog>,
    nutritionLogs: List<NutritionLog>,
    onOpenCategory: (WorkoutCategory) -> Unit,
    onOpenFocus: () -> Unit,
    onOpenBodyNutrition: () -> Unit,
    onQuickProtein: () -> Unit,
    onQuickCoffee: () -> Unit,
    onQuickRest: () -> Unit
) {
    // Live 1-minute ticker so recovery countdowns & buffs stay live
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMs = System.currentTimeMillis()
        }
    }

    val todayStr = LocalDate.now().toString()
    val todayLogs = remember(logs, todayStr) { logs.filter { it.dateIso == todayStr } }
    val todayNutrition = remember(nutritionLogs, todayStr) { nutritionLogs.filter { it.dateIso == todayStr } }
    val todayCalories = todayLogs.sumOf { it.caloriesBurned }
    val todayIntake = todayNutrition.sumOf { it.calories }
    val latestPostWeight = todayLogs.firstOrNull()?.estimatedPostWeightKg ?: profile.weightKg

    val strengthDoneToday = todayLogs.any { it.category == WorkoutCategory.MUSCLE }
    val cardioDoneToday = todayLogs.any { it.category == WorkoutCategory.CARDIO }

    val strengthRecoveryLabel = formatRemainingTime(profile.strengthRecoveryUntilMs - nowMs)
    val cardioRecoveryLabel = formatRemainingTime(profile.cardioRecoveryUntilMs - nowMs)

    val hasStaminaBuff = profile.staminaBuffUntilMs > nowMs
    val hasFocusBuff = profile.focusBuffUntilMs > nowMs
    val hasHealthBuff = profile.healthBuffUntilMs > nowMs

    val bodyShape = remember(profile, todayCalories, todayIntake) {
        FitnessCatalog.computeBodyShape(profile, todayCalories, todayIntake)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 18.dp)
    ) {
        // Active GTA 6 Buff Pills (shown smoothly when player has active buffs)
        item {
            AnimatedVisibility(
                visible = hasStaminaBuff || hasFocusBuff || hasHealthBuff || profile.streakDays > 0,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    if (profile.streakDays > 0) {
                        item {
                            BuffStatusPill(
                                label = "${profile.streakDays}d Streak",
                                icon = Icons.Default.LocalFireDepartment,
                                color = GtaGoldAccent
                            )
                        }
                    }
                    if (hasHealthBuff) {
                        item {
                            BuffStatusPill(
                                label = "Health Buffed",
                                icon = Icons.Default.Favorite,
                                color = GtaStrengthPink
                            )
                        }
                    }
                    if (hasStaminaBuff) {
                        item {
                            BuffStatusPill(
                                label = "Stamina Buffed",
                                icon = Icons.Default.Bolt,
                                color = GtaCardioMint
                            )
                        }
                    }
                    if (hasFocusBuff) {
                        item {
                            BuffStatusPill(
                                label = "Focus Buffed",
                                icon = Icons.Default.Adjust,
                                color = GtaFocusLavender
                            )
                        }
                    }
                }
            }
        }

        // 1. STRENGTH WORKOUT CARD + INLINE WORKOUT WINDOW BAR (Exact GTA 6 Layout)
        item {
            GtaRadialStatCard(
                title = "Strength Workout",
                levelText = "Level ${profile.strengthLevel}/4",
                ringProgress = if (strengthDoneToday) 1.0f else profile.strengthMeter,
                accentColor = GtaStrengthPink,
                icon = Icons.Default.Favorite,
                showWorkoutWindow = true,
                windowProgress = if (strengthDoneToday) 1.0f else profile.strengthWindowProgress.coerceAtLeast(profile.strengthMeter),
                isWindowComplete = strengthDoneToday || strengthRecoveryLabel != null,
                recoveryLabel = strengthRecoveryLabel,
                onClick = { onOpenCategory(WorkoutCategory.MUSCLE) }
            )
        }

        // 2. CARDIO WORKOUT CARD + INLINE WORKOUT WINDOW BAR (Exact GTA 6 Layout)
        item {
            GtaRadialStatCard(
                title = "Cardio Workout",
                levelText = "Level ${profile.cardioLevel}/4",
                ringProgress = if (cardioDoneToday) 1.0f else profile.cardioMeter,
                accentColor = GtaCardioMint,
                icon = Icons.Default.Bolt,
                showWorkoutWindow = true,
                windowProgress = if (cardioDoneToday) 1.0f else profile.cardioWindowProgress.coerceAtLeast(profile.cardioMeter),
                isWindowComplete = cardioDoneToday || cardioRecoveryLabel != null,
                recoveryLabel = cardioRecoveryLabel,
                onClick = { onOpenCategory(WorkoutCategory.CARDIO) }
            )
        }

        // 3. FOCUS CARD WITH ANIMATED LAVENDER RING (Opens real Focus Breathing/Meditation!)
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
                recoveryLabel = null,
                subtitleExtra = if (hasFocusBuff) "Focus buffed • Tap for meditation" else "Tap to start guided focus breathing",
                onClick = onOpenFocus
            )
        }

        // 4. AUTHENTIC GTA 6 BODY & NUTRITION CARD
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBodyNutrition() },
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
                                text = "Body & Nutrition",
                                color = GtaTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${bodyShape.shapeName} • Muscle ${bodyShape.muscleRating} • Body Fat ${bodyShape.bodyFatRating}",
                                color = GtaHealthyGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open Body & Nutrition",
                            tint = GtaTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = GtaSubCardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GtaCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = bodyShape.calorieBalanceTitle,
                                    color = GtaTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bodyShape.calorieBalanceSubtitle,
                                    color = GtaTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${profile.weightKg} → $latestPostWeight kg",
                                    color = GtaGoldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "-$todayCalories kcal today",
                                    color = GtaTextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. GTA 6 QUICK RECOVERY & PRE-WORKOUT ACTIONS
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Recovery & Buffs",
                color = GtaTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickBuffTile(
                    title = "Protein",
                    subtitle = "-50% Recovery",
                    icon = Icons.Default.LocalDrink,
                    accent = GtaStrengthPink,
                    onClick = onQuickProtein,
                    modifier = Modifier.weight(1f)
                )
                QuickBuffTile(
                    title = "Coffee",
                    subtitle = "Stamina Buff",
                    icon = Icons.Default.LocalCafe,
                    accent = GtaGoldAccent,
                    onClick = onQuickCoffee,
                    modifier = Modifier.weight(1f)
                )
                QuickBuffTile(
                    title = "Rest",
                    subtitle = "Reset Window",
                    icon = Icons.Default.Bedtime,
                    accent = GtaCardioMint,
                    onClick = onQuickRest,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GtaRadialStatCard(
    title: String,
    levelText: String,
    ringProgress: Float,
    accentColor: Color,
    icon: ImageVector,
    showWorkoutWindow: Boolean,
    windowProgress: Float,
    isWindowComplete: Boolean,
    recoveryLabel: String?,
    subtitleExtra: String? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = GtaRowCardBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isWindowComplete) accentColor.copy(alpha = 0.45f) else GtaCardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                    if (subtitleExtra != null) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitleExtra,
                            color = accentColor.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                AnimatedRadialStatRing(
                    progress = ringProgress,
                    accentColor = accentColor,
                    icon = icon,
                    contentDescription = title,
                    size = 52.dp,
                    strokeWidth = 4.5.dp,
                    isPulsing = isWindowComplete
                )
            }

            if (showWorkoutWindow) {
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedWorkoutWindowBar(
                    progress = windowProgress,
                    accentColor = accentColor,
                    isWindowComplete = isWindowComplete,
                    recoveryRemainingLabel = recoveryLabel
                )
            }
        }
    }
}

@Composable
private fun BuffStatusPill(label: String, icon: ImageVector, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
            Text(
                text = label,
                color = color,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickBuffTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        color = GtaRowCardBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GtaCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f))
                    .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, color = GtaTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = GtaTextSecondary, fontSize = 10.sp)
        }
    }
}

fun formatRemainingTime(remainingMs: Long): String? {
    if (remainingMs <= 0L) return null
    val totalMin = (remainingMs / 60_000L).coerceAtLeast(1L)
    val hrs = totalMin / 60
    val mins = totalMin % 60
    return if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
}
