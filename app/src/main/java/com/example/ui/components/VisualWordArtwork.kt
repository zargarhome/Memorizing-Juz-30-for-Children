package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VisualWordIcon
import com.example.data.model.VisualWordOption
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LeafContainer
import com.example.ui.theme.LeafSuccess
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseRecord
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VisualWordOptionCard(
    option: VisualWordOption,
    isSelected: Boolean,
    isCorrect: Boolean,
    revealed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(option.accentHex)
    val bgColor = when {
        !revealed -> Color.White
        isCorrect -> LeafContainer
        isSelected && !isCorrect -> RoseContainer
        else -> Color.White.copy(alpha = 0.65f)
    }
    val borderColor = when {
        !revealed -> accent.copy(alpha = 0.45f)
        isCorrect -> LeafSuccess
        isSelected && !isCorrect -> RoseRecord
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    val borderWidth = if (revealed && (isCorrect || isSelected)) 2.6.dp else 1.8.dp

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (revealed && isCorrect) 6.dp else if (revealed) 0.dp else 4.dp
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (!revealed) Modifier.bouncyClickable(onClick = onClick)
                else Modifier
            )
            .semantics {
                contentDescription = if (revealed) "${option.wordArabic}، ${option.meaningFa}" else option.wordArabic
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.12f),
                                    accent.copy(alpha = 0.24f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    VisualWordIllustration(
                        icon = option.icon,
                        accentColor = accent,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Text(
                    text = option.wordArabic,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp
                    ),
                    color = when {
                        revealed && isCorrect -> Color(0xFF14532D)
                        revealed && isSelected && !isCorrect -> Color(0xFF881337)
                        else -> Color(0xFF0F172A)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn() + scaleIn(initialScale = 0.85f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            isCorrect -> LeafSuccess.copy(alpha = 0.16f)
                            isSelected -> RoseRecord.copy(alpha = 0.14f)
                            else -> accent.copy(alpha = 0.14f)
                        }
                    ) {
                        Text(
                            text = option.meaningFa,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                isCorrect -> LeafSuccess
                                isSelected -> RoseRecord
                                else -> Color(0xFF334155)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (revealed && (isCorrect || isSelected)) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = if (isCorrect) "پاسخ درست" else "پاسخ نادرست",
                            tint = if (isCorrect) LeafSuccess else RoseRecord,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisualWordIllustration(
    icon: VisualWordIcon,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Soft storybook glow halo behind artwork
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.85f), accentColor.copy(alpha = 0.0f)),
                center = Offset(cx, cy),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(cx, cy)
        )

        when (icon) {
            VisualWordIcon.PEOPLE -> drawPeopleIcon(w, h)
            VisualWordIcon.DAWN -> drawDawnIcon(w, h)
            VisualWordIcon.FOUNTAIN -> drawFountainIcon(w, h)
            VisualWordIcon.ELEPHANT -> drawElephantIcon(w, h)
            VisualWordIcon.FIRE -> drawFireIcon(w, h)
            VisualWordIcon.HOURGLASS -> drawHourglassIcon(w, h)
            VisualWordIcon.HEART -> drawHeartIcon(w, h)
            VisualWordIcon.SUN -> drawSunIcon(w, h)
            VisualWordIcon.MOON -> drawMoonIcon(w, h)
            VisualWordIcon.NIGHT -> drawNightIcon(w, h)
            VisualWordIcon.BIRD -> drawBirdIcon(w, h)
            VisualWordIcon.SKY -> drawSkyIcon(w, h)
            VisualWordIcon.STONE -> drawStoneIcon(w, h)
            VisualWordIcon.MOUNTAIN -> drawMountainIcon(w, h)
            VisualWordIcon.FIG -> drawFigIcon(w, h)
            VisualWordIcon.KAABA -> drawKaabaIcon(w, h)
        }
    }
}

private fun DrawScope.drawSparkle(center: Offset, radius: Float, color: Color = Color(0xFFFFFFFF)) {
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x, center.y, center.x + radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + radius)
        quadraticTo(center.x, center.y, center.x - radius, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - radius)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawPeopleIcon(w: Float, h: Float) {
    val colors = listOf(Color(0xFF0EA5E9), Color(0xFFF97316), Color(0xFF10B981))
    val centers = listOf(Offset(w * 0.25f, h * 0.44f), Offset(w * 0.75f, h * 0.44f), Offset(w * 0.50f, h * 0.36f))
    val headRadii = listOf(w * 0.11f, w * 0.11f, w * 0.135f)
    for (i in 0..2) {
        val c = centers[i]
        val r = headRadii[i]
        val bodyW = r * 2.5f
        val bodyH = r * 2.3f
        // Body
        drawRoundRect(
            color = colors[i],
            topLeft = Offset(c.x - bodyW / 2f, c.y + r * 0.9f),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(r * 1.1f, r * 1.1f)
        )
        // Collar highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = r * 0.45f,
            center = Offset(c.x - r * 0.35f, c.y + r * 1.45f)
        )
        // Head
        drawCircle(color = Color(0xFFFDE6C4), radius = r, center = c)
        // Hair/cap arc
        drawArc(
            color = if (i == 2) Color(0xFF065F46) else Color(0xFF334155),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r, c.y - r),
            size = Size(r * 2f, r * 1.45f)
        )
        // Cute smile dots
        drawCircle(Color(0xFF1E293B), r * 0.12f, Offset(c.x - r * 0.32f, c.y + r * 0.08f))
        drawCircle(Color(0xFF1E293B), r * 0.12f, Offset(c.x + r * 0.32f, c.y + r * 0.08f))
    }
    drawSparkle(Offset(w * 0.50f, h * 0.12f), w * 0.07f, Color(0xFFFBBF24))
}

