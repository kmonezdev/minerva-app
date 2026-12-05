package com.movil.app_minerva.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MarvisurColorScheme = lightColorScheme(
    primary = MarvisurPrimary,
    onPrimary = Color.White,
    primaryContainer = MarvisurPrimaryContainer,
    onPrimaryContainer = MarvisurOnPrimaryContainer,
    inversePrimary = MarvisurPrimaryFixedDim,
    secondary = MarvisurSecondary,
    onSecondary = Color.White,
    secondaryContainer = MarvisurPrimaryFixed,
    onSecondaryContainer = Color(0xFF610001),
    tertiary = Tertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF706F6F),
    onTertiaryContainer = Color(0xFFF6F3F3),
    background = Surface,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceTint = Color(0xFFBE0E0E),
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface,
    outline = Outline,
    outlineVariant = OutlineVariant,
    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer
)

/**
 * Tema de la app. El diseño de Marvisur está pensado para alto contraste bajo luz solar,
 * por eso se usa siempre el esquema claro de marca (sin color dinámico).
 */
@Composable
fun App_minervaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MarvisurColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
