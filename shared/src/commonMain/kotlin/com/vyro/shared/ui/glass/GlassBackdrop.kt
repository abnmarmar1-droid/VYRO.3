/*
 * Vyro Project (C) 2026
 * Liquid-glass bridge adapted from the Apache-2.0 Kyant0/backdrop sources.
 * Android uses the real-time RenderEffect/runtime-shader implementation;
 * Skiko targets keep a lightweight translucent fallback.
 */
package com.vyro.shared.ui.glass

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Opaque handle to the pixels captured behind liquid-glass surfaces. */
@Stable
interface GlassBackdropState

@Composable
expect fun rememberGlassBackdropState(): GlassBackdropState

/** Marks screen content as the source sampled by glass surfaces. */
expect fun Modifier.glassBackdropSource(state: GlassBackdropState): Modifier

/**
 * Draws a frosted, lightly refractive surface over [state].
 * On Android 13+ the lens shader is enabled; older Android versions retain the
 * translucent fill and highlight without attempting unsupported platform APIs.
 */
expect fun Modifier.liquidGlassSurface(
    state: GlassBackdropState,
    shape: Shape,
    tint: Color,
    blurRadius: Dp = 4.dp,
    lensHeight: Dp = 11.dp,
    lensAmount: Dp = 17.dp,
): Modifier
