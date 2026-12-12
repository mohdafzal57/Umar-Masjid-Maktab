package com.example.umarmasjid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_cursor")
data class SyncCursorEntity(
    @PrimaryKey
    val id: Int = 1,

    val lastVersion: Long = 0
)