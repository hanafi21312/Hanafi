package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val OceanHeroGradient = Brush.linearGradient(
    colors = listOf(OceanDeep, OceanNavy, OceanBlue, OceanMid)
)

val SkyGoldAccentGradient = Brush.horizontalGradient(
    colors = listOf(OceanBlue, SkyBlueBright, SahlimGold)
)

@Composable
fun sahlimHeroBrush(): Brush {
    val palette = LocalSahlimThemePalette.current
    return Brush.linearGradient(
        colors = listOf(
            palette.heroGradientStart,
            palette.heroGradientMid,
            palette.heroGradientEnd
        )
    )
}

/**
 * Draws a subtle Islamic geometric Rub el Hizb & starry lattice watermark in the background.
 */
@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = LocalSahlimThemePalette.current.accentColor.copy(alpha = 0.14f)
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step
                val cy = r * step
                val radius = step * 0.28f
                drawOctagram(
                    center = Offset(cx, cy),
                    radius = radius,
                    color = lineColor,
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOctagram(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val path1 = Path()
    val path2 = Path()
    for (i in 0..3) {
        val a1 = (i * 90.0) * PI / 180.0
        val a2 = (i * 90.0 + 45.0) * PI / 180.0
        val p1 = Offset(center.x + (radius * cos(a1)).toFloat(), center.y + (radius * sin(a1)).toFloat())
        val p2 = Offset(center.x + (radius * cos(a2)).toFloat(), center.y + (radius * sin(a2)).toFloat())
        if (i == 0) {
            path1.moveTo(p1.x, p1.y)
            path2.moveTo(p2.x, p2.y)
        } else {
            path1.lineTo(p1.x, p1.y)
            path2.lineTo(p2.x, p2.y)
        }
    }
    path1.close()
    path2.close()
    drawPath(path1, color = color, style = Stroke(width = strokeWidth))
    drawPath(path2, color = color, style = Stroke(width = strokeWidth))
}

@Composable
fun IslamicOrnamentCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    brush: Brush? = null,
    borderColor: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalSahlimThemePalette.current
    val resolvedBrush = brush ?: sahlimHeroBrush()
    val resolvedBorder = borderColor ?: palette.accentColor.copy(alpha = 0.45f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(resolvedBrush)
            .border(1.dp, resolvedBorder, RoundedCornerShape(cornerRadius))
    ) {
        IslamicGeometricBackground(
            modifier = Modifier.matchParentSize(),
            lineColor = palette.heroOnSurface.copy(alpha = 0.06f)
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accentColor.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.16f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.88f, size.height * 0.16f)
            )
        }
        content()
    }
}

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.End
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        style = TextStyle(
            fontFamily = AmiriFontFamily,
            fontSize = fontSize,
            lineHeight = fontSize * 1.7f,
            fontWeight = FontWeight.Normal,
            textDirection = TextDirection.Rtl
        )
    )
}

@Composable
fun AyahNumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    tint: Color = LocalSahlimThemePalette.current.accentColor
) {
    Box(
        modifier = modifier.padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawOctagram(
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.minDimension * 0.45f,
                color = tint,
                strokeWidth = 1.6.dp.toPx()
            )
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = tint
        )
    }
}
