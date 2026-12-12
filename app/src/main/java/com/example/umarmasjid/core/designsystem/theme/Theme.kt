package com.example.umarmasjid.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val LightColorScheme: ColorScheme = lightColorScheme(
    primary = Emerald40,
    onPrimary = Neutral100,
    primaryContainer = Emerald90,
    onPrimaryContainer = Emerald10,
    inversePrimary = Emerald80,

    secondary = Sage40,
    onSecondary = Neutral100,
    secondaryContainer = Sage90,
    onSecondaryContainer = Sage10,

    tertiary = Mint40,
    onTertiary = Neutral100,
    tertiaryContainer = Mint90,
    onTertiaryContainer = Mint10,

    error = Error40,
    onError = Neutral100,
    errorContainer = Error90,
    onErrorContainer = Error10,

    background = Neutral98,
    onBackground = Neutral10,

    surface = Neutral98,
    onSurface = Neutral10,
    surfaceVariant = NeutralVariant90,
    onSurfaceVariant = NeutralVariant30,

    surfaceContainerLowest = Neutral100,
    surfaceContainerLow = Neutral96,
    surfaceContainer = Neutral94,
    surfaceContainerHigh = Neutral92,
    surfaceContainerHighest = Neutral90,

    inverseSurface = InverseSurfaceLight,
    inverseOnSurface = InverseOnSurfaceLight,

    outline = NeutralVariant50,
    outlineVariant = NeutralVariant80,

    surfaceTint = Emerald40,
    scrim = ScrimColor,
)

private val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = Emerald80,
    onPrimary = Emerald20,
    primaryContainer = Emerald30,
    onPrimaryContainer = Emerald90,
    inversePrimary = Emerald40,

    secondary = Sage80,
    onSecondary = Sage20,
    secondaryContainer = Sage30,
    onSecondaryContainer = Sage90,

    tertiary = Mint80,
    onTertiary = Mint20,
    tertiaryContainer = Mint30,
    onTertiaryContainer = Mint90,

    error = Error80,
    onError = Error10,
    errorContainer = Error20,
    onErrorContainer = Error90,

    background = Neutral6,
    onBackground = InverseSurfaceDark,

    surface = Neutral6,
    onSurface = InverseSurfaceDark,
    surfaceVariant = NeutralVariant30,
    onSurfaceVariant = NeutralVariant80,

    surfaceContainerLowest = Neutral6,
    surfaceContainerLow = Neutral10,
    surfaceContainer = Neutral12,
    surfaceContainerHigh = Neutral17,
    surfaceContainerHighest = Neutral22,

    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,

    outline = NeutralVariant60,
    outlineVariant = NeutralVariant30,

    surfaceTint = Emerald80,
    scrim = ScrimColor,
)

@Composable
fun UmarMasjidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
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
