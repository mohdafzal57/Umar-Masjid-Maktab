package com.example.umarmasjid.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.umarmasjid.core.database.dao.AttendanceDao
import com.example.umarmasjid.core.database.dao.PaymentDao
import com.example.umarmasjid.core.database.dao.PrayerTimesDao
import com.example.umarmasjid.core.database.dao.StudentDao
import com.example.umarmasjid.core.database.dao.SyncCursorDao
import com.example.umarmasjid.core.database.dao.SyncOperationDao
import com.example.umarmasjid.core.database.entity.AttendanceEntity
import com.example.umarmasjid.core.database.entity.PaymentEntity
import com.example.umarmasjid.core.database.entity.PrayerTimesEntity
import com.example.umarmasjid.core.database.entity.StudentEntity
import com.example.umarmasjid.core.database.entity.SyncCursorEntity
import com.example.umarmasjid.core.database.entity.SyncOperationEntity

@Database(
    entities = [
        StudentEntity::class,
        AttendanceEntity::class,
        PaymentEntity::class,
        SyncOperationEntity::class,
        SyncCursorEntity::class,
        PrayerTimesEntity::class,
    ],
    version = 5
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun feeDao(): PaymentDao
    abstract fun syncOperationDao(): SyncOperationDao
    abstract fun syncCursorDao(): SyncCursorDao
    abstract fun prayerTimesDao(): PrayerTimesDao
}
