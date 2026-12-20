package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NumberUtils.toPersianDigits
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.HoneyContainer
import com.example.ui.theme.HoneyGold
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.RoseRecord
import com.example.ui.theme.SkySparkle
import kotlin.math.cos
import kotlin.math.sin

enum class StickerArtType {
    SMILING_STAR,
    GARDEN_FLOWER,
    NIGHTINGALE_MIC,
    GOLDEN_CRESCENT,
    KNOWLEDGE_BUTTERFLY,
    CHAMPION_CROWN,
    RADIANT_HEART,
    EFFORT_ROCKET
}

data class RewardSticker(
    val id: String,
    val titleFa: String,
    val praiseFa: String,
    val unlockHintFa: String,
    val artType: StickerArtType,
    val colorStart: Color,
    val colorEnd: Color,
    val tiltDegrees: Float,
    val isUnlocked: Boolean,
    val currentProgress: Int,
    val targetProgress: Int
) {
    val progressLabel: String
        get() = "${currentProgress.coerceAtMost(targetProgress).toPersianDigits()}/${targetProgress.toPersianDigits()}"
}

/**
 * Computes the 8 collectible Quranic reward stickers purely from real user progress.
 */
fun computeRewardStickers(
    totalStars: Int,
    memorizedCount: Int,
    recordingsCount: Int,
    quizCount: Int,
    favoriteCount: Int,
    streakDays: Int
): List<RewardSticker> = listOf(
    RewardSticker(
        id = "morning_star",
        titleFa = "ستاره صبح",
        praiseFa = "ماشاالله! اولین ستاره نورانی‌ات را گرفتی!",
        unlockHintFa = "با کسب اولین ستاره باز می‌شود",
        artType = StickerArtType.SMILING_STAR,
        colorStart = Color(0xFFFFD54F),
        colorEnd = Color(0xFFF59E0B),
        tiltDegrees = -4f,
        isUnlocked = totalStars >= 1,
        currentProgress = totalStars,
        targetProgress = 1
    ),
    RewardSticker(
        id = "garden_flower",
        titleFa = "گل باغ قرآن",
        praiseFa = "آفرین! باغ قلبت با حفظ سوره شکوفا شد!",
        unlockHintFa = "با حفظ کامل ۱ سوره باز می‌شود",
        artType = StickerArtType.GARDEN_FLOWER,
        colorStart = Color(0xFFF472B6),
        colorEnd = Color(0xFFEC4899),
        tiltDegrees = 3.5f,
        isUnlocked = memorizedCount >= 1,
        currentProgress = memorizedCount,
        targetProgress = 1
    ),
    RewardSticker(
        id = "sweet_nightingale",
        titleFa = "بلبل خوش‌صدا",
        praiseFa = "چه صدای قشنگی! ضبط روخوانی‌ات عالی بود!",
        unlockHintFa = "با ضبط اولین صدای خودت باز می‌شود",
        artType = StickerArtType.NIGHTINGALE_MIC,
        colorStart = Color(0xFFFB923C),
        colorEnd = Color(0xFFEA580C),
        tiltDegrees = -3f,
        isUnlocked = recordingsCount >= 1,
        currentProgress = recordingsCount,
        targetProgress = 1
    ),
    RewardSticker(
        id = "shining_crescent",
        titleFa = "هلال درخشان",
        praiseFa = "درخشیدی! ۱۰ ستاره درخشان جمع کردی!",
        unlockHintFa = "با جمع کردن ۱۰ ستاره باز می‌شود",
        artType = StickerArtType.GOLDEN_CRESCENT,
        colorStart = Color(0xFF2DD4BF),
        colorEnd = Color(0xFF0D9488),
        tiltDegrees = 4f,
        isUnlocked = totalStars >= 10,
        currentProgress = totalStars,
        targetProgress = 10
    ),
    RewardSticker(
        id = "knowledge_butterfly",
        titleFa = "پروانه دانش",
        praiseFa = "هوشمند و پرتلاش! در آزمون شاد شرکت کردی!",
        unlockHintFa = "با تکمیل ۱ آزمون شاد باز می‌شود",
        artType = StickerArtType.KNOWLEDGE_BUTTERFLY,
        colorStart = Color(0xFFA78BFA),
        colorEnd = Color(0xFF7C3AED),
        tiltDegrees = -3.5f,
        isUnlocked = quizCount >= 1,
        currentProgress = quizCount,
        targetProgress = 1
    ),
    RewardSticker(
        id = "radiant_heart",
        titleFa = "قلب نورانی",
        praiseFa = "آیه‌های عزیز را با عشق در دلت نگه داشتی!",
        unlockHintFa = "با نشانه‌گذاری ۱ آیه برگزیده باز می‌شود",
        artType = StickerArtType.RADIANT_HEART,
        colorStart = Color(0xFFFB7185),
        colorEnd = Color(0xFFE11D48),
        tiltDegrees = 3f,
        isUnlocked = favoriteCount >= 1,
        currentProgress = favoriteCount,
        targetProgress = 1
    ),
    RewardSticker(
        id = "champion_crown",
        titleFa = "تاج قهرمان",
        praiseFa = "سلطان حفظ! ۳ سوره را مثل قهرمان‌ها حفظ کردی!",
        unlockHintFa = "با حفظ کامل ۳ سوره باز می‌شود",
        artType = StickerArtType.CHAMPION_CROWN,
        colorStart = Color(0xFFFBBF24),
        colorEnd = Color(0xFFD97706),
        tiltDegrees = -2.5f,
        isUnlocked = memorizedCount >= 3,
        currentProgress = memorizedCount,
        targetProgress = 3
    ),
    RewardSticker(
        id = "effort_rocket",
        titleFa = "موشک تلاش",
        praiseFa = "پشتکار فوق‌العاده! با سرعت به اوج می‌روی!",
        unlockHintFa = "با تمرین ۲ روز پیاپی یا ۲۵ ستاره باز می‌شود",
        artType = StickerArtType.EFFORT_ROCKET,
        colorStart = Color(0xFF38BDF8),
        colorEnd = Color(0xFF0284C7),
        tiltDegrees = 4f,
        isUnlocked = streakDays >= 2 || totalStars >= 25,
        currentProgress = if (streakDays >= 2) 2 else totalStars,
        targetProgress = if (streakDays >= 2) 2 else 25
    )
)

