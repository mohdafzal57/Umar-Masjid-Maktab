package com.example.umarmasjid.feature.attendance.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AttendanceStatus(val color: Color) {
    PRESENT(Color(0xFF22C55E)), // Green
    ABSENT(Color(0xFFEF4444)), // Red
    LATE(Color(0xFFF59E0B)), // Orange
    UNMARKED(Color.Transparent)
}


@Composable
fun AttendanceTopBar(
    currentDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    dateStatuses: Map<LocalDate, AttendanceStatus> = emptyMap(),
) {
    var showCalendar by remember { mutableStateOf(false) }

    val canGoNext = currentDate.isBefore(LocalDate.now())

    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = "ATTENDANCE",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                letterSpacing = 1.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreviousDateAction(
                    onClick = {
                        onDateChange(currentDate.minusDays(1))
                    },
                )

                DatePickerAction(
                    date = currentDate,
                    onClick = {
                        showCalendar = true
                    },
                )

                NextDateAction(
                    enabled = canGoNext,
                    onClick = {
                        onDateChange(currentDate.plusDays(1))
                    },
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )

    if (showCalendar) {
        CalendarPopover(
            currentDate = currentDate,
            onDateSelected = { date ->
                onDateChange(date)
                showCalendar = false
            },
            onDismissRequest = {
                showCalendar = false
            },
            dateStatuses = dateStatuses,
        )
    }
}

// -----------------------------------------------------------------------------
// Previous Date Action
// -----------------------------------------------------------------------------

@Composable
private fun PreviousDateAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DateStepperAction(
        modifier = modifier,
        icon = Icons.Default.ChevronLeft,
        contentDescription = "Previous day",
        onClick = onClick,
    )
}

// -----------------------------------------------------------------------------
// Next Date Action
// -----------------------------------------------------------------------------

@Composable
private fun NextDateAction(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DateStepperAction(
        modifier = modifier,
        icon = Icons.Default.ChevronRight,
        contentDescription = "Next day",
        enabled = enabled,
        onClick = onClick,
    )
}

// -----------------------------------------------------------------------------
// Shared Navigation Action
// -----------------------------------------------------------------------------

@Composable
private fun DateStepperAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(36.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface.copy(
                alpha = if (enabled) 1f else 0.3f,
            ),
        )
    }
}

// -----------------------------------------------------------------------------
// Date Picker Action
// -----------------------------------------------------------------------------

