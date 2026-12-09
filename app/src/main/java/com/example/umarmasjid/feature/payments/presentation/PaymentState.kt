package com.example.umarmasjid.feature.payments.presentation

import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.core.data.local_database.model.StudentWithPayment

data class PaymentState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val paidStudents: List<StudentWithPayment> = emptyList(),
    val unpaidStudents: List<StudentEntity> = emptyList()
)
