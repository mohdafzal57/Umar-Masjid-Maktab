package com.example.umarmasjid.app.di

import com.example.umarmasjid.core.database.dao.PrayerTimesDao
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface PrayerTimesWidgetEntryPoint {
    fun prayerTimesDao(): PrayerTimesDao
}