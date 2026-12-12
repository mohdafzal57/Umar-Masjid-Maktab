package com.example.umarmasjid.feature.prayerwidget.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
import androidx.glance.layout.wrapContentSize
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.umarmasjid.R
import com.example.umarmasjid.feature.prayerwidget.model.PrayerGlanceUiState
import androidx.glance.preview.Preview as GlancePreview
import androidx.glance.preview.ExperimentalGlancePreviewApi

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
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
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
                modifier = GlanceModifier
                    .defaultWeight()
                    .fillMaxHeight()
            )
        }
    }
}

@Composable
private fun TimeCell(
    @DrawableRes iconResId: Int,
    label: String,
    timeString: String,
    modifier: GlanceModifier = GlanceModifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = GlanceModifier.wrapContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = GlanceModifier.wrapContentSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(iconResId),
                    contentDescription = null,
                    modifier = GlanceModifier.size(18.dp) // Locked to 13.sp monospace cap height
                )

                Spacer(modifier = GlanceModifier.width(4.dp))

                Text(
                    text = label.uppercase(),
                    style = monoStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        size = 12.sp,
                        weight = FontWeight.Medium,
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.height(6.dp))

            Text(
                text = timeString,
                style = monoStyle(
                    color = GlanceTheme.colors.onSurface,
                    size = 18.sp,
                    weight = FontWeight.Bold
                ),
                maxLines = 1
            )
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

/**
 * Inserts a Unicode Hair Space (\u200A) between characters.
 * In Monospace, a full space (" ") is a full character cell wide (too wide),
 * whereas \u200A adds a subtle kerning boost without breaking the block width.
 */
private fun String.withSubtleLetterSpacing(): String =
    this.toCharArray().joinToString("\u200A")


@OptIn(ExperimentalGlancePreviewApi::class)
@GlancePreview(
    widthDp = 250,
    heightDp = 100
)
@Composable
fun PrayerTimesGlancePreview() {
    GlanceTheme {
        PrayerTimesGlanceContent(
            state = PrayerGlanceUiState(
                sunrise = "06:32",
                sunset = "17:28"
            )
        )
    }
}