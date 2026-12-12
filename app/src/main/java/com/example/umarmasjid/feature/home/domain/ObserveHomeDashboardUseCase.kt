package com.example.umarmasjid.feature.home.domain

import com.example.umarmasjid.core.domain.repository.DashboardRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveHomeDashboardUseCase @Inject constructor(
    private val repository: DashboardRepository,
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<HomeDashboardData> {
        val pendingStudents = repository.getStudentsWithPendingFees()

        val stats = combine(
            repository.getTotalStudents(),
            repository.getTodayAttendance(),
            repository.getMonthlyFeesCollected(),
            pendingStudents,
        ) { total, present, feesCollected, pending ->
            HomeDashboardStats(
                totalStudents = total,
                presentToday = present,
                attendanceRate = if (total > 0) present.toFloat() / total else 0f,
                feesCollected = feesCollected,
                pendingFees = pending.size * AVERAGE_MONTHLY_FEE,
                pendingStudentsCount = pending.size,
            )
        }

        return stats.map { dashboardStats ->
            HomeDashboardData(
                stats = dashboardStats
            )
        }
    }

    private companion object {
        // Todo: User will set this
        const val AVERAGE_MONTHLY_FEE = 200.0
    }
}

data class HomeDashboardData(
    val stats: HomeDashboardStats
)

data class HomeDashboardStats(
    val totalStudents: Int,
    val presentToday: Int,
    val attendanceRate: Float,
    val feesCollected: Double,
    val pendingFees: Double,
    val pendingStudentsCount: Int,
)

data class StudentSummaryData(
    val id: String,
    val name: String,
    val isFeePending: Boolean,
)
