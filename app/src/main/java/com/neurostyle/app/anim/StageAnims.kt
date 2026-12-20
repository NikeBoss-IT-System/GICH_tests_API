package com.neurostyle.app.anim

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.neurostyle.app.model.BrandCatalog
import com.neurostyle.app.model.NeuroProvider
import com.neurostyle.app.model.StyleDef
import kotlin.math.*

@Composable
fun StageContent(
    provider: NeuroProvider,
    customStyle: String?,
    modifier: Modifier = Modifier
) {
    val def = BrandCatalog.forProvider(provider, customStyle)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(def.bg))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        when (provider) {
            NeuroProvider.DEEPSEEK  -> DeepSeekAnim()
            NeuroProvider.OPENAI    -> OpenAiAnim()
            NeuroProvider.ANTHROPIC -> AnthropicAnim()
            NeuroProvider.GOOGLE    -> GoogleAnim()
            NeuroProvider.GROQ      -> GroqAnim()
            NeuroProvider.CUSTOM    -> CustomAnim(def)
        }
    }
}

/* DeepSeek: волна-«дельфин», пульсирующее бирюзовое кольцо */
@Composable
fun DeepSeekAnim() {
    val transition = rememberInfiniteTransition(label = "deepseek")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    val pulse by transition.animateFloat(1f, 1.18f, infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing)), label = "pulse")
    val accent = Color(0xFF00D4FF)
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r = minOf(size.width, size.height) * 0.28f
        val path = Path()
        for (i in 0..120) {
            val x = cx - r + r * 2f * i / 120f
            val wave = sin((i / 120f) * 2 * PI + t * 2 * PI).toFloat() * 14f
            val y = cy + wave
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, accent.copy(alpha = 0.85f), style = Stroke(width = 3.dp.toPx()))
        drawCircle(accent, radius = r * 0.62f * pulse, style = Stroke(width = 3.dp.toPx()))
        drawCircle(accent.copy(alpha = 0.18f), radius = r * 0.62f * pulse)
        drawCircle(Color.White.copy(alpha = 0.9f), radius = 6.dp.toPx(),
            center = Offset(cx + r * 0.35f, cy - r * 0.28f))
    }
}

/* OpenAI: плавающие точки, чёрный минимализм */
@Composable
fun OpenAiAnim() {
    val transition = rememberInfiniteTransition(label = "openai")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "t")
    val white = Color.White
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r = minOf(size.width, size.height) * 0.3f
        for (i in 0 until 9) {
            val a = (i * 2 * PI / 9).toFloat() + t * 2 * PI.toFloat()
            val rr = r * (0.55f + 0.45f * sin(t * 2 * PI + i).toFloat())
            drawCircle(white.copy(alpha = 0.9f), radius = 7.dp.toPx(),
                center = Offset(cx + cos(a) * rr, cy + sin(a) * rr))
        }
        drawCircle(white.copy(alpha = 0.12f), radius = r * 0.9f)
    }
}

/* Anthropic: мягкое «дыхание» тёплого градиента */
@Composable
fun AnthropicAnim() {
    val transition = rememberInfiniteTransition(label = "anthropic")
    val breathe by transition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "breathe")
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r = minOf(size.width, size.height) * 0.34f * (0.85f + 0.15f * breathe)
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFFB45309)),
                center = Offset(cx, cy), radius = r
            ),
            radius = r, center = Offset(cx, cy)
        )
        drawCircle(Color(0xFF140D06), radius = r * 0.42f, center = Offset(cx, cy))
    }
}

/* Google: кольцо из 4 дуг, вращение */
@Composable
fun GoogleAnim() {
    val transition = rememberInfiniteTransition(label = "google")
    val rot by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "rot")
    val colors = listOf(Color(0xFF4285F4), Color(0xFFEA4335), Color(0xFFFBBC05), Color(0xFF34A853))
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val r = minOf(size.width, size.height) * 0.32f
        for (i in colors.indices) {
            drawArc(
                color = colors[i],
                startAngle = rot + i * 90f,
                sweepAngle = 78f,
                useCenter = false,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

/* Groq: молния + бегущие частицы = скорость */
@Composable
fun GroqAnim() {
    val transition = rememberInfiniteTransition(label = "groq")
    val t by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "t")
    val flash by transition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "flash")
    val accent = Color(0xFFFFB020)
    Canvas(Modifier.fillMaxSize()) {
        val cx = size.width / 2
        val cy = size.height / 2
        val h = minOf(size.width, size.height) * 0.3f
        val bolt = Path()
        bolt.moveTo(cx - h * 0.3f, cy - h * 0.5f)
        bolt.lineTo(cx + h * 0.25f, cy - h * 0.15f)
        bolt.lineTo(cx - h * 0.15f, cy)
        bolt.lineTo(cx + h * 0.3f, cy + h * 0.5f)
        drawPath(bolt, accent.copy(alpha = 0.55f + 0.45f * flash),
            style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round))
        for (i in 0 until 5) {
            val k = (t + i * 0.2f) % 1f
            val y = cy - h * 0.5f + h * k
            drawCircle(accent, radius = 4.dp.toPx(),
                center = Offset(cx + h * 0.7f * sin(k * 2 * PI).toFloat(), y))
        }
    }
}

/* Свой стиль: пульсирующий круг с первой буквой названия */
@Composable
fun CustomAnim(def: StyleDef) {
    val transition = rememberInfiniteTransition(label = "custom")
    val pulse by transition.animateFloat(0.85f, 1.15f,
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val accent = Color(def.accent)
    val letter = def.name.firstOrNull()?.uppercaseChar()?.toString() ?: "N"
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2
            val cy = size.height / 2
            val r = minOf(size.width, size.height) * 0.3f * pulse
            drawCircle(accent.copy(alpha = 0.16f), radius = r)
            drawCircle(accent, radius = r * 0.72f, style = Stroke(width = 4.dp.toPx()))
        }
        androidx.compose.material3.Text(
            text = letter,
            color = Color.White,
            style = MaterialTheme.typography.displayMedium
        )
    }
}
