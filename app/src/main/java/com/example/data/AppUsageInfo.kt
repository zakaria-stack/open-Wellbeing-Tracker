package com.example.data

data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val durationMs: Long,
    val limitMs: Long = 0L,
    val isFocusSelected: Boolean = false,
    val isBlocked: Boolean = false
)
