package com.example.umarmasjid.feature.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.umarmasjid.data.local_database.dao.SyncOperationDao
import com.example.umarmasjid.data.sync.SyncManager
import com.example.umarmasjid.feature.sync.mapper.SyncOperationMapper
import com.example.umarmasjid.feature.sync.model.SyncOperationUiModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class SyncActivityState(
    val operations: List<SyncOperationUiModel> = emptyList(),
    val syncedCount: Int = 0,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val isSyncing: Boolean = false
)

@HiltViewModel
class SyncActivityViewModel @Inject constructor(
    private val syncDao: SyncOperationDao,
    private val syncManager: SyncManager,
    workManager: WorkManager
) : ViewModel() {

    private val workInfoFlow = workManager.getWorkInfosForUniqueWorkFlow("SyncOutboxWork")

    val state: StateFlow<SyncActivityState> = combine(
        syncDao.getAllOperationsFlow(),
        workInfoFlow
    ) { operations, workInfos ->
        val isSyncing = workInfos.any { 
            it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED
        }
        
        SyncActivityState(
            operations = operations.map { SyncOperationMapper.mapToUiModel(it) },
            syncedCount = operations.count { it.status == "SYNCED" },
            pendingCount = operations.count { it.status == "PENDING" },
            failedCount = operations.count { it.status == "FAILED" },
            isSyncing = isSyncing
        )
    }
    .flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SyncActivityState()
    )

    fun syncNow() {
        syncManager.requestSync()
    }
}
