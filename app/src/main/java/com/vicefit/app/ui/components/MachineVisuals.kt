package com.vicefit.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vicefit.app.model.ExerciseItem
import com.vicefit.app.model.WorkoutCategory
import com.vicefit.app.ui.theme.*
import kotlin.math.sin

@Composable
fun MachineArtwork(
    exerciseId: String,
    category: WorkoutCategory,
    modifier: Modifier = Modifier
) {
    val accent = if (category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GtaSubCardBg)
            .border(1.dp, GtaCardBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val w = size.width
            val h = size.height
            val stroke = Stroke(width = w * 0.06f, cap = StrokeCap.Round)

            when (exerciseId) {
                "treadmill", "stair_climber", "elliptical" -> {
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(w * 0.10f, h * 0.72f),
                        size = Size(w * 0.80f, h * 0.12f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawLine(accent, Offset(w * 0.76f, h * 0.72f), Offset(w * 0.68f, h * 0.24f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                    drawLine(GtaTextPrimary, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.76f, h * 0.24f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                    drawCircle(GtaGoldAccent, radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.50f))
                }
                "bike" -> {
                    drawCircle(accent, radius = w * 0.17f, center = Offset(w * 0.28f, h * 0.70f), style = stroke)
                    drawCircle(accent, radius = w * 0.17f, center = Offset(w * 0.74f, h * 0.70f), style = stroke)
                    drawLine(GtaTextPrimary, Offset(w * 0.28f, h * 0.70f), Offset(w * 0.48f, h * 0.42f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawLine(GtaTextPrimary, Offset(w * 0.48f, h * 0.42f), Offset(w * 0.74f, h * 0.70f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawLine(accent, Offset(w * 0.48f, h * 0.42f), Offset(w * 0.42f, h * 0.32f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                }
                "rower" -> {
                    drawLine(accent, Offset(w * 0.12f, h * 0.74f), Offset(w * 0.88f, h * 0.74f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                    drawRoundRect(GtaTextPrimary, Offset(w * 0.40f, h * 0.56f), Size(w * 0.22f, h * 0.12f), CornerRadius(6f, 6f))
                    drawCircle(GtaGoldAccent, radius = w * 0.12f, center = Offset(w * 0.78f, h * 0.62f), style = stroke)
                }
                "bench_press", "chest_press_machine" -> {
                    drawRoundRect(GtaRowCardBg, Offset(w * 0.18f, h * 0.64f), Size(w * 0.64f, h * 0.14f), CornerRadius(8f, 8f))
                    drawLine(accent, Offset(w * 0.12f, h * 0.34f), Offset(w * 0.88f, h * 0.34f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                    drawRoundRect(accent, Offset(w * 0.16f, h * 0.22f), Size(w * 0.09f, h * 0.24f), CornerRadius(4f, 4f))
                    drawRoundRect(accent, Offset(w * 0.75f, h * 0.22f), Size(w * 0.09f, h * 0.24f), CornerRadius(4f, 4f))
                }
                "bicep_curls", "shoulder_press" -> {
                    drawLine(accent, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                    drawRoundRect(GtaTextPrimary, Offset(w * 0.14f, h * 0.32f), Size(w * 0.14f, h * 0.36f), CornerRadius(6f, 6f))
                    drawRoundRect(GtaTextPrimary, Offset(w * 0.72f, h * 0.32f), Size(w * 0.14f, h * 0.36f), CornerRadius(6f, 6f))
                }
                else -> {
                    val path = Path().apply {
                        moveTo(w * 0.22f, h * 0.78f)
                        lineTo(w * 0.22f, h * 0.22f)
                        lineTo(w * 0.78f, h * 0.22f)
                        lineTo(w * 0.78f, h * 0.78f)
                    }
                    drawPath(path, color = accent, style = stroke)
                    drawCircle(GtaGoldAccent, radius = w * 0.11f, center = Offset(w * 0.50f, h * 0.52f))
                }
            }
        }
    }
}

@Composable
fun ExerciseFormAnimation(
    exercise: ExerciseItem,
    modifier: Modifier = Modifier
) {
    val accent = if (exercise.category == WorkoutCategory.CARDIO) GtaCardioMint else GtaStrengthPink
    val infiniteTransition = rememberInfiniteTransition(label = "form_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "phase"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GtaSubCardBg)
            .border(1.dp, GtaCardBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIVE FORM ANIMATION",
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Text(
                text = if (phase > 0.5f) "CONTRACT / DRIVE" else "CONTROL / RETURN",
                color = GtaTextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val floorY = h * 0.88f

            drawLine(
                color = GtaCardBorder,
                start = Offset(w * 0.08f, floorY),
                end = Offset(w * 0.92f, floorY),
                strokeWidth = 3f
            )

            when (exercise.id) {
                "bicep_curls" -> {
                    val shoulder = Offset(cx, h * 0.34f)
                    val elbow = Offset(cx, h * 0.58f)
                    val wristY = h * (0.58f - phase * 0.32f)
                    val wristX = cx + (1f - phase) * w * 0.08f
                    val wrist = Offset(wristX, wristY)
                    drawCircle(GtaTextPrimary, radius = 12f, center = Offset(cx, h * 0.17f))
                    drawLine(GtaTextSecondary, Offset(cx, h * 0.25f), Offset(cx, floorY), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(accent, shoulder, elbow, strokeWidth = 7f, cap = StrokeCap.Round)
                    drawLine(GtaCardioMint, elbow, wrist, strokeWidth = 7f, cap = StrokeCap.Round)
                    drawCircle(GtaGoldAccent, radius = 9f, center = wrist)
                }
                "squats", "leg_press" -> {
                    val hipY = h * (0.48f + phase * 0.22f)
                    val kneeX = cx + phase * w * 0.10f
                    val kneeY = h * (0.68f + phase * 0.08f)
                    val ankle = Offset(cx, floorY)
                    drawCircle(GtaTextPrimary, radius = 12f, center = Offset(cx - phase * 12f, hipY - 38f))
                    drawLine(GtaTextSecondary, Offset(cx - phase * 12f, hipY - 25f), Offset(cx, hipY), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(accent, Offset(cx, hipY), Offset(kneeX, kneeY), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(GtaCardioMint, Offset(kneeX, kneeY), ankle, strokeWidth = 8f, cap = StrokeCap.Round)
                }
                "bench_press", "chest_press_machine" -> {
                    val barY = h * (0.56f - phase * 0.30f)
                    drawRoundRect(GtaRowCardBg, Offset(cx - 75f, h * 0.64f), Size(150f, 16f), CornerRadius(8f, 8f))
                    drawLine(accent, Offset(cx - 95f, barY), Offset(cx + 95f, barY), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawCircle(GtaGoldAccent, radius = 10f, center = Offset(cx - 95f, barY))
                    drawCircle(GtaGoldAccent, radius = 10f, center = Offset(cx + 95f, barY))
                }
                else -> {
                    val wave = sin(phase * Math.PI).toFloat()
                    val runnerX = w * (0.28f + wave * 0.44f)
                    drawCircle(GtaTextPrimary, radius = 12f, center = Offset(runnerX, h * 0.26f))
                    drawLine(accent, Offset(runnerX, h * 0.35f), Offset(runnerX - 10f, h * 0.64f), strokeWidth = 8f, cap = StrokeCap.Round)
                    drawLine(GtaCardioMint, Offset(runnerX - 10f, h * 0.64f), Offset(runnerX + 26f * wave, floorY), strokeWidth = 7f, cap = StrokeCap.Round)
                    drawLine(GtaGoldAccent, Offset(runnerX - 10f, h * 0.64f), Offset(runnerX - 28f * (1f - wave), floorY), strokeWidth = 7f, cap = StrokeCap.Round)
                }
            }
        }
    }
}
