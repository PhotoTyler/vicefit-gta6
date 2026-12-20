package com.vicefit.app.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.model.HudNotification
import com.vicefit.app.model.HudNotificationKind
import com.vicefit.app.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact GTA 6 Circular Radial Progress Gauge with smooth spring sweep,
 * soft glowing arc tip, and centered vector icon.
 */
@Composable
fun AnimatedRadialStatRing(
    progress: Float,
    accentColor: Color,
    icon: ImageVector,
    contentDescription: String,
    size: Dp = 52.dp,
    strokeWidth: Dp = 4.5.dp,
    isPulsing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val clampedTarget = progress.coerceIn(0f, 1.0f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "ring_sweep"
    )

    val infinite = rememberInfiniteTransition(label = "ring_pulse")
    val haloAlpha by infinite.animateFloat(
        initialValue = if (isPulsing) 0.12f else 0.04f,
        targetValue = if (isPulsing) 0.34f else 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_alpha"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val radius = (this.size.minDimension - strokePx) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Dark matte track
            drawArc(
                color = GtaRingTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0.005f) {
                // Soft outer neon halo
                drawArc(
                    color = accentColor.copy(alpha = haloAlpha),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx * 2.3f, cap = StrokeCap.Round)
                )

                // Crisp active arc
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Bright leading-edge glow dot
                val endAngleRad = (-90.0 + 360.0 * animatedProgress) * (PI / 180.0)
                val tip = Offset(
                    center.x + (cos(endAngleRad) * radius).toFloat(),
                    center.y + (sin(endAngleRad) * radius).toFloat()
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = strokePx * 0.42f,
                    center = tip
                )
            }
        }

        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = GtaTextPrimary,
            modifier = Modifier.size(size * 0.38f)
        )
    }
}

/**
 * Authentic GTA 6 inline "Workout window" bar with animated fill,
 * sweeping light sheen, crisp white vertical threshold marker at 75%,
 * and recovery countdown status.
 */
@Composable
fun AnimatedWorkoutWindowBar(
    progress: Float,
    accentColor: Color,
    isWindowComplete: Boolean,
    recoveryRemainingLabel: String?,
    modifier: Modifier = Modifier
) {
    val animatedFill by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1.0f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "window_fill"
    )

    val shimmerTransition = rememberInfiniteTransition(label = "bar_shimmer")
    val shimmerX by shimmerTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    val statusText = when {
        isWindowComplete && recoveryRemainingLabel != null -> "Workout complete • Rest $recoveryRemainingLabel"
        isWindowComplete -> "Workout complete"
        else -> "Workout window"
    }

    Surface(
        color = GtaSubCardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (isWindowComplete) accentColor.copy(alpha = 0.45f) else GtaCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = statusText,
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

            // Progress track + animated sheen + authentic white threshold marker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(GtaRingTrack)
            ) {
                if (animatedFill > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFill)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(accentColor.copy(alpha = 0.78f), accentColor)
                                )
                            )
                    )

                    // Moving subtle sheen highlight across the filled segment
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(animatedFill)
                            .fillMaxHeight()
                    ) {
                        val cx = size.width * shimmerX
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.35f),
                                    Color.Transparent
                                ),
                                startX = cx - 36f,
                                endX = cx + 36f
                            )
                        )
                    }
                }

                // Authentic GTA 6 white threshold marker at 75%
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

/**
 * GTA 6-style sliding HUD notification toast (e.g. "+14% Strength Workout",
 * "Protein reduced your recovery time", "Workout Complete — Time to rest and recover").
 */
