package com.vicefit.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.model.ExerciseItem
import com.vicefit.app.model.WorkoutCategory
import com.vicefit.app.ui.theme.*
import kotlin.math.*

/**
 * Crisp real-photography thumbnail for exercise rows with category rim glow and optional completion badge.
 */
@Composable
fun MachineThumbnail(
    @DrawableRes photoRes: Int,
    contentDescription: String,
    category: WorkoutCategory,
    completedToday: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accent = when (category) {
        WorkoutCategory.CARDIO -> GtaCardioMint
        WorkoutCategory.MUSCLE -> GtaStrengthPink
        WorkoutCategory.FOCUS -> GtaFocusLavender
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GtaSubCardBg)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
    ) {
        Image(
            painter = painterResource(id = photoRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle moody vignette to blend seamlessly into GTA 6 dark cards
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, GtaAppBg.copy(alpha = 0.55f))
                    )
                )
        )
        // Subtle accent corner indicator strip at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.5.dp)
                .background(accent.copy(alpha = 0.85f))
        )
        if (completedToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done today",
                    tint = GtaAppBg,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * Full-bleed photographic hero card for active exercise detail screen or feature headers.
 */
@Composable
fun ExercisePhotoHero(
    @DrawableRes photoRes: Int,
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GtaCardBorder, RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = photoRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            GtaAppBg.copy(alpha = 0.15f),
                            GtaAppBg.copy(alpha = 0.45f),
                            GtaAppBg.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Surface(
            color = accentColor.copy(alpha = 0.22f),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            Text(
                text = badgeText,
                color = accentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = title,
                color = GtaTextPrimary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Interactive multi-joint biomechanical exercise form visualizer.
 * Features dedicated kinematics for every exercise in ViceFit, active muscle glow,
 * trajectory guide paths, live phase cues, and playback speed / pause controls.
 */
@Composable
fun ExerciseFormAnimation(
    exercise: ExerciseItem,
    modifier: Modifier = Modifier
) {
    val accent = when (exercise.category) {
        WorkoutCategory.CARDIO -> GtaCardioMint
        WorkoutCategory.MUSCLE -> GtaStrengthPink
        WorkoutCategory.FOCUS -> GtaFocusLavender
    }

    var isPlaying by remember(exercise.id) { mutableStateOf(true) }
    var speedMultiplier by remember(exercise.id) { mutableFloatStateOf(1.0f) }

    val baseDurationMs = when (exercise.id) {
        "treadmill", "bike", "stair_climber", "elliptical" -> 1150
        "punching_bag" -> 950
        "rower" -> 1850
        else -> 1650
    }

    val cycleDuration = (baseDurationMs / speedMultiplier).roundToInt().coerceAtLeast(450)
    val isContinuous = exercise.id in setOf("treadmill", "bike", "stair_climber", "elliptical", "punching_bag", "rower")

    val infiniteTransition = rememberInfiniteTransition(label = "bio_form_anim")
    val rawPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = cycleDuration,
                easing = if (isContinuous) LinearEasing else FastOutSlowInEasing
            ),
            repeatMode = if (isContinuous) RepeatMode.Restart else RepeatMode.Reverse
        ),
        label = "bio_phase"
    )

    var frozenPhase by remember(exercise.id) { mutableFloatStateOf(0.5f) }
    val phase = if (isPlaying) {
        frozenPhase = rawPhase
        rawPhase
    } else {
        frozenPhase
    }

    val phaseCue = remember(exercise.id, phase) {
        when (exercise.id) {
            "treadmill" -> if (phase < 0.5f) "RIGHT DRIVE • MIDFOOT" else "LEFT DRIVE • RHYTHM"
            "bike" -> if (phase < 0.5f) "POWER DOWNSTROKE" else "PULL THROUGH"
            "rower" -> when {
                phase < 0.35f -> "LEG DRIVE (60%)"
                phase < 0.55f -> "FINISH PULL TO RIBS"
                else -> "CONTROLLED RECOVERY"
            }
            "stair_climber" -> if (phase < 0.5f) "HEEL DRIVE • LEFT" else "HEEL DRIVE • RIGHT"
            "elliptical" -> if (phase < 0.5f) "PUSH & STRIDE" else "PULL & GLIDE"
            "punching_bag" -> when {
                phase < 0.35f -> "SNAP JAB • GUARD UP"
                phase < 0.7f -> "PIVOT CROSS • EXHALE"
                else -> "RESET FOOTWORK"
            }
            "bench_press", "chest_press_machine", "shoulder_press", "pushups" -> when {
                phase > 0.82f -> "PEAK LOCKOUT"
                phase > 0.35f -> "CONCENTRIC • PRESS"
                else -> "ECCENTRIC • CONTROL"
            }
            "squats", "leg_press" -> when {
                phase > 0.80f -> "BOTTOM DEPTH • BRACE"
                phase > 0.35f -> "CONTROLLED DESCENT"
                else -> "EXPLOSIVE DRIVE UP"
            }
            "deadlifts" -> when {
                phase > 0.80f -> "HIP LOCKOUT • TALL"
                phase > 0.35f -> "PUSH FLOOR AWAY"
                else -> "HINGE & RESET"
            }
            else -> when {
                phase > 0.82f -> "PEAK SQUEEZE (1s)"
                phase > 0.35f -> "CONCENTRIC • CONTRACT"
                else -> "ECCENTRIC • LOWER"
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GtaRowCardBg)
            .border(1.dp, GtaCardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        // Header Row with live cue & speed toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) accent else GtaTextMuted)
                    )
                    Text(
                        text = "PRO FORM SIMULATOR",
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = phaseCue,
                    color = GtaTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = GtaSubCardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GtaCardBorder),
                    modifier = Modifier.clickable {
                        speedMultiplier = when (speedMultiplier) {
                            0.5f -> 1.0f
                            1.0f -> 1.5f
                            else -> 0.5f
                        }
                    }
                ) {
                    Text(
                        text = "${speedMultiplier}x",
                        color = GtaTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable { isPlaying = !isPlaying },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Biomechanical Canvas Stage with subtle dimmed photo atmosphere behind it
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GtaSubCardBg)
                .border(1.dp, GtaCardBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(id = exercise.photoRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.13f)
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val floorY = h * 0.86f

                // Floor plane & subtle neon ground glow
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, accent.copy(alpha = 0.45f), Color.Transparent)
                    ),
                    start = Offset(w * 0.06f, floorY),
                    end = Offset(w * 0.94f, floorY),
                    strokeWidth = 2.5f
                )

                when (exercise.id) {
                    "bicep_curls" -> drawBicepCurlKinematics(w, h, floorY, phase, accent)
                    "bench_press" -> drawBenchPressKinematics(w, h, floorY, phase, accent)
                    "chest_press_machine" -> drawSeatedChestPressKinematics(w, h, floorY, phase, accent)
                    "squats" -> drawSquatKinematics(w, h, floorY, phase, accent)
                    "deadlifts" -> drawDeadliftKinematics(w, h, floorY, phase, accent)
                    "lat_pulldown" -> drawLatPulldownKinematics(w, h, floorY, phase, accent)
                    "pullups_dips" -> drawPullUpKinematics(w, h, floorY, phase, accent)
                    "cable_tricep_pushdown" -> drawTricepPushdownKinematics(w, h, floorY, phase, accent)
                    "leg_press" -> drawLegPressKinematics(w, h, floorY, phase, accent)
                    "shoulder_press" -> drawShoulderPressKinematics(w, h, floorY, phase, accent)
                    "pushups" -> drawPushupKinematics(w, h, floorY, phase, accent)
                    "treadmill" -> drawTreadmillKinematics(w, h, floorY, phase, accent)
                    "bike" -> drawSpinBikeKinematics(w, h, floorY, phase, accent)
                    "rower" -> drawRowerKinematics(w, h, floorY, phase, accent)
                    "stair_climber" -> drawStairClimberKinematics(w, h, floorY, phase, accent)
                    "elliptical" -> drawEllipticalKinematics(w, h, floorY, phase, accent)
                    "punching_bag" -> drawPunchingBagKinematics(w, h, floorY, phase, accent)
                    else -> drawBicepCurlKinematics(w, h, floorY, phase, accent)
                }
            }

            // Bottom-left tempo badge
            Surface(
                color = GtaAppBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "TEMPO: ${exercise.tempoCue}",
                    color = GtaTextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Active muscle group chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ACTIVE:",
                color = GtaTextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            exercise.primaryMuscles.forEach { muscle ->
                Surface(
                    color = accent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = muscle,
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

// ==================== BIOMECHANICAL DRAWING HELPERS ====================

private fun DrawScope.drawLimb(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 11f,
    drawJoints: Boolean = true
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    if (drawJoints) {
        drawCircle(color = GtaAppBg, radius = strokeWidth * 0.32f, center = start)
        drawCircle(color = color, radius = strokeWidth * 0.22f, center = start)
        drawCircle(color = GtaAppBg, radius = strokeWidth * 0.32f, center = end)
        drawCircle(color = color, radius = strokeWidth * 0.22f, center = end)
    }
}

private fun DrawScope.drawMuscleGlow(center: Offset, radius: Float, color: Color, intensity: Float) {
    val alpha = (0.14f + intensity * 0.34f).coerceIn(0.05f, 0.55f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawHead(center: Offset, radius: Float = 13f) {
    drawCircle(color = GtaTextPrimary, radius = radius, center = center)
    drawCircle(color = GtaCardBorderBright, radius = radius, center = center, style = Stroke(width = 2f))
}

private fun DrawScope.drawMotionArc(
    points: List<Offset>,
    color: Color
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.4f),
        style = Stroke(
            width = 2.5f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )
    )
}

private fun DrawScope.drawDumbbell(center: Offset, angleRad: Float, accent: Color) {
    val dx = cos(angleRad) * 14f
    val dy = sin(angleRad) * 14f
    drawLine(GtaTextSecondary, Offset(center.x - dx, center.y - dy), Offset(center.x + dx, center.y + dy), strokeWidth = 5f, cap = StrokeCap.Round)
    drawCircle(accent, radius = 7.5f, center = Offset(center.x - dx, center.y - dy))
    drawCircle(accent, radius = 7.5f, center = Offset(center.x + dx, center.y + dy))
}

private fun DrawScope.drawBicepCurlKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.48f
    val hip = Offset(cx, h * 0.56f)
    val shoulder = Offset(cx - 2f, h * 0.30f)
    val head = Offset(cx + 2f, h * 0.16f)
    val knee = Offset(cx + 4f, h * 0.72f)
    val ankle = Offset(cx, floorY)

    val elbow = Offset(cx + 5f, h * 0.49f)
    val forearmLen = h * 0.22f
    // Angle sweeps from +75 deg (down) to -58 deg (curled up)
    val angle = (75f - p * 133f) * (PI / 180.0)
    val wrist = Offset(
        elbow.x + (cos(angle) * forearmLen).toFloat(),
        elbow.y + (sin(angle) * forearmLen).toFloat()
    )

    // Dashed curl trajectory
    val arcPts = (0..12).map { i ->
        val a = (75f - (i / 12f) * 133f) * (PI / 180.0)
        Offset(elbow.x + (cos(a) * forearmLen).toFloat(), elbow.y + (sin(a) * forearmLen).toFloat())
    }
    drawMotionArc(arcPts, accent)

    // Glowing biceps highlight
    drawMuscleGlow(Offset((shoulder.x + elbow.x) / 2f + 6f, (shoulder.y + elbow.y) / 2f), 28f, accent, p)

    // Body silhouette
    drawLimb(hip, knee, GtaTextSecondary, 12f)
    drawLimb(knee, ankle, GtaTextSecondary, 11f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.85f), 16f)
    drawHead(head, 12f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, wrist, GtaCardioMint, 9f)
    drawDumbbell(wrist, (angle + PI / 2).toFloat(), GtaGoldAccent)
}

private fun DrawScope.drawBenchPressKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    val benchY = h * 0.64f

    // Bench frame & uprights
    drawLine(GtaCardBorderBright, Offset(cx - 65f, benchY + 6f), Offset(cx - 65f, floorY), strokeWidth = 7f)
    drawLine(GtaCardBorderBright, Offset(cx + 60f, benchY + 6f), Offset(cx + 60f, floorY), strokeWidth = 7f)
    drawLine(GtaCardBorderBright, Offset(cx - 58f, h * 0.22f), Offset(cx - 58f, benchY), strokeWidth = 5f)
    drawRoundRect(GtaCardElevated, Offset(cx - 75f, benchY), Size(145f, 13f), CornerRadius(6f, 6f))

    // Athlete lying flat on bench (side profile)
    val head = Offset(cx - 62f, benchY - 11f)
    val shoulder = Offset(cx - 34f, benchY - 9f)
    val hip = Offset(cx + 38f, benchY - 7f)
    val knee = Offset(cx + 72f, benchY + 4f)
    val foot = Offset(cx + 76f, floorY)

    val barX = cx - 22f - p * 10f
    val barY = h * (0.48f - p * 0.28f)
    val wrist = Offset(barX, barY)
    val elbow = Offset(shoulder.x + 12f - p * 6f, (shoulder.y + wrist.y) * 0.5f + (1f - p) * 16f)

    // Vertical guide path
    drawMotionArc(listOf(Offset(cx - 22f, h * 0.48f), Offset(cx - 32f, h * 0.20f)), accent)
    drawMuscleGlow(Offset(shoulder.x + 12f, shoulder.y - 6f), 32f, accent, p)

    drawLimb(hip, knee, GtaTextSecondary, 11f)
    drawLimb(knee, foot, GtaTextSecondary, 10f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.85f), 15f)
    drawHead(head, 11f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, wrist, GtaCardioMint, 9f)

    // Olympic plate & barbell end-view
    drawCircle(GtaCardElevated, radius = 19f, center = wrist)
    drawCircle(accent, radius = 19f, center = wrist, style = Stroke(width = 3.5f))
    drawCircle(GtaGoldAccent, radius = 5f, center = wrist)
}

