package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = LacquerRed,
    onPrimary = Color.White,
    primaryContainer = LacquerRedSoft,
    onPrimaryContainer = Color(0xFF5D130E),
    secondary = IndigoInk,
    onSecondary = Color.White,
    secondaryContainer = IndigoInkSoft,
    onSecondaryContainer = Color(0xFF0E2A4D),
    tertiary = EmeraldWin,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldWinSoft,
    onTertiaryContainer = Color(0xFF0D442A),
    background = ParchmentBackground,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentContainer,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = ParchmentSurface,
    surfaceContainer = ParchmentContainer,
    surfaceContainerHigh = ParchmentContainerHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineSubtle,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = LacquerRedDark,
    onPrimary = Color(0xFF470D09),
    primaryContainer = LacquerRedContainerDark,
    onPrimaryContainer = Color(0xFFFFD8D3),
    secondary = IndigoInkDark,
    onSecondary = Color(0xFF082240),
    secondaryContainer = IndigoInkContainerDark,
    onSecondaryContainer = Color(0xFFD2E6FF),
    tertiary = EmeraldWinDark,
    onTertiary = Color(0xFF06331F),
    tertiaryContainer = EmeraldWinContainerDark,
    onTertiaryContainer = Color(0xFFC3F7DD),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightContainer,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightContainer,
    surfaceContainerHigh = NightContainerHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineSubtle,
  )

private val CaroShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun CoCaroTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extendedColors = if (darkTheme) DarkCaroColors else LightCaroColors

  CompositionLocalProvider(LocalCaroColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CaroTypography,
      shapes = CaroShapes,
      content = content,
    )
  }
}
