package com.example.umarmasjid.core.domain.usecase

import com.example.umarmasjid.core.data.sync.PrayerTimesSyncScheduler
import com.example.umarmasjid.core.data.sync.SyncManager
import javax.inject.Inject

class OnAuthenticatedSessionReady @Inject constructor(
    private val syncManager: SyncManager,
    private val prayerTimesSyncScheduler: PrayerTimesSyncScheduler,
) {
    operator fun invoke() {
        syncManager.requestSync()
        prayerTimesSyncScheduler.requestInitialSync()
        prayerTimesSyncScheduler.ensurePeriodicSyncScheduled()
    }
}