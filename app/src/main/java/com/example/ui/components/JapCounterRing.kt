package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CounterAppearance
import com.example.ui.theme.LocalNaamTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JapCounterRing(
    count: Int,
    targetCount: Int,
    counterStyle: CounterAppearance,
    isCompleted: Boolean,
    tapPulse: Long,
    flowerAnimationEnabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    ringSize: Dp = 264.dp,
) {
    val tokens = LocalNaamTokens.current
    val targetFraction = (count.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "jap_progress",
    )

    val pulseScale = remember { Animatable(1f) }
    val rippleProgress = remember { Animatable(0f) }

    LaunchedEffect(tapPulse) {
        if (tapPulse > 0L) {
            pulseScale.snapTo(0.955f)
            pulseScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    LaunchedEffect(tapPulse) {
        if (tapPulse > 0L && flowerAnimationEnabled) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            )
        }
    }

    val ringActive = if (isCompleted) tokens.goldAccent else tokens.ringActive
    val ringTrack = tokens.ringTrack
    val softPetal = tokens.preset.primaryPink
    val innerGlow = tokens.surface

    Box(
        modifier = modifier
            .size(ringSize)
            .scale(pulseScale.value),
        contentAlignment = Alignment.Center,
    ) {
        // Outer translucent cream aura circle (interactive target)
        Box(
            modifier = Modifier
                .size(ringSize - 26.dp)
                .clip(CircleShape)
                .background(innerGlow.copy(alpha = 0.86f))
                .testTag("jap_counter_ring")
                .semantics {
                    contentDescription = if (isCompleted) {
                        "Session complete, $count of $targetCount repetitions"
                    } else {
                        "Naam Jap counter, $count of $targetCount. Tap to count one repetition."
                    }
                }
                .clickable(
                    enabled = !isCompleted,
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = tokens.ringActive),
                    onClick = onTap,
                ),
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx + 10.dp.toPx()
            val arcDiameter = size.minDimension - inset * 2
            val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
            val center = Offset(size.width / 2f, size.height / 2f)

            // Delicate outer hairline ring
            drawCircle(
                color = tokens.hairline.copy(alpha = 0.85f),
                radius = arcDiameter / 2f + 12.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Soft ripple ring on tap
            if (flowerAnimationEnabled && rippleProgress.value > 0f && rippleProgress.value < 1f) {
                val p = rippleProgress.value
                drawCircle(
                    color = softPetal.copy(alpha = (1f - p) * 0.45f),
                    radius = (arcDiameter / 2f - 10.dp.toPx()) + p * 28.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }

            when (counterStyle) {
                CounterAppearance.LOTUS_RING -> {
                    // Track arc
                    drawArc(
                        color = ringTrack,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcDiameter, arcDiameter),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                    // Progress arc
                    if (animatedProgress > 0f) {
                        drawArc(
                            color = ringActive,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }
                    // Delicate 12 lotus marker ticks
                    val markerRadius = arcDiameter / 2f + 12.dp.toPx()
                    for (i in 0 until 12) {
                        val angle = Math.toRadians((i * 30 - 90).toDouble())
                        val pt = Offset(
                            center.x + (markerRadius * cos(angle)).toFloat(),
                            center.y + (markerRadius * sin(angle)).toFloat(),
                        )
                        drawCircle(
                            color = if (i % 3 == 0) ringActive.copy(alpha = 0.7f) else ringTrack,
                            radius = if (i % 3 == 0) 2.8.dp.toPx() else 1.8.dp.toPx(),
                            center = pt,
                        )
                    }
                    // Progress bead tip
                    if (animatedProgress > 0.01f && animatedProgress < 1f) {
                        val tipAngle = Math.toRadians((animatedProgress * 360f - 90f).toDouble())
                        val tipRadius = arcDiameter / 2f
                        val tipCenter = Offset(
                            center.x + (tipRadius * cos(tipAngle)).toFloat(),
                            center.y + (tipRadius * sin(tipAngle)).toFloat(),
                        )
                        drawCircle(color = innerGlow, radius = 6.5.dp.toPx(), center = tipCenter)
                        drawCircle(color = ringActive, radius = 4.dp.toPx(), center = tipCenter)
                    }
                }

                CounterAppearance.BEAD_MALA -> {
                    // 108 discrete mala beads arranged gracefully around the circle
                    val beadRadius = arcDiameter / 2f
                    val beadCount = 54 // Each bead represents 2 japs for ultra-crisp visual clarity on small phones
                    val filledBeads = (count / 2)
                    for (i in 0 until beadCount) {
                        val angle = Math.toRadians(((i.toFloat() / beadCount) * 360f - 90f).toDouble())
                        val pt = Offset(
                            center.x + (beadRadius * cos(angle)).toFloat(),
                            center.y + (beadRadius * sin(angle)).toFloat(),
                        )
                        val isFilled = i < filledBeads || (count == targetCount)
                        val isQuarter = i % 13 == 0
                        drawCircle(
                            color = if (isFilled) ringActive else ringTrack,
                            radius = when {
                                isFilled && isQuarter -> 4.6.dp.toPx()
                                isFilled -> 3.6.dp.toPx()
                                else -> 2.8.dp.toPx()
                            },
                            center = pt,
                        )
                    }
                    // Fine inner guide circle
                    drawCircle(
                        color = ringActive.copy(alpha = 0.25f),
                        radius = beadRadius - 12.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }

                CounterAppearance.MINIMAL_ARC -> {
                    val thinStroke = 6.dp.toPx()
                    drawArc(
                        color = ringTrack,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcDiameter, arcDiameter),
                        style = Stroke(width = thinStroke, cap = StrokeCap.Round),
                    )
                    if (animatedProgress > 0f) {
                        drawArc(
                            color = ringActive,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(arcDiameter, arcDiameter),
                            style = Stroke(width = thinStroke, cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }

        // Center content: Lotus emblem + Count + / 108
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            MiniLotusGlyph(
                color = if (isCompleted) tokens.goldAccent else tokens.ringActive,
                modifier = Modifier.size(width = 30.dp, height = 18.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 58.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 60.sp,
                ),
                color = tokens.textPrimary,
                modifier = Modifier.testTag("jap_count_text"),
            )
            Text(
                text = "/ $targetCount",
                style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.6.sp),
                color = tokens.textMuted,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isCompleted) "Mala Complete" else "Tap to chant",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = if (isCompleted) tokens.goldAccent else tokens.textMuted.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
fun MiniLotusGlyph(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val base = h * 0.9f

        // Center petal
        val centerPath = Path().apply {
            moveTo(cx, base)
            quadraticTo(cx - w * 0.16f, h * 0.35f, cx, h * 0.08f)
            quadraticTo(cx + w * 0.16f, h * 0.35f, cx, base)
            close()
        }
        drawPath(centerPath, color = color.copy(alpha = 0.88f))

        // Left petal
        val leftPath = Path().apply {
            moveTo(cx - w * 0.04f, base)
            quadraticTo(cx - w * 0.36f, h * 0.58f, cx - w * 0.42f, h * 0.25f)
            quadraticTo(cx - w * 0.16f, h * 0.38f, cx - w * 0.04f, base)
            close()
        }
        drawPath(leftPath, color = color.copy(alpha = 0.55f))

        // Right petal
        val rightPath = Path().apply {
            moveTo(cx + w * 0.04f, base)
            quadraticTo(cx + w * 0.36f, h * 0.58f, cx + w * 0.42f, h * 0.25f)
            quadraticTo(cx + w * 0.16f, h * 0.38f, cx + w * 0.04f, base)
            close()
        }
        drawPath(rightPath, color = color.copy(alpha = 0.55f))
    }
}

@Composable
fun FloatingPetalOverlay(
    trigger: Long,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalNaamTokens.current
    val progress = remember { Animatable(0f) }

    LaunchedEffect(trigger) {
        if (trigger > 0L) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2400, easing = LinearEasing),
            )
        }
    }

    if (progress.value <= 0f || progress.value >= 1f) return

    val petalSeeds = remember(trigger) {
        List(16) { idx ->
            val angle = (idx * 22.5f) * (PI / 180.0)
            PetalSeed(
                xRatio = 0.1f + (idx % 8) * 0.115f + (idx / 8) * 0.04f,
                driftX = (cos(angle) * 42f).toFloat(),
                speed = 0.72f + (idx % 4) * 0.14f,
                rotationStart = (idx * 37f) % 360f,
                sizeRatio = 0.8f + (idx % 3) * 0.25f,
                isGold = idx % 5 == 0,
            )
        }
    }

    val p = progress.value
    Canvas(modifier = modifier.fillMaxSize()) {
        val alphaFade = (1f - (p * p)).coerceIn(0f, 1f)
        petalSeeds.forEach { seed ->
            val localP = (p * seed.speed).coerceIn(0f, 1f)
            val x = size.width * seed.xRatio + seed.driftX * localP
            val y = size.height * (0.05f + localP * 0.85f)
            val color = if (seed.isGold) {
                tokens.goldAccent.copy(alpha = alphaFade * 0.65f)
            } else {
                tokens.preset.primaryPink.copy(alpha = alphaFade * 0.75f)
            }
            drawPetal(
                center = Offset(x, y),
                radius = 7.dp.toPx() * seed.sizeRatio,
                rotationDeg = seed.rotationStart + localP * 140f,
                color = color,
            )
        }
    }
}

private data class PetalSeed(
    val xRatio: Float,
    val driftX: Float,
    val speed: Float,
    val rotationStart: Float,
    val sizeRatio: Float,
    val isGold: Boolean,
)

private fun DrawScope.drawPetal(
    center: Offset,
    radius: Float,
    rotationDeg: Float,
    color: Color,
) {
    rotate(degrees = rotationDeg, pivot = center) {
        val path = Path().apply {
            moveTo(center.x, center.y + radius)
            quadraticTo(center.x - radius * 0.9f, center.y, center.x, center.y - radius)
            quadraticTo(center.x + radius * 0.9f, center.y, center.x, center.y + radius)
            close()
        }
        drawPath(path = path, color = color)
    }
}
