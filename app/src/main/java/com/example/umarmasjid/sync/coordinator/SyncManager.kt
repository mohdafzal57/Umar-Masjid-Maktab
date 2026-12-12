package com.example.umarmasjid.sync.coordinator

interface SyncManager {
    fun requestSync()
    fun cancelAllSyncs()
}