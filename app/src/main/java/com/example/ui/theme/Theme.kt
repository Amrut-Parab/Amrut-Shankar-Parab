package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GoaLightColorScheme = lightColorScheme(
  primary = GoaBluePrimary,
  onPrimary = Color.White,
  primaryContainer = GoaBlueContainer,
  onPrimaryContainer = GoaOnBlueContainer,
  secondary = GoaBlueSecondary,
  onSecondary = Color.White,
  secondaryContainer = GoaCyanContainer,
  onSecondaryContainer = GoaOnBlueContainer,
  tertiary = GoaCyanAccent,
  onTertiary = Color.White,
  background = GoaBackgroundGrey,
  onBackground = GoaTextPrimary,
  surface = GoaSurfaceWhite,
  onSurface = GoaTextPrimary,
  surfaceVariant = GoaSurfaceVariant,
  onSurfaceVariant = GoaTextSecondary,
  outline = GoaOutline,
  outlineVariant = GoaOutlineSubtle,
  error = GoaErrorRed,
  onError = Color.White,
  errorContainer = GoaErrorBg,
)

private val GoaDarkColorScheme = darkColorScheme(
  primary = Color(0xFF7CC4FA),
  onPrimary = Color(0xFF042542),
  primaryContainer = Color(0xFF0B4E83),
  onPrimaryContainer = Color(0xFFDCEEFF),
  secondary = Color(0xFF93C5FD),
  onSecondary = Color(0xFF062C4E),
  background = Color(0xFF0B1120),
  onBackground = Color(0xFFF1F5F9),
  surface = Color(0xFF111827),
  onSurface = Color(0xFFF1F5F9),
  surfaceVariant = Color(0xFF1E293B),
  onSurfaceVariant = Color(0xFFCBD5E1),
  outline = Color(0xFF334155),
)

val GoaShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GoaServicesTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) GoaDarkColorScheme else GoaLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = GoaTypography,
    shapes = GoaShapes,
    content = content,
  )
}
