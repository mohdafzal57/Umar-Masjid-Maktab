package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.data.local_database.model.PaymentEntity
import com.example.umarmasjid.core.data.local_database.model.StudentWithPayment
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface PaymentRepository {
    suspend fun insertPayment(studentId: String, amount: Double, note: String?)
    suspend fun updatePayment(payment: PaymentEntity)
    suspend fun deletePayment(paymentId: String)
    fun getPaymentsTillNowByStudentId(studentId: String): Flow<List<PaymentEntity>>
    fun getAllStudentsWithPaymentWithinMonth(startOfMonth: LocalDate, startOfNextMonth: LocalDate): Flow<List<StudentWithPayment>>
}
