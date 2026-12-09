package com.example.umarmasjid.feature.students.presentation

import com.example.umarmasjid.core.data.local_database.model.StudentEntity

sealed class StudentEvent {
    data class AddStudent(val name: String, val phoneNumber: String) : StudentEvent()
    data class UpdateStudent(
        val student: StudentEntity,
        val name: String,
        val phoneNumber: String
    ) : StudentEvent()
    data class DeleteStudent(val student: StudentEntity) : StudentEvent()
}