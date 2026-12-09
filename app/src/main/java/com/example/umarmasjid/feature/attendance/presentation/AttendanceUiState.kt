package com.example.umarmasjid.feature.attendance.presentation

import com.example.umarmasjid.core.data.local_database.model.StudentAttendance
import java.time.LocalDate

sealed class AttendanceUiState {
    data object Loading: AttendanceUiState()
    data class Success(val students: List<StudentAttendance>, val date: LocalDate): AttendanceUiState()
}