private fun DrawScope.drawDawnIcon(w: Float, h: Float) {
    // Horizon pastel sky dome
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFFDBA74), Color(0xFFF472B6))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.08f, h * 0.16f),
        size = Size(w * 0.84f, h * 0.96f)
    )
    // Sun rays
    for (angleDeg in listOf(210, 235, 270, 305, 330)) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val start = Offset(w * 0.5f + cos(rad).toFloat() * w * 0.24f, h * 0.64f + sin(rad).toFloat() * w * 0.24f)
        val end = Offset(w * 0.5f + cos(rad).toFloat() * w * 0.38f, h * 0.64f + sin(rad).toFloat() * w * 0.38f)
        drawLine(Color(0xFFFEF08A), start, end, strokeWidth = w * 0.055f, cap = StrokeCap.Round)
    }
    // Rising sun
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.26f, h * 0.40f),
        size = Size(w * 0.48f, h * 0.48f)
    )
    // Rolling hills foreground
    val hills = Path().apply {
        moveTo(w * 0.06f, h * 0.68f)
        quadraticTo(w * 0.30f, h * 0.54f, w * 0.54f, h * 0.68f)
        quadraticTo(w * 0.78f, h * 0.56f, w * 0.94f, h * 0.68f)
        lineTo(w * 0.94f, h * 0.84f)
        quadraticTo(w * 0.5f, h * 0.92f, w * 0.06f, h * 0.84f)
        close()
    }
    drawPath(hills, Brush.verticalGradient(listOf(Color(0xFF10B981), Color(0xFF047857))))
    drawSparkle(Offset(w * 0.20f, h * 0.24f), w * 0.06f, Color.White)
}

