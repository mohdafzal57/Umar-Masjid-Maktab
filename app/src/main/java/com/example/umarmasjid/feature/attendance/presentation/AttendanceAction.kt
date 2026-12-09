package com.example.umarmasjid.feature.attendance.presentation

import com.example.umarmasjid.core.data.local_database.model.StudentAttendance
import java.time.LocalDate

sealed interface AttendanceAction {
    data class MarkPresent(val student: StudentAttendance) : AttendanceAction
    data class MarkLate(val student: StudentAttendance) : AttendanceAction
    data class MarkAbsent(val student: StudentAttendance) : AttendanceAction
    data class ChangeDate(val date: LocalDate) : AttendanceAction
    data object MarkAllPresent : AttendanceAction
    data object ResetAll : AttendanceAction
}