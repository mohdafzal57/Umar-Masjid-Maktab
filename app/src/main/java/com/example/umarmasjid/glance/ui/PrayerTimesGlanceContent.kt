package com.example.umarmasjid.glance.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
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

    // ArtCraft 1.dp border container
    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .appWidgetBackground()
            .background(GlanceTheme.colors.outline)
            .padding(1.dp)
            .cornerRadius(0.dp)
            .semantics { contentDescription = accessibilityDescription }
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeCell(
                iconResId = R.drawable.ic_sunrise,
                label = context.getString(R.string.prayer_sunrise),
                timeString = state.sunrise,
                modifier = GlanceModifier.defaultWeight()
            )

            // Middle 1.dp hairline divider
            Spacer(
                modifier = GlanceModifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(GlanceTheme.colors.outline)
            )

            TimeCell(
                iconResId = R.drawable.ic_maghrib,
                label = context.getString(R.string.prayer_sunset),
                timeString = state.sunset,
                modifier = GlanceModifier.defaultWeight()
            )
        }
    }
}

@Composable
private fun TimeCell(iconResId: Int, label: String, timeString: String, modifier: GlanceModifier = GlanceModifier) {
    val parts = timeString.split(" ")
    val time = parts.getOrNull(0) ?: ""
    val amPm = parts.getOrNull(1) ?: ""

    Row(modifier = modifier.fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        // ArtCraft Square Avatar
        Box(
            modifier = GlanceModifier
                .padding(horizontal = 14.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = GlanceModifier
                    .size(46.dp)
                    .background(GlanceTheme.colors.primary)
                    .padding(1.dp)
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(iconResId),
                        contentDescription = null,
                        modifier = GlanceModifier.size(24.dp),
                        colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer)
                    )
                }
            }
        }

        // Inner Divider
        Spacer(
            modifier = GlanceModifier
                .width(1.dp)
                .fillMaxHeight()
                .background(GlanceTheme.colors.outline)
        )

        // Text Info
        Column(
            modifier = GlanceModifier.padding(horizontal = 16.dp).fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                maxLines = 1,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(GlanceModifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = time,
                    maxLines = 1,
                    style = monoStyle(GlanceTheme.colors.onSurfaceVariant, 14.sp, FontWeight.Normal)
                )
                if (amPm.isNotEmpty()) {
                    Spacer(GlanceModifier.width(2.dp))
                    Text(
                        text = amPm,
                        maxLines = 1,
                        style = monoStyle(GlanceTheme.colors.onSurfaceVariant, 10.sp, FontWeight.Normal)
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