private fun DrawScope.drawSeatedChestPressKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.44f
    // Seat & upright backrest
    drawRoundRect(GtaCardElevated, Offset(cx - 36f, h * 0.28f), Size(14f, h * 0.36f), CornerRadius(6f, 6f))
    drawRoundRect(GtaCardElevated, Offset(cx - 36f, h * 0.62f), Size(54f, 12f), CornerRadius(6f, 6f))
    drawLine(GtaCardBorderBright, Offset(cx - 20f, h * 0.68f), Offset(cx - 20f, floorY), strokeWidth = 7f)
    // Weight stack behind
    drawRoundRect(GtaCardBorder, Offset(cx - 88f, h * 0.22f), Size(32f, h * 0.62f), CornerRadius(6f, 6f))
    val stackY = h * (0.62f - p * 0.16f)
    drawRoundRect(accent.copy(alpha = 0.7f), Offset(cx - 84f, stackY), Size(24f, 22f), CornerRadius(4f, 4f))

    val hip = Offset(cx - 8f, h * 0.58f)
    val shoulder = Offset(cx - 14f, h * 0.34f)
    val head = Offset(cx - 12f, h * 0.20f)
    val knee = Offset(cx + 28f, h * 0.60f)
    val foot = Offset(cx + 30f, floorY)

    val handleX = cx + 22f + p * 44f
    val handleY = h * 0.38f
    val wrist = Offset(handleX, handleY)
    val elbow = Offset((shoulder.x + wrist.x) * 0.5f - (1f - p) * 14f, shoulder.y + 14f)

    // Lever arm from pivot
    val pivot = Offset(cx - 18f, h * 0.18f)
    drawLine(GtaTextSecondary, pivot, wrist, strokeWidth = 5f, cap = StrokeCap.Round)
    drawMotionArc(listOf(Offset(cx + 22f, handleY), Offset(cx + 66f, handleY)), accent)
    drawMuscleGlow(Offset(shoulder.x + 12f, shoulder.y + 4f), 28f, accent, p)

    drawLimb(hip, knee, GtaTextSecondary, 11f)
    drawLimb(knee, foot, GtaTextSecondary, 10f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.85f), 15f)
    drawHead(head, 11f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, wrist, GtaCardioMint, 9f)
    drawCircle(GtaGoldAccent, radius = 6.5f, center = wrist)
}

