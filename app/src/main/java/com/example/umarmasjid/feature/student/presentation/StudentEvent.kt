package com.example.umarmasjid.feature.student.presentation

import com.example.umarmasjid.core.database.entity.StudentEntity

sealed class StudentEvent {
    data class AddStudent(val name: String, val phoneNumber: String) : StudentEvent()
    data class UpdateStudent(
        val student: StudentEntity,
        val name: String,
        val phoneNumber: String
    ) : StudentEvent()
    data class DeleteStudent(val student: StudentEntity) : StudentEvent()
}