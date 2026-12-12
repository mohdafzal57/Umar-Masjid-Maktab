package com.example.umarmasjid.feature.home.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.umarmasjid.R
import com.example.umarmasjid.core.ui.components.MonospaceSectionHeader
import com.example.umarmasjid.core.designsystem.theme.FeatureColors
import com.example.umarmasjid.core.designsystem.theme.UmarMasjidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    onSettingsClick: () -> Unit,
    onSyncClick: () -> Unit,
    pendingSyncCount: Int,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = stringResource(R.string.umar_masjid_maktab),
                modifier = Modifier.padding(start = 6.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
            )
        },
        navigationIcon = {
            Image(
                painter = painterResource(id = R.drawable.umar_masjid_ic_ts),
                contentDescription = "Umar Masjid Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(0.1f))
                    .graphicsLayer {
                        scaleX = 1.4f
                        scaleY = 1.4f
                    },
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onBackground)
            )
        },
        actions = {
            Row(
                modifier = Modifier.padding(end = 8.dp)
            ) {
                IconButton(
                    onClick = onSyncClick,
                    modifier = Modifier.size(40.dp),
                ) {
                    BadgedBox(
                        badge = {
                            if (pendingSyncCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError,
                                ) {
                                    Text(
                                        text = if (pendingSyncCount > 99) "99+" else pendingSyncCount.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Sync & Activity",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}


@Composable
fun IslamicDateBannerCard(
    islamicDate: IslamicDate,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp,
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.masjid_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(150.dp)
                    .alpha(0.2f)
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = islamicDate.hijriDate,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = islamicDate.gregorianDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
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
                    .padding(vertical = 16.dp, horizontal = 2.dp),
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
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = prayer.time,
                    color = if (isActive) accentColor else MaterialTheme.colorScheme.onSurface,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
        MonospaceSectionHeader(
            title = "PRAYER TIMES",
            trailingText = locationName.uppercase(),
            trailingColor = MaterialTheme.colorScheme.primary,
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
) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceColor = MaterialTheme.colorScheme.surface

    Column(modifier = modifier.fillMaxWidth()) {
        MonospaceSectionHeader(
            title = "QUICK ACTIONS",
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
                    title = stringResource(R.string.record_fee),
                    subtitle = "LEDGER ENTRY",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconBackgroundColor = FeatureColors.RecordFee.container,
                    iconTintColor = FeatureColors.RecordFee.content,
                    onClick = onFeesClick,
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
                    title = stringResource(R.string.mark_attendance),
                    subtitle = "DAILY ROLL",
                    icon = Icons.Default.EventAvailable,
                    iconBackgroundColor = FeatureColors.Attendance.container,
                    iconTintColor = FeatureColors.Attendance.content,
                    onClick = onAttendanceClick,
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
            .padding(horizontal = 10.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackgroundColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTintColor,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                lineHeight = 16.sp,
                letterSpacing = (-0.2).sp,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onViewStudentsClick() }) {
        MonospaceSectionHeader(
            title = "STUDENT OVERVIEW",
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
                    trailingColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                PulseStatColumn(
                    title = "PRESENT",
                    value = presentRate,
                    trailingText = "ON TIME",
                    trailingColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(thickness = 1.dp, color = dividerColor)
                PulseStatColumn(
                    title = "DUES PAID",
                    value = duesPaidRate,
                    trailingText = duesPeriod.uppercase(),
                    trailingColor = MaterialTheme.colorScheme.primary,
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
        modifier = modifier.padding(horizontal = 8.dp, vertical = 14.dp),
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
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 14.sp, // Scaled down from headlineSmall (24sp)
            lineHeight = 20.sp, // Tighter line height for wrapped text
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            maxLines = 2, // Allows wrapping when data strings are long (e.g. "100.0% rate")
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeTopBarPreview() {
    UmarMasjidTheme {
        HomeTopBar(
            onSettingsClick = {},
            onSyncClick = {},
            pendingSyncCount = 3,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IslamicDateBannerCardPreview() {
    UmarMasjidTheme() {
        IslamicDateBannerCard(
            islamicDate = IslamicDate(
                hijriDate = "14 Shawwal 1446",
                gregorianDate = "14 Apr 2025 • Monday",
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PrayerTimesCardPreview() {
    UmarMasjidTheme() {
        PrayerTimesCard(
            modifier = Modifier.padding(16.dp),
            prayerTimes = listOf(
                PrayerTime("Fajr", "04:57 AM", isNext = true),
                PrayerTime("Dhuhr", "11:50 AM"),
                PrayerTime("Asr", "03:48 PM"),
                PrayerTime("Maghrib", "05:25 PM"),
                PrayerTime("Isha", "06:43 PM"),
            ),
            locationName = "Lucknow"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun QuickActionsSectionPreview() {
    UmarMasjidTheme() {
        QuickActionsSection(
            modifier = Modifier,
        onAddStudentClick = {},
        onAttendanceClick = {},
        onFeesClick = {},
        onReportsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentOverviewSectionPreview() {
    UmarMasjidTheme() {
        StudentOverviewSection(
            stats= DashboardStats(),
            onViewStudentsClick = {},
        modifier = Modifier,
        )
    }
}