private fun DrawScope.drawSquatKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.52f
    val ankle = Offset(cx + 4f, floorY)
    val knee = Offset(cx + 8f + p * 26f, h * (0.68f + p * 0.03f))
    val hip = Offset(cx - 2f - p * 34f, h * (0.50f + p * 0.21f))
    val shoulder = Offset(cx - 4f - p * 10f, hip.y - h * (0.24f - p * 0.02f))
    val head = Offset(shoulder.x + 4f + p * 4f, shoulder.y - 18f)

    // Laser vertical bar path through mid-foot
    drawMotionArc(listOf(Offset(shoulder.x, h * 0.22f), Offset(shoulder.x, floorY)), GtaCardioMint)

    // Quad & Glute glow intensifies at bottom & drive
    drawMuscleGlow(Offset((hip.x + knee.x) / 2f, (hip.y + knee.y) / 2f), 32f, accent, p)

    drawLimb(hip, knee, accent, 13f)
    drawLimb(knee, ankle, GtaCardioMint, 11f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.88f), 15f)
    drawHead(head, 12f)

    // Loaded barbell plate on traps
    drawCircle(GtaCardElevated, radius = 17f, center = shoulder)
    drawCircle(GtaGoldAccent, radius = 17f, center = shoulder, style = Stroke(width = 3.5f))
    drawCircle(GtaGoldAccent, radius = 4.5f, center = shoulder)
}

