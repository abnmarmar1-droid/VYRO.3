package com.vyro.shared.ui.player

import com.vyro.shared.ui.theme.rememberReducedMotion
import com.vyro.shared.ui.theme.glassBackdrop
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.luminance
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import com.vyro.shared.settings.Settings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

internal enum class PlayerLook(val title: String) {
    ORIGINAL("الأصلي"),
    SPACE("الفضاء والنجوم"),
    VINYL("القرص"),
    CD("سيدي"),
    RAIN("المطر"),
    SNOW("الثلج"),
    WAVES("الأمواج"),
    AURORA("الشفق"),
    SYNTHWAVE("نيون"),
    BUBBLES("فقاعات زجاجية"),
    FIREFLIES("اليراعات"),
    ;

    val isDisc get() = this == VINYL || this == CD
}

internal object PlayerLooks {
    var current by mutableStateOf(PlayerLook.entries.getOrElse(Settings.shared.playerLook) { PlayerLook.ORIGINAL })
        private set

    fun next() {
        current = PlayerLook.entries[(current.ordinal + 1) % PlayerLook.entries.size]
        Settings.shared.playerLook = current.ordinal
    }
}

/** Background chosen for the whole app in Appearance settings. */
internal object AppLooks {
    val choices = PlayerLook.entries.filterNot { it.isDisc }
    var current by mutableStateOf(choices.firstOrNull { it.ordinal == Settings.shared.appLook } ?: PlayerLook.ORIGINAL)
        private set

    fun select(name: String) {
        current = PlayerLook.valueOf(name)
        Settings.shared.appLook = current.ordinal
    }
}

/** Drawn once behind the whole app so every translucent surface has something to show through. */
@Composable
fun VyroAppBackground() {
    Box(Modifier.fillMaxSize().glassBackdrop())
    // The looks are dark, so light theme keeps the soft backdrop to stay readable.
    val look = AppLooks.current
    if (look == PlayerLook.ORIGINAL || MaterialTheme.colorScheme.surface.luminance() > 0.5f) return
    val time = rememberLookClock(!rememberReducedMotion())
    Canvas(Modifier.fillMaxSize()) { drawLook(look, time.value) }
}

@Composable
internal fun AppLookPreview(look: PlayerLook) {
    val base = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
    if (look == PlayerLook.ORIGINAL) {
        Box(base.glassBackdrop())
    } else {
        Canvas(base) { drawLook(look, 2f) }
    }
}

/** Seconds of animation; only advances while [animate] is true. Read it in draw scope only. */
@Composable
private fun rememberLookClock(animate: Boolean): State<Float> {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            time.floatValue += (now - last) / 1_000_000_000f
            last = now
        }
    }
    return time
}

/** Turns the artwork into a spinning record for the disc looks. */
@Composable
internal fun Modifier.playerLookArtwork(playing: Boolean): Modifier {
    val look = PlayerLooks.current
    if (!look.isDisc) return this
    val time = rememberLookClock(playing)
    return graphicsLayer { rotationZ = (time.value * 40f) % 360f }
        .clip(CircleShape)
        .drawWithContent {
            drawContent()
            val r = size.minDimension / 2
            if (look == PlayerLook.VINYL) {
                // black record with the artwork kept visible as the centre label
                drawCircle(Color.Black.copy(alpha = 0.88f), r * 0.72f, style = Stroke(r * 0.56f))
                for (i in 0..11) {
                    drawCircle(Color.White.copy(alpha = 0.10f), r * (0.47f + i * 0.044f), style = Stroke(1.5f))
                }
                drawCircle(Color.White, r * 0.025f)
            } else {
                drawCircle(
                    Brush.sweepGradient(
                        listOf(Color.Transparent, Color.Cyan, Color.Magenta, Color.Transparent, Color.Yellow, Color.Cyan, Color.Transparent),
                    ),
                    r,
                    alpha = 0.28f,
                )
                drawCircle(Color.White.copy(alpha = 0.55f), r * 0.19f)
                drawCircle(Color(0xFF101418), r * 0.10f)
            }
            drawCircle(Color.White.copy(alpha = 0.35f), r - 1.5f, style = Stroke(3f))
        }
}

/** Stable pseudo-random value in 0..1. */
private fun rnd(i: Int, salt: Int): Float {
    val v = sin(i * 12.9898f + salt * 78.233f) * 43758.547f
    return abs(v - v.toInt())
}

@Composable
internal fun PlayerLookBackground(animate: Boolean, modifier: Modifier = Modifier) {
    val look = PlayerLooks.current
    if (look == PlayerLook.ORIGINAL) return
    val time = rememberLookClock(animate)
    Canvas(modifier) { drawLook(look, time.value) }
}

private fun DrawScope.sky(top: Long, bottom: Long) =
    drawRect(Brush.verticalGradient(listOf(Color(top), Color(bottom))))

private fun DrawScope.glow(color: Color, x: Float, y: Float, radius: Float) {
    val center = Offset(x, y)
    drawCircle(Brush.radialGradient(listOf(color, Color.Transparent), center, radius), radius, center)
}

