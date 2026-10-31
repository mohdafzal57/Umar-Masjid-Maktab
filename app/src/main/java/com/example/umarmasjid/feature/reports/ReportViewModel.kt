package com.example.umarmasjid.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.domain.model.AttendancePeriod
import com.example.umarmasjid.domain.usecase.reports.ObserveReportDataUseCase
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

    private val reportData = observeReportData(attendancePeriod)

    val state: StateFlow<ReportUiState> = combine(
        reportData,
        attendancePeriod
    ) { data, period ->
        ReportUiState(
            attendanceTrend = data.attendanceTrend,
            attendancePeriod = period,
            recentStudents = data.recentStudents.map { student ->
                StudentSummary(
                    id = student.id,
                    initials = student.name.initials(),
                    name = student.name,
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
        }
    }

    private fun String.initials(): String =
        split(" ")
            .filter(String::isNotBlank)
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
}
