package com.example.umarmasjid.core.data.repository

import androidx.room.withTransaction
import com.example.umarmasjid.core.data.local_database.AppDatabase
import com.example.umarmasjid.core.data.local_database.dao.StudentDao
import com.example.umarmasjid.core.data.local_database.dao.SyncEntityType
import com.example.umarmasjid.core.data.local_database.dao.SyncOperationDao
import com.example.umarmasjid.core.data.local_database.dao.SyncOperationType
import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.core.data.local_database.model.SyncOperationEntity
import com.example.umarmasjid.core.data.sync.SyncManager
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID
import com.example.umarmasjid.core.domain.repository.StudentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstStudentRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val studentDao: StudentDao,
    private val syncOperationDao: SyncOperationDao,
    private val syncManager: SyncManager
) : StudentRepository {

    override fun getAllStudents(): Flow<List<StudentEntity>> =
        studentDao.getAllStudents()

    override suspend fun addStudent(name: String, phoneNumber: String) {
        val now = System.currentTimeMillis()
        val studentId = UUID.randomUUID().toString()

        val student = StudentEntity(
            id = studentId,
            name = name,
            phoneNumber = phoneNumber,
            enrollmentDate = LocalDate.now(),
            createdAt = now,
            updatedAt = now,
        )

        val syncOp = SyncOperationEntity(
            entityId = studentId,
            entityType = SyncEntityType.STUDENT,
            operation = SyncOperationType.INSERT,
            createdAt = now,
            entityName = name
        )

        appDatabase.withTransaction {
            studentDao.insertStudent(student)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    override suspend fun updateStudent(name: String, phoneNumber: String, student: StudentEntity) {
        val now = System.currentTimeMillis()
        val updatedStudent = student.copy(
            name = name,
            phoneNumber = phoneNumber,
            updatedAt = now
        )
        val syncOp = SyncOperationEntity(
            entityId = updatedStudent.id,
            entityType = SyncEntityType.STUDENT,
            operation = SyncOperationType.UPDATE,
            createdAt = now,
            entityName = name
        )

        appDatabase.withTransaction {
            studentDao.updateStudent(updatedStudent)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    override suspend fun deleteStudent(
        studentId: String,
        timestamp: Long
    ) {
        appDatabase.withTransaction {
            val studentName = studentDao.getStudentEntityById(studentId)?.name
            
            val syncOp = SyncOperationEntity(
                entityId = studentId,
                entityType = SyncEntityType.STUDENT,
                operation = SyncOperationType.DELETE,
                createdAt = timestamp,
                entityName = studentName
            )
            
            studentDao.deleteStudent(studentId, timestamp)
            syncOperationDao.insert(syncOp)
        }

        syncManager.requestSync()
    }

    override fun getStudentById(studentId: String): Flow<StudentEntity> =
        studentDao.getStudentById(studentId)

    override fun getStudentsWhoNotPaid(
        startOfMonth: LocalDate,
        startOfNextMonth: LocalDate
    ): Flow<List<StudentEntity>> =
        studentDao.getStudentsWhoNotPaid(
            startOfMonth,
            startOfNextMonth
        )

    override fun searchStudents(query: String): Flow<List<StudentEntity>> =
        studentDao.searchStudents(query)
}