private fun DrawScope.drawFountainIcon(w: Float, h: Float) {
    // Pool water oval
    drawOval(
        brush = Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
        topLeft = Offset(w * 0.12f, h * 0.62f),
        size = Size(w * 0.76f, h * 0.26f)
    )
    // Inner ripple
    drawOval(
        color = Color(0xFFBAE6FD),
        topLeft = Offset(w * 0.24f, h * 0.67f),
        size = Size(w * 0.52f, h * 0.13f),
        style = Stroke(width = w * 0.03f)
    )
    // Fountain spout base
    drawRoundRect(
        color = Color(0xFF0EA5E9),
        topLeft = Offset(w * 0.43f, h * 0.44f),
        size = Size(w * 0.14f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Left & right water arcs
    val leftArc = Path().apply {
        moveTo(w * 0.50f, h * 0.44f)
        cubicTo(w * 0.40f, h * 0.10f, w * 0.16f, h * 0.26f, w * 0.22f, h * 0.64f)
    }
    val rightArc = Path().apply {
        moveTo(w * 0.50f, h * 0.44f)
        cubicTo(w * 0.60f, h * 0.10f, w * 0.84f, h * 0.26f, w * 0.78f, h * 0.64f)
    }
    drawPath(leftArc, Color(0xFF38BDF8), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
    drawPath(rightArc, Color(0xFF38BDF8), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
    drawPath(leftArc, Color(0xFFE0F2FE), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
    drawPath(rightArc, Color(0xFFE0F2FE), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
    // Center splash drops
    drawCircle(Color(0xFF7DD3FC), w * 0.055f, Offset(w * 0.50f, h * 0.20f))
    drawSparkle(Offset(w * 0.34f, h * 0.18f), w * 0.055f, Color.White)
    drawSparkle(Offset(w * 0.68f, h * 0.22f), w * 0.05f, Color.White)
}

private fun DrawScope.drawElephantIcon(w: Float, h: Float) {
    val bodyColor = Color(0xFF64748B)
    val darkColor = Color(0xFF475569)
    val earInner = Color(0xFFFBCFE8)
    // Legs
    drawRoundRect(darkColor, Offset(w * 0.26f, h * 0.62f), Size(w * 0.14f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(darkColor, Offset(w * 0.52f, h * 0.62f), Size(w * 0.14f, h * 0.24f), CornerRadius(w * 0.06f, w * 0.06f))
    // Big round body
    drawOval(bodyColor, Offset(w * 0.16f, h * 0.34f), Size(w * 0.56f, h * 0.40f))
    // Royal blanket saddle
    drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.27f, h * 0.34f), Size(w * 0.24f, h * 0.20f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(Color(0xFFE11D48), Offset(w * 0.30f, h * 0.36f), Size(w * 0.18f, h * 0.13f), CornerRadius(w * 0.04f, w * 0.04f))
    // Big friendly ear
    drawOval(bodyColor, Offset(w * 0.44f, h * 0.24f), Size(w * 0.24f, h * 0.32f))
    drawOval(earInner, Offset(w * 0.49f, h * 0.29f), Size(w * 0.15f, h * 0.22f))
    // Head
    drawCircle(bodyColor, w * 0.175f, Offset(w * 0.68f, h * 0.40f))
    // Trunk curving playfully up
    val trunk = Path().apply {
        moveTo(w * 0.81f, h * 0.44f)
        cubicTo(w * 0.94f, h * 0.52f, w * 0.92f, h * 0.72f, w * 0.78f, h * 0.68f)
    }
    drawPath(trunk, bodyColor, style = Stroke(w * 0.11f, cap = StrokeCap.Round))
    // Cute tusk
    drawArc(
        color = Color(0xFFFFFBEB),
        startAngle = 20f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(w * 0.71f, h * 0.44f),
        size = Size(w * 0.16f, h * 0.14f),
        style = Stroke(w * 0.04f, cap = StrokeCap.Round)
    )
    // Eye
    drawCircle(Color(0xFF0F172A), w * 0.032f, Offset(w * 0.73f, h * 0.36f))
    drawCircle(Color.White, w * 0.011f, Offset(w * 0.74f, h * 0.35f))
}

private fun DrawScope.drawFireIcon(w: Float, h: Float) {
    // Outer vibrant flame
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        cubicTo(w * 0.64f, h * 0.30f, w * 0.86f, h * 0.44f, w * 0.78f, h * 0.68f)
        cubicTo(w * 0.72f, h * 0.86f, w * 0.28f, h * 0.86f, w * 0.22f, h * 0.68f)
        cubicTo(w * 0.14f, h * 0.44f, w * 0.36f, h * 0.32f, w * 0.50f, h * 0.10f)
        close()
    }
    drawPath(outer, Brush.verticalGradient(listOf(Color(0xFFF97316), Color(0xFFEF4444), Color(0xFFDC2626))))
    // Mid amber flame
    val mid = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.62f, h * 0.46f, w * 0.70f, h * 0.56f, w * 0.64f, h * 0.72f)
        cubicTo(w * 0.58f, h * 0.82f, w * 0.42f, h * 0.82f, w * 0.36f, h * 0.72f)
        cubicTo(w * 0.30f, h * 0.56f, w * 0.38f, h * 0.46f, w * 0.50f, h * 0.28f)
        close()
    }
    drawPath(mid, Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))))
    // Bright core drop
    drawOval(Color(0xFFFEF9C3), Offset(w * 0.43f, h * 0.58f), Size(w * 0.14f, h * 0.19f))
    // Floating embers
    drawCircle(Color(0xFFFB923C), w * 0.035f, Offset(w * 0.28f, h * 0.26f))
    drawCircle(Color(0xFFFBBF24), w * 0.03f, Offset(w * 0.74f, h * 0.28f))
}

private fun DrawScope.drawHourglassIcon(w: Float, h: Float) {
    // Glass bulbs
    val topBulb = Path().apply {
        moveTo(w * 0.26f, h * 0.18f)
        lineTo(w * 0.74f, h * 0.18f)
        cubicTo(w * 0.74f, h * 0.38f, w * 0.54f, h * 0.48f, w * 0.50f, h * 0.50f)
        cubicTo(w * 0.46f, h * 0.48f, w * 0.26f, h * 0.38f, w * 0.26f, h * 0.18f)
        close()
    }
    val bottomBulb = Path().apply {
        moveTo(w * 0.50f, h * 0.50f)
        cubicTo(w * 0.54f, h * 0.52f, w * 0.74f, h * 0.62f, w * 0.74f, h * 0.82f)
        lineTo(w * 0.26f, h * 0.82f)
        cubicTo(w * 0.26f, h * 0.62f, w * 0.46f, h * 0.52f, w * 0.50f, h * 0.50f)
        close()
    }
    drawPath(topBulb, Color(0xFFE0F2FE))
    drawPath(bottomBulb, Color(0xFFE0F2FE))
    // Golden sand inside
    val topSand = Path().apply {
        moveTo(w * 0.33f, h * 0.30f)
        lineTo(w * 0.67f, h * 0.30f)
        quadraticTo(w * 0.58f, h * 0.44f, w * 0.50f, h * 0.49f)
        quadraticTo(w * 0.42f, h * 0.44f, w * 0.33f, h * 0.30f)
        close()
    }
    val bottomSand = Path().apply {
        moveTo(w * 0.50f, h * 0.65f)
        lineTo(w * 0.70f, h * 0.81f)
        lineTo(w * 0.30f, h * 0.81f)
        close()
    }
    drawPath(topSand, Color(0xFFF59E0B))
    drawPath(bottomSand, Color(0xFFFBBF24))
    drawLine(Color(0xFFF59E0B), Offset(w * 0.50f, h * 0.49f), Offset(w * 0.50f, h * 0.68f), strokeWidth = w * 0.03f)
    // Wooden caps
    drawRoundRect(Color(0xFF92400E), Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.09f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Color(0xFF92400E), Offset(w * 0.20f, h * 0.79f), Size(w * 0.60f, h * 0.09f), CornerRadius(w * 0.05f, w * 0.05f))
    // Glass borders
    drawPath(topBulb, Color(0xFF38BDF8), style = Stroke(w * 0.03f, join = StrokeJoin.Round))
    drawPath(bottomBulb, Color(0xFF38BDF8), style = Stroke(w * 0.03f, join = StrokeJoin.Round))
    // Side shine
    drawSparkle(Offset(w * 0.80f, h * 0.32f), w * 0.06f, Color(0xFFFBBF24))
}

private fun DrawScope.drawHeartIcon(w: Float, h: Float) {
    val heart = Path().apply {
        moveTo(w * 0.50f, h * 0.82f)
        cubicTo(w * 0.14f, h * 0.58f, w * 0.10f, h * 0.22f, w * 0.34f, h * 0.20f)
        cubicTo(w * 0.44f, h * 0.20f, w * 0.48f, h * 0.28f, w * 0.50f, h * 0.34f)
        cubicTo(w * 0.52f, h * 0.28f, w * 0.56f, h * 0.20f, w * 0.66f, h * 0.20f)
        cubicTo(w * 0.90f, h * 0.22f, w * 0.86f, h * 0.58f, w * 0.50f, h * 0.82f)
        close()
    }
    drawPath(heart, Brush.verticalGradient(listOf(Color(0xFFFB7185), Color(0xFFE11D48))))
    drawPath(heart, Color(0xFFBE123C), style = Stroke(w * 0.025f))
    // Gloss highlight
    drawOval(Color.White.copy(alpha = 0.55f), Offset(w * 0.26f, h * 0.28f), Size(w * 0.14f, h * 0.09f))
    drawSparkle(Offset(w * 0.78f, h * 0.22f), w * 0.07f, Color(0xFFFBBF24))
    drawSparkle(Offset(w * 0.20f, h * 0.72f), w * 0.055f, Color(0xFFFDA4AF))
}

private fun DrawScope.drawSunIcon(w: Float, h: Float) {
    val cx = w / 2f
    val cy = h / 2f
    // Outer alternating rays
    for (i in 0 until 12) {
        val rad = i * (2.0 * PI / 12.0)
        val innerR = w * 0.27f
        val outerR = if (i % 2 == 0) w * 0.44f else w * 0.38f
        drawLine(
            color = if (i % 2 == 0) Color(0xFFF59E0B) else Color(0xFFFBBF24),
            start = Offset(cx + cos(rad).toFloat() * innerR, cy + sin(rad).toFloat() * innerR),
            end = Offset(cx + cos(rad).toFloat() * outerR, cy + sin(rad).toFloat() * outerR),
            strokeWidth = w * 0.068f,
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)), Offset(cx - w * 0.06f, cy - w * 0.06f), w * 0.30f),
        radius = w * 0.24f,
        center = Offset(cx, cy)
    )
    // Friendly cheeks & smile
    drawCircle(Color(0xFFF97316).copy(alpha = 0.35f), w * 0.045f, Offset(cx - w * 0.11f, cy + w * 0.04f))
    drawCircle(Color(0xFFF97316).copy(alpha = 0.35f), w * 0.045f, Offset(cx + w * 0.11f, cy + w * 0.04f))
    drawCircle(Color(0xFF78350F), w * 0.028f, Offset(cx - w * 0.075f, cy - w * 0.03f))
    drawCircle(Color(0xFF78350F), w * 0.028f, Offset(cx + w * 0.075f, cy - w * 0.03f))
    drawArc(
        color = Color(0xFF78350F),
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - w * 0.07f, cy + w * 0.01f),
        size = Size(w * 0.14f, w * 0.09f),
        style = Stroke(w * 0.028f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawMoonIcon(w: Float, h: Float) {
    // Cozy midnight backdrop circle
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF4338CA), Color(0xFF1E1B4B))),
        radius = w * 0.42f,
        center = Offset(w * 0.5f, h * 0.5f)
    )
    // Crescent moon
    drawCircle(Color(0xFFFDE047), w * 0.25f, Offset(w * 0.46f, h * 0.50f))
    drawCircle(Color(0xFF312E81), w * 0.21f, Offset(w * 0.57f, h * 0.44f))
    // Twinkling stars
    drawSparkle(Offset(w * 0.67f, h * 0.34f), w * 0.085f, Color(0xFFFEF08A))
    drawSparkle(Offset(w * 0.72f, h * 0.62f), w * 0.055f, Color.White)
    drawCircle(Color.White, w * 0.022f, Offset(w * 0.28f, h * 0.32f))
}

