package com.vyro.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * App-wide "glass" look: cards, rows, chips and sheets get a translucent (frosted) fill instead of a flat opaque one.
 * Used together with a soft coloured backdrop ([glassBackdrop]) so the translucency has something to show.
 */
fun ColorScheme.glass(): ColorScheme =
    copy(
        // Softer fills let the artwork-aware background show through like frosted glass.
        // Keep the base `surface` opaque so text and full-screen fallbacks stay readable.
        surfaceContainerLow = surfaceContainerLow.copy(alpha = 0.46f),
        surfaceContainer = surfaceContainer.copy(alpha = 0.54f),
        surfaceContainerHigh = surfaceContainerHigh.copy(alpha = 0.64f),
        surfaceContainerHighest = surfaceContainerHighest.copy(alpha = 0.72f),
    )

/**
 * Opaque base (the normal surface colour) plus soft blurred-looking colour glows taken from the theme.
 * Draws behind the content, so it is exactly as opaque as the flat surface it replaces.
 */
@Composable
fun Modifier.glassBackdrop(): Modifier {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surface
    val a = scheme.primary
    val b = scheme.tertiary
    val c = scheme.secondary
    return drawBehind {
        drawRect(base)
        val w = size.width
        val h = size.height
        val r = maxOf(w, h)
        drawRect(
            Brush.radialGradient(
                listOf(a.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(w * 0.1f, h * 0.12f),
                radius = r * 0.75f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(b.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(w * 0.95f, h * 0.85f),
                radius = r * 0.80f,
            ),
        )
        drawRect(
            Brush.radialGradient(
                listOf(c.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(w * 0.9f, h * 0.30f),
                radius = r * 0.55f,
            ),
        )
    }
}
