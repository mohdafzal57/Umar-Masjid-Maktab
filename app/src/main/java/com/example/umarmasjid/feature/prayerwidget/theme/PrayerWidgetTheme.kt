package com.example.umarmasjid.feature.prayerwidget.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders
import com.example.umarmasjid.core.designsystem.theme.*

private val WidgetLightColorScheme = lightColorScheme(
    primary = Emerald,
    background = Background,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer
)

private val WidgetDarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    background = BackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldLight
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