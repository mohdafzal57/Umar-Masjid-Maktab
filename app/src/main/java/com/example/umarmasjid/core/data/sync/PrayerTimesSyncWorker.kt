package com.example.umarmasjid.core.data.sync

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.umarmasjid.core.domain.repository.PrayerTimesRepository
import com.example.umarmasjid.feature.prayerwidget.PrayerTimesWidget
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class PrayerTimesSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: PrayerTimesRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = runCatching {
        val force = inputData.getBoolean("force", false)
        repository.syncCurrentAndNextMonth(force)
        PrayerTimesWidget.refresh(applicationContext)
    }.fold(
        onSuccess = { Result.success() },
        onFailure = { Result.retry() },
    )
}