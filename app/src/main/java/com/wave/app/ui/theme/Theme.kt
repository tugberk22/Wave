package com.wave.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val WaveBlue = Color(0xFF1B8BB4)
val WaveBlueDark = Color(0xFF136A8A)
val WaveBlueLight = Color(0xFF6CC3E0)
val IceBlue = Color(0xFFE3F4FA)
val SoftTurquoise = Color(0xFF4FC3C7)
val PositiveGreen = Color(0xFF2E9E6B)
val NegativeRed = Color(0xFFD9534F)
val SoftGrey = Color(0xFFF4F6F8)
val MidGrey = Color(0xFF8A96A3)
val DarkText = Color(0xFF1E2A32)
val NightBackground = Color(0xFF0F171C)
val NightSurface = Color(0xFF18242B)

private val LightColors = lightColorScheme(
    primary = WaveBlue,
    onPrimary = Color.White,
    primaryContainer = IceBlue,
    onPrimaryContainer = WaveBlueDark,
    secondary = SoftTurquoise,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F3F3),
    onSecondaryContainer = Color(0xFF125B5E),
    background = Color.White,
    onBackground = DarkText,
    surface = Color.White,
    onSurface = DarkText,
    surfaceVariant = SoftGrey,
    onSurfaceVariant = MidGrey,
    surfaceContainer = SoftGrey,
    surfaceContainerLow = SoftGrey,
    surfaceContainerHigh = Color(0xFFEDF1F4),
    outline = Color(0xFFD3DAE0)
)

private val DarkColors = darkColorScheme(
    primary = WaveBlueLight,
    onPrimary = Color(0xFF00344A),
    primaryContainer = Color(0xFF14475C),
    onPrimaryContainer = IceBlue,
    secondary = SoftTurquoise,
    onSecondary = Color(0xFF00373A),
    secondaryContainer = Color(0xFF1D4A4C),
    onSecondaryContainer = Color(0xFFD9F3F3),
    background = NightBackground,
    onBackground = Color(0xFFE4EBEF),
    surface = NightBackground,
    onSurface = Color(0xFFE4EBEF),
    surfaceVariant = NightSurface,
    onSurfaceVariant = Color(0xFF9AA8B3),
    surfaceContainer = NightSurface,
    surfaceContainerLow = NightSurface,
    surfaceContainerHigh = Color(0xFF213038),
    outline = Color(0xFF34444E)
)

private val WaveShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun WaveTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = WaveShapes,
        content = content
    )
}
