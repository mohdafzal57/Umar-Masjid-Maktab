package com.example.umarmasjid.core.data.repository

import com.example.umarmasjid.core.domain.util.NetworkError
import com.example.umarmasjid.core.domain.util.Result
import com.example.umarmasjid.core.data.networking.dto.PrayerTimesResponseDto
import com.example.umarmasjid.core.domain.model.PrayerSettings

interface RemotePrayerTimesDataSource {

    suspend fun getMonthlyPrayerTimes(
        year: Int,
        month: Int,
        prayerSettings: PrayerSettings
    ): Result<PrayerTimesResponseDto, NetworkError>

    suspend fun getPrayerTimesRange(
        startDate: String,
        endDate: String,
        prayerSettings: PrayerSettings
    ): Result<PrayerTimesResponseDto, NetworkError>
}