private fun DrawScope.drawDeadliftKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // p = 0 at floor setup, p = 1 at tall lockout
    val cx = w * 0.52f
    val ankle = Offset(cx + 6f, floorY)
    val knee = Offset(cx + 12f - p * 6f, h * (0.69f - p * 0.02f))
    val hip = Offset(cx - 32f + p * 34f, h * (0.60f - p * 0.12f))
    val shoulder = Offset(cx + 8f - p * 4f, h * (0.45f - p * 0.20f))
    val head = Offset(shoulder.x + 12f - p * 10f, shoulder.y - 15f)
    val barY = floorY - 20f - p * (h * 0.28f)
    val wrist = Offset(cx + 14f, barY)

    drawMotionArc(listOf(Offset(cx + 14f, floorY - 20f), Offset(cx + 14f, floorY - 20f - h * 0.28f)), accent)
    drawMuscleGlow(Offset((hip.x + shoulder.x) / 2f, (hip.y + shoulder.y) / 2f), 32f, accent, p)

    drawLimb(hip, knee, accent, 13f)
    drawLimb(knee, ankle, GtaCardioMint, 11f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.9f), 15f)
    drawHead(head, 11.5f)
    drawLimb(shoulder, wrist, GtaTextSecondary, 9f)

    // Heavy bumper plate
    drawCircle(GtaCardElevated, radius = 20f, center = wrist)
    drawCircle(accent, radius = 20f, center = wrist, style = Stroke(width = 3.5f))
    drawCircle(GtaGoldAccent, radius = 5f, center = wrist)
}

private fun DrawScope.drawLatPulldownKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    // Overhead cable frame
    drawLine(GtaCardBorderBright, Offset(cx - 95f, h * 0.08f), Offset(cx + 95f, h * 0.08f), strokeWidth = 6f)
    val barY = h * (0.20f + p * 0.24f)
    drawLine(GtaTextMuted, Offset(cx, h * 0.08f), Offset(cx, barY), strokeWidth = 3f)

    // Wide lat bar
    drawLine(GtaGoldAccent, Offset(cx - 64f, barY), Offset(cx + 64f, barY), strokeWidth = 6f, cap = StrokeCap.Round)

    // Front-view seated athlete
    val head = Offset(cx, h * 0.34f)
    val neck = Offset(cx, h * 0.43f)
    val hip = Offset(cx, h * 0.72f)
    val lShoulder = Offset(cx - 22f, h * 0.45f)
    val rShoulder = Offset(cx + 22f, h * 0.45f)

    val lWrist = Offset(cx - 52f, barY)
    val rWrist = Offset(cx + 52f, barY)
    val lElbow = Offset(cx - 46f + p * 10f, h * (0.35f + p * 0.21f))
    val rElbow = Offset(cx + 46f - p * 10f, h * (0.35f + p * 0.21f))

    // Glowing lat wings
    drawMuscleGlow(Offset(cx - 18f, h * 0.55f), 26f, accent, p)
    drawMuscleGlow(Offset(cx + 18f, h * 0.55f), 26f, accent, p)

    drawRoundRect(GtaCardElevated, Offset(cx - 34f, h * 0.74f), Size(68f, 12f), CornerRadius(6f, 6f))
    drawLimb(neck, hip, GtaTextPrimary.copy(alpha = 0.85f), 22f, drawJoints = false)
    drawHead(head, 12f)
    drawLimb(lShoulder, lElbow, accent, 10f)
    drawLimb(lElbow, lWrist, GtaCardioMint, 9f)
    drawLimb(rShoulder, rElbow, accent, 10f)
    drawLimb(rElbow, rWrist, GtaCardioMint, 9f)
}

