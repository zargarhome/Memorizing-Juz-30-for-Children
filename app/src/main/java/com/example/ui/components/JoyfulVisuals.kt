package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.SkySparkle
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Dreamy, colorful, animated storybook background that adapts gracefully to Light (Warm
 * Sunlit Garden) and Dark (Starry Mosque Night) themes while keeping Quran text ultra-legible.
 */
@Composable
fun JoyfulAnimatedBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.35f
    val transition = rememberInfiniteTransition(label = "joyful_bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_drift"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_twinkle"
    )

    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF071A21),
                Color(0xFF0D2832),
                Color(0xFF12263A),
                Color(0xFF091B1F)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFEBFCF7), // fresh mint sky
                Color(0xFFFFFBF0), // sunlit cream
                Color(0xFFFFF4E3), // warm peach honey
                Color(0xFFEEF7FF)  // gentle sky wash
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = bgBrush)

            // Soft floating pastel bokeh orbs
            val orbs = if (isDark) {
                listOf(
                    QuadOrb(0.18f, 0.14f, 0.34f, Color(0xFF14B8A6).copy(alpha = 0.11f), 1.0f),
                    QuadOrb(0.86f, 0.28f, 0.30f, Color(0xFFFBBF24).copy(alpha = 0.08f), -0.8f),
                    QuadOrb(0.22f, 0.72f, 0.38f, Color(0xFF7C3AED).copy(alpha = 0.09f), 0.7f),
                    QuadOrb(0.82f, 0.86f, 0.32f, Color(0xFF0EA5E9).copy(alpha = 0.09f), -1.1f)
                )
            } else {
                listOf(
                    QuadOrb(0.14f, 0.12f, 0.36f, Color(0xFF6EE7B7).copy(alpha = 0.22f), 1.0f),
                    QuadOrb(0.90f, 0.24f, 0.30f, Color(0xFFFDE68A).copy(alpha = 0.28f), -0.8f),
                    QuadOrb(0.18f, 0.62f, 0.35f, Color(0xFFFBCFE8).copy(alpha = 0.20f), 0.7f),
                    QuadOrb(0.84f, 0.78f, 0.38f, Color(0xFFBAE6FD).copy(alpha = 0.26f), -1.0f),
                    QuadOrb(0.50f, 0.45f, 0.28f, Color(0xFFFED7AA).copy(alpha = 0.16f), 0.5f)
                )
            }

            orbs.forEach { orb ->
                val dx = sin((drift + orb.phase * 2.1f).toDouble()).toFloat() * 14.dp.toPx()
                val dy = cos((drift * 0.8f + orb.phase * 1.4f).toDouble()).toFloat() * 12.dp.toPx()
                val cx = size.width * orb.x + dx
                val cy = size.height * orb.y + dy
                val rad = size.minDimension * orb.radius
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb.color, Color.Transparent),
                        center = Offset(cx, cy),
                        radius = rad
                    ),
                    radius = rad,
                    center = Offset(cx, cy)
                )
            }

            // Subtle rotating geometric Islamic 8-point stars in corners
            val geoColor = if (isDark) Color(0xFF5EEAD4).copy(alpha = 0.06f) else EmeraldPrimary.copy(alpha = 0.065f)
            val cornerCenter1 = Offset(size.width * 0.06f, size.height * 0.88f)
            val cornerCenter2 = Offset(size.width * 0.94f, size.height * 0.09f)
            val rotDeg = (drift * 180f / 3.14159f) * 0.25f

            drawSubtleEightPointStar(cornerCenter1, 64.dp.toPx(), rotDeg, geoColor)
            drawSubtleEightPointStar(cornerCenter2, 52.dp.toPx(), -rotDeg, geoColor)

            // Gentle twinkling star speckles
            val stars = listOf(
                Triple(0.12f, 0.22f, 6.dp),
                Triple(0.84f, 0.16f, 8.dp),
                Triple(0.76f, 0.44f, 5.dp),
                Triple(0.24f, 0.52f, 5.5.dp),
                Triple(0.88f, 0.68f, 7.dp),
                Triple(0.32f, 0.84f, 6.5.dp),
                Triple(0.62f, 0.10f, 5.dp)
            )
            val sparkBase = if (isDark) Color(0xFFFDE68A) else HoneyGold
            stars.forEachIndexed { idx, (xf, yf, radDp) ->
                val pulse = if (idx % 2 == 0) twinkle else (1.15f - twinkle).coerceIn(0.2f, 0.85f)
                val alpha = if (isDark) pulse * 0.55f else pulse * 0.34f
                val cx = size.width * xf
                val cy = size.height * yf + sin((drift + idx).toDouble()).toFloat() * 5.dp.toPx()
                drawPath(
                    path = createSparklePath(cx, cy, radDp.toPx()),
                    color = sparkBase.copy(alpha = alpha)
                )
            }
        }
        content()
    }
}

