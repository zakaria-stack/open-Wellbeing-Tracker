package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_limits")
data class AppLimit(
    @PrimaryKey val packageName: String,
    val appName: String,
    val limitMs: Long = 0L,         // 0L means no timer limit set
    val isFocusSelected: Boolean = false,
    val warningNotificationSent: Boolean = false,
    val finalNotificationSent: Boolean = false
)
