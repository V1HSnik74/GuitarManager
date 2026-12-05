package com.vhsnik.guitarmanager.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SagePrimary,
    onPrimary = SageOnPrimary,
    primaryContainer = SagePrimaryContainer,
    onPrimaryContainer = SageOnPrimaryContainer,
    secondary = SecondaryLight,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = OnSecondaryContainerLight,
    tertiary = TertiaryPink,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryContainerPink,
    onTertiaryContainer = OnTertiaryContainerDark,
    background = DarkBackground,
    onBackground = OnBackgroundLight,
    surface = DarkBackground,
    onSurface = OnSurfaceWhite,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceDim = DarkBackground,
    surfaceBright = SurfaceBright,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = OutlineGray,
    outlineVariant = OutlineVariantGray,
    error = ErrorLight,
    onError = OnErrorDark,
    errorContainer = ErrorContainerRed,
    onErrorContainer = OnErrorContainerLight
)

@Composable
fun GuitarManagerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}