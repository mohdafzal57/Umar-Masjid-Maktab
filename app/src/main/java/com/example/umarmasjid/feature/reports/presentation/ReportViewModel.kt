package com.example.umarmasjid.feature.reports.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.domain.model.AttendancePeriod
import com.example.umarmasjid.feature.reports.domain.ObserveReportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    observeReportData: ObserveReportDataUseCase
) : ViewModel() {

    private val attendancePeriod = MutableStateFlow(AttendancePeriod.SEVEN_DAYS)
    private val recentStudentsLimit = MutableStateFlow(5)

    private val reportData = observeReportData(attendancePeriod, recentStudentsLimit)

    val uiState: StateFlow<ReportUiState> = combine(
        reportData,
        attendancePeriod,
        recentStudentsLimit
    ) { data, period, limit ->
        ReportUiState(
            attendanceTrend = data.attendanceTrend,
            attendancePeriod = period,
            totalStudents = data.totalStudents,
            todayAttendance = data.todayAttendance,
            monthlyFeesCollected = data.monthlyFeesCollected,
            recentStudentsLimit = limit,
            recentStudents = data.recentStudents.map { student ->
                StudentSummary(
                    id = student.id,
                    initials = student.name.initials(),
                    name = student.name,
                    enrollmentDate = student.enrollmentDate,
                    feeStatus = if (student.isFeePending) FeeStatus.PENDING else FeeStatus.PAID
                )
            },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportUiState(isLoading = true)
    )

    fun onAction(action: ReportAction) {
        when (action) {
            is ReportAction.SelectAttendancePeriod -> attendancePeriod.update { action.period }
            is ReportAction.LoadMoreRecentStudents -> recentStudentsLimit.update { it + 5 }
        }
    }

    private fun String.initials(): String =
        split(" ")
            .filter(String::isNotBlank)
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
}
