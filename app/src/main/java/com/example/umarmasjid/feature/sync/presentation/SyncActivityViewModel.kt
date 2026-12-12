package com.example.umarmasjid.feature.sync.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.umarmasjid.sync.coordinator.SyncManager
import com.example.umarmasjid.core.domain.repository.SyncActivityRepository
import com.example.umarmasjid.feature.sync.presentation.mapper.SyncOperationMapper
import com.example.umarmasjid.feature.sync.presentation.model.SyncOperationUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SyncActivityState(
    val operations: List<SyncOperationUiModel> = emptyList(),
    val syncedCount: Int = 0,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val isSyncing: Boolean = false,
)

@HiltViewModel
class SyncActivityViewModel @Inject constructor(
    private val syncActivityRepository: SyncActivityRepository,
    private val syncManager: SyncManager,
) : ViewModel() {

    val uiState: StateFlow<SyncActivityState> = syncActivityRepository
        .observeSyncActivity()
        .map { snapshot ->
            SyncActivityState(
                operations = snapshot.operations.map(SyncOperationMapper::mapToUiModel),
                syncedCount = snapshot.operations.count { it.status == "SYNCED" },
                pendingCount = snapshot.operations.count { it.status == "PENDING" },
                failedCount = snapshot.operations.count { it.status == "FAILED" },
                isSyncing = snapshot.isSyncing,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SyncActivityState(),
        )

    fun syncNow() {
        syncManager.requestSync()
    }
}
