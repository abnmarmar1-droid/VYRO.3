/* Cross-platform fallback: retain the same glass material without Android shaders. */
package com.vyro.shared.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private object SkikoGlassBackdropState : GlassBackdropState

@Composable
actual fun rememberGlassBackdropState(): GlassBackdropState = SkikoGlassBackdropState

actual fun Modifier.glassBackdropSource(state: GlassBackdropState): Modifier = this

actual fun Modifier.liquidGlassSurface(
    state: GlassBackdropState,
    shape: Shape,
    tint: Color,
    blurRadius: Dp,
    lensHeight: Dp,
    lensAmount: Dp,
): Modifier =
    clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(tint.copy(alpha = 0.70f), tint.copy(alpha = 0.46f), tint.copy(alpha = 0.60f)),
            ),
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.08f))),
            shape = shape,
        )
