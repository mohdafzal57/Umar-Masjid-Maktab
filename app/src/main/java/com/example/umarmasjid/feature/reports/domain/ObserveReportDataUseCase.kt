package com.example.umarmasjid.feature.reports.domain

import com.example.umarmasjid.core.domain.model.AttendancePeriod
import com.example.umarmasjid.core.domain.model.AttendancePoint
import com.example.umarmasjid.core.domain.repository.DashboardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import java.time.LocalDate
import javax.inject.Inject

class ObserveReportDataUseCase @Inject constructor(
    private val repository: DashboardRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(period: Flow<AttendancePeriod>, limit: Flow<Int>): Flow<ReportData> {
        val pendingStudents = repository.getStudentsWithPendingFees()

        // When limit changes from 5 to 10,
        // it cancels the previous Room query collection and switches to the new query.
        val recentStudentsFlow = limit.flatMapLatest { value ->
            repository.getRecentStudents(value)
        }

        val recentStudents = combine(
            recentStudentsFlow,
            pendingStudents,
        ) { recent, pending ->
            val pendingIds = pending.map { it.id }.toSet()
            recent.map { student ->
                StudentSummaryData(
                    id = student.id,
                    name = student.name,
                    isFeePending = student.id in pendingIds,
                    enrollmentDate = student.enrollmentDate
                )
            }
        }

        val attendanceTrend = period.flatMapLatest { selectedPeriod ->
            repository.getAttendanceTrend(selectedPeriod)
        }

        val totalStudents = repository.getTotalStudents()
        val todayAttendance = repository.getTodayAttendance()
        val monthlyFees = repository.getMonthlyFeesCollected()

        return combine(
            recentStudents,
            attendanceTrend,
            totalStudents,
            todayAttendance,
            monthlyFees
        ) { students, trend, total, attendance, fees ->
            ReportData(
                recentStudents = students,
                attendanceTrend = trend,
                totalStudents = total,
                todayAttendance = attendance,
                monthlyFeesCollected = fees
            )
        }
    }
}

data class ReportData(
    val recentStudents: List<StudentSummaryData>,
    val attendanceTrend: List<AttendancePoint>,
    val totalStudents: Int,
    val todayAttendance: Int,
    val monthlyFeesCollected: Double,
)

data class StudentSummaryData(
    val id: String,
    val name: String,
    val isFeePending: Boolean,
    val enrollmentDate: LocalDate
)