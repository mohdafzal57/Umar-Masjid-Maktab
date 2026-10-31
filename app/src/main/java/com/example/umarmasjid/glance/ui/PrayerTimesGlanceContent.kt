package com.example.umarmasjid.glance.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.umarmasjid.R
import com.example.umarmasjid.glance.model.PrayerGlanceUiState

@Composable
fun PrayerTimesGlanceContent(state: PrayerGlanceUiState) {
    val context = LocalContext.current
    val accessibilityDescription = context.getString(
        R.string.cd_prayer_times,
        state.sunrise,
        state.sunset
    )

    Row(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.background)
            .cornerRadius(16.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { contentDescription = accessibilityDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TimeCell(
            iconResId = R.drawable.ic_sunrise,
            label = context.getString(R.string.prayer_sunrise),
            timeString = state.sunrise
        )

        Spacer(GlanceModifier.defaultWeight())

        TimeCell(
            iconResId = R.drawable.ic_maghrib,
            label = context.getString(R.string.prayer_sunset),
            timeString = state.sunset
        )
    }
}

@Composable
private fun TimeCell(iconResId: Int, label: String, timeString: String) {
    val parts = timeString.split(" ")
    val time = parts.getOrNull(0) ?: ""
    val amPm = parts.getOrNull(1) ?: ""

    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            provider = ImageProvider(iconResId),
            contentDescription = null,
            modifier = GlanceModifier.size(24.dp)
        )
        Spacer(GlanceModifier.width(8.dp))
        Column {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onBackground,
                    fontSize = 10.sp
                )
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = time,
                    maxLines = 1,
                    style = monoStyle(GlanceTheme.colors.onBackground, 16.sp, FontWeight.Bold)
                )
                if (amPm.isNotEmpty()) {
                    Spacer(GlanceModifier.width(2.dp))
                    Text(
                        text = amPm,
                        maxLines = 1,
                        style = TextStyle(
                            color = GlanceTheme.colors.onBackground,
                            fontSize = 8.sp,
                        )
                    )
                }
            }
        }
    }
}

private fun monoStyle(
    color: ColorProvider,
    size: TextUnit,
    weight: FontWeight = FontWeight.Normal
) = TextStyle(
    color = color,
    fontSize = size,
    fontWeight = weight,
    fontFamily = FontFamily.Monospace
)