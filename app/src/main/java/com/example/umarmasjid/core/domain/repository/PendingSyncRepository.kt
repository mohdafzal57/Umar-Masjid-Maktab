package com.example.umarmasjid.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface PendingSyncRepository {
    fun observePendingCount(): Flow<Int>
}
