package com.example.umarmasjid.feature.search.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.umarmasjid.core.data.local_database.model.StudentEntity
import com.example.umarmasjid.feature.students.presentation.StudentEvent
import com.example.umarmasjid.feature.students.presentation.components.AddStudentBottomSheet
import com.example.umarmasjid.feature.students.presentation.components.ArtCraftStudentItem
import com.example.umarmasjid.feature.students.presentation.components.StudentMenuAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    searchResults: List<StudentEntity>,
    onBackClick: () -> Unit,
    navigateToPayment: (String) -> Unit,
    navigateToAttendance: (String) -> Unit,
    onEvent: (StudentEvent) -> Unit = {}
) {
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    var studentToCall by remember { mutableStateOf<StudentEntity?>(null) }
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    var showSheet by remember { mutableStateOf(false) }
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showDeleteDialog by remember { mutableStateOf<StudentEntity?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && studentToCall != null) {
            val intent = Intent(Intent.ACTION_CALL, "tel:${studentToCall!!.phoneNumber}".toUri())
            context.startActivity(intent)
            studentToCall = null
        } else {
            Toast.makeText(context, "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .height(60.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .fillMaxHeight()
                                .clickable(onClick = onBackClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.fillMaxHeight()
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester),
                                decorationBox = { innerTextField ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search student name or phone...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }

                        if (searchQuery.isNotEmpty()) {
                            VerticalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.fillMaxHeight()
                            )
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .fillMaxHeight()
                                    .clickable { onSearchQueryChange("") },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear Search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // MATCHING STUDENT ROWS
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 48.dp)
            ) {
                item {
                    com.example.umarmasjid.core.ui.components.MonospaceSectionHeader(
                        title = "SEARCH RESULTS",
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
                items(
                    items = searchResults,
                    key = { it.id }
                ) { student ->
                    ArtCraftStudentItem(
                        student = student,
                        onRowClick = { },
                        onMenuAction = { action ->
                            when (action) {
                                StudentMenuAction.PAYMENTS -> navigateToPayment(student.id)
                                StudentMenuAction.ATTENDANCE -> navigateToAttendance(student.id)
                                StudentMenuAction.EDIT -> {
                                    selectedStudent = student
                                    showSheet = true
                                }
                                StudentMenuAction.WHATSAPP -> {
                                    try {
                                        val uri = "https://wa.me/${student.phoneNumber}".toUri()
                                        val intent = Intent(Intent.ACTION_VIEW, uri)
                                        intent.setPackage("com.whatsapp")
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Whatsapp not installed.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                StudentMenuAction.CALL -> {
                                    if (ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CALL_PHONE
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        val intent = Intent(Intent.ACTION_CALL, "tel:${student.phoneNumber}".toUri())
                                        context.startActivity(intent)
                                    } else {
                                        studentToCall = student
                                        permissionLauncher.launch(Manifest.permission.CALL_PHONE)
                                    }
                                }
                                StudentMenuAction.DELETE -> {
                                    showDeleteDialog = student
                                }
                            }
                        }
                    )
                }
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

        if (showDeleteDialog != null) {
            val student = showDeleteDialog!!
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RectangleShape,
                title = {
                    Text(
                        text = "Delete Student",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete ${student.name}? This action cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onEvent(StudentEvent.DeleteStudent(student))
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RectangleShape
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = null },
                        shape = RectangleShape
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            )
        }
    }
}
