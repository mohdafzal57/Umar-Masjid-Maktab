package com.example.umarmasjid.feature.students.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.core.domain.repository.StudentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StudentProfileState(
    val students: List<StudentEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearching: Boolean = false,
    val searchQuery: String = ""
)

@HiltViewModel
class StudentProfileViewModel @Inject constructor(
    private val offlineFirstStudentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentProfileState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            offlineFirstStudentRepository.getAllStudents()
                .collect { students ->
                    _uiState.update { it.copy(students = students, isLoading = false) }
                }
        }
    }

    fun onEvent(event: StudentEvent) {
        when (event) {
            is StudentEvent.AddStudent -> {
                if (event.name.isBlank() || event.phoneNumber.isBlank()) return
                viewModelScope.launch {
                    offlineFirstStudentRepository.addStudent(event.name, event.phoneNumber)
                }
            }
            is StudentEvent.UpdateStudent -> {
                viewModelScope.launch {
                    offlineFirstStudentRepository.updateStudent(
                        name = event.name,
                        phoneNumber = event.phoneNumber,
                        student = event.student
                    )
                }
            }
            is StudentEvent.DeleteStudent -> {
                viewModelScope.launch {
                    offlineFirstStudentRepository.deleteStudent(
                        studentId = event.student.id,
                        timestamp = System.currentTimeMillis()
                    )
                }
            }
        }
    }
}