private fun DrawScope.drawPullUpKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    val barY = h * 0.14f
    // Pull-up rig
    drawLine(GtaCardBorderBright, Offset(cx - 82f, barY), Offset(cx - 82f, floorY), strokeWidth = 6f)
    drawLine(GtaCardBorderBright, Offset(cx + 82f, barY), Offset(cx + 82f, floorY), strokeWidth = 6f)
    drawLine(GtaGoldAccent, Offset(cx - 82f, barY), Offset(cx + 82f, barY), strokeWidth = 6f, cap = StrokeCap.Round)

    val rise = p * h * 0.25f
    val head = Offset(cx, h * 0.42f - rise)
    val neck = Offset(cx, h * 0.51f - rise)
    val hip = Offset(cx, h * 0.74f - rise)
    val lShoulder = Offset(cx - 20f, h * 0.52f - rise)
    val rShoulder = Offset(cx + 20f, h * 0.52f - rise)
    val lHand = Offset(cx - 42f, barY)
    val rHand = Offset(cx + 42f, barY)
    val lElbow = Offset(cx - 38f - p * 12f, (lShoulder.y + lHand.y) * 0.5f + p * 22f)
    val rElbow = Offset(cx + 38f + p * 12f, (rShoulder.y + rHand.y) * 0.5f + p * 22f)

    drawMuscleGlow(Offset(cx, h * 0.58f - rise), 32f, accent, p)

    drawLimb(hip, Offset(cx - 10f, hip.y + 32f), GtaTextSecondary, 10f, drawJoints = false)
    drawLimb(hip, Offset(cx + 10f, hip.y + 32f), GtaTextSecondary, 10f, drawJoints = false)
    drawLimb(neck, hip, GtaTextPrimary.copy(alpha = 0.85f), 20f, drawJoints = false)
    drawHead(head, 11.5f)
    drawLimb(lShoulder, lElbow, accent, 10f)
    drawLimb(lElbow, lHand, GtaCardioMint, 9f)
    drawLimb(rShoulder, rElbow, accent, 10f)
    drawLimb(rElbow, rHand, GtaCardioMint, 9f)
}

private fun DrawScope.drawTricepPushdownKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.45f
    val pulley = Offset(cx + 44f, h * 0.12f)
    drawLine(GtaCardBorderBright, Offset(cx + 62f, h * 0.08f), Offset(cx + 62f, floorY), strokeWidth = 7f)
    drawCircle(GtaCardElevated, radius = 9f, center = pulley)
    drawCircle(accent, radius = 9f, center = pulley, style = Stroke(2.5f))

    val hip = Offset(cx - 8f, h * 0.56f)
    val shoulder = Offset(cx - 2f, h * 0.30f)
    val head = Offset(cx + 4f, h * 0.16f)
    val knee = Offset(cx - 2f, h * 0.72f)
    val ankle = Offset(cx - 6f, floorY)

    // Upper arm stays frozen!
    val elbow = Offset(cx + 6f, h * 0.48f)
    val forearmLen = h * 0.21f
    val angle = (-25f + p * 105f) * (PI / 180.0)
    val wrist = Offset(
        elbow.x + (cos(angle) * forearmLen).toFloat(),
        elbow.y + (sin(angle) * forearmLen).toFloat()
    )

    // Cable line
    drawLine(GtaTextSecondary, pulley, wrist, strokeWidth = 3f)
    drawMuscleGlow(Offset((shoulder.x + elbow.x) / 2f - 4f, (shoulder.y + elbow.y) / 2f), 26f, accent, p)

    drawLimb(hip, knee, GtaTextSecondary, 11f)
    drawLimb(knee, ankle, GtaTextSecondary, 10f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.85f), 15f)
    drawHead(head, 11.5f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, wrist, GtaCardioMint, 9f)
    drawCircle(GtaGoldAccent, radius = 7f, center = wrist)
}

private fun DrawScope.drawLegPressKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // 45-degree sled rails
    val railBottom = Offset(w * 0.46f, h * 0.74f)
    val railTop = Offset(w * 0.82f, h * 0.20f)
    drawLine(GtaCardBorderBright, railBottom, railTop, strokeWidth = 7f, cap = StrokeCap.Round)

    // Seat pad
    val seatHip = Offset(w * 0.30f, h * 0.72f)
    val backTop = Offset(w * 0.18f, h * 0.44f)
    drawLine(GtaCardElevated, Offset(w * 0.15f, h * 0.46f), Offset(w * 0.34f, h * 0.76f), strokeWidth = 14f, cap = StrokeCap.Round)

    // Sled position moves along rail (p = 0 extended, p = 1 flexed)
    val t = 0.85f - p * 0.48f
    val foot = Offset(
        railBottom.x + (railTop.x - railBottom.x) * t,
        railBottom.y + (railTop.y - railBottom.y) * t
    )
    // Footplate perpendicular to rail
    drawLine(GtaGoldAccent, Offset(foot.x - 12f, foot.y - 18f), Offset(foot.x + 12f, foot.y + 18f), strokeWidth = 7f, cap = StrokeCap.Round)
    drawCircle(accent, radius = 14f, center = Offset(foot.x + 14f, foot.y - 6f), style = Stroke(3.5f))

    val knee = Offset(
        (seatHip.x + foot.x) * 0.5f - p * 18f,
        (seatHip.y + foot.y) * 0.5f - 18f - p * 16f
    )
    val head = Offset(backTop.x - 4f, backTop.y - 12f)

    drawMuscleGlow(Offset((seatHip.x + knee.x) / 2f, (seatHip.y + knee.y) / 2f), 32f, accent, p)
    drawLimb(backTop, seatHip, GtaTextPrimary.copy(alpha = 0.85f), 15f)
    drawHead(head, 11.5f)
    drawLimb(seatHip, knee, accent, 13f)
    drawLimb(knee, foot, GtaCardioMint, 11f)
}

