package com.example.umarmasjid.core.domain.model

import java.time.LocalDate

data class Student(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val enrollmentDate: LocalDate,
    val createdAt: Long,
)