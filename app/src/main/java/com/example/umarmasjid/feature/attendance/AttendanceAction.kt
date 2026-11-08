package com.example.umarmasjid.feature.attendance

import com.example.umarmasjid.data.local_database.model.StudentAttendance

sealed interface AttendanceAction {
    data class MarkPresent(val student: StudentAttendance) : AttendanceAction
    data class MarkLate(val student: StudentAttendance) : AttendanceAction
    data class MarkAbsent(val student: StudentAttendance) : AttendanceAction
    data object MarkAllPresent : AttendanceAction
    data object ResetAll : AttendanceAction
}