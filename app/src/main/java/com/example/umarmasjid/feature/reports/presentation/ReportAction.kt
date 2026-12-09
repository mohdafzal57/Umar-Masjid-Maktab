package com.example.umarmasjid.feature.reports.presentation

import com.example.umarmasjid.core.domain.model.AttendancePeriod

sealed interface ReportAction {
    data class SelectAttendancePeriod(val period: AttendancePeriod) : ReportAction
    data object LoadMoreRecentStudents : ReportAction
}