private data class QuadOrb(
    val x: Float,
    val y: Float,
    val radius: Float,
    val color: Color,
    val phase: Float
)

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSubtleEightPointStar(
    center: Offset,
    side: Float,
    rotationDeg: Float,
    color: Color
) {
    val tl = Offset(center.x - side / 2f, center.y - side / 2f)
    rotate(degrees = rotationDeg, pivot = center) {
        drawRoundRect(
            color = color,
            topLeft = tl,
            size = Size(side, side),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
    }
    rotate(degrees = rotationDeg + 45f, pivot = center) {
        drawRoundRect(
            color = color,
            topLeft = tl,
            size = Size(side, side),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        )
    }
}

private fun createSparklePath(cx: Float, cy: Float, outerR: Float): Path {
    val path = Path()
    val innerR = outerR * 0.32f
    for (i in 0 until 8) {
        val angle = Math.toRadians((i * 45 - 90).toDouble())
        val r = if (i % 2 == 0) outerR else innerR
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/**
 * Playful bouncy spring press modifier with ripple feedback for kids' cards and buttons.
 */
fun Modifier.bouncyClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bouncy_scale"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Gentle floating bob animation for trophies, hero badges, and featured reward stickers.
 */
@Composable
fun GentleFloatBox(
    amplitude: Dp = 5.dp,
    durationMs: Int = 2200,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "gentle_float")
    val offsetY by transition.animateFloat(
        initialValue = -amplitude.value,
        targetValue = amplitude.value,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    Box(modifier = modifier.offset(y = offsetY.dp)) {
        content()
    }
}

/**
 * Gentle pulsing scale for streak flame, stars pill, and celebration badges.
 */
@Composable
fun GentlePulseBox(
    maxScale: Float = 1.12f,
    durationMs: Int = 1100,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "gentle_pulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    Box(modifier = modifier.scale(scale)) {
        content()
    }
}

/**
 * Staggered cheerful spring reveal for screen cards and menu rows.
 */
@Composable
fun StaggeredReveal(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(260)) +
            slideInVertically(
                initialOffsetY = { it / 4 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Extra joyful rainbow burst confetti overlay used in sticker popups and celebrations.
 */
@Composable
fun RainbowStickerConfetti(
    modifier: Modifier = Modifier
) {
    data class Piece(
        val x: Float,
        val speed: Float,
        val phase: Float,
        val size: Float,
        val color: Color,
        val shapeKind: Int // 0 = star, 1 = circle, 2 = ribbon
    )

    val palette = remember {
        listOf(
            HoneyGold,
            EmeraldPrimary,
            CoralJoy,
            SkySparkle,
            LeafSuccess,
            BerryPurple,
            Color(0xFFEC4899)
        )
    }
    val pieces = remember {
        val rng = Random(99)
        List(44) {
            Piece(
                x = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.95f,
                phase = rng.nextFloat(),
                size = 7f + rng.nextFloat() * 9f,
                color = palette[rng.nextInt(palette.size)],
                shapeKind = rng.nextInt(3)
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "rainbow_confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbow_prog"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        pieces.forEach { p ->
            val yFrac = (p.phase + progress * p.speed) % 1f
            val driftX = sin((progress * 6.28f + p.phase * 11f).toDouble()).toFloat() * 20.dp.toPx()
            val cx = p.x * size.width + driftX
            val cy = yFrac * size.height
            val alpha = (1f - yFrac * 0.4f).coerceIn(0.25f, 1f)
            when (p.shapeKind) {
                0 -> drawPath(createSparklePath(cx, cy, p.size * 1.15f), color = p.color.copy(alpha = alpha))
                1 -> drawCircle(color = p.color.copy(alpha = alpha), radius = p.size * 0.48f, center = Offset(cx, cy))
                else -> rotate(degrees = progress * 420f * p.speed, pivot = Offset(cx, cy)) {
                    drawRoundRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(cx - p.size * 0.6f, cy - p.size * 0.25f),
                        size = Size(p.size * 1.2f, p.size * 0.5f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
    }
}
