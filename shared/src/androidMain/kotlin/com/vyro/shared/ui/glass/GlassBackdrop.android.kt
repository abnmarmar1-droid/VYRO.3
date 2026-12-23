/* Apache-2.0 backdrop engine integration for Android. */
package com.vyro.shared.ui.glass

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vyro.shared.ui.glass.backdrop.backdrops.LayerBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.layerBackdrop
import com.vyro.shared.ui.glass.backdrop.backdrops.rememberLayerBackdrop
import com.vyro.shared.ui.glass.backdrop.drawBackdrop
import com.vyro.shared.ui.glass.backdrop.effects.blur
import com.vyro.shared.ui.glass.backdrop.effects.lens
import com.vyro.shared.ui.glass.backdrop.effects.vibrancy
import com.vyro.shared.ui.glass.backdrop.highlight.Highlight
import com.vyro.shared.ui.glass.backdrop.highlight.HighlightStyle
import com.vyro.shared.ui.glass.backdrop.isRenderEffectSupported
import com.vyro.shared.ui.glass.backdrop.isRuntimeShaderSupported
import com.vyro.shared.ui.glass.backdrop.shadow.Shadow

private class AndroidGlassBackdropState(val layer: LayerBackdrop) : GlassBackdropState

@Composable
actual fun rememberGlassBackdropState(): GlassBackdropState {
    val baseSurface = MaterialTheme.colorScheme.surface
    // Backdrop capture must include the opaque app surface before screen content;
    // otherwise blur can sample transparent pixels and appear washed out.
    val layer = rememberLayerBackdrop(
        onDraw = remember(baseSurface) {
            {
                drawRect(baseSurface)
                drawContent()
            }
        },
    )
    return remember(layer) { AndroidGlassBackdropState(layer) }
}

actual fun Modifier.glassBackdropSource(state: GlassBackdropState): Modifier {
    val layer = (state as? AndroidGlassBackdropState)?.layer ?: return this
    return graphicsLayer().layerBackdrop(layer).graphicsLayer()
}

actual fun Modifier.liquidGlassSurface(
    state: GlassBackdropState,
    shape: Shape,
    tint: Color,
    blurRadius: Dp,
    lensHeight: Dp,
    lensAmount: Dp,
): Modifier {
    val layer = (state as? AndroidGlassBackdropState)?.layer ?: return this
    return drawBackdrop(
        backdrop = layer,
        shape = { shape },
        effects = {
            if (isRenderEffectSupported()) {
                vibrancy()
                blur(blurRadius.toPx())
            }
            if (isRuntimeShaderSupported()) {
                lens(lensHeight.toPx(), lensAmount.toPx())
            }
        },
        highlight = {
            Highlight(
                width = 0.85.dp,
                alpha = 0.58f,
                style = HighlightStyle.Default,
            )
        },
        shadow = { Shadow.Default },
        onDrawSurface = {
            // The source capture may be unavailable on the first draw or on old devices.
            drawRect(tint.copy(alpha = if (isRenderEffectSupported()) 0.26f else 0.62f))
        },
        backdropScale = 0.55f,
    )
}