private fun DrawScope.drawNightIcon(w: Float, h: Float) {
    // Deep starry sky rounded square
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF4C1D95))),
        topLeft = Offset(w * 0.10f, h * 0.12f),
        size = Size(w * 0.80f, h * 0.76f),
        cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
    )
    // Silhouetted hills
    val hill = Path().apply {
        moveTo(w * 0.10f, h * 0.70f)
        quadraticTo(w * 0.34f, h * 0.58f, w * 0.58f, h * 0.70f)
        quadraticTo(w * 0.76f, h * 0.60f, w * 0.90f, h * 0.72f)
        lineTo(w * 0.90f, h * 0.80f)
        quadraticTo(w * 0.50f, h * 0.90f, w * 0.10f, h * 0.80f)
        close()
    }
    drawPath(hill, Color(0xFF020617))
    // Bright stars & tiny crescent
    drawSparkle(Offset(w * 0.32f, h * 0.32f), w * 0.07f, Color(0xFFFDE68A))
    drawSparkle(Offset(w * 0.58f, h * 0.44f), w * 0.055f, Color.White)
    drawCircle(Color(0xFFFDE047), w * 0.09f, Offset(w * 0.70f, h * 0.30f))
    drawCircle(Color(0xFF282068), w * 0.075f, Offset(w * 0.74f, h * 0.27f))
    drawCircle(Color.White, w * 0.02f, Offset(w * 0.46f, h * 0.26f))
    drawCircle(Color.White, w * 0.018f, Offset(w * 0.24f, h * 0.50f))
}

