package com.example.umarmasjid.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ============================================================================
// Material Design 3 Tonal Palettes (Emerald Brand Identity)
// ============================================================================

// Primary Palette (Emerald Green)
internal val Emerald10 = Color(0xFF002111)
internal val Emerald20 = Color(0xFF003820)
internal val Emerald30 = Color(0xFF155135)
internal val Emerald40 = Color(0xFF1A6C44) // Main Light Primary
internal val Emerald80 = Color(0xFF85D7A4) // Main Dark Primary (Muted pastel green)
internal val Emerald90 = Color(0xFFCDE8D8) // Light Primary Container / Dark OnPrimaryContainer
internal val Emerald95 = Color(0xFFEBF6EF)

// Secondary Palette (Sage Green)
internal val Sage10 = Color(0xFF0A1F14)
internal val Sage20 = Color(0xFF1E3528)
internal val Sage30 = Color(0xFF344C3E)
internal val Sage40 = Color(0xFF4B6455)
internal val Sage80 = Color(0xFFB1CCBC)
internal val Sage90 = Color(0xFFCDE8D7)
internal val Sage95 = Color(0xFFEBF6EE)

// Tertiary Palette (Mint / Soft Teal)
internal val Mint10 = Color(0xFF00201A)
internal val Mint20 = Color(0xFF0A3730)
internal val Mint30 = Color(0xFF264D45)
internal val Mint40 = Color(0xFF3D655C)
internal val Mint80 = Color(0xFFA3D0C4)
internal val Mint90 = Color(0xFFBEECDF)
internal val Mint95 = Color(0xFFE2FAF2)

// Neutral Palette (Surfaces & Backgrounds)
internal val Neutral6 = Color(0xFF101412) // Dark Background & Dark Surface
internal val Neutral10 = Color(0xFF191C1A) // Dark Surface Container Low / Light OnSurface
internal val Neutral12 = Color(0xFF1D201E) // Dark Surface Container
internal val Neutral17 = Color(0xFF272B28) // Dark Surface Container High
internal val Neutral22 = Color(0xFF323633) // Dark Surface Container Highest
internal val Neutral87 = Color(0xFFD6DDD8) // Surface Dim Light
internal val Neutral90 = Color(0xFFDEE4DF) // Light Surface Container Highest
internal val Neutral92 = Color(0xFFE4E9E4) // Light Surface Container High
internal val Neutral94 = Color(0xFFEAEFEA) // Light Surface Container
internal val Neutral96 = Color(0xFFF0F5F1) // Light Surface Container Low
internal val Neutral98 = Color(0xFFF6FBF6) // Light Background & Light Surface
internal val Neutral100 = Color(0xFFFFFFFF) // Light Surface Container Lowest

// Neutral Variant Palette (Outlines & Surface Variants)
internal val NeutralVariant30 = Color(0xFF404943) // Dark OutlineVariant & Dark SurfaceVariant
internal val NeutralVariant50 = Color(0xFF707973) // Light Outline
internal val NeutralVariant60 = Color(0xFF8A938C) // Dark Outline
internal val NeutralVariant80 = Color(0xFFC0C9C2) // Light OutlineVariant & Dark OnSurfaceVariant
internal val NeutralVariant90 = Color(0xFFDCE5DD) // Light SurfaceVariant

// Error Palette (Standard M3 Error Tones)
internal val Error10 = Color(0xFF410002)
internal val Error20 = Color(0xFF690005)
internal val Error40 = Color(0xFFBA1A1A)
internal val Error80 = Color(0xFFFFB4AB)
internal val Error90 = Color(0xFFFFDAD6)

// Inverse Palette
internal val InverseSurfaceLight = Color(0xFF2E312E)
internal val InverseOnSurfaceLight = Color(0xFFF0F1ED)
internal val InverseSurfaceDark = Color(0xFFE1E3DF)
internal val InverseOnSurfaceDark = Color(0xFF2E312E)

// Scrim
internal val ScrimColor = Color(0xFF000000)

// ============================================================================
// Legacy & Widget Color Aliases (Maintains Backwards Compatibility)
// ============================================================================

internal val Emerald = Emerald40
internal val EmeraldLight = Emerald80
internal val EmeraldContainer = Emerald90
internal val EmeraldContainerDark = Emerald30
internal val OnEmeraldContainer = Emerald10

internal val Sage = Sage40
internal val SageLight = Sage80
internal val SageContainer = Sage90
internal val OnSageContainer = Sage10

internal val WarmSage = Mint40
internal val WarmSageContainer = Mint90

internal val Error = Error40
internal val ErrorLight = Error80
internal val ErrorContainer = Error90
internal val OnErrorContainer = Error10

internal val Background = Neutral98
internal val Surface = Neutral98
internal val SurfaceVariant = NeutralVariant90

internal val OnBackground = Neutral10
internal val OnSurface = Neutral10
internal val OnSurfaceVariant = NeutralVariant30

internal val Outline = NeutralVariant50
internal val OutlineVariant = NeutralVariant80

internal val BackgroundDark = Neutral6
internal val SurfaceDark = Neutral6
internal val SurfaceVariantDark = NeutralVariant30

internal val OnBackgroundDark = InverseSurfaceDark
internal val OnSurfaceDark = InverseSurfaceDark
internal val OnSurfaceVariantDark = NeutralVariant80

internal val OutlineDark = NeutralVariant60
internal val OutlineVariantDark = NeutralVariant30

// ============================================================================
// Feature-Specific Colors
// ============================================================================

object FeatureColors {

    object AddStudent {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF163E27) else Color(0xFFE8F5ED)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF8CD9AA) else Color(0xFF0F522E)
    }

    object Attendance {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF172A59) else Color(0xFFEEF3FE)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFB4CAFF) else Color(0xFF1B4BB7)
    }

    object RecordFee {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF422D00) else Color(0xFFFFF5E0)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFFFDF9E) else Color(0xFF825500)
    }

    object Reports {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF39195C) else Color(0xFFF5EAFE)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFE2C2FF) else Color(0xFF6B2FA0)
    }
}
