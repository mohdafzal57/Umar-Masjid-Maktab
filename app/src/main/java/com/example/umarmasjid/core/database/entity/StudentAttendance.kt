package com.example.umarmasjid.core.database.entity

data class StudentAttendance(
    val studentId: String,
    val name: String,
    val status: AttendanceStatus? = null
)

enum class AttendanceStatus { PRESENT, ABSENT, LATE }
