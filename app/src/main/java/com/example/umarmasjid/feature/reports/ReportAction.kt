package com.example.umarmasjid.feature.reports

import com.example.umarmasjid.domain.model.AttendancePeriod

sealed interface ReportAction {
    data class SelectAttendancePeriod(val period: AttendancePeriod) : ReportAction
    data object LoadMoreRecentStudents : ReportAction
}