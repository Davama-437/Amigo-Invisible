package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Rarity
import com.example.viewmodel.ImpactFrameEvent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ImpactFrameOverlay(
    event: ImpactFrameEvent?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    val haptics = LocalHapticFeedback.current
    val progress = remember(event.id) { Animatable(0f) }

    LaunchedEffect(event.id) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        progress.snapTo(0f)
        val duration = if (event.rarity == Rarity.LEGENDARY) 820 else 650
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = LinearEasing)
        )
        onFinished()
    }

    val t = progress.value
    val isLegendary = event.rarity == Rarity.LEGENDARY
    val accent = event.rarity.primaryColor

    // Rapid high-contrast manga impact frames during the first 48% of the animation
    val isStrobePhase = t < 0.48f
    val frameIndex = ((t / 0.08f).toInt()) // ~50-65ms per impact frame
    val isWhiteFrame = isStrobePhase && (frameIndex % 2 == 0)
    val isBlackFrame = isStrobePhase && (frameIndex % 2 == 1)

    val overlayBg = when {
        isWhiteFrame -> Color.White.copy(alpha = 0.92f)
        isBlackFrame -> Color(0xFF050509).copy(alpha = 0.94f)
        else -> accent.copy(alpha = ((1f - t) * 0.45f).coerceIn(0f, 0.45f))
    }

    val strokeColor = when {
        isWhiteFrame -> Color(0xFF07070C)
        isBlackFrame -> Color.White
        else -> accent.copy(alpha = (1f - t).coerceIn(0f, 1f))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(overlayBg),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.maxDimension * 0.85f

            // Expanding shockwave rings
            val shockRadius = (t * 1.4f).coerceAtMost(1f) * maxR
            drawCircle(
                color = strokeColor,
                radius = shockRadius,
                center = Offset(cx, cy),
                style = Stroke(width = if (isStrobePhase) 18f else 8f)
            )
            if (isLegendary || isStrobePhase) {
                drawCircle(
                    color = if (isWhiteFrame) event.rarity.secondaryColor else Color.White.copy(alpha = (1f - t).coerceIn(0f, 1f)),
                    radius = (shockRadius * 0.68f),
                    center = Offset(cx, cy),
                    style = Stroke(width = 10f)
                )
            }

            // Jagged anime speedlines & lightning fractures radiating from center
            val rayCount = if (isLegendary) 28 else 20
            for (i in 0 until rayCount) {
                val angle = (2.0 * PI * i / rayCount) + (frameIndex * 0.14)
                val inner = size.minDimension * (if (i % 2 == 0) 0.14f else 0.22f)
                val outer = maxR * (if (i % 3 == 0) 1.0f else 0.78f)
                val thickness = if (isStrobePhase && i % 2 == 0) 12f else 5f
                drawLine(
                    color = strokeColor,
                    start = Offset(cx + (cos(angle) * inner).toFloat(), cy + (sin(angle) * inner).toFloat()),
                    end = Offset(cx + (cos(angle) * outer).toFloat(), cy + (sin(angle) * outer).toFloat()),
                    strokeWidth = thickness,
                    cap = StrokeCap.Round
                )
            }

            // Cross slash / star flash in center during strobe phase
            if (isStrobePhase) {
                val slashLength = size.minDimension * 0.52f
                val path = Path().apply {
                    moveTo(cx - slashLength, cy - slashLength * 0.2f)
                    lineTo(cx, cy - 18f)
                    lineTo(cx + slashLength, cy + slashLength * 0.2f)
                    lineTo(cx, cy + 18f)
                    close()
                }
                drawPath(path, color = if (isWhiteFrame) Color.Black else Color.White)

                val crossPath = Path().apply {
                    moveTo(cx - slashLength * 0.22f, cy - slashLength)
                    lineTo(cx + 18f, cy)
                    lineTo(cx + slashLength * 0.22f, cy + slashLength)
                    lineTo(cx - 18f, cy)
                    close()
                }
                drawPath(crossPath, color = if (isWhiteFrame) event.rarity.secondaryColor else accent)
            }
        }

        // Dramatic Impact Banner
        val labelAlpha = if (t < 0.75f) 1f else ((1f - t) / 0.25f).coerceIn(0f, 1f)
        if (labelAlpha > 0.02f) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isWhiteFrame) Color(0xFF0A0A10) else Color(0xEE0B0E1A),
                modifier = Modifier
                    .padding(horizontal = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    event.rarity.secondaryColor.copy(alpha = 0.45f * labelAlpha),
                                    Color.Transparent,
                                    accent.copy(alpha = 0.45f * labelAlpha)
                                )
                            )
                        )
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isLegendary) "⚡ ¡¡IMPACTO LEGENDARIO!! ⚡" else "⚡ ¡¡IMPACTO ÉPICO!! ⚡",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            ),
                            color = if (isWhiteFrame) Color.White else accent,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = event.cardName,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = labelAlpha),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
