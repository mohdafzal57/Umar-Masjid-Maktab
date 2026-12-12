package com.example.umarmasjid.core.domain.repository

interface LocationRepository {
    suspend fun fetchAndSaveCurrentLocation(markInitialized: Boolean = true): Boolean
}
