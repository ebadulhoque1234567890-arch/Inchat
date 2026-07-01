package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val CosmicDarkColorScheme = darkColorScheme(
  primary = PrimaryNeon,
  secondary = AccentGold,
  tertiary = AccentPink,
  background = CosmicDarkBg,
  surface = CosmicDarkSurface,
  onPrimary = TextWhite,
  onSecondary = CosmicDarkBg,
  onTertiary = TextWhite,
  onBackground = TextWhite,
  onSurface = TextWhite,
  surfaceVariant = CosmicDarkCard,
  onSurfaceVariant = TextGray
)

private val LightColorScheme = lightColorScheme(
  primary = PrimaryDark,
  secondary = AccentGold,
  tertiary = AccentPink,
  background = Color(0xFFF6F5FC),
  surface = Color.White,
  onPrimary = Color.White,
  onSecondary = Color.Black,
  onTertiary = Color.White,
  onBackground = Color(0xFF1C1B1F),
  onSurface = Color(0xFF1C1B1F)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force beautiful premium dark theme by default for social voice chat vibe
  dynamicColor: Boolean = false, // Set to false to preserve our hand-crafted neon cosmic theme
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) CosmicDarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