private fun DrawScope.drawShoulderPressKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    // Backrest
    drawRoundRect(GtaCardElevated, Offset(cx - 18f, h * 0.38f), Size(36f, h * 0.44f), CornerRadius(8f, 8f))

    val head = Offset(cx, h * 0.32f)
    val neck = Offset(cx, h * 0.42f)
    val hip = Offset(cx, h * 0.74f)
    val lShoulder = Offset(cx - 22f, h * 0.44f)
    val rShoulder = Offset(cx + 22f, h * 0.44f)

    val handY = h * (0.40f - p * 0.25f)
    val handOffsetX = 48f - p * 22f
    val lWrist = Offset(cx - handOffsetX, handY)
    val rWrist = Offset(cx + handOffsetX, handY)
    val lElbow = Offset(cx - 46f + p * 12f, h * (0.50f - p * 0.16f))
    val rElbow = Offset(cx + 46f - p * 12f, h * (0.50f - p * 0.16f))

    drawMotionArc(listOf(Offset(cx - 48f, h * 0.40f), Offset(cx - 26f, h * 0.15f)), accent)
    drawMotionArc(listOf(Offset(cx + 48f, h * 0.40f), Offset(cx + 26f, h * 0.15f)), accent)
    drawMuscleGlow(lShoulder, 24f, accent, p)
    drawMuscleGlow(rShoulder, 24f, accent, p)

    drawLimb(neck, hip, GtaTextPrimary.copy(alpha = 0.85f), 22f, drawJoints = false)
    drawHead(head, 12f)
    drawLimb(lShoulder, lElbow, accent, 10f)
    drawLimb(lElbow, lWrist, GtaCardioMint, 9f)
    drawLimb(rShoulder, rElbow, accent, 10f)
    drawLimb(rElbow, rWrist, GtaCardioMint, 9f)
    drawDumbbell(lWrist, 0f, GtaGoldAccent)
    drawDumbbell(rWrist, 0f, GtaGoldAccent)
}

private fun DrawScope.drawPushupKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // p = 0 bottom, p = 1 top lockout
    val foot = Offset(w * 0.22f, floorY - 3f)
    val hand = Offset(w * 0.72f, floorY - 3f)
    val bodyLift = 14f + p * 44f
    val shoulder = Offset(w * 0.68f, floorY - bodyLift)
    val hip = Offset(
        foot.x + (shoulder.x - foot.x) * 0.56f,
        foot.y + (shoulder.y - foot.y) * 0.56f
    )
    val head = Offset(shoulder.x + 18f, shoulder.y - 6f)
    val elbow = Offset(shoulder.x - 14f * (1f - p), (shoulder.y + hand.y) * 0.5f)

    // Rigid plank alignment laser line
    drawMotionArc(listOf(foot, shoulder), GtaCardioMint)
    drawMuscleGlow(Offset(shoulder.x - 6f, shoulder.y + 8f), 30f, accent, p)

    drawLimb(foot, hip, GtaTextSecondary, 11f)
    drawLimb(hip, shoulder, GtaTextPrimary.copy(alpha = 0.88f), 14f)
    drawHead(head, 11f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, hand, GtaCardioMint, 9f)
}

private fun DrawScope.drawTreadmillKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val beltY = floorY - 12f
    // Treadmill deck & console
    drawRoundRect(GtaCardElevated, Offset(w * 0.16f, beltY), Size(w * 0.68f, 12f), CornerRadius(6f, 6f))
    drawLine(GtaCardBorderBright, Offset(w * 0.74f, beltY), Offset(w * 0.68f, h * 0.26f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(accent, Offset(w * 0.58f, h * 0.26f), Offset(w * 0.76f, h * 0.22f), strokeWidth = 7f, cap = StrokeCap.Round)

    // Animated moving belt dashes
    val dashOffset = (p * 48f) % 24f
    for (x in 0..7) {
        val bx = w * 0.20f + x * 28f - dashOffset
        if (bx in (w * 0.18f)..(w * 0.80f)) {
            drawLine(accent.copy(alpha = 0.55f), Offset(bx, beltY + 6f), Offset(bx + 10f, beltY + 6f), strokeWidth = 3f)
        }
    }

    // Dynamic articulated runner
    val a = p * 2f * PI.toFloat()
    val bob = abs(sin(a)) * 8f
    val cx = w * 0.46f
    val hip = Offset(cx, h * 0.50f - bob)
    val shoulder = Offset(cx + 8f, h * 0.27f - bob)
    val head = Offset(cx + 13f, h * 0.15f - bob)

    // Back leg
    val backKnee = Offset(hip.x + sin(a + PI.toFloat()) * 22f, hip.y + 26f)
    val backFoot = Offset(backKnee.x + sin(a + PI.toFloat() - 0.7f) * 20f, (beltY - 4f) - max(0f, -cos(a + PI.toFloat())) * 14f)
    // Front leg
    val frontKnee = Offset(hip.x + sin(a) * 24f, hip.y + 26f)
    val frontFoot = Offset(frontKnee.x + sin(a - 0.7f) * 20f, (beltY - 4f) - max(0f, -cos(a)) * 14f)

    // Pumping arms
    val armSwing = sin(a) * 18f
    val frontElbow = Offset(shoulder.x - armSwing, shoulder.y + 20f)
    val frontHand = Offset(frontElbow.x + 14f, frontElbow.y - 6f)

    drawMuscleGlow(Offset(hip.x, hip.y + 12f), 32f, accent, abs(sin(a)))

    drawLimb(hip, backKnee, GtaTextMuted, 10f)
    drawLimb(backKnee, backFoot, GtaTextMuted, 9f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.9f), 14f)
    drawHead(head, 11f)
    drawLimb(hip, frontKnee, accent, 11f)
    drawLimb(frontKnee, frontFoot, GtaGoldAccent, 10f)
    drawLimb(shoulder, frontElbow, GtaTextPrimary, 9f)
    drawLimb(frontElbow, frontHand, accent, 8f)
}

