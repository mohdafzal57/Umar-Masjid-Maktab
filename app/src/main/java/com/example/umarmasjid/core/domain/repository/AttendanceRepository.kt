package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.data.local_database.model.AttendanceEntity
import com.example.umarmasjid.core.data.local_database.model.StudentAttendance
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface AttendanceRepository {
    fun getStudentsWithAttendance(date: LocalDate): Flow<List<StudentAttendance>>
    suspend fun markAttendance(studentAttendance: StudentAttendance, date: LocalDate = LocalDate.now())
    fun getAttendanceForMonth(studentId: String, startOfMonth: LocalDate, startOfNextMonth: LocalDate): Flow<List<AttendanceEntity>>
}
