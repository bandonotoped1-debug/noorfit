package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransitionStyle
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCardHighlight
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PearlText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle futuristic dark obsidian canvas with modern Islamic 8-pointed star (Rub el Hizb)
 * geometric tessellation and radial ambient gold lighting.
 */
@Composable
fun IslamicGeometricBackdrop(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    ObsidianVoid,
                    Color(0xFF09101B),
                    ObsidianVoid
                )
            )
        )

        // Subtle ambient luxury gold aura at top-right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LuxuryGold.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.75f
            ),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.85f, size.height * 0.12f)
        )

        // Islamic 8-pointed Rub el Hizb geometric lattice
        val cellSize = 110.dp.toPx()
        val half = cellSize * 0.34f
        val cols = (size.width / cellSize).toInt() + 2
        val rows = (size.height / cellSize).toInt() + 2

        val lineColor = LuxuryGold.copy(alpha = 0.045f)
        val accentDotColor = LuminousGold.copy(alpha = 0.07f)

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * cellSize + if (r % 2 == 1) cellSize / 2f else 0f
                val cy = r * cellSize
                // Square 1
                drawRect(
                    color = lineColor,
                    topLeft = Offset(cx - half, cy - half),
                    size = Size(half * 2, half * 2),
                    style = Stroke(width = 1.dp.toPx())
                )
                // Rotated 45° Square 2 -> 8-pointed Rub el Hizb star
                rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(cx - half, cy - half),
                        size = Size(half * 2, half * 2),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                drawCircle(
                    color = accentDotColor,
                    radius = 1.5.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
fun LuxuryGlassCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (highlightGold) {
        Brush.linearGradient(
            colors = listOf(
                LuminousGold.copy(alpha = 0.65f),
                DeepBronzeGold.copy(alpha = 0.25f),
                LuxuryGold.copy(alpha = 0.50f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                LuxuryGold.copy(alpha = 0.24f),
                ObsidianBorder.copy(alpha = 0.7f),
                ObsidianBorder.copy(alpha = 0.4f)
            )
        )
    }

    val containerBrush = if (highlightGold) {
        Brush.linearGradient(
            colors = listOf(
                ObsidianCardHighlight,
                ObsidianElevated,
                ObsidianSurface
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                ObsidianElevated.copy(alpha = 0.92f),
                ObsidianSurface.copy(alpha = 0.96f)
            )
        )
    }

    val shape = RoundedCornerShape(22.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, borderBrush),
            tonalElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .background(containerBrush)
                    .padding(contentPadding)
            ) {
                Column(content = content)
            }
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(1.dp, borderBrush),
            tonalElevation = 0.dp
        ) {
            Box(
                modifier = Modifier
                    .background(containerBrush)
                    .padding(contentPadding)
            ) {
                Column(content = content)
            }
        }
    }
}

/**
 * Glowing futuristic circular progress indicator with Islamic 8-point subtle tick accents,
 * multi-layer radial glow halo, and animated luminous arc tip.
 */
@Composable
fun GlowingCircularMetricIndicator(
    progress: Float,
    valueText: String,
    unitText: String,
    label: String,
    accentColor: Color = LuxuryGold,
    secondaryColor: Color = LuminousGold,
    size: Dp = 128.dp,
    strokeWidth: Dp = 9.dp,
    transitionStyle: TransitionStyle = TransitionStyle.SPRING_FLOW,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = when (transitionStyle) {
            TransitionStyle.SPRING_FLOW -> spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
            TransitionStyle.LUMINOUS_FADE -> tween(durationMillis = 650, easing = FastOutSlowInEasing)
            TransitionStyle.CRISP -> tween(durationMillis = 180)
        },
        label = "glowing_ring_progress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = strokeWidth.toPx()
                val pad = strokePx * 1.45f
                val arcSize = Size(this.size.width - pad * 2, this.size.height - pad * 2)
                val topLeft = Offset(pad, pad)
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radius = arcSize.width / 2f

                // Ambient radial glow behind the ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.16f * (0.35f + 0.65f * animatedProgress)),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius * 1.32f
                    ),
                    radius = radius * 1.32f,
                    center = center
                )

                // 8-point subtle Islamic compass tick marks
                for (i in 0 until 8) {
                    val angleRad = (i * 45.0 - 90.0) * PI / 180.0
                    val innerR = radius - strokePx * 0.9f
                    val outerR = radius - strokePx * 0.58f
                    drawLine(
                        color = accentColor.copy(alpha = 0.25f),
                        start = Offset(
                            center.x + (innerR * cos(angleRad)).toFloat(),
                            center.y + (innerR * sin(angleRad)).toFloat()
                        ),
                        end = Offset(
                            center.x + (outerR * cos(angleRad)).toFloat(),
                            center.y + (outerR * sin(angleRad)).toFloat()
                        ),
                        strokeWidth = 1.4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Track ring
                drawArc(
                    color = ObsidianBorder.copy(alpha = 0.65f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                val sweep = 360f * animatedProgress
                if (sweep > 1f) {
                    // Outer soft neon glow arc
                    drawArc(
                        color = accentColor.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx * 2.1f, cap = StrokeCap.Round)
                    )

                    // Primary luminous sweep arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to accentColor,
                            0.55f to secondaryColor,
                            1.0f to accentColor
                        ),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Bright glowing tip orb
                    val tipRad = ((sweep - 90f) * PI / 180.0)
                    val tipX = center.x + (radius * cos(tipRad)).toFloat()
                    val tipY = center.y + (radius * sin(tipRad)).toFloat()
                    drawCircle(
                        color = secondaryColor.copy(alpha = 0.45f),
                        radius = strokePx * 0.95f,
                        center = Offset(tipX, tipY)
                    )
                    drawCircle(
                        color = PearlText,
                        radius = strokePx * 0.38f,
                        center = Offset(tipX, tipY)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (size >= 150.dp) 28.sp else 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PearlText,
                    maxLines = 1
                )
                if (unitText.isNotBlank()) {
                    Text(
                        text = unitText,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                        maxLines = 1
                    )
                }
            }
        }

        if (label.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSilver,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(LuxuryGold)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = LuminousGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuxuryGold.copy(alpha = 0.5f), Color.Transparent)
                        )
                    )
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver
            )
        }
    }
}

@Composable
fun <T> SmoothTabTransition(
    targetState: T,
    transitionStyle: TransitionStyle,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        transitionSpec = {
            when (transitionStyle) {
                TransitionStyle.SPRING_FLOW -> {
                    (fadeIn(animationSpec = tween(260)) +
                        slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { fullWidth -> fullWidth / 12 } +
                        scaleIn(initialScale = 0.98f, animationSpec = tween(260))) togetherWith
                        (fadeOut(animationSpec = tween(180)) +
                            slideOutHorizontally(animationSpec = tween(180)) { fullWidth -> -fullWidth / 16 })
                }
                TransitionStyle.LUMINOUS_FADE -> {
                    (fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(320))) togetherWith
                        fadeOut(animationSpec = tween(220))
                }
                TransitionStyle.CRISP -> {
                    fadeIn(animationSpec = snap()) togetherWith fadeOut(animationSpec = snap())
                }
            }
        },
        label = "noorfit_tab_transition"
    ) { state ->
        content(state)
    }
}
