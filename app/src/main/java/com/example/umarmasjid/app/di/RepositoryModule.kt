package com.example.umarmasjid.app.di

import com.example.umarmasjid.core.data.repository.DefaultLocationRepository
import com.example.umarmasjid.core.data.repository.HomeDashboardRepository
import com.example.umarmasjid.core.data.repository.AndroidContactsRepository
import com.example.umarmasjid.core.data.repository.RoomPendingSyncRepository
import com.example.umarmasjid.core.data.repository.RoomSyncActivityRepository
import com.example.umarmasjid.core.data.repository.LocalPrayerTimesDataSource
import com.example.umarmasjid.core.data.repository.OfflineFirstPrayerTimesRepository
import com.example.umarmasjid.core.data.repository.RoomPrayerTimesDataSource
import com.example.umarmasjid.core.data.repository.SupabaseAuthRepository
import com.example.umarmasjid.core.data.sync.DebouncedSyncManager
import com.example.umarmasjid.core.data.sync.SyncManager
import com.example.umarmasjid.core.domain.repository.AuthRepository
import com.example.umarmasjid.core.domain.repository.DashboardRepository
import com.example.umarmasjid.core.domain.repository.ContactsRepository
import com.example.umarmasjid.core.domain.repository.PendingSyncRepository
import com.example.umarmasjid.core.domain.repository.SyncActivityRepository
import com.example.umarmasjid.core.domain.repository.LocationRepository
import com.example.umarmasjid.core.domain.repository.PrayerTimesRepository
import com.example.umarmasjid.core.domain.repository.StudentRepository
import com.example.umarmasjid.core.domain.repository.PaymentRepository
import com.example.umarmasjid.core.domain.repository.AttendanceRepository
import com.example.umarmasjid.core.data.repository.OfflineFirstStudentRepository
import com.example.umarmasjid.core.data.repository.OfflineFirstPaymentRepository
import com.example.umarmasjid.core.data.repository.OfflineFirstAttendanceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPrayerTimesRepository(
        impl: OfflineFirstPrayerTimesRepository
    ): PrayerTimesRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(impl: HomeDashboardRepository): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindStudentRepository(impl: OfflineFirstStudentRepository): StudentRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(impl: OfflineFirstPaymentRepository): PaymentRepository

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(impl: OfflineFirstAttendanceRepository): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: SupabaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: DefaultLocationRepository
    ): LocationRepository

    @Binds
    @Singleton
    abstract fun bindContactsRepository(impl: AndroidContactsRepository): ContactsRepository

    @Binds
    @Singleton
    abstract fun bindPendingSyncRepository(impl: RoomPendingSyncRepository): PendingSyncRepository

    @Binds
    @Singleton
    abstract fun bindSyncActivityRepository(impl: RoomSyncActivityRepository): SyncActivityRepository

    /*@Binds
    @Singleton
    abstract fun bindSyncManager(impl: WorkManagerSyncManager): SyncManager*/

    @Binds
    @Singleton
    abstract fun bindSyncManager(impl: DebouncedSyncManager): SyncManager

    @Binds
    @Singleton
    abstract fun provideLocalPrayerTimesDataSource(
        impl: RoomPrayerTimesDataSource
    ): LocalPrayerTimesDataSource

}
