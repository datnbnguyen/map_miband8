package com.band8nav.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF0D1117)
val CardDark = Color(0xFF161B22)
val CardElevated = Color(0xFF1F2630)
val BorderSubtle = Color(0xFF2B3442)
val EmeraldAccent = Color(0xFF10B981)
val EmeraldSoft = Color(0x2610B981)
val AmberWarning = Color(0xFFF59E0B)
val AmberSoft = Color(0x26F59E0B)
val RedAlert = Color(0xFFEF4444)
val TextPrimary = Color(0xFFF3F4F6)
val TextSecondary = Color(0xFF9CA3AF)

private val Band8DarkColorScheme = darkColorScheme(
    primary = EmeraldAccent,
    onPrimary = Color(0xFF042217),
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldAccent,
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF06202C),
    background = BgDark,
    onBackground = TextPrimary,
    surface = CardDark,
    onSurface = TextPrimary,
    surfaceVariant = CardElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = RedAlert
)

@Composable
fun Band8NavTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Band8DarkColorScheme,
        content = content
    )
}
