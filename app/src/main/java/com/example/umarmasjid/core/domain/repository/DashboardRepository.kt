package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.core.domain.model.AttendancePeriod
import com.example.umarmasjid.core.domain.model.AttendancePoint
import kotlinx.coroutines.flow.Flow

interface DashboardRepository {
    fun getTotalStudents(): Flow<Int>
    fun getRecentStudents(limit: Int = 5): Flow<List<StudentEntity>>
    fun getStudentsWithPendingFees(): Flow<List<StudentEntity>>
    fun getTodayAttendance(): Flow<Int>
    fun getAttendanceTrend(period: AttendancePeriod): Flow<List<AttendancePoint>>
    fun getMonthlyFeesCollected(): Flow<Double>
}
