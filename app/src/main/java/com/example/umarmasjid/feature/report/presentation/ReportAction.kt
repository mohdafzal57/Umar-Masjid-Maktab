package com.example.umarmasjid.feature.report.presentation

import com.example.umarmasjid.core.model.AttendancePeriod

sealed interface ReportAction {
    data class SelectAttendancePeriod(val period: AttendancePeriod) : ReportAction
    data object LoadMoreRecentStudents : ReportAction
}