private fun DrawScope.drawSpinBikeKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    val wheelCenter = Offset(cx + 58f, floorY - 26f)
    val crankCenter = Offset(cx - 6f, floorY - 24f)
    val seat = Offset(cx - 34f, h * 0.48f)
    val bars = Offset(cx + 48f, h * 0.34f)

    // Bike frame
    drawLine(GtaCardBorderBright, Offset(cx - 56f, floorY - 4f), Offset(cx + 76f, floorY - 4f), strokeWidth = 6f, cap = StrokeCap.Round)
    drawLine(GtaCardBorderBright, crankCenter, seat, strokeWidth = 6f)
    drawLine(GtaCardBorderBright, crankCenter, bars, strokeWidth = 6f)
    drawLine(GtaCardBorderBright, bars, wheelCenter, strokeWidth = 6f)

    // Spinning flywheel with rotating spoke
    val angle = p * 2f * PI.toFloat()
    drawCircle(GtaCardElevated, radius = 24f, center = wheelCenter)
    drawCircle(accent, radius = 24f, center = wheelCenter, style = Stroke(4f))
    val spokeEnd = Offset(wheelCenter.x + cos(angle * 2f) * 20f, wheelCenter.y + sin(angle * 2f) * 20f)
    drawLine(GtaGoldAccent, wheelCenter, spokeEnd, strokeWidth = 3f)

    // Pedal orbit
    val pedalR = 16f
    val pedal = Offset(crankCenter.x + cos(angle) * pedalR, crankCenter.y + sin(angle) * pedalR)
    drawCircle(GtaRingTrack, radius = pedalR, center = crankCenter, style = Stroke(2f))
    drawLine(GtaGoldAccent, crankCenter, pedal, strokeWidth = 4f)

    // Rider
    val hip = Offset(seat.x + 2f, seat.y - 6f)
    val shoulder = Offset(cx + 12f, h * 0.28f)
    val head = Offset(cx + 22f, h * 0.16f)
    val knee = Offset((hip.x + pedal.x) * 0.5f + 16f, (hip.y + pedal.y) * 0.5f - 10f)

    drawMuscleGlow(Offset((hip.x + knee.x) / 2f, (hip.y + knee.y) / 2f), 28f, accent, (sin(angle) + 1f) * 0.5f)
    drawLimb(hip, shoulder, GtaTextPrimary.copy(alpha = 0.88f), 14f)
    drawHead(head, 11f)
    drawLimb(shoulder, bars, GtaTextSecondary, 9f)
    drawLimb(hip, knee, accent, 12f)
    drawLimb(knee, pedal, GtaGoldAccent, 10f)
    drawCircle(GtaGoldAccent, radius = 5.5f, center = pedal)
}

private fun DrawScope.drawRowerKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // 0..0.45 drive back, 0.45..1.0 recover forward
    val drive = if (p < 0.45f) (p / 0.45f) else (1f - (p - 0.45f) / 0.55f)
    val railY = floorY - 14f

    // Monorail & flywheel
    drawLine(GtaCardBorderBright, Offset(w * 0.14f, railY), Offset(w * 0.82f, railY), strokeWidth = 7f, cap = StrokeCap.Round)
    val flyCenter = Offset(w * 0.80f, railY - 18f)
    drawCircle(GtaCardElevated, radius = 22f, center = flyCenter)
    drawCircle(accent, radius = 22f, center = flyCenter, style = Stroke(3.5f))

    val foot = Offset(w * 0.64f, railY - 6f)
    val seatX = w * (0.50f - drive * 0.26f)
    val hip = Offset(seatX, railY - 14f)
    val lean = -0.22f + drive * 0.56f
    val shoulder = Offset(hip.x - sin(lean) * 44f, hip.y - cos(lean) * 44f)
    val head = Offset(shoulder.x - sin(lean) * 14f, shoulder.y - 14f)
    val knee = Offset((hip.x + foot.x) * 0.5f, railY - 14f - (1f - drive) * 26f)
    val hand = Offset(w * (0.64f - drive * 0.30f), shoulder.y + 12f)

    // Chain cable
    drawLine(GtaTextSecondary, flyCenter, hand, strokeWidth = 2.5f)
    drawMuscleGlow(Offset((hip.x + shoulder.x) / 2f, (hip.y + shoulder.y) / 2f), 30f, accent, drive)

    drawRoundRect(GtaCardElevated, Offset(seatX - 12f, railY - 8f), Size(24f, 8f), CornerRadius(4f, 4f))
    drawLimb(hip, knee, accent, 12f)
    drawLimb(knee, foot, GtaTextSecondary, 10f)
    drawLimb(hip, shoulder, GtaTextPrimary.copy(alpha = 0.88f), 14f)
    drawHead(head, 11f)
    drawLimb(shoulder, hand, GtaGoldAccent, 9f)
}

