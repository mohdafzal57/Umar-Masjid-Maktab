package com.example.umarmasjid.feature.students.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.feature.students.presentation.components.AddStudentBottomSheet
import com.example.umarmasjid.feature.students.presentation.components.AddStudentFAB

import com.example.umarmasjid.feature.students.presentation.components.EmptyStudentsState
import com.example.umarmasjid.feature.students.presentation.components.StudentTopAppBar
import com.example.umarmasjid.feature.students.presentation.components.StudentsList

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun StudentScreen(
    students: List<StudentEntity>,
    isLoading: Boolean,
    navigateToPayment: (studentId: String) -> Unit,
    navigateToSearch: () -> Unit,
    onEvent: (StudentEvent) -> Unit,
    navigateToAttendanceBarChart: (String) -> Unit
) {
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var showSheet by remember { mutableStateOf(false) }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            StudentTopAppBar(
                onSearchClick = navigateToSearch
            )
        },
        floatingActionButton = {
            AddStudentFAB(onClick = { showSheet = true })
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (students.isEmpty() && !isLoading) {
                EmptyStudentsState(onAddStudent = { showSheet = true })
            } else {
                StudentsList(
                    isLoading = isLoading,
                    students = students,
                    onEdit = { student ->
                        showSheet = true
                        selectedStudent = student
                    },
                    onDelete = { student -> onEvent(StudentEvent.DeleteStudent(student)) },
                    navigateToPayment = navigateToPayment,
                    navigateToAttendance = navigateToAttendanceBarChart,
                )
            }
        }

        if (showSheet) {
            AddStudentBottomSheet(
                sheetState = sheetState,
                onDismiss = {
                    showSheet = false
                    selectedStudent = null
                },
                student = selectedStudent,
                onAdd = { name, phone -> onEvent(StudentEvent.AddStudent(name, phone)) },
                onUpdate = { student, name, phone ->
                    onEvent(
                        StudentEvent.UpdateStudent(
                            student,
                            name,
                            phone
                        )
                    )
                },
                onDelete = { student -> onEvent(StudentEvent.DeleteStudent(student)) }
            )
        }
    }
}