private fun DrawScope.drawBirdIcon(w: Float, h: Float) {
    // Cloud puff behind bird
    drawCircle(Color.White.copy(alpha = 0.85f), w * 0.11f, Offset(w * 0.24f, h * 0.34f))
    drawCircle(Color.White.copy(alpha = 0.85f), w * 0.13f, Offset(w * 0.36f, h * 0.30f))
    // Tail feathers
    val tail = Path().apply {
        moveTo(w * 0.28f, h * 0.54f)
        lineTo(w * 0.10f, h * 0.42f)
        lineTo(w * 0.15f, h * 0.62f)
        close()
    }
    drawPath(tail, Color(0xFF0284C7))
    // Cute rounded body
    drawOval(Color(0xFF0EA5E9), Offset(w * 0.24f, h * 0.36f), Size(w * 0.52f, h * 0.36f))
    // Warm cream belly
    drawOval(Color(0xFFE0F2FE), Offset(w * 0.34f, h * 0.52f), Size(w * 0.34f, h * 0.18f))
    // Wing lifted joyfully
    val wing = Path().apply {
        moveTo(w * 0.40f, h * 0.50f)
        quadraticTo(w * 0.28f, h * 0.18f, w * 0.60f, h * 0.30f)
        quadraticTo(w * 0.54f, h * 0.50f, w * 0.40f, h * 0.50f)
        close()
    }
    drawPath(wing, Color(0xFF38BDF8))
    // Beak
    val beak = Path().apply {
        moveTo(w * 0.74f, h * 0.46f)
        lineTo(w * 0.90f, h * 0.51f)
        lineTo(w * 0.73f, h * 0.56f)
        close()
    }
    drawPath(beak, Color(0xFFF59E0B))
    // Bright eye
    drawCircle(Color(0xFF0F172A), w * 0.036f, Offset(w * 0.65f, h * 0.46f))
    drawCircle(Color.White, w * 0.014f, Offset(w * 0.66f, h * 0.45f))
}

