package com.example.umarmasjid.feature.attendance_bar_chart.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.umarmasjid.core.data.local_database.model.AttendanceStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceBarChartScreen(
    modifier: Modifier = Modifier,
    viewModel: AttendanceBarChartViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val attendanceList by viewModel.uiState.collectAsStateWithLifecycle()
    val currentMonthName = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    }
    
    val statusList = remember(attendanceList) {
        attendanceList.map { it.attendanceStatus }
    }

    Scaffold(
        topBar = {
            com.example.umarmasjid.core.ui.components.TopLevelTopAppBar(
                title = "Attendance History",
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            Crossfade(
                targetState = statusList.isEmpty(),
                label = "AttendanceStateCrossfade"
            ) { isEmpty ->
                if (isEmpty) {
                    EmptyAttendanceState(monthName = currentMonthName)
                } else {
                    AttendanceBarChart(
                        attendanceData = statusList,
                        monthName = currentMonthName
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyAttendanceState(
    monthName: String,
    modifier: Modifier = Modifier
) {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
                .background(surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "[ NO ATTENDANCE FOR ${monthName.uppercase()} ]",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}

@Composable
fun AttendanceBarChart(
    attendanceData: List<AttendanceStatus>,
    monthName: String,
    modifier: Modifier = Modifier
) {
    val presentColor = MaterialTheme.colorScheme.primary
    val lateColor = MaterialTheme.colorScheme.tertiary
    val absentColor = MaterialTheme.colorScheme.error
    val gridLineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val highlightColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    val (presentDays, lateDays, absentDays) = remember(attendanceData) {
        Triple(
            attendanceData.count { it == AttendanceStatus.PRESENT },
            attendanceData.count { it == AttendanceStatus.LATE },
            attendanceData.count { it == AttendanceStatus.ABSENT }
        )
    }
    val totalDays = attendanceData.size

    var selectedDayIndex by remember { mutableStateOf<Int?>(null) }
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(attendanceData) {
        selectedDayIndex = null
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
    }

    val textMeasurer = rememberTextMeasurer()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        com.example.umarmasjid.core.ui.components.MonospaceSectionHeader(
            title = "MONTHLY ATTENDANCE",
            trailingText = monthName.uppercase(),
            trailingColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Interactive Selection Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(surfaceVariant)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (selectedDayIndex != null && selectedDayIndex in attendanceData.indices) {
                val day = selectedDayIndex!! + 1
                val status = attendanceData[selectedDayIndex!!]
                val statusColor = when (status) {
                    AttendanceStatus.PRESENT -> presentColor
                    AttendanceStatus.LATE -> lateColor
                    AttendanceStatus.ABSENT -> absentColor
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(statusColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DAY $day / ${status.name.uppercase()}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = statusColor
                    )
                }
            } else {
                Text(
                    text = "[ TAP BAR TO INSPECT ]",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        letterSpacing = 1.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = gridLineColor)

        // Pure Canvas Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            if (attendanceData.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "[ NO RECORDS ]",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            letterSpacing = 1.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(attendanceData) {
                            detectTapGestures { tapOffset ->
                                val slotWidth = size.width / attendanceData.size.toFloat()
                                val tappedIndex = (tapOffset.x / slotWidth)
                                    .toInt()
                                    .coerceIn(0, attendanceData.lastIndex)
                                selectedDayIndex = if (selectedDayIndex == tappedIndex) {
                                    null
                                } else {
                                    tappedIndex
                                }
                            }
                        }
                ) {
                    val bottomLabelAreaHeight = 28.dp.toPx()
                    val chartAreaHeight = size.height - bottomLabelAreaHeight
                    val slotWidth = size.width / totalDays

                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    val guideLevels = listOf(0.1f, 0.45f)
                    guideLevels.forEach { fraction ->
                        val y = chartAreaHeight * fraction
                        drawLine(
                            color = gridLineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = dashEffect
                        )
                    }

                    attendanceData.forEachIndexed { index, status ->
                        val isSelected = index == selectedDayIndex

                        if (isSelected) {
                            drawRoundRect(
                                color = highlightColor,
                                topLeft = Offset(index * slotWidth, 0f),
                                size = Size(slotWidth, chartAreaHeight),
                                cornerRadius = CornerRadius(0f)
                            )
                        }

                        val baseColor = when (status) {
                            AttendanceStatus.PRESENT -> presentColor
                            AttendanceStatus.LATE -> lateColor
                            AttendanceStatus.ABSENT -> absentColor
                        }

                        val targetHeightFactor = when (status) {
                            AttendanceStatus.PRESENT -> 0.90f
                            AttendanceStatus.LATE -> 0.55f
                            AttendanceStatus.ABSENT -> 0.15f
                        }

                        val barHeight = chartAreaHeight * targetHeightFactor * animationProgress.value
                        val barWidth = (slotWidth * 0.65f).coerceAtLeast(3.dp.toPx())
                        val barX = index * slotWidth + (slotWidth - barWidth) / 2f
                        val barTopY = chartAreaHeight - barHeight

                        drawRoundRect(
                            color = if (selectedDayIndex == null || isSelected) baseColor else baseColor.copy(alpha = 0.4f),
                            topLeft = Offset(barX, barTopY),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(0f)
                        )

                        val shouldShowLabel = totalDays <= 15 || index == 0 || (index + 1) % 5 == 0 || index == totalDays - 1 || isSelected

                        if (shouldShowLabel) {
                            val labelText = "${index + 1}"
                            val textLayoutResult = textMeasurer.measure(
                                text = labelText,
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) baseColor else labelTextColor
                                )
                            )

                            val textX = index * slotWidth + (slotWidth - textLayoutResult.size.width) / 2f
                            val textY = chartAreaHeight + 8.dp.toPx()

                            drawText(
                                textLayoutResult = textLayoutResult,
                                topLeft = Offset(textX, textY)
                            )
                        }
                    }

                    drawLine(
                        color = gridLineColor,
                        start = Offset(0f, chartAreaHeight),
                        end = Offset(size.width, chartAreaHeight),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = gridLineColor)

        // Summary & Legend Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
                .background(surfaceVariant),
        ) {
            Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                SummaryLegendChip(color = presentColor, label = "PRESENT", count = presentDays)
            }
            androidx.compose.material3.VerticalDivider(thickness = 1.dp, color = gridLineColor, modifier = Modifier.fillMaxHeight())
            Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                SummaryLegendChip(color = lateColor, label = "LATE", count = lateDays)
            }
            androidx.compose.material3.VerticalDivider(thickness = 1.dp, color = gridLineColor, modifier = Modifier.fillMaxHeight())
            Box(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                SummaryLegendChip(color = absentColor, label = "ABSENT", count = absentDays)
            }
        }
        HorizontalDivider(thickness = 1.dp, color = gridLineColor)
    }
}

@Composable
private fun SummaryLegendChip(
    color: Color,
    label: String,
    count: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color = color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}