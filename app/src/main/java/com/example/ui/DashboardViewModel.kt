package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppUsageInfo
import com.example.repository.WellbeingRepository
import com.example.service.UsageMonitorService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val apps: List<AppUsageInfo> = emptyList(),
    val totalTimeMs: Long = 0L,
    val isFocusModeActive: Boolean = false,
    val hasUsagePermission: Boolean = false,
    val selectedAppForTimer: AppUsageInfo? = null,
    val isRefreshing: Boolean = false,
    val showAppBlockedDialog: Pair<String, String>? = null // (packageName, appLabel) to show local block overlay
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WellbeingRepository(application)
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        // Start Foreground monitoring service immediately
        UsageMonitorService.start(application)

        // Observe focus mode state reactively
        viewModelScope.launch {
            repository.isFocusModeActiveFlow.collectLatest { isActive ->
                _uiState.update { it.copy(isFocusModeActive = isActive) }
                refreshUsageData()
            }
        }

        // Start periodic usage data auto-refresher (every 10 seconds to keep charts and times perfectly updated!)
        viewModelScope.launch {
            while (true) {
                delay(10000)
                refreshUsageData()
            }
        }
    }

    fun refreshUsageData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, hasUsagePermission = repository.hasUsageStatsPermission()) }
            val apps = repository.getTodayUsageInfo()
            val totalTime = apps.sumOf { it.durationMs }
            _uiState.update { 
                it.copy(
                    apps = apps,
                    totalTimeMs = totalTime,
                    isRefreshing = false
                )
            }
        }
    }

    fun selectAppForTimer(app: AppUsageInfo?) {
        _uiState.update { it.copy(selectedAppForTimer = app) }
    }

    fun setAppLimit(packageName: String, appName: String, limitMinutes: Int) {
        viewModelScope.launch {
            val limitMs = limitMinutes * 60 * 1000L
            repository.setAppLimit(packageName, appName, limitMs)
            refreshUsageData()
        }
    }

    fun removeAppLimit(packageName: String) {
        viewModelScope.launch {
            repository.removeAppLimit(packageName)
            refreshUsageData()
        }
    }

    fun toggleFocusSelected(packageName: String, appName: String, isSelected: Boolean) {
        viewModelScope.launch {
            repository.setFocusSelected(packageName, appName, isSelected)
            refreshUsageData()
        }
    }

    fun toggleFocusMode() {
        viewModelScope.launch {
            val nextState = !uiState.value.isFocusModeActive
            repository.setFocusModeActive(nextState)
        }
    }

    fun addExtraMinutes(packageName: String, minutes: Int) {
        viewModelScope.launch {
            repository.addExtraMinutes(packageName, minutes)
            dismissBlockedDialog()
            refreshUsageData()
        }
    }

    fun showBlockedDialog(packageName: String, appLabel: String) {
        _uiState.update { it.copy(showAppBlockedDialog = packageName to appLabel) }
    }

    fun dismissBlockedDialog() {
        _uiState.update { it.copy(showAppBlockedDialog = null) }
    }
}
