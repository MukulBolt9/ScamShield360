package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Cybera-Inspired Futuristic Cyber Palette (Dark Primary Experience)
val CyberBg = Color(0xFF071426)
val CyberBgSecondary = Color(0xFF0B1B2D)
val CyberSurface = Color(0xFF0E2034)
val CyberCard = Color(0xFF14283A)
val CyberCardElevated = Color(0xFF19324A)
val CyberBorder = Color(0xFF213C56)
val CyberDivider = Color(0xFF1A3147)

// Brand & Neon Gradient Accents
val CyberCyan = Color(0xFF15D9E8)
val CyberBlue = Color(0xFF287BEA)
val CyberPurple = Color(0xFF6545E8)
val CyberSuccess = Color(0xFF35D6A0)
val CyberTealGlow = Color(0xFF0D4E63)

// Text Tokens (Dark)
val CyberTextPrimary = Color(0xFFF5F7FC)
val CyberTextSecondary = Color(0xFF9BAFC1)
val CyberTextMuted = Color(0xFF647D94)

// Light Theme Palette (Clean Aerospace Light Mode Alternative)
val LightBg = Color(0xFFF4F8FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceElevated = Color(0xFFEBF2F9)
val LightBorder = Color(0xFFD5E1EE)
val LightDivider = Color(0xFFE2EBF4)
val LightTextPrimary = Color(0xFF071426)
val LightTextSecondary = Color(0xFF475D73)
val LightTextMuted = Color(0xFF6B8196)

// Legacy / Semantic Mappings preserved for compatibility across components
val DarkBg = CyberBg
val DarkSurface = CyberSurface
val DarkSurfaceElevated = CyberCard
val DarkBorder = CyberBorder
val DarkDivider = CyberDivider
val DarkTextPrimary = CyberTextPrimary
val DarkTextSecondary = CyberTextSecondary
val DarkTextMuted = CyberTextMuted

// Accents
val AccentBlue = CyberBlue
val AccentBlueSoft = CyberCyan
val AccentBlueContainerLight = Color(0xFFDBEAFE)
val AccentBlueContainerDark = Color(0xFF132D4A)

// Semantic Risk Colors
val StatusSafe = Color(0xFF35D6A0)
val StatusSafeContainerDark = Color(0xFF0B352D)
val StatusSafeContainerLight = Color(0xFFE8FAF3)

val StatusSuspicious = Color(0xFFF5B731)
val StatusSuspiciousContainerDark = Color(0xFF38270B)
val StatusSuspiciousContainerLight = Color(0xFFFFF8E6)

val StatusDanger = Color(0xFFF05252)
val StatusDangerContainerDark = Color(0xFF3B131D)
val StatusDangerContainerLight = Color(0xFFFEF0F0)

// Power / Dev Mode / Gradient Accents
val DevModeAmber = Color(0xFFF5B731)
val DevModeCyan = CyberCyan
val SamsungNowbarPurple = CyberPurple

// Compatibility Tokens
val MinimalDarkBg = CyberBg
val MinimalSurface = CyberSurface
val MinimalSurfaceElevated = CyberCard
val MinimalBorder = CyberBorder
val MinimalDivider = CyberDivider
val TextPrimary = CyberTextPrimary
val TextSecondary = CyberTextSecondary
val TextMuted = CyberTextMuted

// High-contrast adaptive colors for both Dark Cyber mode and Light Aerospace mode
fun adaptiveCyan(isDark: Boolean): Color = if (isDark) CyberCyan else Color(0xFF007791)
fun adaptiveSafeColor(isDark: Boolean): Color = if (isDark) StatusSafe else Color(0xFF0B7A56)
fun adaptiveWarnColor(isDark: Boolean): Color = if (isDark) StatusSuspicious else Color(0xFFB45309)
fun adaptiveDangerColor(isDark: Boolean): Color = if (isDark) StatusDanger else Color(0xFFC81E1E)
fun adaptivePurple(isDark: Boolean): Color = if (isDark) CyberPurple else Color(0xFF5333D6)
fun adaptiveStarColor(isDark: Boolean): Color = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)