private fun DrawScope.drawSkyIcon(w: Float, h: Float) {
    // Pastel blue sky patch
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFFBAE6FD))),
        topLeft = Offset(w * 0.10f, h * 0.14f),
        size = Size(w * 0.80f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
    )
    // Bright mini sun
    drawCircle(Color(0xFFFDE047), w * 0.12f, Offset(w * 0.70f, h * 0.32f))
    // Fluffy white cloud
    drawCircle(Color.White, w * 0.14f, Offset(w * 0.34f, h * 0.56f))
    drawCircle(Color.White, w * 0.17f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(Color.White, w * 0.13f, Offset(w * 0.66f, h * 0.56f))
    drawRoundRect(Color.White, Offset(w * 0.24f, h * 0.54f), Size(w * 0.52f, h * 0.16f), CornerRadius(w * 0.08f, w * 0.08f))
    drawSparkle(Offset(w * 0.26f, h * 0.30f), w * 0.06f, Color.White)
}

private fun DrawScope.drawStoneIcon(w: Float, h: Float) {
    // Ground shadow
    drawOval(Color(0xFF94A3B8).copy(alpha = 0.28f), Offset(w * 0.14f, h * 0.72f), Size(w * 0.72f, h * 0.14f))
    // Big rounded pebble
    val rock1 = Path().apply {
        moveTo(w * 0.16f, h * 0.70f)
        cubicTo(w * 0.12f, h * 0.42f, w * 0.34f, h * 0.22f, w * 0.56f, h * 0.28f)
        cubicTo(w * 0.74f, h * 0.34f, w * 0.84f, h * 0.56f, w * 0.72f, h * 0.74f)
        quadraticTo(w * 0.44f, h * 0.82f, w * 0.16f, h * 0.70f)
        close()
    }
    drawPath(rock1, Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))))
    // Facet highlight
    drawOval(Color.White.copy(alpha = 0.32f), Offset(w * 0.28f, h * 0.34f), Size(w * 0.24f, h * 0.12f))
    // Smaller front stone
    val rock2 = Path().apply {
        moveTo(w * 0.50f, h * 0.76f)
        cubicTo(w * 0.48f, h * 0.58f, w * 0.66f, h * 0.48f, w * 0.80f, h * 0.56f)
        cubicTo(w * 0.88f, h * 0.62f, w * 0.88f, h * 0.76f, w * 0.76f, h * 0.79f)
        close()
    }
    drawPath(rock2, Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF64748B))))
    drawSparkle(Offset(w * 0.72f, h * 0.26f), w * 0.06f, Color(0xFFF59E0B))
}

