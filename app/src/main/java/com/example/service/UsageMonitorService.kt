package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.repository.WellbeingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UsageMonitorService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())
    private lateinit var repository: WellbeingRepository
    private var windowManager: WindowManager? = null
    private var overlayView: View? = null
    private var currentlyBlockedPackage: String? = null
    private var overlayLifecycleOwner: ServiceLifecycleOwner? = null

    companion object {
        const val CHANNEL_ID = "WellbeingTrackerServiceChannel"
        const val ALERT_CHANNEL_ID = "WellbeingTrackerAlertChannel"
        const val SERVICE_NOTIFICATION_ID = 1001
        const val ALERT_NOTIFICATION_ID_OFFSET = 2000

        fun start(context: Context) {
            val intent = Intent(context, UsageMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, UsageMonitorService::class.java)
            context.stopService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = WellbeingRepository(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        createNotificationChannels()
        startForeground(SERVICE_NOTIFICATION_ID, createServiceNotification())

        // Start monitoring loop
        serviceScope.launch {
            while (true) {
                try {
                    monitorForegroundApp()
                } catch (e: Exception) {
                    Log.e("UsageMonitorService", "Error in monitor loop", e)
                }
                delay(3000) // Sleep 3 seconds
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        dismissBlockedOverlay()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Background Precision Tracker",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors app usage and enforces healthy limits"
            }

            val alertChannel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Time Limits & Warning Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifies you when time limits are reached or close"
                enableVibration(true)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
            manager.createNotificationChannel(alertChannel)
        }
    }

    private fun createServiceNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Digital Wellbeing Active")
            .setContentText("Enforcing active screen limits in background")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentIntent(pendingIntent)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build()
    }

    private suspend fun monitorForegroundApp() {
        val topPackage = getForegroundPackageName() ?: return
        if (topPackage == packageName) {
            // Don't block our own app or run blocking overlay inside our app
            return
        }

        // Get detailed status of this app from repository
        val apps = repository.getTodayUsageInfo()
        val appInfo = apps.find { it.packageName == topPackage } ?: return

        if (appInfo.isBlocked) {
            // Launch overlay
            withContext(Dispatchers.Main) {
                showBlockedOverlay(appInfo.packageName, appInfo.appName)
            }

            // Post time up notification if not already sent
            sendTimeUpNotification(appInfo.packageName, appInfo.appName)
        } else {
            // Dismiss overlay if this app is no longer blocked (e.g. limit increased or different app)
            if (currentlyBlockedPackage == topPackage) {
                withContext(Dispatchers.Main) {
                    dismissBlockedOverlay()
                }
            }

            // Check if 5 minutes left warning is needed
            if (appInfo.limitMs > 0) {
                val remainingMs = appInfo.limitMs - appInfo.durationMs
                val fiveMinutesMs = 5 * 60 * 1000L
                if (remainingMs in 1..fiveMinutesMs) {
                    sendWarningNotification(appInfo.packageName, appInfo.appName, remainingMs)
                }
            }
        }
    }

    private fun getForegroundPackageName(): String? {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        // Query last 15 seconds of events
        val events = usageStatsManager.queryEvents(time - 15000, time) ?: return null
        val event = UsageEvents.Event()
        var lastResumedPackage: String? = null
        var lastResumedTime = 0L

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                if (event.timeStamp > lastResumedTime) {
                    lastResumedPackage = event.packageName
                    lastResumedTime = event.timeStamp
                }
            }
        }
        return lastResumedPackage
    }

    private suspend fun sendWarningNotification(packageName: String, appName: String, remainingMs: Long) {
        val appLimits = repository.appLimitsFlow.first()
        val appLimit = appLimits.find { it.packageName == packageName }

        val alreadySent = appLimit?.warningNotificationSent ?: false

        if (!alreadySent) {
            val minutesLeft = (remainingMs / 1000L / 60L).toInt() + 1
            val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
                .setContentTitle("Limit Approaching")
                .setContentText("You have exactly $minutesLeft minutes left for $appName.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(packageName.hashCode() + ALERT_NOTIFICATION_ID_OFFSET, notification)
            repository.setWarningNotificationSent(packageName, true)
        }
    }

    private suspend fun sendTimeUpNotification(packageName: String, appName: String) {
        val appLimits = repository.appLimitsFlow.first()
        val appLimit = appLimits.find { it.packageName == packageName }

        val alreadySent = appLimit?.finalNotificationSent ?: false

        if (!alreadySent) {
            val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
                .setContentTitle("Screen Timeout")
                .setContentText("Time is up for $appName!")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(packageName.hashCode() + ALERT_NOTIFICATION_ID_OFFSET + 1, notification)
            repository.setFinalNotificationSent(packageName, true)
        }
    }

    private fun showBlockedOverlay(pkg: String, label: String) {
        if (currentlyBlockedPackage == pkg) return
        dismissBlockedOverlay()

        currentlyBlockedPackage = pkg

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Log.w("UsageMonitorService", "Overlay permission not granted. Launching screen overlay inside App.")
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("BLOCKED_PACKAGE", pkg)
                putExtra("BLOCKED_LABEL", label)
            }
            startActivity(intent)
            return
        }

        val layoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        val lifecycleOwner = ServiceLifecycleOwner().apply {
            onCreate()
            onResume()
        }
        overlayLifecycleOwner = lifecycleOwner

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setContent {
                com.example.ui.theme.MyApplicationTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.95f))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Blocked App",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(72.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "Limit Reached",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "You have reached your daily screen limit for $label.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.LightGray,
                                textAlign = TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(32.dp))
                            
                            Button(
                                onClick = {
                                    val startMain = Intent(Intent.ACTION_MAIN).apply {
                                        addCategory(Intent.CATEGORY_HOME)
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    startActivity(startMain)
                                    dismissBlockedOverlay()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Close App", color = Color.White)
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            TextButton(
                                onClick = {
                                    serviceScope.launch {
                                        repository.addExtraMinutes(pkg, 5)
                                        withContext(Dispatchers.Main) {
                                            dismissBlockedOverlay()
                                        }
                                    }
                                }
                            ) {
                                Text(
                                    "Add 5 more minutes", 
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        try {
            windowManager?.addView(composeView, layoutParams)
            overlayView = composeView
        } catch (e: Exception) {
            Log.e("UsageMonitorService", "Failed to add system overlay view", e)
        }
    }

    private fun dismissBlockedOverlay() {
        currentlyBlockedPackage = null
        overlayLifecycleOwner?.onDestroy()
        overlayLifecycleOwner = null
        overlayView?.let {
            try {
                windowManager?.removeView(it)
            } catch (e: Exception) {
                Log.e("UsageMonitorService", "Failed to remove system overlay view", e)
            }
            overlayView = null
        }
    }
}

class ServiceLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    init {
        lifecycleRegistry.currentState = Lifecycle.State.INITIALIZED
    }

    fun onCreate() {
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
    }

    fun onResume() {
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    fun onDestroy() {
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        store.clear()
    }

    override val lifecycle: Lifecycle = lifecycleRegistry
    override val viewModelStore: ViewModelStore = store
    override val savedStateRegistry: SavedStateRegistry = savedStateRegistryController.savedStateRegistry
}
