package com.example.umarmasjid.core.data.repository

import com.example.umarmasjid.core.data.local_database.dao.AttendanceDao
import com.example.umarmasjid.core.data.local_database.dao.PaymentDao
import com.example.umarmasjid.core.data.local_database.dao.StudentDao
import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.core.domain.model.AttendancePeriod
import com.example.umarmasjid.core.domain.repository.DashboardRepository
import com.example.umarmasjid.core.domain.model.AttendancePoint
import com.example.umarmasjid.core.common.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeDashboardRepository @Inject constructor(
    private val studentDao: StudentDao,
    private val attendanceDao: AttendanceDao,
    private val paymentDao: PaymentDao
) : DashboardRepository {

    private val startOfTheMonth = DateUtils.getCurrentMonthRange().first
    private val startOfNextMonth = DateUtils.getCurrentMonthRange().second

    override fun getTotalStudents(): Flow<Int> {
        return studentDao.getStudentCount()
    }

    override fun getRecentStudents(limit: Int): Flow<List<StudentEntity>> =
        studentDao.getRecentStudents(limit = limit)

    override fun getStudentsWithPendingFees(): Flow<List<StudentEntity>> {
        return studentDao.getStudentsWhoNotPaid(startOfTheMonth, startOfNextMonth)
    }

    override fun getTodayAttendance(): Flow<Int> {
        return attendanceDao.getPresentCount(LocalDate.now())
    }

    override fun getAttendanceTrend(period: AttendancePeriod): Flow<List<AttendancePoint>> {
        val ranges = period.dateRanges()

        // Create a list of Flows for each period range
        val pointFlows = ranges.map { range ->
            attendanceDao.getAttendancePercentageForRange(range.start, range.endExclusive)
                .map { percentage ->
                    AttendancePoint(
                        day = range.label,
                        percentage = percentage ?: 0f // Default to 0 if no data
                    )
                }
        }

        // Combine them all into a single Flow<List<AttendancePoint>>
        return combine(pointFlows) { it.toList() }
    }

    override fun getMonthlyFeesCollected(): Flow<Double> {
        return paymentDao.getMonthlyPaymentTotal(startOfTheMonth, startOfNextMonth)
            .map { it ?: 0.0 }
    }

    private data class PeriodRange(
        val label: String,
        val start: LocalDate,
        val endExclusive: LocalDate
    )

    private fun AttendancePeriod.dateRanges(): List<PeriodRange> {
        val today = LocalDate.now()
        return when (this) {
            AttendancePeriod.SEVEN_DAYS -> (6 downTo 0).map { daysAgo ->
                val date = today.minusDays(daysAgo.toLong())
                PeriodRange(
                    label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    start = date,
                    endExclusive = date.plusDays(1)
                )
            }

            AttendancePeriod.THIRTY_DAYS -> (3 downTo 0).map { weeksAgo ->
                val weekStart = today.minusWeeks(weeksAgo.toLong()).with(DayOfWeek.MONDAY)
                PeriodRange(
                    label = "W${4 - weeksAgo}",
                    start = weekStart,
                    endExclusive = weekStart.plusWeeks(1)
                )
            }

            AttendancePeriod.THREE_MONTHS -> (2 downTo 0).map { monthsAgo ->
                val month = today.minusMonths(monthsAgo.toLong())
                val monthStart = month.withDayOfMonth(1)
                PeriodRange(
                    label = month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                    start = monthStart,
                    endExclusive = monthStart.plusMonths(1)
                )
            }
        }
    }
}