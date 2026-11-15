package com.example.umarmasjid.feature.reports

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

import com.example.umarmasjid.ui.theme.StatusColors

import com.example.umarmasjid.domain.model.AttendancePeriod
import com.example.umarmasjid.domain.model.AttendancePoint
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ------------------------------------------------------------------------
// SCREEN: ReportScreen
// ------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onNavigateBack: () -> Unit,
    viewModel: ReportViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ReportScreenContent(
        state = state,
        onNavigateBack = onNavigateBack,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReportScreenContent(
    state: ReportUiState,
    onNavigateBack: () -> Unit,
    onAction: (ReportAction) -> Unit
) {
    Scaffold(
        topBar = {
            val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            Column(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "STUDENT REPORT",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            letterSpacing = 1.5.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                ReportKPIDashboard(
                    totalStudents = state.totalStudents,
                    todayAttendance = state.todayAttendance,
                    monthlyFees = state.monthlyFeesCollected,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                AttendanceTrendChart(
                    points = state.attendanceTrend,
                    selectedPeriod = state.attendancePeriod,
                    onPeriodSelected = { onAction(ReportAction.SelectAttendancePeriod(it)) },
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                // Section Header for Students
                val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(surfaceVariant)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "04 / STUDENT ROSTER",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.6.sp
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
            }

            items(state.recentStudents) { student ->
                StudentEntryRow(
                    student = student,
                    onClick = { /* Handle student click */ }
                )
            }

            item {
                val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(surfaceVariant)
                        .clickable { onAction(ReportAction.LoadMoreRecentStudents) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "VIEW MORE",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
            }
        }
    }
}

// ------------------------------------------------------------------------
// REDESIGNED ReportKPIDashboard (Zero-Gap Hairline Canvas Dashboard)
// ------------------------------------------------------------------------
@Composable
fun ReportKPIDashboard(
    totalStudents: Int,
    todayAttendance: Int,
    monthlyFees: Double,
    modifier: Modifier = Modifier,
    sectionIndex: String = "02"
) {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Structural 1dp Hairline
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // SECTION HEADER ROW
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "$sectionIndex / KPI TELEMETRY",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp
            )
        }

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // METRICS ROW (2 Columns)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Column: Today's Attendance Gauge (Canvas)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TODAY'S ATTENDANCE",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val progress = if (totalStudents > 0) todayAttendance.toFloat() / totalStudents else 0f
                    
                    var animationTriggered by remember { mutableStateOf(false) }
                    val animatedProgress by animateFloatAsState(
                        targetValue = if (animationTriggered) progress else 0f,
                        animationSpec = tween(durationMillis = 1000),
                        label = "AttendanceGauge"
                    )

                    LaunchedEffect(progress) {
                        animationTriggered = true
                    }

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 8.dp.toPx()
                        val radius = size.minDimension / 2 - strokeWidth / 2

                        // Draw Background Track
                        drawArc(
                            color = trackColor,
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Draw Progress Arc
                        drawArc(
                            color = primaryColor,
                            startAngle = 135f,
                            sweepAngle = 270f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Draw Indicator Dot
                        if (animatedProgress > 0) {
                            val angleInDegrees = 135f + (270f * animatedProgress)
                            val angleInRadians = angleInDegrees * PI / 180f
                            val dotX = center.x + radius * cos(angleInRadians).toFloat()
                            val dotY = center.y + radius * sin(angleInRadians).toFloat()

                            drawCircle(
                                color = primaryColor,
                                radius = strokeWidth * 0.8f,
                                center = Offset(dotX, dotY)
                            )
                        }
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$todayAttendance",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ $totalStudents",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // Right Column: Monthly Fees Collected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MONTHLY FEES",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.4.sp
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "₹${"%.2f".format(Locale.US, monthlyFees)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Abstract sparkline/accent line using Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(24.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, size.height / 2)
                        lineTo(size.width * 0.2f, size.height * 0.8f)
                        lineTo(size.width * 0.4f, size.height * 0.2f)
                        lineTo(size.width * 0.6f, size.height * 0.6f)
                        lineTo(size.width * 0.8f, size.height * 0.1f)
                        lineTo(size.width, size.height / 2)
                    }

                    drawPath(
                        path = path,
                        color = primaryColor.copy(alpha = 0.4f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )

                    // Draw abstract dot at the end
                    drawCircle(
                        color = primaryColor,
                        radius = 3.dp.toPx(),
                        center = Offset(size.width, size.height / 2)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}

// ------------------------------------------------------------------------
// 2. REDESIGNED AttendanceTrendChart (Zero-Gap Hairline Architecture)
// ------------------------------------------------------------------------
@Composable
fun AttendanceTrendChart(
    points: List<AttendancePoint>,
    selectedPeriod: AttendancePeriod,
    onPeriodSelected: (AttendancePeriod) -> Unit,
    modifier: Modifier = Modifier,
    sectionIndex: String = "03",
) {
    var expanded by remember { mutableStateOf(false) }

    val avgRate = remember(points) {
        if (points.isEmpty()) 0f else points.map { it.percentage }.average().toFloat()
    }
    val peakPoint = remember(points) {
        points.maxByOrNull { it.percentage }
    }

    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Structural 1dp Hairline
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // SECTION HEADER ROW + STRUCTURAL DROPDOWN CELL
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(surfaceVariant),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Title Cell
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$sectionIndex / ATTENDANCE TREND",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp
                )
            }

            // 1dp Vertical Divider before Dropdown Trigger
            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // Right Period Selector Cell
            Box {
                Row(
                    modifier = Modifier
                        .clickable { expanded = true }
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedPeriod.label,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select Period",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Sharp Rectangular 1dp Bordered Dropdown Menu
                MaterialTheme(
                    shapes = MaterialTheme.shapes.copy(extraSmall = RoundedCornerShape(0.dp))
                ) {
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier
                            .background(surfaceVariant)
                            .border(1.dp, outlineVariant)
                    ) {
                        AttendancePeriod.entries.forEachIndexed { idx, period ->
                            val isSelected = period == selectedPeriod
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = period.label,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        letterSpacing = 1.2.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                    )
                                },
                                onClick = {
                                    onPeriodSelected(period)
                                    expanded = false
                                },
                                trailingIcon = if (isSelected) {
                                    {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                } else null
                            )
                            if (idx < AttendancePeriod.entries.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // TELEMETRY KPI STRIP (AVG & PEAK CELLS)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "AVG ATTENDANCE",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${"%.1f".format(Locale.US, avgRate)}%",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "PEAK SESSION",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.4.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (peakPoint != null) "${peakPoint.day.uppercase()} · ${peakPoint.percentage.roundToInt()}%" else "--",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // ARCHITECTURAL CANVAS PLOT
        AttendanceLineChart(
            points = points,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}

// ------------------------------------------------------------------------
// 3. REDESIGNED AttendanceLineChart (Matrix Grid + Square Technical Nodes)
// ------------------------------------------------------------------------
@Composable
fun AttendanceLineChart(
    points: List<AttendancePoint>,
    modifier: Modifier = Modifier,
) {
    val textMuted = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "[ NO TELEMETRY DATA ]",
                color = textMuted,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp
            )
        }
        return
    }

    val minPercentage = points.minOfOrNull { it.percentage } ?: 0f
    val maxPercentage = points.maxOfOrNull { it.percentage } ?: 100f

    val yMin = (minPercentage - 10f).coerceAtLeast(0f).roundToInt() / 10 * 10
    val yMax = (maxPercentage + 10f).coerceAtMost(100f).roundToInt() / 10 * 10
    val finalYMax = if (yMax == yMin) (yMin + 20).coerceAtMost(100) else yMax

    val yLabels = listOf(yMin, yMin + (finalYMax - yMin) / 2, finalYMax)
    val yRange = (finalYMax - yMin).toFloat().coerceAtLeast(1f)

    var animationTriggered by remember { mutableStateOf(false) }
    val animationProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 850),
        label = "ArtCraftChartAnim"
    )

    LaunchedEffect(points) {
        animationTriggered = true
    }

    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = TextStyle(
        color = textMuted,
        fontSize = 10.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium
    )

    val chartGridLine = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    val hairlineBorder = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val signalEmerald = MaterialTheme.colorScheme.primary
    val obsidianBg = MaterialTheme.colorScheme.background

    Canvas(modifier = modifier) {
        val yLabelWidth = 36.dp.toPx()
        val xAxisHeight = 24.dp.toPx()
        val chartLeft = yLabelWidth + 6.dp.toPx()
        val chartRight = size.width - 4.dp.toPx()
        val chartTop = 12.dp.toPx()
        val chartBottom = size.height - xAxisHeight
        val chartWidth = chartRight - chartLeft
        val chartHeight = chartBottom - chartTop

        val xStep = chartWidth / (points.size - 1).coerceAtLeast(1)

        // 1. Vertical Hairline Matrix Columns
        points.forEachIndexed { i, _ ->
            val x = chartLeft + i * xStep
            drawLine(
                color = chartGridLine,
                start = Offset(x, chartTop),
                end = Offset(x, chartBottom),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 2. Horizontal Hairline Grid & Monospace Y-Axis Labels
        yLabels.forEach { value ->
            val fraction = (value - yMin).toFloat() / yRange
            val y = chartBottom - fraction * chartHeight

            drawLine(
                color = hairlineBorder,
                start = Offset(chartLeft, y),
                end = Offset(chartRight, y),
                strokeWidth = 1.dp.toPx()
            )

            val measured = textMeasurer.measure("${value}%", axisTextStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = yLabelWidth - measured.size.width,
                    y = y - measured.size.height / 2f
                )
            )
        }

        // 3. Calculate Point Coordinates
        val coords = points.mapIndexed { i, p ->
            val x = chartLeft + i * xStep
            val fraction = (p.percentage - yMin) / yRange
            val animatedFraction = fraction * animationProgress
            val y = chartBottom - animatedFraction.coerceIn(0f, 1f) * chartHeight
            Offset(x, y)
        }

        // 4. Draw Monospace X-Axis Labels
        points.forEachIndexed { i, p ->
            val measured = textMeasurer.measure(p.day.uppercase(), axisTextStyle)
            val xOffset = when (i) {
                0 -> coords[i].x
                points.lastIndex -> coords[i].x - measured.size.width
                else -> coords[i].x - measured.size.width / 2f
            }
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(x = xOffset, y = chartBottom + 7.dp.toPx())
            )
        }

        // 5. Draw Emerald Telemetry Curve & Vertical Gradient Fill
        if (coords.size > 1) {
            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 0 until coords.size - 1) {
                    val cur = coords[i]
                    val next = coords[i + 1]
                    val cpX = cur.x + (next.x - cur.x) / 2f
                    cubicTo(cpX, cur.y, cpX, next.y, next.x, next.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coords.last().x, chartBottom)
                lineTo(coords.first().x, chartBottom)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        signalEmerald.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    startY = chartTop,
                    endY = chartBottom
                )
            )

            drawPath(
                path = linePath,
                color = signalEmerald,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter
                )
            )
        }

        // 6. Draw Square Technical Nodes (Instead of Material Circles)
        val outerNodeSize = 7.dp.toPx()
        val halfOuter = outerNodeSize / 2f
        coords.forEach { center ->
            // Obsidian inner fill
            drawRect(
                color = obsidianBg,
                topLeft = Offset(center.x - halfOuter, center.y - halfOuter),
                size = Size(outerNodeSize, outerNodeSize)
            )
            // Crisp 1.5dp Emerald square border
            drawRect(
                color = signalEmerald,
                topLeft = Offset(center.x - halfOuter, center.y - halfOuter),
                size = Size(outerNodeSize, outerNodeSize),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
    }
}

// ------------------------------------------------------------------------
// 4. REDESIGNED StudentEntryRow (Edge-to-Edge Hairline Cell Architecture)
// ------------------------------------------------------------------------
@Composable
fun StudentEntryRow(
    student: StudentSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPaid = student.feeStatus == FeeStatus.PAID

    // Using Material 3 color scheme tokens for semantic status styling
    val badgeBg = if (isPaid) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
    }

    val badgeBorder = if (isPaid) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
    }

    val badgeTextColor = if (isPaid) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(MaterialTheme.colorScheme.background)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Left Monospace Initials Cell (Fixed 56.dp square-ish chamber)
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(surfaceVariant)
                        .border(1.dp, outlineVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = student.initials.uppercase(),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 1dp Vertical Structural Hairline
            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // 2. Center Student Identity Cell
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = student.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
                Text(
                    text = "Enrolled: ${student.enrollmentDate.format(formatter)}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            }

            // 1dp Vertical Structural Hairline
            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // 3. Right Rectangular Status Tag Cell
            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .background(badgeBg)
                        .border(1.dp, badgeBorder)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isPaid) "PAID" else "PENDING",
                        color = badgeTextColor,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }

        // Bottom 1dp Structural Row Divider
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}