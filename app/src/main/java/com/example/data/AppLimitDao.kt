package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLimitDao {
    @Query("SELECT * FROM app_limits")
    fun getAllLimitsFlow(): Flow<List<AppLimit>>

    @Query("SELECT * FROM app_limits")
    suspend fun getAllLimits(): List<AppLimit>

    @Query("SELECT * FROM app_limits WHERE packageName = :packageName LIMIT 1")
    suspend fun getLimitForApp(packageName: String): AppLimit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(limit: AppLimit)

    @Query("UPDATE app_limits SET limitMs = :limitMs, warningNotificationSent = 0, finalNotificationSent = 0 WHERE packageName = :packageName")
    suspend fun setLimit(packageName: String, limitMs: Long)

    @Query("UPDATE app_limits SET isFocusSelected = :isFocusSelected WHERE packageName = :packageName")
    suspend fun setFocusSelected(packageName: String, isFocusSelected: Boolean)

    @Query("UPDATE app_limits SET warningNotificationSent = :sent WHERE packageName = :packageName")
    suspend fun setWarningSent(packageName: String, sent: Boolean)

    @Query("UPDATE app_limits SET finalNotificationSent = :sent WHERE packageName = :packageName")
    suspend fun setFinalSent(packageName: String, sent: Boolean)

    @Query("DELETE FROM app_limits WHERE packageName = :packageName")
    suspend fun deleteLimit(packageName: String)
}
