package com.example.umarmasjid.feature.attendance

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.umarmasjid.data.local_database.model.AttendanceStatus
import com.example.umarmasjid.data.local_database.model.StudentAttendance
import com.example.umarmasjid.feature.components.TopLevelTopAppBar
import com.example.umarmasjid.ui.theme.LocalIsDarkTheme
import com.example.umarmasjid.ui.theme.UmarMasjidTheme


@Composable
fun AttendanceScreen(
    uiState: AttendanceUiState,
    onEvent: (AttendanceAction) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {

        AttendanceUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is AttendanceUiState.Success -> {

            val students = uiState.students

            val presentCount = students.count {
                it.status == AttendanceStatus.PRESENT
            }

            val absentCount = students.count {
                it.status == AttendanceStatus.ABSENT
            }

            val lateCount = students.count {
                it.status == AttendanceStatus.LATE
            }

            val totalStudents = students.size

            Scaffold(
                topBar = {
                    TopLevelTopAppBar(
                        title = "Attendance"
                    )
                }) { padding ->

                LazyColumn(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        com.example.umarmasjid.feature.attendance.components.AttendanceDateStepper(
                            currentDate = uiState.date,
                            onDateChange = { date ->
                                onEvent(AttendanceAction.ChangeDate(date))
                            }
                        )
                    }

                    item {
                        AttendanceSummaryCard(
                            presentCount = presentCount,
                            absentCount = absentCount,
                            lateCount = lateCount,
                            totalStudents = totalStudents
                        )
                    }

                    if (students.isEmpty()) {

                        item {
                            EmptyAttendanceState()
                        }

                    } else {
                        item {
                            com.example.umarmasjid.feature.components.MonospaceSectionHeader(
                                title = "STUDENT ATTENDANCE",
                                sectionIndex = "03"
                            )
                        }
                        items(
                            items = students,
                            key = { it.studentId },
                            contentType = { "student_attendance" }
                        ) { studentAttendance ->
                            SwissStudentAttendanceCard(
                                student = studentAttendance,
                                onPresentClick = {
                                    onEvent(AttendanceAction.MarkPresent(studentAttendance))
                                },
                                onLateClick = {
                                    onEvent(AttendanceAction.MarkLate(studentAttendance))
                                },
                                onAbsentClick = {
                                    onEvent(AttendanceAction.MarkAbsent(studentAttendance))
                                }
                            )
                        }                    }

                    item {
                        Spacer(
                            modifier = Modifier.height(80.dp)
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun EmptyAttendanceState() {

    Card(
        modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ), shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                imageVector = Icons.Default.Group,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "No students enrolled",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Add students first to start taking attendance",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

internal object WarningColors {
    val containerLight = Color(0xFFFFF4DF)
    val contentLight = Color(0xFF85530D)

    val containerDark = Color(0xFF493719)
    val contentDark = Color(0xFFFFD28A)
}

@Composable
fun SwissStudentAttendanceCard(
    student: StudentAttendance,
    onPresentClick: () -> Unit,
    onLateClick: () -> Unit,
    onAbsentClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = LocalIsDarkTheme.current
    val isMarked = student.status != null

    val (accentColor, containerColor, contentColor, statusLabel) =
        when (student.status) {
            AttendanceStatus.PRESENT -> Quadruple(
                colorScheme.primary,
                colorScheme.primaryContainer,
                colorScheme.onPrimaryContainer,
                "PRESENT"
            )

            AttendanceStatus.LATE -> Quadruple(
                if (isDark) WarningColors.contentDark else WarningColors.contentLight,
                if (isDark) WarningColors.containerDark else WarningColors.containerLight,
                if (isDark) WarningColors.contentDark else WarningColors.contentLight,
                "LATE"
            )

            AttendanceStatus.ABSENT -> Quadruple(
                colorScheme.error,
                colorScheme.errorContainer,
                colorScheme.onErrorContainer,
                "ABSENT"
            )

            null -> Quadruple(
                colorScheme.outlineVariant,
                colorScheme.surfaceVariant,
                colorScheme.onSurfaceVariant,
                "UNMARKED"
            )
        }

    val initials = remember(student.name) {
        student.name.trim()
            .split("\\s+".toRegex())
            .mapNotNull { it.firstOrNull() }
            .take(2)
            .joinToString("")
            .uppercase()
            .ifEmpty { "?" }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RectangleShape,
        color = colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isMarked) accentColor.copy(alpha = 0.35f)
            else colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = RectangleShape,
                    color = if (isMarked) containerColor
                    else colorScheme.surfaceContainerHighest,
                    border = BorderStroke(
                        1.dp,
                        if (isMarked) accentColor.copy(alpha = 0.35f)
                        else colorScheme.outlineVariant
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = contentColor
                        )
                    }
                }
            }

            androidx.compose.material3.VerticalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxHeight()
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    color = accentColor,
                    letterSpacing = 0.5.sp
                )
            }

            androidx.compose.material3.VerticalDivider(
                thickness = 1.dp,
                color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SwissStatusButton(
                        label = "P",
                        isSelected = student.status == AttendanceStatus.PRESENT,
                        activeColor = colorScheme.primaryContainer,
                        activeContentColor = colorScheme.onPrimaryContainer,
                        onClick = onPresentClick
                    )

                    SwissStatusButton(
                        label = "L",
                        isSelected = student.status == AttendanceStatus.LATE,
                        activeColor = if (isDark) WarningColors.containerDark
                        else WarningColors.containerLight,
                        activeContentColor = if (isDark) WarningColors.contentDark
                        else WarningColors.contentLight,
                        onClick = onLateClick
                    )

                    SwissStatusButton(
                        label = "A",
                        isSelected = student.status == AttendanceStatus.ABSENT,
                        activeColor = colorScheme.errorContainer,
                        activeContentColor = colorScheme.onErrorContainer,
                        onClick = onAbsentClick
                    )
                }
            }
        }
    }
}

private data class Quadruple(
    val first: Color,
    val second: Color,
    val third: Color,
    val fourth: String
)

@Composable
fun SwissStatusButton(
    modifier: Modifier = Modifier,
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    activeContentColor: Color,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    val backgroundColor =
        if (isSelected) activeColor else Color.Transparent

    val contentColor =
        if (isSelected) activeContentColor
        else colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .size(38.dp),
        shape = RectangleShape,
        color = backgroundColor,
        border = BorderStroke(
            1.dp,
            if (isSelected) activeColor
            else colorScheme.outlineVariant
        ),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = contentColor
            )
        }
    }
}

@Preview(
    name = "Student Attendance Card",
    showBackground = true,
    backgroundColor = 0xFF101510
)
@Composable
private fun ModernStudentAttendanceCardPreview() {
    UmarMasjidTheme() {
        SwissStudentAttendanceCard(
            modifier = Modifier.padding(16.dp),
            student = StudentAttendance(
                studentId = "1",
                name = "Mohd Irfan",
                status = null
            ),
            onPresentClick = {},
            onLateClick = {},
            onAbsentClick = {},
        )
    }
}
