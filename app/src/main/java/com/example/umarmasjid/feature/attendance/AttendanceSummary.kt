package com.example.umarmasjid.feature.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.sp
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

    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        com.example.umarmasjid.feature.components.MonospaceSectionHeader(
            title = "ATTENDANCE OVERVIEW",
            sectionIndex = "02"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .border(1.dp, outlineVariant)
        ) {
            Row(
                modifier = Modifier.weight(0.72f)
            ) {
                // TOTAL
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TOTAL", style = MaterialTheme.typography.labelSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, letterSpacing = 1.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("$totalStudents", style = MaterialTheme.typography.titleLarge.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onBackground)
                }
                
                androidx.compose.material3.VerticalDivider(thickness = 1.dp, color = outlineVariant, modifier = Modifier.padding(vertical = 12.dp))

                // P
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("P", style = MaterialTheme.typography.labelSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, letterSpacing = 1.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("$presentCount", style = MaterialTheme.typography.titleLarge.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                }

                androidx.compose.material3.VerticalDivider(thickness = 1.dp, color = outlineVariant, modifier = Modifier.padding(vertical = 12.dp))

                // A
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("A", style = MaterialTheme.typography.labelSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, letterSpacing = 1.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("$absentCount", style = MaterialTheme.typography.titleLarge.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                }

                androidx.compose.material3.VerticalDivider(thickness = 1.dp, color = outlineVariant, modifier = Modifier.padding(vertical = 12.dp))

                // L
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("L", style = MaterialTheme.typography.labelSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, letterSpacing = 1.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("$lateCount", style = MaterialTheme.typography.titleLarge.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.tertiary)
                }
            }

            androidx.compose.material3.VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            Box(
                modifier = Modifier.weight(0.28f).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                CompactArcGauge(
                    percentage = attendanceRate / 100f,
                    colors = gradientColors,
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 6.dp
                ) {
                    Text(
                        text = "$animatedRate%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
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