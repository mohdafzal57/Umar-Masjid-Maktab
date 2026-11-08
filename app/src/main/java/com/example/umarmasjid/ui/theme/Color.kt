package com.example.umarmasjid.ui.theme


import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand colors
internal val Emerald = Color(0xFF247A4D)
internal val EmeraldLight = Color(0xFF46E895)
internal val EmeraldContainer = Color(0xFFD0F2DF)
internal val EmeraldContainerDark = Color(0xFF225C3C)
internal val OnEmeraldContainer = Color(0xFF04462D)

internal val Sage = Color(0xFF3E6353)
internal val SageLight = Color(0xFF99C2A7)
internal val SageContainer = Color(0xFFEFF8F3)
internal val OnSageContainer = Color(0xFF285C45)

internal val WarmSage = Color(0xFF527362)
internal val WarmSageContainer = Color(0xFFF6F8EE)

// Error colors
internal val Error = Color(0xFFC94A4A)
internal val ErrorLight = Color(0xFFFFB4AB)
internal val ErrorContainer = Color(0xFFFDF0EF)
internal val OnErrorContainer = Color(0xFF410002)

// Neutral colors
internal val Background = Color(0xFFF1F5F3)
internal val Surface = Color(0xFFFFFFFF)
internal val SurfaceVariant = Color(0xFFE2E6E5)

internal val OnBackground = Color(0xFF171918)
internal val OnSurface = Color(0xFF171918)
internal val OnSurfaceVariant = Color(0xFF404944)

internal val Outline = Color(0xFFDCE2DF)
internal val OutlineVariant = Color(0xFFDCE2DF) // matching outline for hairlines

// Dark theme surfaces
internal val BackgroundDark = Color(0xFF111412)
internal val SurfaceDark = Color(0xFF1C221F)
internal val SurfaceVariantDark = Color(0xFF2A312E)

internal val OnBackgroundDark = Color(0xFFECEEEC)
internal val OnSurfaceDark = Color(0xFFECEEEC)
internal val OnSurfaceVariantDark = Color(0xFFC7CBCC)

internal val OutlineDark = Color(0xFF444E48)
internal val OutlineVariantDark = Color(0xFF444E48) // matching outline for hairlines

// Feature-specific colors
object FeatureColors {

    // Quick actions
    object AddStudent {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF153320) else Color(0xFFE9F5EA)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF9CF3C1) else Color(0xFF1E5D36)
    }

    object Attendance {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF15264F) else Color(0xFFEEF3FE)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFAEC6FF) else Color(0xFF2856B7)
    }

    object RecordFee {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF4A340C) else Color(0xFFFFF7E3)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFFFDB94) else Color(0xFFB18120)
    }

    object Reports {
        val container @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF2F154A) else Color(0xFFF6E8FE)
        val content @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFDCB8FF) else Color(0xFF562886)
    }
}

// Semantic colors
internal object StatusColors {

    object Present {
        val content = Color(0xFF285C45)
        val container = Color(0xFFEFF8F3)
        val indicator = Color(0xFF158741)
    }

    object Absent {
        val content = Color(0xFFA44446)
        val container = Color(0xFFFDF0EF)
        val indicator = Color(0xFFF26060)
    }

    object Pending {
        val content = Color(0xFFC94A4A)
        val container = Color(0xFFFFE9E7)
    }

    object Active {
        val content = Color(0xFF38B151)
    }

    object Holiday {
        val content = Color(0xFF6F7676)
        val container = Color(0xFFECEEEC)
    }
}

