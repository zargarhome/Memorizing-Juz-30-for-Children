package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.SkySparkle
import com.example.ui.theme.StarInactive
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 8-pointed Islamic geometric star (Rub el Hizb) badge with Surah number inside.
 */
@Composable
fun IslamicStarBadge(
    number: Int,
    accentColor: Color,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val side = this.size.minDimension * 0.72f
            val left = (this.size.width - side) / 2f
            val top = (this.size.height - side) / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)

            // Outer rotated square
            rotate(degrees = 45f, pivot = center) {
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.22f),
                    topLeft = Offset(left - 2.dp.toPx(), top - 2.dp.toPx()),
                    size = Size(side + 4.dp.toPx(), side + 4.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
            // Inner crisp squares forming the 8-pointed star
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(left, top),
                size = Size(side, side),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            rotate(degrees = 45f, pivot = center) {
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = side * 0.38f,
                center = center
            )
        }
        Text(
            text = number.toPersianDigits(),
            style = MaterialTheme.typography.labelLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (number >= 100) 12.sp else 14.sp
            )
        )
    }
}

/**
 * Animated 3-Star mastery indicator for kids' Surahs and quizzes.
 */
@Composable
fun ThreeStarRating(
    earnedStars: Int,
    starSize: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val isEarned = i <= earnedStars
            val scale by animateFloatAsState(
                targetValue = if (isEarned) 1f else 0.88f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "star_scale_$i"
            )
            Icon(
                imageVector = if (isEarned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = if (isEarned) "ستاره کسب‌شده" else "ستاره خالی",
                tint = if (isEarned) HoneyGold else StarInactive,
                modifier = Modifier
                    .size(starSize)
                    .scale(scale)
            )
        }
    }
}

/**
 * Cheerful animated audio equalizer bars shown while Tarteel recitation plays.
 */
@Composable
fun AudioEqualizerBars(
    isPlaying: Boolean,
    barColor: Color = EmeraldPrimary,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "eq")
    val bars = listOf(0, 180, 90, 260, 140)
    Row(
        modifier = modifier.height(26.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEachIndexed { idx, delayMs ->
            val animHeight by infiniteTransition.animateFloat(
                initialValue = 0.25f,
                targetValue = if (idx % 2 == 0) 0.95f else 0.72f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480 + (idx * 70), delayMillis = delayMs, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$idx"
            )
            val fraction = if (isPlaying) animHeight else 0.22f
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(24.dp * fraction)
                    .clip(RoundedCornerShape(50))
                    .background(barColor)
            )
        }
    }
}

/**
 * Live voice amplitude visualizer reacting to MediaRecorder amplitude.
 */
@Composable
fun LiveVoiceWaveform(
    amplitude: Float,
    isRecording: Boolean,
    barColor: Color = CoralJoy,
    modifier: Modifier = Modifier
) {
    val weights = listOf(0.45f, 0.7f, 0.95f, 1.0f, 0.8f, 0.95f, 0.65f, 0.45f)
    Row(
        modifier = modifier.height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        weights.forEachIndexed { idx, weight ->
            val target = if (isRecording) {
                (amplitude * weight + 0.14f).coerceIn(0.14f, 1f)
            } else 0.18f
            val smooth by animateFloatAsState(
                targetValue = target,
                animationSpec = tween(durationMillis = 90),
                label = "wave_$idx"
            )
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(32.dp * smooth)
                    .clip(RoundedCornerShape(50))
                    .background(if (isRecording) barColor else barColor.copy(alpha = 0.35f))
            )
        }
    }
}

/**
 * Joyful animated confetti & twinkling stars overlay for celebrations!
 */
@Composable
fun ConfettiCelebrationOverlay(
    modifier: Modifier = Modifier
) {
    data class Particle(
        val x: Float,
        val speed: Float,
        val phase: Float,
        val size: Float,
        val color: Color,
        val isStar: Boolean
    )

    val palette = remember { listOf(HoneyGold, EmeraldPrimary, CoralJoy, SkySparkle, LeafSuccess) }
    val particles = remember {
        val rng = Random(42)
        List(36) {
            Particle(
                x = rng.nextFloat(),
                speed = 0.5f + rng.nextFloat() * 0.9f,
                phase = rng.nextFloat(),
                size = 6f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)],
                isStar = rng.nextBoolean()
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val yFrac = (p.phase + progress * p.speed) % 1f
            val xDrift = sin((progress * 6.28f + p.phase * 10f).toDouble()).toFloat() * 18.dp.toPx()
            val cx = p.x * size.width + xDrift
            val cy = yFrac * size.height
            val alpha = (1f - (yFrac * 0.45f)).coerceIn(0.25f, 1f)
            if (p.isStar) {
                val path = createMiniStarPath(cx, cy, p.size * 1.1f)
                drawPath(path, color = p.color.copy(alpha = alpha))
            } else {
                rotate(degrees = progress * 360f * p.speed, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(cx - p.size / 2f, cy - p.size / 4f),
                        size = Size(p.size, p.size * 0.65f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
            }
        }
    }
}

private fun createMiniStarPath(cx: Float, cy: Float, outerR: Float): Path {
    val path = Path()
    val innerR = outerR * 0.46f
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Subtle decorative twinkling stars for hero cards and empty states.
 */
@Composable
fun TwinklingStarsBackdrop(
    color: Color = HoneyGold,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "twinkle")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    Canvas(modifier = modifier) {
        val spots = listOf(
            Triple(0.12f, 0.22f, 10f),
            Triple(0.84f, 0.16f, 13f),
            Triple(0.24f, 0.78f, 8f),
            Triple(0.76f, 0.72f, 9f),
            Triple(0.52f, 0.12f, 7f)
        )
        spots.forEachIndexed { idx, (xf, yf, rad) ->
            val alpha = if (idx % 2 == 0) pulse else (1.25f - pulse).coerceIn(0.3f, 0.85f)
            drawPath(
                createMiniStarPath(size.width * xf, size.height * yf, rad),
                color = color.copy(alpha = alpha * 0.45f)
            )
        }
    }
}
