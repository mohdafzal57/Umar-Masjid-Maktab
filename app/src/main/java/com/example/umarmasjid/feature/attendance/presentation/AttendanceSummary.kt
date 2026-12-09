package com.example.umarmasjid.feature.attendance.presentation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun AttendanceSummaryCard(
    presentCount: Int,
    absentCount: Int,
    lateCount: Int,
    totalStudents: Int,
) {
    val colorScheme = MaterialTheme.colorScheme

    val attendanceRate = if (totalStudents > 0) {
        ((presentCount + lateCount) * 100f / totalStudents).toInt()
    } else {
        0
    }

    val rateColor = when {
        attendanceRate >= 85 -> colorScheme.primary
        attendanceRate >= 70 -> colorScheme.tertiary
        else -> colorScheme.error
    }

    val animatedRate by animateIntAsState(
        targetValue = attendanceRate,
        animationSpec = tween(
            durationMillis = 1500,
            easing = FastOutSlowInEasing
        ),
        label = "AttendanceRate"
    )

    val dividerColor = colorScheme.outlineVariant.copy(alpha = 0.5f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.background)
            .border(1.dp, dividerColor)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(colorScheme.primary)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "ATTENDANCE OVERVIEW",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                ),
                color = colorScheme.onSurface,
                maxLines = 1
            )
        }

        HorizontalDivider(color = dividerColor)

        // Summary statistics and gauge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(0.72f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AttendanceStat(
                    label = "TOTAL",
                    value = totalStudents,
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = dividerColor
                )

                AttendanceStat(
                    label = "P",
                    value = presentCount,
                    color = colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = dividerColor
                )

                AttendanceStat(
                    label = "A",
                    value = absentCount,
                    color = colorScheme.error,
                    modifier = Modifier.weight(1f)
                )

                VerticalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = dividerColor
                )

                AttendanceStat(
                    label = "L",
                    value = lateCount,
                    color = colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }

            VerticalDivider(
                color = dividerColor,
                modifier = Modifier.fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                CompactArcGauge(
                    percentage = attendanceRate / 100f,
                    colors = listOf(rateColor, rateColor),
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 6.dp
                ) {
                    Text(
                        text = "$animatedRate%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colorScheme.onSurface
                    )
                }
            }
        }
    }
}


@Composable
private fun AttendanceStat(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = modifier.padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

@Composable
private fun CompactArcGauge(
    percentage: Float,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 8.dp,
    centerContent: @Composable () -> Unit
) {

    val animatedSweep by animateFloatAsState(
        targetValue = 250f * percentage, animationSpec = tween(
            durationMillis = 1500, easing = FastOutSlowInEasing
        ), label = "ArcSweep"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        contentAlignment = Alignment.Center, modifier = modifier
    ) {

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {

            val strokeWidthPx = strokeWidth.toPx()
            val sizeOffset = strokeWidthPx / 2

            val arcSize = Size(
                size.width - strokeWidthPx, size.height - strokeWidthPx
            )

            drawArc(
                color = trackColor,
                startAngle = 145f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(
                    sizeOffset, sizeOffset
                ),
                size = arcSize,
                style = Stroke(
                    width = strokeWidthPx, cap = StrokeCap.Round
                )
            )

            if (animatedSweep > 0f) {

                drawArc(
                    brush = Brush.sweepGradient(colors),
                    startAngle = 145f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(
                        sizeOffset, sizeOffset
                    ),
                    size = arcSize,
                    style = Stroke(
                        width = strokeWidthPx, cap = StrokeCap.Round
                    )
                )
            }
        }

        centerContent()
    }
}