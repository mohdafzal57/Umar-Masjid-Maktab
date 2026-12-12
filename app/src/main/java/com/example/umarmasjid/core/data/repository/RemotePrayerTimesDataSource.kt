package com.example.umarmasjid.core.data.repository

import com.example.umarmasjid.core.common.result.NetworkError
import com.example.umarmasjid.core.common.result.Result
import com.example.umarmasjid.core.network.model.PrayerTimesResponseDto
import com.example.umarmasjid.core.model.PrayerSettings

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