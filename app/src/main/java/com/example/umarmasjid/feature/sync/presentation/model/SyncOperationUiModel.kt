package com.example.umarmasjid.feature.sync.presentation.model

enum class SyncOperationStatus {
    PENDING,
    SYNCED,
    FAILED
}

data class SyncOperationUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val status: SyncOperationStatus,
    val timestampText: String,
    val errorMessage: String?
) {
    val isFailed: Boolean get() = status == SyncOperationStatus.FAILED
    val isSynced: Boolean get() = status == SyncOperationStatus.SYNCED
    val isPending: Boolean get() = status == SyncOperationStatus.PENDING
}
