package com.example.umarmasjid.feature.home

import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.umarmasjid.R
import com.example.umarmasjid.ui.theme.FeatureColors

// ─── Top Bar Header Component ──────────────────────────────────────────────────

@Composable
fun HomeTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Umar Masjid Logo Icon
            Image(
                painter = painterResource(id = R.drawable.umar_masjid_ic_ts),
                contentDescription = "Umar Masjid Logo",
                contentScale = ContentScale.Crop, // Scales the image to fill the circle
                modifier = Modifier
                    .size(38.dp)                 // 1. First, strictly define the fixed size
                    .clip(CircleShape)           // 2. Then, clip that fixed area into a circle
                    .graphicsLayer(
                        scaleX = 1.5f, // Increase this value to zoom in on the content
                        scaleY = 1.5f
                    )
            )

            Text(
                text = stringResource(R.string.umar_masjid_maktab),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 20.sp,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Notification Bell with Red Badge Dot
            Box(contentAlignment = Alignment.TopEnd) {
                IconButton(
                    onClick = { /* Notification Handler */ },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp, end = 8.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B30)),
                )
            }

            // Settings Action Button
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

// ─── Islamic Date Banner Component with Low Opacity Watermark ─────────────────


@Composable
fun IslamicDateBannerCard(
    islamicDate: IslamicDate,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean = com.example.umarmasjid.ui.theme.LocalIsDarkTheme.current,
) {
    val displayHijri = islamicDate.hijriDate
        .ifBlank { "12 Rabi al-Awwal 1447" }

    val displayGregorian = islamicDate.gregorianDate
        .ifBlank { "6 Oct 2025 • Monday" }

    // Exact color palette from your Dark and Light screenshots
    val cardBackgroundColor = if (isDarkTheme) {
        Color(0xFF0D3323) // Deep emerald green
    } else {
        Color(0xFFF6F9EE) // Soft cream/sage tint
    }

    val cardBorder = if (isDarkTheme) {
        BorderStroke(1.dp, Color(0xFF1F543D))
    } else {
        BorderStroke(1.dp, Color(0xFFE6EEDF))
    }

    val iconCircleBg = if (isDarkTheme) {
        Color(0xFF154D36) // Circular badge visible in dark mode
    } else {
        Color.Transparent
    }

    val iconTint = if (isDarkTheme) {
        Color.White
    } else {
        Color(0xFF0F5338)
    }

    val labelColor = if (isDarkTheme) {
        Color(0xFF5CE1A6) // Mint green
    } else {
        Color(0xFF285A43) // Forest green
    }

    val hijriTextColor = if (isDarkTheme) {
        Color.White
    } else {
        Color(0xFF0E4D34) // Bold dark emerald
    }

    val gregorianTextColor = if (isDarkTheme) {
        Color(0xFF8AB5A2) // Muted sage grey-green
    } else {
        Color(0xFF386952) // Medium forest green
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = cardBorder,
        colors = CardDefaults.cardColors(
            containerColor = cardBackgroundColor,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // Decorative mosque illustration aligned to right with smooth left-fade
            Image(
                painter = painterResource(R.drawable.masjid_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopEnd,
                // No colorFilter needed since your asset colors are already a natural green tint
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    // Simplify by dropping Offscreen compositing strategy unless strictly necessary,
                    // or keep it clean with a direct alpha modifier:
                    .alpha(if (isDarkTheme) 0.35f else 0.20f)
                    .drawWithContent {
                        drawContent()
                        // Fades out the left edge of the banner image smoothly
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.2f to Color.Transparent,
                                0.6f to Color.Black,
                                1.0f to Color.Black,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    }
            )
            // Foreground content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 16.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Calendar Icon with Dark Mode Circular Container
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconCircleBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        // Replace with painterResource(R.drawable.ic_calendar) if you have a custom vector
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.islamic_date),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                        ),
                        fontWeight = FontWeight.Medium,
                        color = labelColor,
                    )

                    Text(
                        text = displayHijri,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = hijriTextColor,
                    )

                    Text(
                        text = displayGregorian,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                        ),
                        fontWeight = FontWeight.Normal,
                        color = gregorianTextColor,
                    )
                }
            }
        }
    }
}
// ------------------------------------------------------------------------
// MONOSPACE NUMBERED SECTION HEADER (e.g., "01 / PRAYER TIMES")
// ------------------------------------------------------------------------
@Composable
fun HairlineSectionHeader(
    index: String,
    title: String,
    trailingText: String? = null,
    trailingColor: Color = MaterialTheme.colorScheme.primary,
    showPulseDot: Boolean = false
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$index / $title",
                color = textColor,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Medium
            )

            if (trailingText != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showPulseDot) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(trailingColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = trailingText,
                        color = trailingColor,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
    }
}

