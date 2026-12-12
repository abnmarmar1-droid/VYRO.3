package com.vyro.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * App-wide "glass" look: cards, rows, chips and menus get a translucent (frosted) fill instead of a flat opaque one.
 *
 * [translucentContainer] = false keeps `surfaceContainer` opaque; some hosts use it as the opaque base of full-screen sheets.
 */
fun ColorScheme.glass(translucentContainer: Boolean = true): ColorScheme =
    copy(
        surfaceContainerLow = surfaceContainerLow.copy(alpha = 0.70f),
        surfaceContainer = if (translucentContainer) surfaceContainer.copy(alpha = 0.72f) else surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh.copy(alpha = 0.80f),
        surfaceContainerHighest = surfaceContainerHighest.copy(alpha = 0.84f),
    )

/**
 * Soft coloured glows (taken from the theme) drawn over the WHOLE app, so every screen, card and bar gets the same
 * glass backdrop without each screen having to paint it. Screen blend on dark themes, Multiply on light ones: it
 * lifts/tints the flat backgrounds and leaves bright text and icons almost untouched.
 */
@Composable
fun Modifier.glassOverlay(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val a = scheme.primary
    val b = scheme.tertiary
    val c = scheme.secondary
    val mode = if (dark) BlendMode.Screen else BlendMode.Multiply
    val k = if (dark) 1f else 0.45f
    return drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val r = maxOf(w, h)
        drawRect(
            Brush.radialGradient(
                listOf(a.copy(alpha = 0.26f * k), Color.Transparent),
                center = Offset(w * 0.08f, h * 0.10f),
                radius = r * 0.80f,
            ),
            blendMode = mode,
        )
        drawRect(
            Brush.radialGradient(
                listOf(b.copy(alpha = 0.20f * k), Color.Transparent),
                center = Offset(w * 0.95f, h * 0.88f),
                radius = r * 0.85f,
            ),
            blendMode = mode,
        )
        drawRect(
            Brush.radialGradient(
                listOf(c.copy(alpha = 0.12f * k), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.32f),
                radius = r * 0.60f,
            ),
            blendMode = mode,
        )
    }
}
