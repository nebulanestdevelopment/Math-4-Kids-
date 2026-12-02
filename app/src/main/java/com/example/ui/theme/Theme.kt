package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MateKidsLightColorScheme = lightColorScheme(
    primary = MateBlue,
    onPrimary = Color.White,
    primaryContainer = MateBlueSoft,
    onPrimaryContainer = MateBlueDeep,
    secondary = MateTurquoise,
    onSecondary = Color.White,
    secondaryContainer = MateTurquoiseSoft,
    onSecondaryContainer = MateTurquoiseDeep,
    tertiary = MateViolet,
    onTertiary = Color.White,
    tertiaryContainer = MateVioletSoft,
    onTertiaryContainer = MateVioletDeep,
    background = WarmBackground,
    onBackground = InkPrimary,
    surface = WarmSurface,
    onSurface = InkPrimary,
    surfaceVariant = WarmSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    outline = WarmOutline,
    error = MateCoral,
    onError = Color.White,
    errorContainer = MateCoralSoft,
    onErrorContainer = MateCoralDeep
)

private val MateKidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MateKidsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MateKidsLightColorScheme,
        typography = MateKidsTypography,
        shapes = MateKidsShapes,
        content = content
    )
}
