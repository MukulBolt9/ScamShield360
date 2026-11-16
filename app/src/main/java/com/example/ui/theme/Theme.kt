package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
  primary = CyberCyan,
  onPrimary = CyberBg,
  primaryContainer = AccentBlueContainerDark,
  onPrimaryContainer = CyberTextPrimary,
  secondary = CyberBlue,
  onSecondary = CyberTextPrimary,
  secondaryContainer = CyberCard,
  onSecondaryContainer = CyberTextPrimary,
  tertiary = CyberPurple,
  onTertiary = CyberTextPrimary,
  error = StatusDanger,
  onError = CyberTextPrimary,
  errorContainer = StatusDangerContainerDark,
  onErrorContainer = StatusDanger,
  background = CyberBg,
  onBackground = CyberTextPrimary,
  surface = CyberSurface,
  onSurface = CyberTextPrimary,
  surfaceVariant = CyberCard,
  onSurfaceVariant = CyberTextSecondary,
  outline = CyberBorder,
  outlineVariant = CyberDivider
)

private val LightColorScheme = lightColorScheme(
  primary = CyberBlue,
  onPrimary = LightSurface,
  primaryContainer = AccentBlueContainerLight,
  onPrimaryContainer = LightTextPrimary,
  secondary = CyberCyan,
  onSecondary = LightTextPrimary,
  secondaryContainer = LightSurfaceElevated,
  onSecondaryContainer = LightTextPrimary,
  tertiary = CyberPurple,
  onTertiary = LightSurface,
  error = StatusDanger,
  onError = LightSurface,
  errorContainer = StatusDangerContainerLight,
  onErrorContainer = StatusDanger,
  background = LightBg,
  onBackground = LightTextPrimary,
  surface = LightSurface,
  onSurface = LightTextPrimary,
  surfaceVariant = LightSurfaceElevated,
  onSurfaceVariant = LightTextSecondary,
  outline = LightBorder,
  outlineVariant = LightDivider
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val activity = view.context as? Activity
      val window = activity?.window
      if (window != null) {
        @Suppress("DEPRECATION")
        window.statusBarColor = Color.Transparent.toArgb()
        @Suppress("DEPRECATION")
        window.navigationBarColor = Color.Transparent.toArgb()
        val windowInsetsController = WindowCompat.getInsetsController(window, view)
        windowInsetsController.isAppearanceLightStatusBars = !darkTheme
        windowInsetsController.isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content
  )
}
