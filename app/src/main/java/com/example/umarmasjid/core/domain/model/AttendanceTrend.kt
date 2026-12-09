package com.example.umarmasjid.core.domain.model

data class AttendancePoint(
    val day: String,
    val percentage: Float,
)

enum class AttendancePeriod(val label: String) {
    SEVEN_DAYS("LAST 7 DAYS"),
    THIRTY_DAYS("LAST 30 DAYS"),
    THREE_MONTHS("THIS TERM"),
}