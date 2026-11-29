package com.blumen.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable

/**
 * Material 3 roles mapped from [BlumenColors]. The world is a dark one by its own logic
 * (evening use, discreet on a shared screen), not a dark-mode toggle; Dynamic Color stays
 * off so the chosen palette always wins.
 */
private val scheme = darkColorScheme(
    primary = BlumenColors.Ink,
    onPrimary = BlumenColors.Ground,
    primaryContainer = BlumenColors.Ink,
    onPrimaryContainer = BlumenColors.Ground,
    secondary = BlumenColors.InkMuted,
    onSecondary = BlumenColors.Ground,
    secondaryContainer = BlumenColors.Ink,
    onSecondaryContainer = BlumenColors.Ground,
    background = BlumenColors.Ground,
    onBackground = BlumenColors.Ink,
    surface = BlumenColors.Ground,
    onSurface = BlumenColors.Ink,
    surfaceVariant = BlumenColors.Raised,
    onSurfaceVariant = BlumenColors.InkMuted,
    surfaceContainer = BlumenColors.Ground,
    surfaceContainerHigh = BlumenColors.Raised,
    outline = BlumenColors.InkMuted,
    outlineVariant = BlumenColors.Rule,
    error = BlumenColors.Alert,
    onError = BlumenColors.Ink,
)

private val shapes = Shapes(
    extraSmall = RoundedCornerShape(BlumenShape.Corner),
    small = RoundedCornerShape(BlumenShape.Corner),
    medium = RoundedCornerShape(BlumenShape.Corner),
    large = RoundedCornerShape(BlumenShape.Corner),
    // Bottom sheets use extraLarge (top corners only): same 4 dp as everything else.
    extraLarge = RoundedCornerShape(BlumenShape.Corner),
)

@Composable
fun BlumenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = scheme,
        typography = BlumenTypography,
        shapes = shapes,
        content = content,
    )
}