@Composable
fun GtaHudToastBanner(
    notification: HudNotification?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = notification != null,
        enter = slideInVertically(
            initialOffsetY = { -it - 40 },
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        ) + fadeIn(animationSpec = tween(220)),
        exit = slideOutVertically(
            targetOffsetY = { -it - 40 },
            animationSpec = tween(260)
        ) + fadeOut(animationSpec = tween(200)),
        modifier = modifier
    ) {
        notification?.let { hud ->
            val accent = when (hud.kind) {
                HudNotificationKind.STRENGTH -> GtaStrengthPink
                HudNotificationKind.CARDIO -> GtaCardioMint
                HudNotificationKind.FOCUS -> GtaFocusLavender
                HudNotificationKind.BUFF -> GtaGoldAccent
                HudNotificationKind.WARNING -> GtaTiredRed
                HudNotificationKind.LEVEL_UP -> GtaGoldAccent
            }
            val icon = when (hud.kind) {
                HudNotificationKind.STRENGTH -> Icons.Default.Favorite
                HudNotificationKind.CARDIO -> Icons.Default.Bolt
                HudNotificationKind.FOCUS -> Icons.Default.Adjust
                HudNotificationKind.BUFF -> Icons.Default.LocalDrink
                HudNotificationKind.WARNING -> Icons.Default.Warning
                HudNotificationKind.LEVEL_UP -> Icons.Default.EmojiEvents
            }

            Surface(
                color = GtaCardElevated.copy(alpha = 0.96f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onDismiss() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Neon GTA HUD vertical left bar
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .fillMaxHeight()
                            .background(accent)
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.18f))
                                .border(1.5.dp, accent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hud.title,
                                color = GtaTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = hud.subtitle,
                                color = GtaTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        hud.badgeText?.let { badge ->
                            Surface(
                                color = accent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = badge,
                                    color = accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * GTA 6-style top-left teal Stamina bar used during live interactive workouts.
 */
@Composable
fun GtaStaminaBar(
    stamina: Float,
    modifier: Modifier = Modifier
) {
    val animStamina by animateFloatAsState(
        targetValue = stamina.coerceIn(0f, 1f),
        animationSpec = tween(350, easing = FastOutSlowInEasing),
        label = "stamina_anim"
    )
    val barColor = if (animStamina < 0.25f) GtaTiredRed else GtaCardioMint

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = barColor, modifier = Modifier.size(13.dp))
                Text(
                    text = if (animStamina < 0.25f) "LOW STAMINA — RECOVER" else "STAMINA",
                    color = barColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
            Text(
                text = "${(animStamina * 100).toInt()}%",
                color = GtaTextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(GtaRingTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animStamina)
                    .fillMaxHeight()
                    .background(barColor)
            )
        }
    }
}

/**
 * Full-screen GTA 6 "WORKOUT COMPLETE" / "LEVEL UP" animated celebration modal
 * with animated radial ring fill, count-up calories, and instant Protein Shake recovery action.
 */
@Composable
fun WorkoutCompleteOverlay(
    exerciseName: String,
    categoryLabel: String,
    accentColor: Color,
    icon: ImageVector,
    xpPercentEarned: Int,
    caloriesBurned: Int,
    estimatedWeightKg: Double,
    leveledUpTo: Int?,
    onTakeProtein: () -> Unit,
    onContinue: () -> Unit
) {
    var launched by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { launched = true }

    val cardScale by animateFloatAsState(
        targetValue = if (launched) 1f else 0.86f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "complete_scale"
    )
    val animatedCalories by animateIntAsState(
        targetValue = if (launched) caloriesBurned else 0,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "cal_countup"
    )
    val ringFill by animateFloatAsState(
        targetValue = if (launched) 1f else 0.1f,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "complete_ring"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(enabled = false) {}
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = GtaRowCardBg,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .scale(cardScale)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (leveledUpTo != null) {
                    Surface(
                        color = GtaGoldAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, GtaGoldAccent)
                    ) {
                        Text(
                            text = "LEVEL UP • LEVEL $leveledUpTo/4",
                            color = GtaGoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                AnimatedRadialStatRing(
                    progress = ringFill,
                    accentColor = accentColor,
                    icon = icon,
                    contentDescription = "Workout Complete",
                    size = 78.dp,
                    strokeWidth = 6.dp,
                    isPulsing = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Workout Complete",
                    color = GtaTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Time to rest and recover",
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$exerciseName • +$xpPercentEarned% $categoryLabel",
                    color = GtaTextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = GtaSubCardBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("BURNED", color = GtaTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("$animatedCalories kcal", color = GtaGoldAccent, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(GtaCardBorder)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("EST. WEIGHT", color = GtaTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("$estimatedWeightKg kg", color = GtaCardioMint, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Authentic GTA 6 post-workout prompt: drink protein to cut recovery time by 50%!
                OutlinedButton(
                    onClick = onTakeProtein,
                    border = BorderStroke(1.dp, GtaGoldAccent.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Default.LocalDrink, contentDescription = null, tint = GtaGoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DRINK PROTEIN (-50% RECOVERY)",
                        color = GtaGoldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "DONE",
                        color = GtaAppBg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }
    }
}