private fun DrawScope.drawStairClimberKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // Stepped escalator frame
    val baseStartX = w * 0.28f
    for (i in 0..3) {
        val shift = (p * 1.0f) % 1f
        val stepIdx = i + shift
        val sx = baseStartX + stepIdx * 24f
        val sy = floorY - 12f - stepIdx * 16f
        if (sy > h * 0.34f && sy < floorY) {
            drawRoundRect(
                color = GtaCardElevated,
                topLeft = Offset(sx, sy),
                size = Size(34f, 10f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawLine(accent.copy(alpha = 0.5f), Offset(sx, sy), Offset(sx + 34f, sy), strokeWidth = 2f)
        }
    }

    val a = p * 2f * PI.toFloat()
    val cx = w * 0.48f
    val bob = sin(a * 2f) * 4f
    val hip = Offset(cx, h * 0.44f + bob)
    val shoulder = Offset(cx + 4f, h * 0.22f + bob)
    val head = Offset(cx + 6f, h * 0.11f + bob)

    val lFoot = Offset(cx + 6f + sin(a) * 14f, h * 0.72f - max(0f, sin(a)) * 22f)
    val lKnee = Offset((hip.x + lFoot.x) * 0.5f + 18f, (hip.y + lFoot.y) * 0.5f - 4f)
    val rFoot = Offset(cx + 6f + sin(a + PI.toFloat()) * 14f, h * 0.72f - max(0f, sin(a + PI.toFloat())) * 22f)
    val rKnee = Offset((hip.x + rFoot.x) * 0.5f + 18f, (hip.y + rFoot.y) * 0.5f - 4f)

    drawMuscleGlow(Offset(cx + 4f, h * 0.52f), 30f, accent, abs(sin(a)))
    drawLimb(hip, rKnee, GtaTextMuted, 10f)
    drawLimb(rKnee, rFoot, GtaTextMuted, 9f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.88f), 14f)
    drawHead(head, 10.5f)
    drawLimb(hip, lKnee, accent, 11f)
    drawLimb(lKnee, lFoot, GtaGoldAccent, 10f)
}

private fun DrawScope.drawEllipticalKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val a = p * 2f * PI.toFloat()
    val cx = w * 0.48f
    val orbitCenter = Offset(cx, floorY - 22f)
    drawOval(
        color = GtaRingTrack,
        topLeft = Offset(orbitCenter.x - 42f, orbitCenter.y - 14f),
        size = Size(84f, 28f),
        style = Stroke(2.5f)
    )

    val hip = Offset(cx, h * 0.48f)
    val shoulder = Offset(cx + 4f, h * 0.25f)
    val head = Offset(cx + 6f, h * 0.13f)

    val f1 = Offset(orbitCenter.x + cos(a) * 38f, orbitCenter.y + sin(a) * 12f)
    val f2 = Offset(orbitCenter.x + cos(a + PI.toFloat()) * 38f, orbitCenter.y + sin(a + PI.toFloat()) * 12f)
    val k1 = Offset((hip.x + f1.x) * 0.5f + 12f, (hip.y + f1.y) * 0.5f)
    val k2 = Offset((hip.x + f2.x) * 0.5f + 12f, (hip.y + f2.y) * 0.5f)

    val handleTop = Offset(cx + 38f - cos(a) * 16f, h * 0.30f)
    drawLine(GtaCardBorderBright, handleTop, Offset(cx + 44f, floorY - 8f), strokeWidth = 5f)

    drawMuscleGlow(Offset(cx, h * 0.56f), 28f, accent, abs(cos(a)))
    drawLimb(hip, k2, GtaTextMuted, 10f)
    drawLimb(k2, f2, GtaTextMuted, 9f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.88f), 14f)
    drawHead(head, 11f)
    drawLimb(hip, k1, accent, 11f)
    drawLimb(k1, f1, GtaGoldAccent, 10f)
    drawLimb(shoulder, handleTop, accent, 9f)
}

private fun DrawScope.drawPunchingBagKinematics(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    // Punch extends cleanly around p = 0.45
    val strike = exp(-((p - 0.45f) * 8f).pow(2))
    val bagSwing = strike * 16f

    // Hanging heavy leather bag
    val bagAnchor = Offset(w * 0.68f, h * 0.05f)
    val bagTop = Offset(w * 0.68f + bagSwing * 0.5f, h * 0.22f)
    drawLine(GtaTextMuted, bagAnchor, bagTop, strokeWidth = 3f)
    drawRoundRect(
        color = GtaCardElevated,
        topLeft = Offset(bagTop.x - 18f, bagTop.y),
        size = Size(36f, h * 0.48f),
        cornerRadius = CornerRadius(14f, 14f)
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.4f + strike * 0.55f),
        topLeft = Offset(bagTop.x - 18f, bagTop.y),
        size = Size(36f, h * 0.48f),
        cornerRadius = CornerRadius(14f, 14f),
        style = Stroke(3f)
    )

    // Impact ripple shockwave on bag hit
    if (strike > 0.2f) {
        val hitPt = Offset(bagTop.x - 18f, h * 0.36f)
        drawCircle(
            color = GtaGoldAccent.copy(alpha = strike * 0.7f),
            radius = 12f + (1f - strike) * 26f,
            center = hitPt,
            style = Stroke(3f)
        )
    }

    // Boxer stance
    val cx = w * 0.36f
    val hip = Offset(cx + strike * 8f, h * 0.54f)
    val shoulder = Offset(cx + 6f + strike * 12f, h * 0.32f)
    val head = Offset(shoulder.x + 4f, shoulder.y - 16f)
    val lFoot = Offset(cx - 22f, floorY)
    val rFoot = Offset(cx + 22f, floorY)

    val fist = Offset(shoulder.x + 18f + strike * (w * 0.20f), h * 0.35f)
    val elbow = Offset((shoulder.x + fist.x) * 0.5f, shoulder.y + (1f - strike) * 14f)

    drawMuscleGlow(shoulder, 26f, accent, strike)
    drawLimb(hip, lFoot, GtaTextSecondary, 11f)
    drawLimb(hip, rFoot, GtaTextPrimary.copy(alpha = 0.8f), 11f)
    drawLimb(shoulder, hip, GtaTextPrimary.copy(alpha = 0.9f), 15f)
    drawHead(head, 11.5f)
    drawLimb(shoulder, elbow, accent, 10f)
    drawLimb(elbow, fist, GtaGoldAccent, 9.5f)
    drawCircle(GtaStrengthPink, radius = 8.5f, center = fist)
}
