package com.neurostyle.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.neurostyle.app.model.BrandCatalog
import com.neurostyle.app.model.NeuroProvider
import com.neurostyle.app.model.StyleDef

@Composable
fun brandScheme(dark: Boolean, def: StyleDef): androidx.compose.material3.ColorScheme {
    val accent = Color(def.accent)
    val bg = Color(def.bg)
    val onPrimary = if (accent.luminance() > 0.5f) Color.Black else Color.White
    return if (dark) darkColorScheme(
        primary = accent,
        secondary = accent.copy(alpha = 0.7f),
        tertiary = accent.copy(alpha = 0.55f),
        background = bg,
        surface = bg,
        surfaceVariant = bg,
        onPrimary = onPrimary,
        onBackground = Color.White,
        onSurface = Color.White,
        primaryContainer = accent.copy(alpha = 0.25f),
        onPrimaryContainer = accent
    ) else lightColorScheme(
        primary = accent,
        background = bg,
        surface = bg,
        onBackground = Color.White,
        onSurface = Color.White,
        onPrimary = onPrimary
    )
}

@Composable
fun NeuroTheme(
    provider: NeuroProvider?,
    customStyle: String?,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val def = BrandCatalog.forProvider(provider ?: NeuroProvider.CUSTOM, customStyle)
    MaterialTheme(
        colorScheme = brandScheme(darkTheme, def),
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
