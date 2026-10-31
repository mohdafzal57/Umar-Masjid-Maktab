package com.example.umarmasjid.domain.usecase.reports

import com.example.umarmasjid.domain.model.AttendancePeriod
import com.example.umarmasjid.domain.model.AttendancePoint
import com.example.umarmasjid.repository.HomeDashboardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

class ObserveReportDataUseCase @Inject constructor(
    private val repository: HomeDashboardRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(period: Flow<AttendancePeriod>): Flow<ReportData> {
        val pendingStudents = repository.getStudentsWithPendingFees()

        val recentStudents = combine(
            repository.getRecentStudents(),
            pendingStudents,
        ) { recent, pending ->
            val pendingIds = pending.map { it.id }.toSet()
            recent.map { student ->
                StudentSummaryData(
                    id = student.id,
                    name = student.name,
                    isFeePending = student.id in pendingIds,
                )
            }
        }

        val attendanceTrend = period.flatMapLatest { selectedPeriod ->
            repository.getAttendanceTrend(selectedPeriod)
        }

        return combine(recentStudents, attendanceTrend) { students, trend ->
            ReportData(
                recentStudents = students,
                attendanceTrend = trend,
            )
        }
    }
}

data class ReportData(
    val recentStudents: List<StudentSummaryData>,
    val attendanceTrend: List<AttendancePoint>,
)

data class StudentSummaryData(
    val id: String,
    val name: String,
    val isFeePending: Boolean,
)