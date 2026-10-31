package com.example.umarmasjid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalIsDarkTheme = staticCompositionLocalOf { false }

@Composable
fun UmarMasjidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

private val LightColorScheme = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,

    secondary = Sage,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,

    tertiary = WarmSage,
    onTertiary = Color.White,
    tertiaryContainer = WarmSageContainer,
    onTertiaryContainer = Color(0xFF325C49),

    error = Error,
    onError = Color.White,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,

    background = Background,
    onBackground = OnBackground,

    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,

    outline = Outline,
    outlineVariant = OutlineVariant,

    inverseSurface = Color(0xFF2D312F),
    inverseOnSurface = Color(0xFFF3F4F3),
    inversePrimary = EmeraldLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = Color(0xFF002115),
    primaryContainer = Color(0xFF003827),
    onPrimaryContainer = Color(0xFFC3DACA),

    secondary = SageLight,
    onSecondary = Color(0xFF092016),
    secondaryContainer = Color(0xFF285C45),
    onSecondaryContainer = Color(0xFFD4EBDE),

    tertiary = Color(0xFFBAC9B4),
    onTertiary = Color(0xFF141F16),
    tertiaryContainer = Color(0xFF3B4A39),
    onTertiaryContainer = Color(0xFFD5E4D0),

    error = ErrorLight,
    onError = Color(0xFF410002),
    errorContainer = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFE9E7),

    background = BackgroundDark,
    onBackground = OnBackgroundDark,

    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,

    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,

    inverseSurface = Color(0xFFECEEEC),
    inverseOnSurface = Color(0xFF2D312F),
    inversePrimary = Emerald
)