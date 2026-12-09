package com.example.umarmasjid.core.domain.repository

import com.example.umarmasjid.core.domain.model.SyncActivitySnapshot
import kotlinx.coroutines.flow.Flow

interface SyncActivityRepository {
    fun observeSyncActivity(): Flow<SyncActivitySnapshot>
}
