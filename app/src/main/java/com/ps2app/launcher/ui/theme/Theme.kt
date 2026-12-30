package com.ps2app.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PsConsoleColorScheme = darkColorScheme(
    primary = PsBluePrimary,
    onPrimary = PsTextPrimary,
    primaryContainer = PsSurfaceElevated,
    onPrimaryContainer = PsCyanAccent,
    secondary = PsBlueGlow,
    onSecondary = PsObsidian,
    background = PsObsidian,
    onBackground = PsTextPrimary,
    surface = PsDeepMidnight,
    onSurface = PsTextPrimary,
    surfaceVariant = PsSurfaceCard,
    onSurfaceVariant = PsTextSecondary,
    outline = PsTextMuted,
    error = PsAlertRed
)

@Composable
fun PS2LauncherTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PsConsoleColorScheme,
        typography = PsLauncherTypography,
        content = content
    )
}
