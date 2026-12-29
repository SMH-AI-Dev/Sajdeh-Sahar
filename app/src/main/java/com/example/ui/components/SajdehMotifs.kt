package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hairline horizontal divider accented by a custom-drawn 8-point Persian Shamseh star.
 */
@Composable
fun ShamsehDivider(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.outline,
    starColor: Color = MaterialTheme.colorScheme.secondary,
    starSize: Dp = 14.dp
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = lineColor
        )
        Canvas(
            modifier = Modifier
                .padding(horizontal = 10.dp)
                .size(starSize)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outer = size.minDimension * 0.48f
            val inner = outer * 0.46f
            val path = Path()
            for (i in 0 until 16) {
                val angle = (i * 360.0 / 16.0) * PI / 180.0
                val r = if (i % 2 == 0) outer else inner
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = starColor, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(color = starColor, radius = inner * 0.42f, center = Offset(cx, cy))
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.8.dp,
            color = lineColor
        )
    }
}

/**
 * Subtle Persian astrolabe semi-circle arc showing progress toward the next prayer time.
 */
@Composable
fun AstrolabeArcHeader(
    progress: Float,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.White.copy(alpha = 0.22f),
    arcColor: Color = Color(0xFFE3BE6F),
    dotColor: Color = Color(0xFF28B8AC)
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(modifier = modifier) {
        val stroke = 2.dp.toPx()
        val diameter = size.width.coerceAtMost(size.height * 2f) - stroke * 4f
        if (diameter <= 10f) return@Canvas
        val left = (size.width - diameter) / 2f
        val top = size.height - diameter / 2f - stroke * 2f
        val arcSize = Size(diameter, diameter)

        // Subtle dashed horizon line
        drawLine(
            color = trackColor,
            start = Offset(left - 6.dp.toPx(), size.height - stroke * 2f),
            end = Offset(left + diameter + 6.dp.toPx(), size.height - stroke * 2f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )

        // Base astrolabe track arc
        drawArc(
            color = trackColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(left, top),
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        // Active golden progress arc
        val sweep = 180f * clamped
        drawArc(
            brush = Brush.horizontalGradient(listOf(dotColor, arcColor)),
            startAngle = 180f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = Offset(left, top),
            size = arcSize,
            style = Stroke(width = stroke * 1.4f, cap = StrokeCap.Round)
        )

        // Celestial sun/moon marker dot on the arc
        val rad = (180.0 + sweep) * PI / 180.0
        val r = diameter / 2f
        val cx = size.width / 2f
        val cy = top + r
        val mx = cx + (cos(rad) * r).toFloat()
        val my = cy + (sin(rad) * r).toFloat()
        drawCircle(color = arcColor.copy(alpha = 0.28f), radius = 9.dp.toPx(), center = Offset(mx, my))
        drawCircle(color = arcColor, radius = 4.dp.toPx(), center = Offset(mx, my))
    }
}

/**
 * Restrained editorial section header with a thin gold vertical accent bar (no boxed card clutter).
 */
@Composable
fun EditorialSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                modifier = Modifier
                    .width(3.dp)
                    .height(if (subtitle != null) 34.dp else 20.dp),
                color = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(2.dp)
            ) {}
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Architectural hairline-framed surface for editorial content blocks without heavy shadows.
 */
@Composable
fun PersianHairlineFrame(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier.border(0.9.dp, borderColor, RoundedCornerShape(14.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * Compact hairline-outlined label tag (e.g., for theme labels or subtle status pills).
 */
@Composable
fun PersianBadgeTag(
    label: String,
    color: Color = MaterialTheme.colorScheme.secondary,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.10f),
        modifier = modifier.border(0.8.dp, color.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun EditorialRowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
