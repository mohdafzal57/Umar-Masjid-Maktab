package com.example.umarmasjid.feature.payment.presentation

import com.example.umarmasjid.core.database.entity.StudentEntity
import com.example.umarmasjid.core.database.entity.StudentWithPayment

data class PaymentState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val paidStudents: List<StudentWithPayment> = emptyList(),
    val unpaidStudents: List<StudentEntity> = emptyList()
)
