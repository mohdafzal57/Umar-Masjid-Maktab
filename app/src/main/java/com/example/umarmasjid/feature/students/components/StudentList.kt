package com.example.umarmasjid.feature.students.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.umarmasjid.data.local_database.model.StudentEntity

val StudentEntity.initial: String
    get() = name.trim().firstOrNull()?.uppercase() ?: "?"

enum class StudentMenuAction(
    val label: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
) {
    PAYMENTS("Payments", Icons.Outlined.CreditCard),
    ATTENDANCE("Attendance", Icons.Outlined.DateRange),
    EDIT("Edit", Icons.Outlined.Edit),
    WHATSAPP("WhatsApp", Icons.Outlined.ChatBubbleOutline),
    CALL("Call", Icons.Outlined.Call),
    DELETE("Delete", Icons.Outlined.Delete, isDestructive = true),
}

@Composable
fun StudentsList(
    isLoading: Boolean,
    students: List<StudentEntity>,
    onEdit: (StudentEntity) -> Unit,
    onDelete: (StudentEntity) -> Unit,
    navigateToPayment: (studentId: String) -> Unit,
    navigateToAttendance: (String) -> Unit,
) {
    val context = LocalContext.current
    var studentToCall by remember { mutableStateOf<StudentEntity?>(null) }
    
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
    
    var showDeleteDialog by remember { mutableStateOf<StudentEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        if (isLoading) {
            // Can add shimmer here if needed
        } else {
            item {
                com.example.umarmasjid.feature.components.MonospaceSectionHeader(
                    title = "STUDENT LIST",
                    sectionIndex = "01"
                )
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            }
            items(
                items = students,
                key = { it.id }
            ) { student ->
                ArtCraftStudentItem(
                    student = student,
                    onRowClick = { },
                    onMenuAction = { action ->
                        when (action) {
                            StudentMenuAction.PAYMENTS -> navigateToPayment(student.id)
                            StudentMenuAction.ATTENDANCE -> navigateToAttendance(student.id)
                            StudentMenuAction.EDIT -> onEdit(student)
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
                            StudentMenuAction.DELETE -> showDeleteDialog = student
                        }
                    }
                )
            }
        }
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
                        onDelete(student)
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

@Composable
fun ArtCraftStudentItem(
    student: StudentEntity,
    onRowClick: () -> Unit,
    onMenuAction: (StudentMenuAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(
                    if (menuExpanded) surfaceVariant else MaterialTheme.colorScheme.background
                )
                .clickable(onClick = onRowClick)
                .drawBehind {
                    if (menuExpanded) {
                        drawRect(
                            color = primaryColor,
                            topLeft = Offset.Zero,
                            size = Size(width = 3.dp.toPx(), height = size.height)
                        )
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Left Monospace Initials Cell
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(surfaceVariant)
                        .border(1.dp, outlineVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = student.initial,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // 1dp Vertical Structural Hairline
            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // 2. Center Student Identity Cell
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = student.phoneNumber,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1dp Vertical Structural Hairline
            VerticalDivider(
                thickness = 1.dp,
                color = outlineVariant,
                modifier = Modifier.fillMaxHeight()
            )

            // 3. Right More Options Cell
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .clickable { menuExpanded = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Options for ${student.name}",
                    tint = if (menuExpanded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp)
                )

                ArtCraftStudentDropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    onActionSelected = { action ->
                        menuExpanded = false
                        onMenuAction(action)
                    }
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}

@Composable
fun ArtCraftStudentDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    onActionSelected: (StudentMenuAction) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = DpOffset(x = (-4).dp, y = 0.dp),
        shape = RectangleShape,
        containerColor = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(188.dp)
    ) {
        StudentMenuAction.entries.forEachIndexed { index, action ->
            val itemColor = if (action.isDestructive) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }

            if (action.isDestructive && index > 0) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            DropdownMenuItem(
                text = {
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = itemColor
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = action.label,
                        tint = itemColor,
                        modifier = Modifier.size(19.dp)
                    )
                },
                onClick = { onActionSelected(action) },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)
            )
        }
    }
}