private fun DrawScope.drawMountainIcon(w: Float, h: Float) {
    // Back peak
    val backPeak = Path().apply {
        moveTo(w * 0.32f, h * 0.80f)
        lineTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.92f, h * 0.80f)
        close()
    }
    drawPath(backPeak, Color(0xFF475569))
    // Main tall mountain
    val mainPeak = Path().apply {
        moveTo(w * 0.08f, h * 0.80f)
        lineTo(w * 0.44f, h * 0.16f)
        lineTo(w * 0.78f, h * 0.80f)
        close()
    }
    drawPath(mainPeak, Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF334155))))
    // Snow cap
    val snowCap = Path().apply {
        moveTo(w * 0.44f, h * 0.16f)
        lineTo(w * 0.57f, h * 0.40f)
        lineTo(w * 0.50f, h * 0.36f)
        lineTo(w * 0.44f, h * 0.42f)
        lineTo(w * 0.37f, h * 0.36f)
        lineTo(w * 0.31f, h * 0.40f)
        close()
    }
    drawPath(snowCap, Color(0xFFF8FAFC))
    // Small snow cap on back peak
    val backSnow = Path().apply {
        moveTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.74f, h * 0.41f)
        lineTo(w * 0.66f, h * 0.37f)
        lineTo(w * 0.58f, h * 0.41f)
        close()
    }
    drawPath(backSnow, Color(0xFFE2E8F0))
    drawSparkle(Offset(w * 0.24f, h * 0.26f), w * 0.06f, Color(0xFFFBBF24))
}

