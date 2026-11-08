package com.example.umarmasjid.feature.attendance

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AttendanceSummaryCard(
    presentCount: Int, absentCount: Int, lateCount: Int, totalStudents: Int
) {

    /*
     * Attendance percentage is based on students who are
     * PRESENT or LATE.
     *
     * If you want LATE to be counted as absent instead,
     * change this calculation accordingly.
     */
    val attendanceRate = remember(
        presentCount, lateCount, totalStudents
    ) {
        if (totalStudents > 0) {
            (((presentCount + lateCount).toFloat() / totalStudents) * 100).toInt()
        } else {
            0
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error

    val gradientColors = remember(attendanceRate, primaryColor, tertiaryColor, errorColor) {
        when {
            attendanceRate >= 85 -> listOf(primaryColor, primaryColor)
            attendanceRate >= 70 -> listOf(tertiaryColor, tertiaryColor)
            else -> listOf(errorColor, errorColor)
        }
    }

    val animatedRate by animateIntAsState(
        targetValue = attendanceRate, animationSpec = tween(
            durationMillis = 1500, easing = FastOutSlowInEasing
        ), label = "RateTicker"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Column {

                    Text(
                        text = "Today's Attendance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Total Enrolled: $totalStudents",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CompactStatPill(
                        count = presentCount,
                        color = MaterialTheme.colorScheme.primary,
                        icon = Icons.Rounded.CheckCircle
                    )

                    CompactStatPill(
                        count = absentCount,
                        color = MaterialTheme.colorScheme.error,
                        icon = Icons.Rounded.Cancel
                    )

                    CompactStatPill(
                        count = lateCount,
                        color = MaterialTheme.colorScheme.tertiary,
                        icon = Icons.Default.RadioButtonUnchecked
                    )
                }
            }

            CompactArcGauge(
                percentage = attendanceRate / 100f,
                colors = gradientColors,
                modifier = Modifier.size(72.dp),
                strokeWidth = 8.dp
            ) {
                Text(
                    text = "$animatedRate%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}


@Composable
private fun CompactStatPill(
    count: Int, color: Color, icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )

        Spacer(
            modifier = Modifier.width(4.dp)
        )

        Text(
            text = "$count",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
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
        targetValue = 240f * percentage, animationSpec = tween(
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
                startAngle = 150f,
                sweepAngle = 240f,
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
                    startAngle = 150f,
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