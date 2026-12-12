package com.example.umarmasjid.feature.home.domain

import com.example.umarmasjid.core.database.entity.PrayerTimesEntity
import com.example.umarmasjid.core.domain.repository.PrayerTimesRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class ObserveTodayPrayerUseCase @Inject constructor(
    private val repository: PrayerTimesRepository,
) {
    operator fun invoke(date: LocalDate = LocalDate.now()): Flow<PrayerTimesEntity?> =
        repository.observePrayerTime(date)
}
