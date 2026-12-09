package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface StudentRepository {
    fun getAllStudents(): Flow<List<StudentEntity>>
    suspend fun addStudent(name: String, phoneNumber: String)
    suspend fun updateStudent(name: String, phoneNumber: String, student: StudentEntity)
    suspend fun deleteStudent(studentId: String, timestamp: Long)
    fun getStudentById(studentId: String): Flow<StudentEntity>
    fun getStudentsWhoNotPaid(startOfMonth: LocalDate, startOfNextMonth: LocalDate): Flow<List<StudentEntity>>
    fun searchStudents(query: String): Flow<List<StudentEntity>>
}
