package com.wave.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val WaveBlue = Color(0xFF2F6BFF)
val WaveBlueDark = Color(0xFF0B3A9E)
val WaveBlueLight = Color(0xFF00D1FF)
val IceBlue = Color(0xFFE3F0FF)
val SoftTurquoise = Color(0xFF00D1FF)
val PositiveGreen = Color(0xFF2E9E6B)
val NegativeRed = Color(0xFFD9534F)
val SoftGrey = Color(0xFFF2F7FF)
val MidGrey = Color(0xFF5B6B85)
val DarkText = Color(0xFF1A2340)
val NightBackground = Color(0xFF1D3F9E)
val NightSurface = Color(0xFF2A52B8)

private val LightColors = lightColorScheme(
    primary = WaveBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = WaveBlueDark,
    secondary = Color(0xFF0A7FD6),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4F4FB),
    onSecondaryContainer = Color(0xFF004E5E),
    background = IceBlue,
    onBackground = DarkText,
    surface = IceBlue,
    onSurface = DarkText,
    surfaceVariant = Color.White,
    onSurfaceVariant = MidGrey,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = SoftGrey,
    surfaceContainerHighest = Color(0xFFE6EEFB),
    outline = Color(0xFFC6D4E8)
)

private val DarkColors = darkColorScheme(
    primary = WaveBlueLight,
    onPrimary = Color(0xFF00315C),
    primaryContainer = Color(0xFF1F6FC8),
    onPrimaryContainer = Color.White,
    secondary = SoftTurquoise,
    onSecondary = Color(0xFF00315C),
    secondaryContainer = Color(0xFF1B5FB0),
    onSecondaryContainer = Color(0xFFE0F7FF),
    background = NightBackground,
    onBackground = Color(0xFFEEF4F8),
    surface = NightBackground,
    onSurface = Color(0xFFEEF4F8),
    surfaceVariant = NightSurface,
    onSurfaceVariant = Color(0xFFB4CBDA),
    surfaceContainerLowest = Color(0xFF183680),
    surfaceContainerLow = Color(0xFF2349AB),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = Color(0xFF3560C6),
    surfaceContainerHighest = Color(0xFF3D69CF),
    outline = Color(0xFF5A7BD0)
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