/**
 * Glossy die-cut illustrated kids' reward sticker rendered crisply on Compose Canvas.
 */
@Composable
fun DieCutStickerArt(
    sticker: RewardSticker,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    val glowTransition = rememberInfiniteTransition(label = "sticker_glow_${sticker.id}")
    val shineAlpha by glowTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shine_alpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .rotate(if (sticker.isUnlocked) sticker.tiltDegrees else 0f)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = this.size.minDimension * 0.46f

            // White die-cut sticker border + soft shadow feel
            drawCircle(
                color = if (sticker.isUnlocked) Color.Black.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f),
                radius = outerR + 1.5.dp.toPx(),
                center = Offset(cx, cy + 2.5.dp.toPx())
            )
            drawCircle(
                color = if (sticker.isUnlocked) Color.White else Color(0xFFE2E8F0),
                radius = outerR + 2.dp.toPx(),
                center = Offset(cx, cy)
            )

            // Vibrant inner badge disc
            val discBrush = if (sticker.isUnlocked) {
                Brush.linearGradient(
                    colors = listOf(sticker.colorStart, sticker.colorEnd),
                    start = Offset(cx - outerR, cy - outerR),
                    end = Offset(cx + outerR, cy + outerR)
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                )
            }
            drawCircle(brush = discBrush, radius = outerR - 3.5.dp.toPx(), center = Offset(cx, cy))

            // Glossy top-left arc highlight
            drawArc(
                color = Color.White.copy(alpha = if (sticker.isUnlocked) 0.34f else 0.16f),
                startAngle = 195f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - outerR * 0.72f, cy - outerR * 0.72f),
                size = Size(outerR * 1.44f, outerR * 1.44f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw the charming sticker emblem
            val emblemScale = outerR * 0.56f
            val fg = if (sticker.isUnlocked) Color.White else Color.White.copy(alpha = 0.55f)
            when (sticker.artType) {
                StickerArtType.SMILING_STAR -> drawSmilingStar(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.GARDEN_FLOWER -> drawGardenFlower(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.NIGHTINGALE_MIC -> drawNightingaleMic(cx, cy, emblemScale, fg)
                StickerArtType.GOLDEN_CRESCENT -> drawGoldenCrescent(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.KNOWLEDGE_BUTTERFLY -> drawButterfly(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.CHAMPION_CROWN -> drawCrown(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.RADIANT_HEART -> drawRadiantHeart(cx, cy, emblemScale, sticker.isUnlocked)
                StickerArtType.EFFORT_ROCKET -> drawRocket(cx, cy, emblemScale, sticker.isUnlocked)
            }

            // Twinkling mini sparkle dots on unlocked stickers
            if (sticker.isUnlocked) {
                drawStickerSparkle(cx + outerR * 0.62f, cy - outerR * 0.56f, 5.dp.toPx(), Color.White.copy(alpha = shineAlpha))
                drawStickerSparkle(cx - outerR * 0.58f, cy + outerR * 0.52f, 3.8.dp.toPx(), Color.White.copy(alpha = 1f - shineAlpha * 0.5f))
            }
        }

        if (!sticker.isUnlocked) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF475569).copy(alpha = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "قفل",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawStickerSparkle(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.3f, cy - r * 0.3f)
        lineTo(cx + r, cy)
        lineTo(cx + r * 0.3f, cy + r * 0.3f)
        lineTo(cx, cy + r)
        lineTo(cx - r * 0.3f, cy + r * 0.3f)
        lineTo(cx - r, cy)
        lineTo(cx - r * 0.3f, cy - r * 0.3f)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawSmilingStar(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val path = Path()
    val inner = r * 0.52f
    for (i in 0 until 10) {
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val rad = if (i % 2 == 0) r * 1.15f else inner
        val x = cx + (rad * cos(angle)).toFloat()
        val y = cy + (rad * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = if (unlocked) Color(0xFFFFF8E1) else Color.White.copy(alpha = 0.6f))
    if (unlocked) {
        val ink = Color(0xFF78350F)
        drawCircle(ink, radius = r * 0.10f, center = Offset(cx - r * 0.22f, cy - r * 0.05f))
        drawCircle(ink, radius = r * 0.10f, center = Offset(cx + r * 0.22f, cy - r * 0.05f))
        drawCircle(Color(0xFFFB7185).copy(alpha = 0.55f), radius = r * 0.11f, center = Offset(cx - r * 0.34f, cy + r * 0.12f))
        drawCircle(Color(0xFFFB7185).copy(alpha = 0.55f), radius = r * 0.11f, center = Offset(cx + r * 0.34f, cy + r * 0.12f))
        drawArc(
            color = ink,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.18f, cy + r * 0.02f),
            size = Size(r * 0.36f, r * 0.22f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawGardenFlower(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val petalColor = if (unlocked) Color(0xFFFFF1F2) else Color.White.copy(alpha = 0.6f)
    for (i in 0 until 6) {
        val angle = Math.toRadians((i * 60).toDouble())
        val px = cx + (r * 0.52f * cos(angle)).toFloat()
        val py = cy + (r * 0.52f * sin(angle)).toFloat()
        drawCircle(color = petalColor, radius = r * 0.38f, center = Offset(px, py))
    }
    drawCircle(
        color = if (unlocked) Color(0xFFFDE047) else Color(0xFFE2E8F0),
        radius = r * 0.36f,
        center = Offset(cx, cy)
    )
    if (unlocked) {
        drawCircle(Color(0xFF92400E), radius = r * 0.07f, center = Offset(cx - r * 0.12f, cy - r * 0.04f))
        drawCircle(Color(0xFF92400E), radius = r * 0.07f, center = Offset(cx + r * 0.12f, cy - r * 0.04f))
    }
}

private fun DrawScope.drawNightingaleMic(cx: Float, cy: Float, r: Float, fg: Color) {
    drawRoundRect(
        color = fg,
        topLeft = Offset(cx - r * 0.32f, cy - r * 0.72f),
        size = Size(r * 0.64f, r * 0.92f),
        cornerRadius = CornerRadius(r * 0.32f, r * 0.32f)
    )
    drawArc(
        color = fg,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.54f, cy - r * 0.25f),
        size = Size(r * 1.08f, r * 0.85f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )
    drawLine(fg, Offset(cx, cy + r * 0.60f), Offset(cx, cy + r * 0.90f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
    drawLine(fg, Offset(cx - r * 0.32f, cy + r * 0.90f), Offset(cx + r * 0.32f, cy + r * 0.90f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
}

private fun DrawScope.drawGoldenCrescent(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val moonPath = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.78f, cy - r * 0.78f, cx + r * 0.78f, cy + r * 0.78f))
    }
    val cutPath = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(cx - r * 0.28f, cy - r * 0.92f, cx + r * 1.02f, cy + r * 0.52f))
    }
    val crescent = Path.combine(androidx.compose.ui.graphics.PathOperation.Difference, moonPath, cutPath)
    drawPath(crescent, color = if (unlocked) Color(0xFFFEF3C7) else Color.White.copy(alpha = 0.6f))
    drawStickerSparkle(cx + r * 0.38f, cy - r * 0.22f, r * 0.34f, if (unlocked) Color(0xFFFDE047) else Color.White.copy(alpha = 0.55f))
}

private fun DrawScope.drawButterfly(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val wingMain = if (unlocked) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.6f)
    val wingLow = if (unlocked) Color(0xFFFBCFE8) else Color.White.copy(alpha = 0.45f)
    drawOval(wingMain, Offset(cx - r * 0.95f, cy - r * 0.65f), Size(r * 0.85f, r * 0.72f))
    drawOval(wingMain, Offset(cx + r * 0.10f, cy - r * 0.65f), Size(r * 0.85f, r * 0.72f))
    drawOval(wingLow, Offset(cx - r * 0.72f, cy - r * 0.02f), Size(r * 0.64f, r * 0.58f))
    drawOval(wingLow, Offset(cx + r * 0.08f, cy - r * 0.02f), Size(r * 0.64f, r * 0.58f))
    drawRoundRect(
        color = if (unlocked) Color(0xFF4C1D95) else Color.White.copy(alpha = 0.7f),
        topLeft = Offset(cx - r * 0.12f, cy - r * 0.58f),
        size = Size(r * 0.24f, r * 1.15f),
        cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
    )
}

private fun DrawScope.drawCrown(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val path = Path().apply {
        moveTo(cx - r * 0.86f, cy + r * 0.50f)
        lineTo(cx - r * 0.92f, cy - r * 0.35f)
        lineTo(cx - r * 0.35f, cy + r * 0.08f)
        lineTo(cx, cy - r * 0.68f)
        lineTo(cx + r * 0.35f, cy + r * 0.08f)
        lineTo(cx + r * 0.92f, cy - r * 0.35f)
        lineTo(cx + r * 0.86f, cy + r * 0.50f)
        close()
    }
    drawPath(path, color = if (unlocked) Color(0xFFFFFBEB) else Color.White.copy(alpha = 0.6f))
    if (unlocked) {
        drawCircle(RoseRecord, radius = r * 0.13f, center = Offset(cx, cy + r * 0.22f))
        drawCircle(EmeraldPrimary, radius = r * 0.10f, center = Offset(cx - r * 0.45f, cy + r * 0.24f))
        drawCircle(SkySparkle, radius = r * 0.10f, center = Offset(cx + r * 0.45f, cy + r * 0.24f))
    }
}

private fun DrawScope.drawRadiantHeart(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.72f)
        cubicTo(cx - r * 1.15f, cy + r * 0.1f, cx - r * 0.95f, cy - r * 0.88f, cx, cy - r * 0.25f)
        cubicTo(cx + r * 0.95f, cy - r * 0.88f, cx + r * 1.15f, cy + r * 0.1f, cx, cy + r * 0.72f)
        close()
    }
    drawPath(path, color = if (unlocked) Color(0xFFFFF1F2) else Color.White.copy(alpha = 0.6f))
    if (unlocked) {
        drawStickerSparkle(cx - r * 0.24f, cy - r * 0.18f, r * 0.22f, Color(0xFFFDE047))
    }
}

private fun DrawScope.drawRocket(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    rotate(degrees = 40f, pivot = Offset(cx, cy)) {
        val body = Path().apply {
            moveTo(cx, cy - r * 0.95f)
            quadraticTo(cx + r * 0.48f, cy - r * 0.25f, cx + r * 0.36f, cy + r * 0.48f)
            lineTo(cx - r * 0.36f, cy + r * 0.48f)
            quadraticTo(cx - r * 0.48f, cy - r * 0.25f, cx, cy - r * 0.95f)
            close()
        }
        drawPath(body, color = if (unlocked) Color.White else Color.White.copy(alpha = 0.6f))
        // Fins
        val leftFin = Path().apply {
            moveTo(cx - r * 0.34f, cy + r * 0.12f)
            lineTo(cx - r * 0.72f, cy + r * 0.56f)
            lineTo(cx - r * 0.32f, cy + r * 0.46f)
            close()
        }
        val rightFin = Path().apply {
            moveTo(cx + r * 0.34f, cy + r * 0.12f)
            lineTo(cx + r * 0.72f, cy + r * 0.56f)
            lineTo(cx + r * 0.32f, cy + r * 0.46f)
            close()
        }
        val finColor = if (unlocked) CoralJoy else Color.White.copy(alpha = 0.45f)
        drawPath(leftFin, color = finColor)
        drawPath(rightFin, color = finColor)
        // Window
        drawCircle(if (unlocked) SkySparkle else Color(0xFFCBD5E1), radius = r * 0.2f, center = Offset(cx, cy - r * 0.12f))
        // Flame
        if (unlocked) {
            val flame = Path().apply {
                moveTo(cx - r * 0.22f, cy + r * 0.50f)
                lineTo(cx, cy + r * 0.95f)
                lineTo(cx + r * 0.22f, cy + r * 0.50f)
                close()
            }
            drawPath(flame, color = HoneyGold)
        }
    }
}

/**
 * Interactive grid tile displaying one collectible sticker with title and progress pill.
 */
@Composable
fun RewardStickerTile(
    sticker: RewardSticker,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (sticker.isUnlocked) sticker.colorStart.copy(alpha = 0.16f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (sticker.isUnlocked) 1.6.dp else 1.dp,
            color = if (sticker.isUnlocked) sticker.colorEnd.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .bouncyClickable(onClick = onClick)
            .testTag("sticker_tile_${sticker.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DieCutStickerArt(sticker = sticker, size = 68.dp)
            Text(
                text = sticker.titleFa,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (sticker.isUnlocked) sticker.colorEnd else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (sticker.isUnlocked) "داریش!" else sticker.progressLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = if (sticker.isUnlocked) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * Compact horizontal sticker showcase strip used on HomeScreen.
 */
@Composable
fun StickerPreviewStrip(
    stickers: List<RewardSticker>,
    onOpenAlbum: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = stickers.count { it.isUnlocked }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = HoneyGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "استیکرهای جایزه (${unlockedCount.toPersianDigits()} از ${stickers.size.toPersianDigits()})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = HoneyContainer,
                modifier = Modifier
                    .bouncyClickable(onClick = onOpenAlbum)
                    .testTag("home_open_stickers_button")
            ) {
                Text(
                    text = "آلبوم کامل",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF5C3A00),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stickers, key = { it.id }) { sticker ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .width(74.dp)
                        .alpha(if (sticker.isUnlocked) 1f else 0.72f)
                        .bouncyClickable(onClick = onOpenAlbum)
                ) {
                    DieCutStickerArt(sticker = sticker, size = 62.dp)
                    Text(
                        text = sticker.titleFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Giant joyful popup shown when a kid taps any sticker in their Reward Sticker Album.
 */
@Composable
fun StickerCelebrationDialog(
    sticker: RewardSticker,
    onDismiss: () -> Unit
) {
    var popped by remember(sticker.id) { mutableStateOf(false) }
    LaunchedEffect(sticker.id) { popped = true }
    val popScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.3f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "sticker_pop"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (sticker.isUnlocked) {
            RainbowStickerConfetti()
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(32.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GentleFloatBox(amplitude = 4.dp, durationMs = 1700) {
                        DieCutStickerArt(
                            sticker = sticker,
                            size = 128.dp,
                            modifier = Modifier.scale(popScale)
                        )
                    }
                    Text(
                        text = sticker.titleFa,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (sticker.isUnlocked) sticker.praiseFa else sticker.unlockHintFa,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (sticker.isUnlocked) sticker.colorStart.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (sticker.isUnlocked) "استیکر جایزه باز شده!" else "پیشرفت: ${sticker.progressLabel}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sticker.isUnlocked) sticker.colorEnd else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (sticker.isUnlocked) sticker.colorEnd else EmeraldPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (sticker.isUnlocked) "هورا! بستن" else "حتماً تلاش می‌کنم!")
                }
            }
        )
    }
}
