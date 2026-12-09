package com.example.umarmasjid.feature.attendance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.core.data.local_database.model.AttendanceStatus
import com.example.umarmasjid.core.data.local_database.model.StudentAttendance
import com.example.umarmasjid.core.domain.repository.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val offlineFirstAttendanceRepository: AttendanceRepository
) : ViewModel() {

    private val _currentDate = MutableStateFlow(LocalDate.now())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AttendanceUiState> =
        _currentDate
            .flatMapLatest { date ->
                offlineFirstAttendanceRepository
                    .getStudentsWithAttendance(date)
                    .distinctUntilChanged()
                    .map { students ->
                        AttendanceUiState.Success(students, date)
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AttendanceUiState.Loading
            )


    fun onAction(action: AttendanceAction) {
        when (action) {
            is AttendanceAction.MarkPresent -> updateStatus(
                action.student,
                AttendanceStatus.PRESENT
            )

            is AttendanceAction.MarkLate -> updateStatus(action.student, AttendanceStatus.LATE)
            is AttendanceAction.MarkAbsent -> updateStatus(action.student, AttendanceStatus.ABSENT)
            is AttendanceAction.ChangeDate -> _currentDate.value = action.date
            AttendanceAction.MarkAllPresent -> markAll(AttendanceStatus.PRESENT)
            AttendanceAction.ResetAll -> markAll(null)
        }
    }

    private fun markAll(status: AttendanceStatus?) {

    }

    private fun updateStatus(student: StudentAttendance, target: AttendanceStatus) {
        viewModelScope.launch {
            offlineFirstAttendanceRepository
                .markAttendance(
                    StudentAttendance(
                        studentId = student.studentId,
                        name = student.name,
                        status = target
                    ),
                    _currentDate.value
                )
        }
    }

}
