package com.example.umarmasjid.feature.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.domain.repository.StudentRepository
import com.example.umarmasjid.feature.students.presentation.StudentEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val results: List<com.example.umarmasjid.core.data.local_database.model.StudentEntity> = emptyList(),
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val studentRepository: StudentRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        studentRepository.getAllStudents(),
        query,
    ) { students, currentQuery ->
        SearchUiState(
            query = currentQuery,
            results = if (currentQuery.isBlank()) {
                emptyList()
            } else {
                students.filter { student ->
                    student.name.contains(currentQuery, ignoreCase = true) ||
                        student.phoneNumber.contains(currentQuery)
                }
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onSearchQueryChange(newQuery: String) {
        query.update { newQuery }
    }

    fun onEvent(event: StudentEvent) {
        when (event) {
            is StudentEvent.AddStudent -> {
                if (event.name.isBlank() || event.phoneNumber.isBlank()) return
                viewModelScope.launch {
                    studentRepository.addStudent(event.name, event.phoneNumber)
                }
            }
            is StudentEvent.UpdateStudent -> viewModelScope.launch {
                studentRepository.updateStudent(
                    name = event.name,
                    phoneNumber = event.phoneNumber,
                    student = event.student,
                )
            }
            is StudentEvent.DeleteStudent -> viewModelScope.launch {
                studentRepository.deleteStudent(
                    studentId = event.student.id,
                    timestamp = System.currentTimeMillis(),
                )
            }
        }
    }
}