private fun DrawScope.drawLook(look: PlayerLook, t: Float) {
    val w = size.width
    val h = size.height
    val d = density
    when (look) {
        PlayerLook.ORIGINAL -> Unit
        PlayerLook.SPACE -> {
            sky(0xF2050514, 0xF2140A2E)
            glow(Color(0x557B3FF2), w * 0.2f, h * 0.25f, w * 0.8f)
            glow(Color(0x44207BD9), w * 0.85f, h * 0.7f, w * 0.7f)
            repeat(130) {
                val twinkle = 0.35f + 0.65f * abs(sin(t * (0.5f + rnd(it, 3)) + it))
                val y = (rnd(it, 2) * h + t * 3f * d * rnd(it, 4)) % h
                drawCircle(Color.White.copy(alpha = twinkle), (0.4f + rnd(it, 5) * 1.3f) * d, Offset(rnd(it, 1) * w, y))
            }
            val p = (t % 6f) / 0.9f // shooting star
            if (p < 1f) {
                val head = Offset(w * (0.9f - p * 0.7f), h * (0.08f + p * 0.22f))
                drawLine(Color.White.copy(alpha = 1f - p), head, head + Offset(50 * d, -16 * d), 2 * d, StrokeCap.Round)
            }
        }
        PlayerLook.VINYL -> {
            sky(0xF22B1A12, 0xF20E0806)
            glow(Color(0x66D98A3D), w / 2, h * 0.36f, w * 0.85f)
        }
        PlayerLook.CD -> {
            sky(0xF2101820, 0xF2050709)
            glow(Color(0x5532D6E6), w * 0.15f, h * 0.3f, w * 0.7f)
            glow(Color(0x55E64FC4), w * 0.9f, h * 0.45f, w * 0.7f)
        }
        PlayerLook.RAIN -> {
            sky(0xEE182735, 0xF2060B12)
            repeat(110) {
                val x = rnd(it, 1) * w
                val y = (rnd(it, 2) * h + t * (420f + 300f * rnd(it, 3)) * d) % h
                drawLine(Color(0x779CC8E8), Offset(x, y), Offset(x - 2 * d, y + 16 * d), 1.2f * d, StrokeCap.Round)
            }
        }
        PlayerLook.SNOW -> {
            sky(0xEE24364F, 0xF20C1422)
            repeat(90) {
                val x = rnd(it, 1) * w + sin(t + it) * 10 * d
                val y = (rnd(it, 2) * h + t * (20f + 35f * rnd(it, 3)) * d) % h
                drawCircle(Color.White.copy(alpha = 0.35f + 0.5f * rnd(it, 4)), (1f + 2.5f * rnd(it, 5)) * d, Offset(x, y))
            }
        }
        PlayerLook.WAVES -> {
            sky(0xF2041A2B, 0xF2020A14)
            listOf(Color(0x5523C4D8), Color(0x553A7BFF), Color(0x6614508C)).forEachIndexed { i, color ->
                val base = h * (0.66f + i * 0.08f)
                val path = Path().apply {
                    moveTo(0f, h)
                    for (s in 0..40) {
                        lineTo(w * s / 40f, base + sin(s / 40f * 2f * PI.toFloat() * 1.5f + t * (1f + i * 0.4f) + i) * 22 * d)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(path, color)
            }
        }
        PlayerLook.AURORA -> {
            sky(0xF2031018, 0xF2060A14)
            listOf(Color(0x6632F5A0), Color(0x5540C8FF), Color(0x559A5CFF)).forEachIndexed { i, color ->
                glow(color, w * (0.5f + 0.45f * sin(t * 0.25f + i * 2f)), h * (0.18f + i * 0.16f), w * 0.8f)
            }
        }
        PlayerLook.SYNTHWAVE -> {
            sky(0xF21A0533, 0xF20A0214)
            glow(Color(0x88FF4FA3), w / 2, h * 0.62f, w * 0.7f)
            val horizon = h * 0.66f
            val line = Color(0xAAFF3DCE)
            for (i in -8..8) drawLine(line, Offset(w / 2 + i * w * 0.05f, horizon), Offset(w / 2 + i * w * 0.3f, h), d)
            repeat(10) {
                val p = ((it + t * 0.8f) % 10f) / 10f
                val y = horizon + (h - horizon) * p * p
                drawLine(line, Offset(0f, y), Offset(w, y), d)
            }
        }
        PlayerLook.BUBBLES -> {
            sky(0xEE123046, 0xF20A1220)
            repeat(22) {
                val r = (10f + 34f * rnd(it, 3)) * d
                val travel = h + 2 * r
                val y = travel - (rnd(it, 2) * travel + t * (14f + 26f * rnd(it, 4)) * d) % travel - r
                val c = Offset(rnd(it, 1) * w + sin(t * 0.6f + it) * 14 * d, y)
                drawCircle(Color.White.copy(alpha = 0.07f), r, c)
                drawCircle(Color.White.copy(alpha = 0.28f), r, c, style = Stroke(d))
                drawCircle(Color.White.copy(alpha = 0.35f), r * 0.16f, c + Offset(-r * 0.4f, -r * 0.4f))
            }
        }
        PlayerLook.FIREFLIES -> {
            sky(0xF2071A10, 0xF2030A07)
            drawRect(Color.Black.copy(alpha = 0.1f), size = Size(w, h))
            repeat(38) {
                val x = rnd(it, 1) * w + sin(t * (0.2f + rnd(it, 3)) + it) * 30 * d
                val y = rnd(it, 2) * h + sin(t * (0.2f + rnd(it, 4)) + it * 2) * 30 * d
                val a = abs(sin(t * (0.6f + rnd(it, 5)) + it))
                glow(Color(0xFFE8FF6A).copy(alpha = a * 0.8f), x, y, 9 * d)
            }
        }
    }
}

/** Four-point sparkle used as the icon of the look button. */
@Composable
internal fun PlayerLookIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val c = s / 2
        val path = Path().apply {
            moveTo(c, 0f)
            quadraticTo(c, c, s, c)
            quadraticTo(c, c, c, s)
            quadraticTo(c, c, 0f, c)
            quadraticTo(c, c, c, 0f)
        }
        drawPath(path, tint)
    }
}
