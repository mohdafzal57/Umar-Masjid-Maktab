package com.example.umarmasjid.feature.reports.presentation

import androidx.compose.runtime.Immutable
import com.example.umarmasjid.core.domain.model.AttendancePeriod
import com.example.umarmasjid.core.domain.model.AttendancePoint
import java.time.LocalDate

@Immutable
data class ReportUiState(
    val attendanceTrend: List<AttendancePoint> = emptyList(),
    val attendancePeriod: AttendancePeriod = AttendancePeriod.SEVEN_DAYS,
    val recentStudents: List<StudentSummary> = emptyList(),
    val totalStudents: Int = 0,
    val todayAttendance: Int = 0,
    val monthlyFeesCollected: Double = 0.0,
    val recentStudentsLimit: Int = 5,
    val isLoading: Boolean = false,
)

@Immutable
data class StudentSummary(
    val id: String,
    val initials: String,
    val name: String,
    val enrollmentDate: LocalDate,
    val feeStatus: FeeStatus,
)

enum class FeeStatus { PAID, PENDING }