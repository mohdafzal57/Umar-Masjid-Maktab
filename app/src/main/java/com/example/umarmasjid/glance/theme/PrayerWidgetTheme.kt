package com.example.umarmasjid.glance.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders
import com.example.umarmasjid.ui.theme.*

private val WidgetLightColorScheme = lightColorScheme(
    primary = Emerald,
    background = Background,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant
)

private val WidgetDarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark
)

internal val WidgetColorProviders = ColorProviders(
    light = WidgetLightColorScheme,
    dark = WidgetDarkColorScheme
)

@Composable
fun PrayerWidgetTheme(
    content: @Composable () -> Unit
) {
    GlanceTheme(
        colors = WidgetColorProviders,
        content = content
    )
}