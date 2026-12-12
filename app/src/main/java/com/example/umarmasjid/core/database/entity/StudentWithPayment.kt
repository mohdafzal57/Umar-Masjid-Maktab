package com.example.umarmasjid.core.database.entity

import java.time.LocalDate

data class StudentWithPayment(
    val studentId: String,
    val studentName: String,
    val phoneNumber: String,
    val paymentDate: LocalDate,
    val amount: Double,
    val note: String?
)