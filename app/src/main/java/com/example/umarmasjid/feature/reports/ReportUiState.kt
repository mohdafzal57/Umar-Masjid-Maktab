package com.example.umarmasjid.feature.reports

import androidx.compose.runtime.Immutable
import com.example.umarmasjid.domain.model.AttendancePeriod
import com.example.umarmasjid.domain.model.AttendancePoint

@Immutable
data class ReportUiState(
    val attendanceTrend: List<AttendancePoint> = emptyList(),
    val attendancePeriod: AttendancePeriod = AttendancePeriod.SEVEN_DAYS,
    val recentStudents: List<StudentSummary> = emptyList(),
    val isLoading: Boolean = false,
)

@Immutable
data class StudentSummary(
    val id: String,
    val initials: String,
    val name: String,
    val feeStatus: FeeStatus,
)

enum class FeeStatus { PAID, PENDING }