@Composable
private fun DatePickerAction(
    date: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(36.dp)
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.background,
        shape = RectangleShape,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = "Select date",
                modifier = Modifier.size(15.dp),
                tint = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.width(5.dp))

            Text(
                text = date.format(
                    DateTimeFormatter.ofPattern("MMM dd", Locale.US)
                ).uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

// -----------------------------------------------------------------------------
// Calendar Popover
// -----------------------------------------------------------------------------

@Composable
private fun CalendarPopover(
    currentDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit,
    dateStatuses: Map<LocalDate, AttendanceStatus>,
) {
    var displayMonth by remember(currentDate) {
        mutableStateOf(YearMonth.from(currentDate))
    }

    var selectedDate by remember(currentDate) {
        mutableStateOf(currentDate)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
            ) {
                // Month navigation

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            displayMonth = displayMonth.minusMonths(1)
                        },
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous month",
                        )
                    }

                    Text(
                        text = displayMonth.format(
                            DateTimeFormatter.ofPattern("MMMM yyyy")
                                .withLocale(Locale.ENGLISH)
                        ).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    IconButton(
                        onClick = {
                            displayMonth = displayMonth.plusMonths(1)
                        },
                        enabled = displayMonth.isBefore(
                            YearMonth.from(LocalDate.now())
                        ),
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next month",
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Weekdays

                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Calendar grid

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                        )
                        .background(
                            MaterialTheme.colorScheme.outlineVariant,
                        ),
                ) {
                    val firstDayOfWeek =
                        displayMonth.atDay(1).dayOfWeek.value

                    val daysInMonth = displayMonth.lengthOfMonth()
                    val totalCells = firstDayOfWeek - 1 + daysInMonth
                    val rows = (totalCells + 6) / 7

                    var currentDay = 1

                    repeat(rows) { row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            repeat(7) { col ->
                                val cellIndex = row * 7 + col

                                val isCurrentMonth =
                                    cellIndex >= firstDayOfWeek - 1 &&
                                            currentDay <= daysInMonth

                                val day = if (isCurrentMonth) {
                                    currentDay++
                                } else {
                                    null
                                }

                                val date = day?.let {
                                    displayMonth.atDay(it)
                                }

                                val isSelected = date == selectedDate
                                val isFutureDate =
                                    date?.isAfter(LocalDate.now()) == true

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(
                                            end = if (col < 6) 1.dp else 0.dp,
                                            bottom = if (row < rows - 1) 1.dp else 0.dp,
                                        )
                                        .background(
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh
                                            }
                                        )
                                        .then(
                                            if (date != null && !isFutureDate) {
                                                Modifier.clickable {
                                                    selectedDate = date
                                                }
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (date != null) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = when {
                                                    isSelected ->
                                                        MaterialTheme.colorScheme.onPrimary

                                                    isFutureDate ->
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                            alpha = 0.38f
                                                        )

                                                    else ->
                                                        MaterialTheme.colorScheme.onSurface
                                                },
                                            )

                                            Spacer(Modifier.height(2.dp))

                                            val status = dateStatuses[date]
                                                ?: AttendanceStatus.UNMARKED

                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            status.color == Color.Transparent ->
                                                                Color.Transparent

                                                            isSelected ->
                                                                MaterialTheme.colorScheme.onPrimary

                                                            else -> status.color
                                                        }
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Calendar actions

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val today = LocalDate.now()
                            selectedDate = today
                            displayMonth = YearMonth.from(today)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Text(
                            "JUMP TO TODAY",
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Button(
                        onClick = {
                            onDateSelected(selectedDate)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) {
                        Text(
                            "APPLY",
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}



/*

@Composable
fun AttendanceTopBar(
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = "ATTENDANCE",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 16.sp,
                letterSpacing = 1.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface,
        ),
    )
}

@Composable
fun AttendanceDateStepper(
    currentDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    dateStatuses: Map<LocalDate, AttendanceStatus> = emptyMap()
) {
    var showPopover by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val borderColor = colorScheme.outlineVariant.copy(alpha = 0.55f)
    val contentColor = colorScheme.onBackground
    val accentColor = Color(0xFF00C853)

    val canGoNext = currentDate.isBefore(LocalDate.now())

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colorScheme.background)
    ) {
        Surface(
            color = colorScheme.background,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .width(210.dp)
                    .height(40.dp)
                    .border(1.dp, borderColor, RectangleShape),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous button
                DateStepperButton(
                    icon = Icons.Default.ChevronLeft,
                    contentDescription = "Previous day",
                    onClick = { onDateChange(currentDate.minusDays(1)) },
                    borderColor = borderColor
                )

                VerticalDivider(
                    thickness = 1.dp,
                    color = borderColor
                )

                // Date section
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { showPopover = true },
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = "Select date",
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = currentDate.format(
                                DateTimeFormatter.ofPattern(
                                    "MMM dd, yyyy",
                                    Locale.US
                                )
                            ).uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(accentColor)
                            .align(Alignment.BottomCenter)
                    )
                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = borderColor
                )

                // Next button
                DateStepperButton(
                    icon = Icons.Default.ChevronRight,
                    contentDescription = "Next day",
                    enabled = canGoNext,
                    onClick = { onDateChange(currentDate.plusDays(1)) },
                    borderColor = borderColor
                )
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = borderColor
        )

        if (showPopover) {
            CalendarPopover(
                currentDate = currentDate,
                onDateSelected = {
                    onDateChange(it)
                    showPopover = false
                },
                onDismissRequest = {
                    showPopover = false
                },
                dateStatuses = dateStatuses
            )
        }
    }
}


@Composable
private fun DateStepperButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    borderColor: Color,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .width(32.dp)
            .fillMaxHeight()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onBackground.copy(
                alpha = if (enabled) 1f else 0.3f
            ),
            modifier = Modifier.size(20.dp)
        )
    }
}


@Composable
private fun CalendarPopover(
    currentDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismissRequest: () -> Unit,
    dateStatuses: Map<LocalDate, AttendanceStatus>
) {
    var displayMonth by remember { mutableStateOf(YearMonth.from(currentDate)) }
    var selectedDate by remember { mutableStateOf(currentDate) }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month")
                    }
                    Text(
                        text = displayMonth.format(
                            DateTimeFormatter.ofPattern("MMMM yyyy").withLocale(Locale.ENGLISH)
                        ).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { displayMonth = displayMonth.plusMonths(1) },
                        enabled = displayMonth.isBefore(YearMonth.from(LocalDate.now()))
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next Month")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Days of week
                Row(modifier = Modifier.fillMaxWidth()) {
                    val days = listOf("M", "T", "W", "T", "F", "S", "S")
                    days.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Swiss-grid Calendar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                ) {
                    val firstDayOfWeek =
                        displayMonth.atDay(1).dayOfWeek.value // 1 (Monday) to 7 (Sunday)
                    val daysInMonth = displayMonth.lengthOfMonth()

                    var currentDay = 1
                    val totalCells = (firstDayOfWeek - 1) + daysInMonth
                    val rows = kotlin.math.ceil(totalCells / 7.0).toInt()

                    for (row in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val isCurrentMonth =
                                    cellIndex >= (firstDayOfWeek - 1) && currentDay <= daysInMonth
                                val day = if (isCurrentMonth) currentDay++ else null
                                val date = day?.let { displayMonth.atDay(it) }

                                val isSelected = date == selectedDate
                                val isFutureDate = date?.isAfter(LocalDate.now()) == true
                                val cellBackground = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(
                                            end = if (col < 6) 1.dp else 0.dp,
                                            bottom = if (row < rows - 1) 1.dp else 0.dp
                                        )
                                        .background(cellBackground)
                                        .then(
                                            if (date != null && !isFutureDate) {
                                                Modifier.clickable { selectedDate = date }
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (date != null) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else if (isFutureDate) MaterialTheme.colorScheme.onSurface.copy(
                                                    alpha = 0.38f
                                                ) else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            val status =
                                                dateStatuses[date] ?: AttendanceStatus.UNMARKED
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (status.color != Color.Transparent) {
                                                            if (isSelected) MaterialTheme.colorScheme.onPrimary else status.color
                                                        } else {
                                                            Color.Transparent
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val today = LocalDate.now()
                            selectedDate = today
                            displayMonth = YearMonth.from(today)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("JUMP TO TODAY", color = MaterialTheme.colorScheme.onSurface)
                    }

                    Button(
                        onClick = { onDateSelected(selectedDate) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("APPLY", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
fun AttendanceDateStepperPreview() {
    com.example.umarmasjid.core.designsystem.theme.UmarMasjidTheme(darkTheme = true) {
        AttendanceDateStepper(
            currentDate = LocalDate.now(),
            onDateChange = {}
        )
    }
}

@Preview(
    name = "Attendance Date Stepper - Light",
    showBackground = true,
    widthDp = 400
)
@Composable
private fun AttendanceDateStepperLightPreview() {
    UmarMasjidTheme(
        darkTheme = false,
        dynamicColor = false
    ) {
        AttendanceDateStepper(
            currentDate = LocalDate.of(2026, 11, 23),
            onDateChange = {},
            dateStatuses = emptyMap()
        )
    }
}

@Preview(
    name = "Top App Bar - Dark",
    showBackground = true,
    widthDp = 400
)
@Composable
private fun TopAppBarDarkPreview() {
    UmarMasjidTheme(
        darkTheme = true,
        dynamicColor = false
    ) {
        AttendanceTopBar( )
    }
}*/
