package com.example.booster.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object Neon {
    val Bg = Color(0xFF07070D)
    val Panel = Color(0xFF12121E)
    val Cyan = Color(0xFF00F0FF)
    val Magenta = Color(0xFFFF2BD6)
    val Green = Color(0xFF39FF14)
    val Red = Color(0xFFFF3B3B)
    val Text = Color(0xFFE6E6F0)
    val Dim = Color(0xFF7C7C99)
}

private val NeonColors = darkColorScheme(
    primary = Neon.Cyan,
    onPrimary = Neon.Bg,
    secondary = Neon.Magenta,
    onSecondary = Neon.Bg,
    background = Neon.Bg,
    onBackground = Neon.Text,
    surface = Neon.Panel,
    onSurface = Neon.Text,
    surfaceVariant = Neon.Panel,
    onSurfaceVariant = Neon.Dim,
    outline = Neon.Dim,
    error = Neon.Red,
)

private val Mono = FontFamily.Monospace

private val NeonTypography = Typography().let { t ->
    t.copy(
        headlineMedium = t.headlineMedium.copy(fontFamily = Mono, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
        titleMedium = t.titleMedium.copy(fontFamily = Mono, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
        bodyMedium = t.bodyMedium.copy(fontFamily = Mono),
        bodySmall = t.bodySmall.copy(fontFamily = Mono),
        labelLarge = t.labelLarge.copy(fontFamily = Mono),
        labelMedium = t.labelMedium.copy(fontFamily = Mono),
    )
}

@Composable
fun BoosterTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NeonColors, typography = NeonTypography, content = content)
}

/** Title with an RGB-split glitch burst every few seconds. */
@Composable
fun GlitchText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
) {
    val transition = rememberInfiniteTransition(label = "glitch")
    val dx by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes<Float> {
                durationMillis = 3200
                0f at 0
                0f at 2500
                7f at 2540
                -6f at 2600
                3f at 2660
                0f at 2720
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "dx",
    )
    Box(modifier) {
        Text(text, style = style, color = Neon.Magenta.copy(alpha = 0.85f), modifier = Modifier.offset(x = (-dx).dp))
        Text(text, style = style, color = Neon.Cyan.copy(alpha = 0.85f), modifier = Modifier.offset(x = dx.dp))
        Text(text, style = style, color = Neon.Text)
    }
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    accent: Color = Neon.Cyan,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CutCornerShape(topEnd = 18.dp, bottomStart = 18.dp),
        colors = CardDefaults.cardColors(containerColor = Neon.Panel),
        border = BorderStroke(1.dp, accent),
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

/** Game-style segmented bar. Turns red when nearly full. */
@Composable
fun SegBar(progress: Float, accent: Color, modifier: Modifier = Modifier) {
    val segments = 24
    val p = progress.coerceIn(0f, 1f)
    val filled = (p * segments).toInt()
    val color = if (p > 0.85f) Neon.Red else accent
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(segments) { i ->
            Box(
                Modifier
                    .weight(1f)
                    .height(12.dp)
                    .background(if (i < filled) color else color.copy(alpha = 0.15f))
            )
        }
    }
}

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Neon.Cyan,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        enabled = enabled,
        shape = CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Neon.Bg,
            disabledContainerColor = color.copy(alpha = 0.2f),
            disabledContentColor = Neon.Dim,
        ),
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

/** Faint CRT scanlines over the whole screen. */
@Composable
fun Scanlines() {
    Canvas(Modifier.fillMaxSize()) {
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.White.copy(alpha = 0.035f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
            )
            y += 4f
        }
    }
}
