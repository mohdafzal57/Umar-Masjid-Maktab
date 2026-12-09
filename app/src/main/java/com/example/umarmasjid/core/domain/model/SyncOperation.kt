package com.example.umarmasjid.core.domain.model

data class SyncOperation(
    val id: String,
    val entityType: String,
    val operation: String,
    val createdAt: Long,
    val status: String,
    val errorMessage: String?,
    val syncedAt: Long?,
    val entityName: String?,
    val entityDetails: String?,
    val amount: Double?,
    val relatedDate: Long?,
)

data class SyncActivitySnapshot(
    val operations: List<SyncOperation>,
    val isSyncing: Boolean,
)