// ------------------------------------------------------------------------
// 5-COLUMN EDGE-TO-EDGE PRAYER TIMES HAIRLINE GRID
// ------------------------------------------------------------------------
@Composable
fun PrayerTimesHairlineGrid(prayers: List<PrayerTime>) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(surfaceColor)
    ) {
        prayers.forEachIndexed { index, prayer ->
            val isActive = prayer.isNext
            val accentColor = getPrayerAccentColor(prayer.name)

            val cellBrush = if (isActive) {
                Brush.verticalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.15f),
                        surfaceColor
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(surfaceColor, surfaceColor)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(cellBrush)
                    .drawWithContent {
                        drawContent()
                        if (isActive) {
                            drawLine(
                                color = accentColor,
                                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                    }
                    .padding(vertical = 16.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Squircle Badge Icon
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) accentColor.copy(alpha = 0.16f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isActive) accentColor.copy(alpha = 0.45f) else dividerColor,
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = getPrayerIconRes(prayer.name)),
                        contentDescription = prayer.name,
                        tint = if (isActive) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = prayer.name,
                    color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = prayer.time,
                    color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurface,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // 1dp Vertical Hairline Divider between columns
            if (index < prayers.lastIndex) {
                VerticalDivider(
                    thickness = 1.dp,
                    color = dividerColor,
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun getPrayerAccentColor(name: String): Color {
    return when (name.lowercase()) {
        "fajr" -> FeatureColors.AddStudent.content
        "dhuhr" -> FeatureColors.Attendance.content
        "asr" -> FeatureColors.RecordFee.content
        "maghrib" -> FeatureColors.Reports.content
        "isha" -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.primary
    }
}

private fun getPrayerIconRes(name: String): Int {
    return when (name.lowercase()) {
        "fajr" -> R.drawable.ic_fajr
        "dhuhr" -> R.drawable.ic_dhuhr
        "asr" -> R.drawable.ic_asr
        "maghrib" -> R.drawable.ic_maghrib
        "isha" -> R.drawable.ic_isha
        else -> R.drawable.ic_dhuhr
    }
}

// ─── Prayer Times Component ───────────────────────────────────────────────────

@Composable
fun PrayerTimesCard(
    modifier: Modifier = Modifier,
    prayerTimes: List<PrayerTime>,
    locationName: String = "Lucknow",
) {
    val defaultPrayers = listOf(
        PrayerTime("Fajr", "04:57 AM", isNext = true),
        PrayerTime("Dhuhr", "11:50 AM"),
        PrayerTime("Asr", "03:48 PM"),
        PrayerTime("Maghrib", "05:25 PM"),
        PrayerTime("Isha", "06:43 PM"),
    )

    val displayPrayers = prayerTimes.ifEmpty { defaultPrayers }

    Column(modifier = modifier.fillMaxWidth()) {
        HairlineSectionHeader(
            index = "01",
            title = stringResource(R.string.prayer_times).uppercase(),
            trailingText = locationName.uppercase(),
            trailingColor = FeatureColors.AddStudent.content,
            showPulseDot = true
        )
        PrayerTimesHairlineGrid(prayers = displayPrayers)
    }
}

// ─── Quick Actions Grid Component ─────────────────────────────────────────────

@Composable
fun QuickActionsSection(
    modifier: Modifier = Modifier,
    onAddStudentClick: () -> Unit,
    onAttendanceClick: () -> Unit,
    onFeesClick: () -> Unit,
    onReportsClick: () -> Unit,
    isWideScreen: Boolean = false,
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        HairlineSectionHeader(
            index = "02",
            title = stringResource(R.string.quick_actions).uppercase(),
            trailingText = "4 MODULES",
            trailingColor = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                QuickActionCard(
                    title = stringResource(R.string.add_student),
                    subtitle = "NEW ADMISSION",
                    icon = Icons.Default.Person,
                    iconBackgroundColor = FeatureColors.AddStudent.container,
                    iconTintColor = FeatureColors.AddStudent.content,
                    onClick = onAddStudentClick,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                QuickActionCard(
                    title = stringResource(R.string.mark_attendance),
                    subtitle = "DAILY ROLL",
                    icon = Icons.Default.EventAvailable,
                    iconBackgroundColor = FeatureColors.Attendance.container,
                    iconTintColor = FeatureColors.Attendance.content,
                    onClick = onAttendanceClick,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                QuickActionCard(
                    title = stringResource(R.string.record_fee),
                    subtitle = "LEDGER ENTRY",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconBackgroundColor = FeatureColors.RecordFee.container,
                    iconTintColor = FeatureColors.RecordFee.content,
                    onClick = onFeesClick,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                QuickActionCard(
                    title = stringResource(R.string.view_reports),
                    subtitle = "ANALYTICS",
                    icon = Icons.Default.BarChart,
                    iconBackgroundColor = FeatureColors.Reports.container,
                    iconTintColor = FeatureColors.Reports.content,
                    onClick = onReportsClick,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBackgroundColor: Color,
    iconTintColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTintColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ─── Student Overview Component ───────────────────────────────────────────────

@Composable
fun StudentOverviewSection(
    stats: DashboardStats,
    onViewStudentsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalCount = if (stats.totalStudents > 0) stats.totalStudents.toString() else "0"
    val studentDelta = if (stats.studentDelta > 0) "+${stats.studentDelta}" else "0"
    val presentRate = stats.attendanceRate.ifBlank { "0.0%" }
    val duesPaidRate = stats.feesCollected.ifBlank { "₹0" }
    val duesPeriod = stats.feesCollectedPeriod.ifBlank { "THIS MONTH" }

    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth().clickable { onViewStudentsClick() }) {
        HairlineSectionHeader(
            index = "03",
            title = "TODAY'S PULSE",
            trailingText = "LIVE SYNC",
            trailingColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                PulseStatColumn(
                    title = "STUDENTS",
                    value = totalCount,
                    trailingText = studentDelta,
                    trailingColor = FeatureColors.AddStudent.content, // Matches Green in the image
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                PulseStatColumn(
                    title = "PRESENT",
                    value = presentRate,
                    trailingText = "ON TIME",
                    trailingColor = FeatureColors.Attendance.content, // Matches Blue in the image
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                PulseStatColumn(
                    title = "DUES PAID",
                    value = duesPaidRate,
                    trailingText = duesPeriod.uppercase(),
                    trailingColor = FeatureColors.RecordFee.content, // Matches Amber in the image
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)

            // Footer Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$presentRate Attendance Marked Today",
                    style = MaterialTheme.typography.bodySmall,
                    color = FeatureColors.Attendance.content,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
    }
}

@Composable
private fun PulseStatColumn(
    title: String,
    value: String,
    trailingText: String,
    trailingColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
        )
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 18.sp, // Scaled down from headlineSmall (24sp)
                lineHeight = 20.sp, // Tighter line height for wrapped text
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2, // Allows wrapping when data strings are long (e.g. "100.0% rate")
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                // Assign weight(1f, fill=false) so it gives priority to trailingText width
                modifier = Modifier.weight(1f, fill = false) 
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = trailingColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
        }
    }
}
