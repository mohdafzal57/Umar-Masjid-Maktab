package com.example.umarmasjid.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.repository.OfflineFirstStudentRepository
import com.example.umarmasjid.feature.students.StudentEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val offlineFirstStudentRepository: OfflineFirstStudentRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val allStudents = offlineFirstStudentRepository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchResults = combine(allStudents, _searchQuery) { students, query ->
        if (query.isBlank()) {
            emptyList()
        } else {
            students.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.phoneNumber.contains(query)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.update { newQuery }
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
