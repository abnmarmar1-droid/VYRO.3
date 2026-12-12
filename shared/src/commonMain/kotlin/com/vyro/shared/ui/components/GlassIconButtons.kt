@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.vyro.shared.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconButtonShapes
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.FilledIconButton as M3FilledIconButton
import androidx.compose.material3.FilledTonalIconButton as M3FilledTonalIconButton
import androidx.compose.material3.IconButton as M3IconButton

/**
 * Glass icon buttons. They look exactly like the player's control row: a frosted translucent fill
 * ([playerInactiveControlContainerColor]) with the thin light rim ([GlassRimBrush]), always a 40dp circle.
 * They have the same signatures as the Material 3 buttons, so a file only has to import these instead of
 * `androidx.compose.material3.IconButton` / `FilledTonalIconButton` / `FilledIconButton`.
 */
private val GlassButtonSize = 40.dp

private fun IconButtonColors.isPlain(): Boolean = containerColor == Color.Unspecified || containerColor.alpha < 0.01f

/** Plain icon button: always the same 40dp glass circle, centered inside the usual 48dp touch target. */
@Composable
private fun GlassPlainIconButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    colors: IconButtonColors,
    interactionSource: MutableInteractionSource?,
    shapes: IconButtonShapes?,
    shape: Shape,
    content: @Composable () -> Unit,
) {
    val fill = playerInactiveControlContainerColor()
    val glassColors = if (colors.isPlain()) colors.copy(containerColor = fill) else colors
    val buttonModifier = Modifier.size(GlassButtonSize)
    Box(modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.Center) {
        if (shapes != null) {
            M3IconButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = glassColors,
                interactionSource = interactionSource,
                shapes = shapes,
                content = { GlassRimContent(shape, content) },
            )
        } else {
            M3IconButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = glassColors,
                interactionSource = interactionSource,
                shape = shape,
                content = { GlassRimContent(shape, content) },
            )
        }
    }
}

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) = GlassPlainIconButton(onClick, modifier, enabled, colors, interactionSource, shapes, shapes.shape, content)

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) = GlassPlainIconButton(onClick, modifier, enabled, colors, interactionSource, null, shape, content)

@Composable
private fun tonalGlassColors(colors: IconButtonColors): IconButtonColors {
    // The default tonal fill becomes the glass fill; a colour chosen by the caller (selected state and so on) is kept.
    val default = IconButtonDefaults.filledTonalIconButtonColors().containerColor
    return if (colors.containerColor == default || colors.isPlain()) colors.copy(containerColor = playerInactiveControlContainerColor()) else colors
}

/** Draws the glass rim inside the button, exactly on the edge of its fill (so there is never an outer ring). */
@Composable
private fun GlassRimContent(
    shape: Shape,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize().glassRim(shape), contentAlignment = Alignment.Center) { content() }
}

/** The glass rim as a modifier, for rows, cards and other containers that should match the glass buttons. */
fun Modifier.glassRim(shape: Shape): Modifier = border(1.dp, GlassRimBrush, shape)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) {
    Box(modifier.defaultMinSize(GlassButtonSize, GlassButtonSize), contentAlignment = Alignment.Center) {
        M3FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize(),
            enabled = enabled,
            colors = tonalGlassColors(colors),
            interactionSource = interactionSource,
            shapes = shapes,
            content = { GlassRimContent(shapes.shape, content) },
        )
    }
}

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    Box(modifier.defaultMinSize(GlassButtonSize, GlassButtonSize), contentAlignment = Alignment.Center) {
        M3FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize(),
            enabled = enabled,
            colors = tonalGlassColors(colors),
            interactionSource = interactionSource,
            shape = shape,
            content = { GlassRimContent(shape, content) },
        )
    }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shapes: IconButtonShapes,
    content: @Composable () -> Unit,
) {
    Box(modifier.defaultMinSize(GlassButtonSize, GlassButtonSize), contentAlignment = Alignment.Center) {
        M3FilledIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize(),
            enabled = enabled,
            colors = colors,
            interactionSource = interactionSource,
            shapes = shapes,
            content = { GlassRimContent(shapes.shape, content) },
        )
    }
}

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = CircleShape,
    content: @Composable () -> Unit,
) {
    Box(modifier.defaultMinSize(GlassButtonSize, GlassButtonSize), contentAlignment = Alignment.Center) {
        M3FilledIconButton(
            onClick = onClick,
            modifier = Modifier.matchParentSize(),
            enabled = enabled,
            colors = colors,
            interactionSource = interactionSource,
            shape = shape,
            content = { GlassRimContent(shape, content) },
        )
    }
}
