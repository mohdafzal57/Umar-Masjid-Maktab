package com.example.umarmasjid.core.data.repository

import androidx.room.withTransaction
import com.example.umarmasjid.core.data.local_database.AppDatabase
import com.example.umarmasjid.core.data.local_database.dao.PaymentDao
import com.example.umarmasjid.core.data.local_database.dao.SyncEntityType
import com.example.umarmasjid.core.data.local_database.dao.SyncOperationDao
import com.example.umarmasjid.core.data.local_database.dao.SyncOperationType
import com.example.umarmasjid.core.data.local_database.model.PaymentEntity
import com.example.umarmasjid.core.data.local_database.model.StudentWithPayment
import com.example.umarmasjid.core.data.local_database.model.SyncOperationEntity
import com.example.umarmasjid.core.data.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import com.example.umarmasjid.core.domain.repository.PaymentRepository
import javax.inject.Inject
import javax.inject.Singleton
import com.example.umarmasjid.core.data.local_database.dao.StudentDao

@Singleton
class OfflineFirstPaymentRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val paymentDao: PaymentDao,
    private val studentDao: StudentDao,
    private val syncOperationDao: SyncOperationDao,
    private val syncManager: SyncManager
) : PaymentRepository {
    override suspend fun insertPayment(
        studentId: String,
        amount: Double,
        note: String?,
    ) {
        val now = System.currentTimeMillis()
        val payment = PaymentEntity(
            studentId = studentId,
            amount = amount,
            note = note,
            paymentDate = LocalDate.now(),
            createdAt = now,
            updatedAt = now
        )

        appDatabase.withTransaction {
            val studentName = studentDao.getStudentEntityById(studentId)?.name
            
            val syncOp = SyncOperationEntity(
                entityId = payment.id,
                entityType = SyncEntityType.PAYMENT,
                operation = SyncOperationType.INSERT,
                createdAt = now,
                entityName = studentName,
                amount = amount,
                relatedDate = LocalDate.now().toEpochDay() * 24 * 60 * 60 * 1000
            )
            
            paymentDao.insertPayment(payment)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    // We don't give update payment functionality
    // user has to delete it and create new.
    override suspend fun updatePayment(payment: PaymentEntity) {
        val now = System.currentTimeMillis()
        
        appDatabase.withTransaction {
            val studentName = studentDao.getStudentEntityById(payment.studentId)?.name
            
            val syncOp = SyncOperationEntity(
                entityId = payment.id,
                entityType = SyncEntityType.PAYMENT,
                operation = SyncOperationType.UPDATE,
                createdAt = now,
                entityName = studentName,
                amount = payment.amount,
                relatedDate = payment.paymentDate.toEpochDay() * 24 * 60 * 60 * 1000
            )
            
            paymentDao.updatePayment(payment)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    override suspend fun deletePayment(paymentId: String) {
        val timestamp = System.currentTimeMillis()

        appDatabase.withTransaction {
            val payment = paymentDao.getPaymentById(paymentId)
            val studentName = payment?.studentId?.let { studentDao.getStudentEntityById(it)?.name }
            
            val syncOp = SyncOperationEntity(
                entityId = paymentId,
                entityType = SyncEntityType.PAYMENT,
                operation = SyncOperationType.DELETE,
                createdAt = timestamp,
                entityName = studentName,
                amount = payment?.amount,
                relatedDate = payment?.paymentDate?.toEpochDay()?.times(24 * 60 * 60 * 1000)
            )
            
            paymentDao.softDeletePayment(paymentId, timestamp)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    override fun getPaymentsTillNowByStudentId(
        studentId: String
    ): Flow<List<PaymentEntity>> {
        return paymentDao.getPaymentsTillNowByStudentId(
            studentId = studentId
        )
    }

    override fun getAllStudentsWithPaymentWithinMonth(
        startOfMonth: LocalDate,
        startOfNextMonth: LocalDate
    ): Flow<List<StudentWithPayment>> {
        return paymentDao.getAllStudentsWithPayment(
            startOfMonth = startOfMonth,
            startOfNextMonth = startOfNextMonth
        )
    }
}