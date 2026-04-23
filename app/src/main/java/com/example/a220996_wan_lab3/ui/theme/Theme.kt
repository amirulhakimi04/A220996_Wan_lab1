package com.example.a220996_wan_lab3.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// ── Light Color Scheme
private val NextStopLightColorScheme = lightColorScheme(
    primary            = md_primary,
    onPrimary          = md_onPrimary,
    primaryContainer   = md_primaryContainer,
    onPrimaryContainer = md_onPrimaryContainer,

    secondary            = md_secondary,
    onSecondary          = md_onSecondary,
    secondaryContainer   = md_secondaryContainer,
    onSecondaryContainer = md_onSecondaryContainer,

    tertiary            = md_tertiary,
    onTertiary          = md_onTertiary,
    tertiaryContainer   = md_tertiaryContainer,
    onTertiaryContainer = md_onTertiaryContainer,

    error            = md_error,
    onError          = md_onError,
    errorContainer   = md_errorContainer,
    onErrorContainer = md_onErrorContainer,

    background   = md_background,
    onBackground = md_onBackground,
    surface      = md_surface,
    onSurface    = md_onSurface,

    surfaceVariant   = md_surfaceVariant,
    onSurfaceVariant = md_onSurfaceVariant,
    outline          = md_outline,
    outlineVariant   = md_outlineVariant
)

//  NextStop Theme
@Composable
fun NextStopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NextStopLightColorScheme,
        content     = content
    )
}