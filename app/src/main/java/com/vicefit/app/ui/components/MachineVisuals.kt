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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, GtaAppBg.copy(alpha = 0.55f))
                    )
                )
        )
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
            .height(168.dp)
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
                            GtaAppBg.copy(alpha = 0.12f),
                            GtaAppBg.copy(alpha = 0.42f),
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
 * Photorealistic Live Human Exercise Demonstration Player:
 * - Plays 16-frame optical-flow motion-interpolated 4x4 WebP sprite sheets directly on a
 *   60fps Canvas with smooth inter-frame blending and natural gym rep tempo (6.4s/rep for
 *   strength with subtle peak/start dwell, 3.8s for rhythmic cardio).
 * - For cardio machines without photo sheets yet, renders a sculpted shaded human athlete
 *   at relaxed, realistic cadence over the real gym machine photo backdrop.
 * - Includes tappable 4-step phase scrubber, 0.5x / 0.75x / 1.0x / 1.25x speed selector,
 *   and Play/Pause toggle.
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
    var manualPhaseIndex by remember(exercise.id) { mutableStateOf<Int?>(null) }

    val sheetRes = exercise.formSpriteSheetRes
    val resources = LocalContext.current.resources
    val sheetBitmap = remember(sheetRes) {
        sheetRes?.let { ImageBitmap.imageResource(resources, it) }
    }

    // Natural, readable gym rep cadence (much slower and smoother!)
    val baseCycleMs = when {
        exercise.id in setOf("treadmill", "punching_bag") -> 3800
        sheetBitmap != null -> 6400
        exercise.id == "rower" -> 3600
        else -> 2800
    }
    val cycleDuration = (baseCycleMs / speedMultiplier).roundToInt().coerceAtLeast(1200)

    val infiniteTransition = rememberInfiniteTransition(label = "human_form_loop")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "human_loop_progress"
    )

    var frozenProgress by remember(exercise.id) { mutableFloatStateOf(0f) }
    val rawProgress = when {
        manualPhaseIndex != null -> (manualPhaseIndex!! / 4f)
        isPlaying -> {
            frozenProgress = animProgress
            animProgress
        }
        else -> frozenProgress
    }

    // Natural biomechanical tempo shaping: slight dwell at Start (0.0) & Peak (0.5) on strength lifts
    val shapedProgress = if (manualPhaseIndex == null && exercise.category == WorkoutCategory.MUSCLE) {
        (rawProgress - 0.028f * sin(4.0 * PI * rawProgress).toFloat()).let {
            ((it % 1f) + 1f) % 1f
        }
    } else {
        rawProgress
    }

    val labels = if (exercise.phaseLabels.size == 4) {
        exercise.phaseLabels
    } else {
        listOf("START", "DRIVE", "PEAK", "RETURN")
    }

    val currentPhaseIdx = ((shapedProgress * 4f).toInt()).coerceIn(0, 3)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GtaRowCardBg)
            .border(1.dp, GtaCardBorder, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        // Header Row with live cue, speed toggle, and play/pause
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying && manualPhaseIndex == null) accent else GtaTextMuted)
                    )
                    Text(
                        text = if (sheetBitmap != null) "LIVE HUMAN FORM DEMO" else "ATHLETE FORM SIMULATOR",
                        color = accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.9.sp
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "PHASE ${currentPhaseIdx + 1}/4 • ${labels[currentPhaseIdx]}",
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
                            0.5f -> 0.75f
                            0.75f -> 1.0f
                            1.0f -> 1.25f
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
                        .clickable {
                            if (manualPhaseIndex != null) {
                                manualPhaseIndex = null
                                isPlaying = true
                            } else {
                                isPlaying = !isPlaying
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying && manualPhaseIndex == null) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying && manualPhaseIndex == null) "Pause" else "Play",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Widescreen 16:9 Smooth 16-Frame Human Motion Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(GtaSubCardBg)
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
        ) {
            if (sheetBitmap != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = 4
                    val rows = 4
                    val totalFrames = cols * rows
                    val cellW = sheetBitmap.width / cols
                    val cellH = sheetBitmap.height / rows
                    val dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())

                    val exactPos = (shapedProgress * totalFrames) % totalFrames
                    val idxA = exactPos.toInt().coerceIn(0, totalFrames - 1)
                    val idxB = (idxA + 1) % totalFrames
                    val frac = if (manualPhaseIndex != null) 0f else (exactPos - idxA).coerceIn(0f, 1f)

                    val srcA = IntOffset((idxA % cols) * cellW, (idxA / cols) * cellH)
                    val srcB = IntOffset((idxB % cols) * cellW, (idxB / cols) * cellH)
                    val srcSize = IntSize(cellW, cellH)

                    drawImage(
                        image = sheetBitmap,
                        srcOffset = srcA,
                        srcSize = srcSize,
                        dstOffset = IntOffset.Zero,
                        dstSize = dstSize,
                        alpha = 1f,
                        filterQuality = FilterQuality.High
                    )
                    if (frac > 0.01f) {
                        drawImage(
                            image = sheetBitmap,
                            srcOffset = srcB,
                            srcSize = srcSize,
                            dstOffset = IntOffset.Zero,
                            dstSize = dstSize,
                            alpha = frac,
                            filterQuality = FilterQuality.High
                        )
                    }
                }

                // Subtle bottom vignette for crisp HUD badges
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    GtaAppBg.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
            } else {
                // Sculpted Shaded Human Athlete rendered over real cardio machine photo
                Image(
                    painter = painterResource(id = exercise.photoRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(GtaAppBg.copy(alpha = 0.25f), GtaAppBg.copy(alpha = 0.78f))
                            )
                        )
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val floorY = h * 0.87f
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.55f), Color.Transparent)),
                        start = Offset(w * 0.08f, floorY),
                        end = Offset(w * 0.92f, floorY),
                        strokeWidth = 3f
                    )
                    when (exercise.id) {
                        "bike" -> drawSculptedCyclist(w, h, floorY, shapedProgress, accent)
                        "rower" -> drawSculptedRower(w, h, floorY, shapedProgress, accent)
                        "stair_climber" -> drawSculptedStairClimber(w, h, floorY, shapedProgress, accent)
                        else -> drawSculptedEllipticalAthlete(w, h, floorY, shapedProgress, accent)
                    }
                }
            }

            // Bottom-left tempo badge
            Surface(
                color = GtaAppBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, GtaCardBorder),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "TEMPO: ${exercise.tempoCue}",
                    color = GtaTextPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            // Bottom-right active phase pill
            Surface(
                color = accent.copy(alpha = 0.88f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = labels[currentPhaseIdx],
                    color = GtaAppBg,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive 4-Step Phase Scrubber (tap any step to freeze & inspect exact human form!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            labels.forEachIndexed { idx, phaseName ->
                val isActive = currentPhaseIdx == idx
                Surface(
                    color = if (isActive) accent.copy(alpha = 0.22f) else GtaSubCardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, if (isActive) accent else GtaCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            manualPhaseIndex = if (manualPhaseIndex == idx) null else idx
                            if (manualPhaseIndex == null) isPlaying = true
                        }
                ) {
                    Text(
                        text = "${idx + 1}. $phaseName",
                        color = if (isActive) accent else GtaTextSecondary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Active muscle chips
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

// ==================== SCULPTED SHADED ANATOMICAL HUMAN RENDERER ====================

private val SkinLight = Color(0xFFE0B192)
private val SkinMid = Color(0xFFC99372)
private val SkinShadow = Color(0xFF8F6146)
private val HairDark = Color(0xFF231D1A)
private val ApparelBlack = Color(0xFF1A1E24)
private val ApparelHighlight = Color(0xFF343B46)
private val ShoeDark = Color(0xFF252A33)

private fun DrawScope.drawTaperedLimb(
    start: Offset,
    end: Offset,
    startRadius: Float,
    endRadius: Float,
    color: Color,
    rimColor: Color? = null
) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val path = Path().apply {
        moveTo(start.x + nx * startRadius, start.y + ny * startRadius)
        lineTo(end.x + nx * endRadius, end.y + ny * endRadius)
        lineTo(end.x - nx * endRadius, end.y - ny * endRadius)
        lineTo(start.x - nx * startRadius, start.y - ny * startRadius)
        close()
    }
    drawPath(path, color = color)
    drawCircle(color, radius = startRadius, center = start)
    drawCircle(color, radius = endRadius, center = end)
    if (rimColor != null) {
        drawLine(
            color = rimColor.copy(alpha = 0.45f),
            start = Offset(start.x + nx * (startRadius * 0.72f), start.y + ny * (startRadius * 0.72f)),
            end = Offset(end.x + nx * (endRadius * 0.72f), end.y + ny * (endRadius * 0.72f)),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSculptedTorso(shoulder: Offset, hip: Offset, widthTop: Float, widthBottom: Float, accent: Color) {
    drawTaperedLimb(shoulder, hip, widthTop, widthBottom, ApparelBlack, rimColor = accent)
    drawTaperedLimb(
        Offset(shoulder.x, shoulder.y + 3f),
        Offset((shoulder.x + hip.x) * 0.5f, (shoulder.y + hip.y) * 0.5f),
        widthTop * 0.65f,
        widthBottom * 0.65f,
        ApparelHighlight.copy(alpha = 0.45f)
    )
}

private fun DrawScope.drawSculptedHead(neckBase: Offset, headCenter: Offset, radius: Float = 15f, facingRight: Boolean = true) {
    drawTaperedLimb(neckBase, headCenter, 7f, 6.5f, SkinMid)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SkinLight, SkinMid, SkinShadow),
            center = Offset(headCenter.x + (if (facingRight) 4f else -4f), headCenter.y - 3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = headCenter
    )
    val hairDir = if (facingRight) -1f else 1f
    drawArc(
        color = HairDark,
        startAngle = if (facingRight) 145f else 225f,
        sweepAngle = 175f,
        useCenter = true,
        topLeft = Offset(headCenter.x - radius - 1f, headCenter.y - radius - 2f),
        size = Size((radius + 1f) * 2f, (radius + 1f) * 1.85f)
    )
    drawCircle(
        color = SkinLight,
        radius = 3.2f,
        center = Offset(headCenter.x + (if (facingRight) radius * 0.85f else -radius * 0.85f), headCenter.y + 1f)
    )
    drawCircle(HairDark, radius = 4f, center = Offset(headCenter.x + hairDir * radius * 0.65f, headCenter.y - 2f))
}

private fun DrawScope.drawSneaker(ankle: Offset, facingRight: Boolean = true, accent: Color) {
    val dir = if (facingRight) 1f else -1f
    val toe = Offset(ankle.x + dir * 20f, ankle.y + 5f)
    drawTaperedLimb(ankle, toe, 7.5f, 5.5f, ShoeDark)
    drawLine(
        color = accent,
        start = Offset(ankle.x - dir * 5f, ankle.y + 8f),
        end = Offset(toe.x + dir * 2f, toe.y + 3f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawSculptedCyclist(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val cx = w * 0.50f
    val wheelCenter = Offset(cx + 76f, floorY - 34f)
    val crankCenter = Offset(cx - 8f, floorY - 32f)
    val seat = Offset(cx - 46f, h * 0.50f)
    val bars = Offset(cx + 62f, h * 0.34f)

    drawLine(Color(0xFF2B313C), Offset(cx - 72f, floorY - 5f), Offset(cx + 96f, floorY - 5f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawLine(Color(0xFF2B313C), crankCenter, seat, strokeWidth = 8f)
    drawLine(Color(0xFF2B313C), crankCenter, bars, strokeWidth = 8f)
    drawLine(Color(0xFF2B313C), bars, wheelCenter, strokeWidth = 7f)
    drawRoundRect(ApparelBlack, Offset(seat.x - 18f, seat.y - 4f), Size(36f, 10f), CornerRadius(5f, 5f))

    val angle = p * 2f * PI.toFloat()
    drawCircle(Color(0xFF1A1F27), radius = 32f, center = wheelCenter)
    drawCircle(accent, radius = 32f, center = wheelCenter, style = Stroke(4f))
    for (i in 0..2) {
        val sa = angle * 2f + i * (2f * PI.toFloat() / 3f)
        drawLine(GtaTextMuted, wheelCenter, Offset(wheelCenter.x + cos(sa) * 28f, wheelCenter.y + sin(sa) * 28f), strokeWidth = 2.5f)
    }

    val pedalR = 22f
    val pedalFront = Offset(crankCenter.x + cos(angle) * pedalR, crankCenter.y + sin(angle) * pedalR)
    val pedalBack = Offset(crankCenter.x + cos(angle + PI.toFloat()) * pedalR, crankCenter.y + sin(angle + PI.toFloat()) * pedalR)

    val hip = Offset(seat.x + 2f, seat.y - 10f)
    val shoulder = Offset(cx + 16f, h * 0.28f)
    val head = Offset(cx + 34f, h * 0.16f)

    val kneeBack = Offset((hip.x + pedalBack.x) * 0.5f + 22f, (hip.y + pedalBack.y) * 0.5f - 14f)
    val kneeFront = Offset((hip.x + pedalFront.x) * 0.5f + 22f, (hip.y + pedalFront.y) * 0.5f - 14f)
    val elbow = Offset((shoulder.x + bars.x) * 0.5f - 4f, (shoulder.y + bars.y) * 0.5f + 12f)

    drawTaperedLimb(hip, kneeBack, 13f, 9f, Color(0xFF15181E))
    drawTaperedLimb(kneeBack, pedalBack, 8.5f, 6f, SkinShadow)
    drawSneaker(pedalBack, true, accent.copy(alpha = 0.5f))

    drawSculptedTorso(shoulder, hip, 18f, 14f, accent)
    drawSculptedHead(shoulder, head, 14f, facingRight = true)
    drawTaperedLimb(shoulder, elbow, 10f, 7.5f, SkinMid, accent)
    drawTaperedLimb(elbow, bars, 7.5f, 5.5f, SkinLight)

    val shortEnd = Offset(hip.x + (kneeFront.x - hip.x) * 0.58f, hip.y + (kneeFront.y - hip.y) * 0.58f)
    drawTaperedLimb(hip, shortEnd, 15f, 12f, ApparelBlack, accent)
    drawTaperedLimb(shortEnd, kneeFront, 11f, 9f, SkinLight, accent)
    drawTaperedLimb(kneeFront, pedalFront, 9f, 6f, SkinMid)
    drawSneaker(pedalFront, true, accent)
}

private fun DrawScope.drawSculptedRower(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val drive = if (p < 0.45f) (p / 0.45f) else (1f - (p - 0.45f) / 0.55f)
    val railY = floorY - 16f

    drawLine(Color(0xFF2E3440), Offset(w * 0.12f, railY), Offset(w * 0.84f, railY), strokeWidth = 8f, cap = StrokeCap.Round)
    val flyCenter = Offset(w * 0.82f, railY - 24f)
    drawCircle(ApparelBlack, radius = 28f, center = flyCenter)
    drawCircle(accent, radius = 28f, center = flyCenter, style = Stroke(3.5f))

    val foot = Offset(w * 0.64f, railY - 8f)
    val seatX = w * (0.50f - drive * 0.25f)
    val hip = Offset(seatX, railY - 18f)
    val lean = -0.25f + drive * 0.58f
    val shoulder = Offset(hip.x - sin(lean) * 56f, hip.y - cos(lean) * 56f)
    val head = Offset(shoulder.x - sin(lean) * 16f + 6f, shoulder.y - 18f)
    val knee = Offset((hip.x + foot.x) * 0.5f, railY - 18f - (1f - drive) * 34f)
    val hand = Offset(w * (0.64f - drive * 0.30f), shoulder.y + 18f)
    val elbow = Offset((shoulder.x + hand.x) * 0.5f - drive * 16f, (shoulder.y + hand.y) * 0.5f + 10f)

    drawLine(GtaTextSecondary, flyCenter, hand, strokeWidth = 2.5f)
    drawRoundRect(ApparelHighlight, Offset(seatX - 15f, railY - 10f), Size(30f, 10f), CornerRadius(5f, 5f))

    val shortEnd = Offset(hip.x + (knee.x - hip.x) * 0.58f, hip.y + (knee.y - hip.y) * 0.58f)
    drawTaperedLimb(hip, shortEnd, 15f, 12f, ApparelBlack, accent)
    drawTaperedLimb(shortEnd, knee, 11f, 8.5f, SkinLight)
    drawTaperedLimb(knee, foot, 8.5f, 6f, SkinMid)
    drawSneaker(foot, true, accent)

    drawSculptedTorso(shoulder, hip, 18f, 14f, accent)
    drawSculptedHead(shoulder, head, 13.5f, facingRight = true)
    drawTaperedLimb(shoulder, elbow, 10f, 7.5f, SkinLight, accent)
    drawTaperedLimb(elbow, hand, 7.5f, 5.5f, SkinMid)
}

private fun DrawScope.drawSculptedStairClimber(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val baseStartX = w * 0.26f
    for (i in 0..3) {
        val shift = p % 1f
        val stepIdx = i + shift
        val sx = baseStartX + stepIdx * 28f
        val sy = floorY - 14f - stepIdx * 20f
        if (sy > h * 0.36f && sy < floorY) {
            drawRoundRect(Color(0xFF232832), Offset(sx, sy), Size(46f, 12f), CornerRadius(3f, 3f))
            drawLine(accent.copy(alpha = 0.65f), Offset(sx, sy), Offset(sx + 46f, sy), strokeWidth = 2.5f)
        }
    }

    val a = p * 2f * PI.toFloat()
    val cx = w * 0.48f
    val bob = sin(a * 2f) * 5f
    val hip = Offset(cx, h * 0.46f + bob)
    val shoulder = Offset(cx + 6f, h * 0.24f + bob)
    val head = Offset(cx + 9f, h * 0.12f + bob)

    val lFoot = Offset(cx + 8f + sin(a) * 16f, h * 0.77f - max(0f, sin(a)) * 28f)
    val lKnee = Offset((hip.x + lFoot.x) * 0.5f + 22f, (hip.y + lFoot.y) * 0.5f - 4f)
    val rFoot = Offset(cx + 8f + sin(a + PI.toFloat()) * 16f, h * 0.77f - max(0f, sin(a + PI.toFloat())) * 28f)
    val rKnee = Offset((hip.x + rFoot.x) * 0.5f + 22f, (hip.y + rFoot.y) * 0.5f - 4f)

    val railHand = Offset(cx + 42f, h * 0.36f)
    val elbow = Offset(cx + 18f, h * 0.39f + bob)

    drawTaperedLimb(hip, rKnee, 13f, 9f, Color(0xFF15181E))
    drawTaperedLimb(rKnee, rFoot, 8.5f, 6f, SkinShadow)
    drawSneaker(rFoot, true, accent.copy(alpha = 0.5f))

    drawSculptedTorso(shoulder, hip, 17f, 13f, accent)
    drawSculptedHead(shoulder, head, 13f, facingRight = true)

    val shortEnd = Offset(hip.x + (lKnee.x - hip.x) * 0.56f, hip.y + (lKnee.y - hip.y) * 0.56f)
    drawTaperedLimb(hip, shortEnd, 14.5f, 11.5f, ApparelBlack, accent)
    drawTaperedLimb(shortEnd, lKnee, 10.5f, 8.5f, SkinLight, accent)
    drawTaperedLimb(lKnee, lFoot, 8.5f, 6f, SkinMid)
    drawSneaker(lFoot, true, accent)

    drawTaperedLimb(shoulder, elbow, 9.5f, 7f, SkinLight)
    drawTaperedLimb(elbow, railHand, 7f, 5.5f, SkinMid)
}

private fun DrawScope.drawSculptedEllipticalAthlete(w: Float, h: Float, floorY: Float, p: Float, accent: Color) {
    val a = p * 2f * PI.toFloat()
    val cx = w * 0.48f
    val orbitCenter = Offset(cx, floorY - 26f)
    drawOval(
        color = GtaRingTrack,
        topLeft = Offset(orbitCenter.x - 54f, orbitCenter.y - 16f),
        size = Size(108f, 32f),
        style = Stroke(3f)
    )

    val hip = Offset(cx, h * 0.49f)
    val shoulder = Offset(cx + 6f, h * 0.25f)
    val head = Offset(cx + 9f, h * 0.13f)

    val f1 = Offset(orbitCenter.x + cos(a) * 48f, orbitCenter.y + sin(a) * 14f)
    val f2 = Offset(orbitCenter.x + cos(a + PI.toFloat()) * 48f, orbitCenter.y + sin(a + PI.toFloat()) * 14f)
    val k1 = Offset((hip.x + f1.x) * 0.5f + 16f, (hip.y + f1.y) * 0.5f)
    val k2 = Offset((hip.x + f2.x) * 0.5f + 16f, (hip.y + f2.y) * 0.5f)

    val handleTop = Offset(cx + 48f - cos(a) * 20f, h * 0.30f)
    val elbow = Offset((shoulder.x + handleTop.x) * 0.5f - 6f, (shoulder.y + handleTop.y) * 0.5f + 16f)
    drawLine(Color(0xFF343B46), handleTop, Offset(cx + 54f, floorY - 8f), strokeWidth = 6f, cap = StrokeCap.Round)

    drawTaperedLimb(hip, k2, 13f, 9f, Color(0xFF15181E))
    drawTaperedLimb(k2, f2, 8.5f, 6f, SkinShadow)
    drawSneaker(f2, true, accent.copy(alpha = 0.5f))

    drawSculptedTorso(shoulder, hip, 17f, 13.5f, accent)
    drawSculptedHead(shoulder, head, 13.5f, facingRight = true)

    val shortEnd = Offset(hip.x + (k1.x - hip.x) * 0.56f, hip.y + (k1.y - hip.y) * 0.56f)
    drawTaperedLimb(hip, shortEnd, 14.5f, 11.5f, ApparelBlack, accent)
    drawTaperedLimb(shortEnd, k1, 10.5f, 8.5f, SkinLight, accent)
    drawTaperedLimb(k1, f1, 8.5f, 6f, SkinMid)
    drawSneaker(f1, true, accent)

    drawTaperedLimb(shoulder, elbow, 9.5f, 7f, SkinLight, accent)
    drawTaperedLimb(elbow, handleTop, 7f, 5.5f, SkinMid)
}
