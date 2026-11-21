package com.example.umarmasjid.feature.sync

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.umarmasjid.feature.components.MonospaceSectionHeader
import com.example.umarmasjid.feature.sync.model.SyncOperationUiModel

import com.example.umarmasjid.feature.sync.model.SyncOperationStatus

@Composable
fun SyncOperationStatus.color(): Color {
    return when (this) {
        SyncOperationStatus.SYNCED -> Color(0xFF10B981) // Or FeatureColors if available
        SyncOperationStatus.FAILED -> MaterialTheme.colorScheme.error
        SyncOperationStatus.PENDING -> Color(0xFFF59E0B)
    }
}

@Composable
fun SyncOperationStatus.label(): String {
    return when (this) {
        SyncOperationStatus.SYNCED -> "SYNCED"
        SyncOperationStatus.FAILED -> "FAILED"
        SyncOperationStatus.PENDING -> "PENDING"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncActivityScreen(
    onNavigateBack: () -> Unit,
    viewModel: SyncActivityViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "SYNC & ACTIVITY",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp,
                            letterSpacing = 1.5.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                SyncKPIDashboard(
                    synced = state.syncedCount,
                    pending = state.pendingCount,
                    failed = state.failedCount,
                    isSyncing = state.isSyncing,
                    onSyncClick = viewModel::syncNow,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            item {
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
                MonospaceSectionHeader(
                    title = "RECENT ACTIVITY",
                    sectionIndex = "02"
                )
                HorizontalDivider(thickness = 1.dp, color = outlineVariant)
            }

            if (state.operations.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "[ NO ACTIVITY RECORDED ]",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                }
            } else {
                items(state.operations, key = { it.id }) { operation ->
                    SyncActivityRow(operation = operation)
                }
            }
        }
    }
}

@Composable
private fun SyncKPIDashboard(
    synced: Int,
    pending: Int,
    failed: Int,
    isSyncing: Boolean,
    onSyncClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
        MonospaceSectionHeader(
            title = "SYNC STATUS",
            sectionIndex = "01"
        )
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // KPI Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(surfaceVariant)
                .height(IntrinsicSize.Min)
        ) {
            // Pending Col
            SyncKpiStat(
                label = "PENDING",
                value = pending.toString(),
                color = SyncOperationStatus.PENDING.color(),
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(thickness = 1.dp, color = outlineVariant)

            // Failed Col
            SyncKpiStat(
                label = "FAILED",
                value = failed.toString(),
                color = SyncOperationStatus.FAILED.color(),
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(thickness = 1.dp, color = outlineVariant)

            // Synced Col
            SyncKpiStat(
                label = "SYNCED",
                value = synced.toString(),
                color = SyncOperationStatus.SYNCED.color(),
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)

        // Sync Button Row
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            OutlinedButton(
                onClick = onSyncClick,
                enabled = !isSyncing,
                shape = RectangleShape,
                border = BorderStroke(1.dp, outlineVariant),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    disabledContentColor = Color(0xFF777777)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isSyncing) {
                    InnovativeLoadingIndicator()
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "INITIATE SYNC",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            fontSize = 12.sp
                        )
                    }
                }
            }        }
        HorizontalDivider(thickness = 1.dp, color = outlineVariant)
    }
}

@Composable
private fun SyncKpiStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = value,
            color = color,
            fontSize = 28.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun InnovativeLoadingIndicator(
    color: Color = androidx.compose.material3.LocalContentColor.current
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sync_indicator")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp).rotate(rotation)) {
            val strokeWidth = 2.dp.toPx()
            drawArc(
                color = color.copy(alpha = alphaAnim),
                startAngle = 0f,
                sweepAngle = 140f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Square)
            )
            drawArc(
                color = color.copy(alpha = alphaAnim),
                startAngle = 180f,
                sweepAngle = 140f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Square)
            )

            // Abstract center dot
            drawCircle(
                color = color,
                radius = 2.dp.toPx(),
                center = Offset(size.width / 2f, size.height / 2f)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "SYNCING DATA...",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = color.copy(alpha = alphaAnim),
            letterSpacing = 2.sp,
            fontSize = 13.sp
        )
    }
}


@Composable
private fun SyncActivityRow(
    operation: SyncOperationUiModel
) {
    val statusColor = operation.status.color()
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(10.dp)) {
                val size = this.size.minDimension
                val inset = 3.dp.toPx()

                drawRect(
                    color = statusColor,
                    size = Size(size, size),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                if (operation.isSynced) {
                    drawRect(
                        color = statusColor.copy(alpha = 0.5f),
                        topLeft = Offset(inset, inset),
                        size = Size(size - inset * 2, size - inset * 2)
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = operation.title,
                        color = colorScheme.onBackground,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Text(
                        text = operation.status.label(),
                        color = statusColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = operation.subtitle,
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.2.sp,
                    lineHeight = 16.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = operation.timestampText,
                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (operation.isFailed && !operation.errorMessage.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .background(
                                color = colorScheme.error.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "!",
                            color = colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = operation.errorMessage,
                            color = colorScheme.error,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            thickness = 1.dp,
            color = colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    }
}