private fun DrawScope.drawFigIcon(w: Float, h: Float) {
    // Stem
    drawLine(
        color = Color(0xFF78350F),
        start = Offset(w * 0.50f, h * 0.14f),
        end = Offset(w * 0.50f, h * 0.29f),
        strokeWidth = w * 0.06f,
        cap = StrokeCap.Round
    )
    // Cute green leaf
    val leaf = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.66f, h * 0.06f, w * 0.86f, h * 0.16f, w * 0.72f, h * 0.32f)
        quadraticTo(w * 0.58f, h * 0.34f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))))
    // Plump purple fig teardrop body
    val fig = Path().apply {
        moveTo(w * 0.50f, h * 0.25f)
        cubicTo(w * 0.62f, h * 0.32f, w * 0.82f, h * 0.50f, w * 0.78f, h * 0.68f)
        cubicTo(w * 0.74f, h * 0.88f, w * 0.26f, h * 0.88f, w * 0.22f, h * 0.68f)
        cubicTo(w * 0.18f, h * 0.50f, w * 0.38f, h * 0.32f, w * 0.50f, h * 0.25f)
        close()
    }
    drawPath(fig, Brush.verticalGradient(listOf(Color(0xFFA855F7), Color(0xFF6B21A8))))
    // Glossy shine & warm blush
    drawOval(Color.White.copy(alpha = 0.35f), Offset(w * 0.31f, h * 0.46f), Size(w * 0.12f, h * 0.22f))
    drawCircle(Color(0xFFF472B6).copy(alpha = 0.45f), w * 0.07f, Offset(w * 0.62f, h * 0.66f))
    drawSparkle(Offset(w * 0.22f, h * 0.24f), w * 0.055f, Color(0xFFFBBF24))
}

private fun DrawScope.drawKaabaIcon(w: Float, h: Float) {
    // Ground halo
    drawOval(Color(0xFFFDE68A).copy(alpha = 0.55f), Offset(w * 0.10f, h * 0.68f), Size(w * 0.80f, h * 0.18f))
    // Left face (slightly lighter charcoal)
    val leftFace = Path().apply {
        moveTo(w * 0.18f, h * 0.32f)
        lineTo(w * 0.50f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.80f)
        lineTo(w * 0.18f, h * 0.70f)
        close()
    }
    drawPath(leftFace, Color(0xFF27272A))
    // Right face (deeper black)
    val rightFace = Path().apply {
        moveTo(w * 0.50f, h * 0.42f)
        lineTo(w * 0.82f, h * 0.32f)
        lineTo(w * 0.82f, h * 0.70f)
        lineTo(w * 0.50f, h * 0.80f)
        close()
    }
    drawPath(rightFace, Color(0xFF09090B))
    // Top roof
    val roof = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        lineTo(w * 0.82f, h * 0.32f)
        lineTo(w * 0.50f, h * 0.42f)
        lineTo(w * 0.18f, h * 0.32f)
        close()
    }
    drawPath(roof, Color(0xFF3F3F46))
    // Golden Kiswah belt (left + right)
    val beltLeft = Path().apply {
        moveTo(w * 0.18f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.59f)
        lineTo(w * 0.18f, h * 0.49f)
        close()
    }
    val beltRight = Path().apply {
        moveTo(w * 0.50f, h * 0.52f)
        lineTo(w * 0.82f, h * 0.42f)
        lineTo(w * 0.82f, h * 0.49f)
        lineTo(w * 0.50f, h * 0.59f)
        close()
    }
    drawPath(beltLeft, Color(0xFFFBBF24))
    drawPath(beltRight, Color(0xFFF59E0B))
    // Golden door on right face
    val door = Path().apply {
        moveTo(w * 0.60f, h * 0.59f)
        lineTo(w * 0.70f, h * 0.56f)
        lineTo(w * 0.70f, h * 0.73f)
        lineTo(w * 0.60f, h * 0.76f)
        close()
    }
    drawPath(door, Color(0xFFFDE047))
    drawSparkle(Offset(w * 0.50f, h * 0.12f), w * 0.065f, Color(0xFFF59E0B))
    drawSparkle(Offset(w * 0.84f, h * 0.22f), w * 0.048f, Color(0xFFFBBF24))
}
