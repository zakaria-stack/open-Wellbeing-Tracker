package com.example.repository

import android.content.Context
import com.example.data.AppDatabase
import com.example.data.AppLimit
import com.example.data.AppUsageInfo
import com.example.data.SystemSetting
import com.example.utils.UsageStatsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class WellbeingRepository(private val context: Context) {

    private val database = AppDatabase.getDatabase(context)
    private val limitDao = database.appLimitDao()
    private val settingDao = database.systemSettingDao()
    private val usageStatsHelper = UsageStatsHelper(context)

    // Flow of all configured app limits from room
    val appLimitsFlow: Flow<List<AppLimit>> = limitDao.getAllLimitsFlow()

    // Flow of focus mode active state
    val isFocusModeActiveFlow: Flow<Boolean> = settingDao.getSettingFlow(KEY_FOCUS_MODE_ACTIVE)
        .map { it?.value?.toBoolean() ?: false }

    suspend fun isFocusModeActive(): Boolean = withContext(Dispatchers.IO) {
        settingDao.getSetting(KEY_FOCUS_MODE_ACTIVE)?.value?.toBoolean() ?: false
    }

    suspend fun setFocusModeActive(active: Boolean) = withContext(Dispatchers.IO) {
        settingDao.saveSetting(SystemSetting(KEY_FOCUS_MODE_ACTIVE, active.toString()))
    }

    suspend fun setAppLimit(packageName: String, appName: String, limitMs: Long) = withContext(Dispatchers.IO) {
        val existing = limitDao.getLimitForApp(packageName)
        if (existing != null) {
            limitDao.insertOrUpdate(existing.copy(limitMs = limitMs, warningNotificationSent = false, finalNotificationSent = false))
        } else {
            limitDao.insertOrUpdate(AppLimit(packageName = packageName, appName = appName, limitMs = limitMs))
        }
    }

    suspend fun setFocusSelected(packageName: String, appName: String, isSelected: Boolean) = withContext(Dispatchers.IO) {
        val existing = limitDao.getLimitForApp(packageName)
        if (existing != null) {
            limitDao.insertOrUpdate(existing.copy(isFocusSelected = isSelected))
        } else {
            limitDao.insertOrUpdate(AppLimit(packageName = packageName, appName = appName, isFocusSelected = isSelected))
        }
    }

    suspend fun removeAppLimit(packageName: String) = withContext(Dispatchers.IO) {
        val existing = limitDao.getLimitForApp(packageName)
        if (existing != null) {
            if (existing.isFocusSelected) {
                limitDao.insertOrUpdate(existing.copy(limitMs = 0L, warningNotificationSent = false, finalNotificationSent = false))
            } else {
                limitDao.deleteLimit(packageName)
            }
        }
    }

    suspend fun getTodayUsageInfo(): List<AppUsageInfo> = withContext(Dispatchers.IO) {
        val rawUsage = usageStatsHelper.getTodayUsage()
        val limitsList = limitDao.getAllLimits()
        val limitsMap = limitsList.associateBy { it.packageName }
        val isFocusActive = isFocusModeActive()

        rawUsage.map { usage ->
            val limit = limitsMap[usage.packageName]
            val limitMs = limit?.limitMs ?: 0L
            val isFocusSelected = limit?.isFocusSelected ?: false

            // App is blocked if:
            // 1. Focus Mode is active AND this app is selected for Focus Mode (limit is treated as 0)
            // 2. A custom daily limit is set (limitMs > 0) AND today's usage exceeds it (durationMs >= limitMs)
            val isBlocked = (isFocusActive && isFocusSelected) || (limitMs > 0L && usage.durationMs >= limitMs)

            usage.copy(
                limitMs = limitMs,
                isFocusSelected = isFocusSelected,
                isBlocked = isBlocked
            )
        }
    }

    suspend fun setWarningNotificationSent(packageName: String, sent: Boolean) = withContext(Dispatchers.IO) {
        limitDao.setWarningSent(packageName, sent)
    }

    suspend fun setFinalNotificationSent(packageName: String, sent: Boolean) = withContext(Dispatchers.IO) {
        limitDao.setFinalSent(packageName, sent)
    }

    suspend fun addExtraMinutes(packageName: String, minutes: Int) = withContext(Dispatchers.IO) {
        val limit = limitDao.getLimitForApp(packageName)
        if (limit != null && limit.limitMs > 0) {
            val extensionMs = minutes * 60 * 1000L
            limitDao.insertOrUpdate(
                limit.copy(
                    limitMs = limit.limitMs + extensionMs,
                    warningNotificationSent = false,
                    finalNotificationSent = false
                )
            )
        }
    }

    fun hasUsageStatsPermission(): Boolean {
        return usageStatsHelper.hasUsageStatsPermission()
    }

    companion object {
        const val KEY_FOCUS_MODE_ACTIVE = "focus_mode_active"
    }
}
