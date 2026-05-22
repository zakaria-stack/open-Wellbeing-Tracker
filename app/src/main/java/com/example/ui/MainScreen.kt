package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.AppUsageInfo
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekContainer
import com.example.ui.theme.SleekLightContainer
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekError
import com.example.ui.theme.SleekErrorContainer
import com.example.ui.theme.SleekOnErrorContainer
import com.example.ui.theme.SleekTextDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: DashboardViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var currentTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Trigger immediate refresh on resume
    LaunchedEffect(Unit) {
        viewModel.refreshUsageData()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Digital Wellbeing",
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-1).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "ZenFlow Tracker",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshUsageData() },
                        modifier = Modifier.testTag("refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            tint = SleekPrimary,
                            contentDescription = "Refresh usage metrics"
                        )
                    }

                    // Initial avatar placeholder "JD" from design theme
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SleekLightContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFFF3EDF7)
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Limits dashboard overview"
                        )
                    },
                    label = { Text("Dashboard") },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Focus mode setup"
                        )
                    },
                    label = { Text("Focus Mode") },
                    modifier = Modifier.testTag("nav_focus")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Permission Alert Cards
            PermissionBanners(uiState.hasUsagePermission)

            // Content Switcher
            Crossfade(
                targetState = currentTab,
                animationSpec = spring(),
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) { tab ->
                when (tab) {
                    0 -> DashboardTab(
                        uiState = uiState,
                        onAppClick = { viewModel.selectAppForTimer(it) }
                    )
                    1 -> FocusModeTab(
                        uiState = uiState,
                        onToggleAppFocus = { pkg, name, select ->
                            viewModel.toggleFocusSelected(pkg, name, select)
                        },
                        onToggleFocusMode = { viewModel.toggleFocusMode() }
                    )
                }
            }
        }

        // Timer Bottom-sheet / Dialog
        uiState.selectedAppForTimer?.let { app ->
            TimerSettingDialog(
                app = app,
                onDismiss = { viewModel.selectAppForTimer(null) },
                onSaveLimit = { minutes ->
                    viewModel.setAppLimit(app.packageName, app.appName, minutes)
                    viewModel.selectAppForTimer(null)
                },
                onRemoveLimit = {
                    viewModel.removeAppLimit(app.packageName)
                    viewModel.selectAppForTimer(null)
                }
            )
        }

        // Local Fallback Simulation Blocked dialog
        uiState.showAppBlockedDialog?.let { (pkg, appLabel) ->
            LocalBlockedDialog(
                appLabel = appLabel,
                onCloseApp = { viewModel.dismissBlockedDialog() },
                onAdd5Minutes = { viewModel.addExtraMinutes(pkg, 5) }
            )
        }
    }
}

@Composable
fun PermissionBanners(hasUsagePermission: Boolean) {
    val context = LocalContext.current
    var hasOverlayPermission by remember { mutableStateOf(true) }

    // Periodically re-check overlay settings
    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            hasOverlayPermission = Settings.canDrawOverlays(context)
        }
    }

    Column {
        if (!hasUsagePermission) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Usage Permission Warning",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Usage Permission Required",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "To track daily usage, please grant Usage Stats permissions in Settings.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val intent2 = Intent(Settings.ACTION_SETTINGS)
                                    context.startActivity(intent2)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("grant_usage_perm_btn")
                        ) {
                            Text("Grant Permission", color = Color.White)
                        }
                    }
                }
            }
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M && !hasOverlayPermission) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Overlay alerts",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Overlay Permission Optional",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "To draw screen-blocking overlays over other applications immediately when limits expire.",
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                try {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    val intent2 = Intent(Settings.ACTION_SETTINGS)
                                    context.startActivity(intent2)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("grant_overlay_perm_btn")
                        ) {
                            Text("Enable Overlays")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardTab(
    uiState: DashboardUiState,
    onAppClick: (AppUsageInfo) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item {
            UsageSummaryChart(
                totalTimeMs = uiState.totalTimeMs,
                apps = uiState.apps
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "APP BREAKDOWN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "View All",
                    color = SleekPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {}
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        if (uiState.apps.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Loading application stats...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(uiState.apps, key = { it.packageName }) { app ->
                AppUsageItem(
                    app = app,
                    onClick = { onAppClick(app) }
                )
            }
        }
    }
}

@Composable
fun AppUsageItem(
    app: AppUsageInfo,
    onClick: () -> Unit
) {
    val hrs = (app.durationMs / 1000L / 60L / 60L).toInt()
    val mins = ((app.durationMs / 1000L / 60L) % 60L).toInt()
    val limitMins = (app.limitMs / 1000L / 60L).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick)
            .testTag("app_item_${app.packageName}"),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (app.isBlocked) SleekError.copy(alpha = 0.4f) else SleekBorder.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Apply Grayscale Matrix filter if blocked
            val colorMatrix = remember(app.isBlocked) {
                ColorMatrix().apply {
                    if (app.isBlocked) setToSaturation(0f)
                }
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (app.isBlocked) Color(0xFFF1F1F1)
                        else if (app.appName == "Instagram" || app.packageName.contains("instagram")) Color(0xFFFEEFC3)
                        else if (app.appName == "Slack" || app.packageName.contains("slack")) Color(0xFFD2E3FC)
                        else SleekContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                val context = LocalContext.current
                val pm = context.packageManager
                val iconDrawable = remember(app.packageName) {
                    try {
                        pm.getApplicationIcon(app.packageName)
                    } catch (e: Exception) {
                        null
                    }
                }

                if (iconDrawable != null) {
                    AsyncImage(
                        model = iconDrawable,
                        contentDescription = "App Icon",
                        modifier = Modifier.size(36.dp),
                        colorFilter = ColorFilter.colorMatrix(colorMatrix)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = "Alternative Default Android Icon",
                        tint = if (app.isBlocked) Color.Gray else SleekPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                if (app.isBlocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(16.dp)
                            .background(SleekError, shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Lock indicator",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (app.isBlocked) Color.Gray else SleekTextDark,
                        textDecoration = if (app.isBlocked) TextDecoration.LineThrough else null
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (app.isBlocked) {
                    Text(
                        text = "Limit Reached (${limitMins}m)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekError
                    )
                } else if (app.limitMs > 0) {
                    val progress = (app.durationMs.toFloat() / app.limitMs.toFloat()).coerceIn(0f, 1f)
                    val remainingMins = maxOf(0, limitMins - mins)

                    Column {
                        // Progress bar track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(SleekLightContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .background(SleekPrimary)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(0.95f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (hrs > 0) "${hrs}h ${mins}m spent" else "${mins}m spent",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${remainingMins}m left",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekError
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (hrs > 0) "${hrs}h ${mins}m spent • No limit set" else "${mins}m spent • No limit set",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (app.isBlocked) {
                // inline viewModel retrieval context
                val scope = androidx.lifecycle.viewmodel.compose.viewModel<DashboardViewModel>()
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SleekErrorContainer)
                        .clickable { scope.addExtraMinutes(app.packageName, 5) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "+ 5 min",
                        color = SleekOnErrorContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (app.limitMs == 0L) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(SleekContainer, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(SleekPrimary, shape = CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun FocusModeTab(
    uiState: DashboardUiState,
    onToggleAppFocus: (String, String, Boolean) -> Unit,
    onToggleFocusMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Large aesthetic Focus Hero Card
        Card(
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (uiState.isFocusModeActive) {
                    SleekPrimary
                } else {
                    SleekContainer
                }
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (uiState.isFocusModeActive) Color.Transparent else SleekBorder.copy(alpha = 0.4f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (uiState.isFocusModeActive) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Focus status indicator",
                    tint = if (uiState.isFocusModeActive) Color.White else SleekPrimary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (uiState.isFocusModeActive) "Zen Mode Active" else "Pause Distractions",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.isFocusModeActive) Color.White else SleekTextDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (uiState.isFocusModeActive) {
                        "All selected distracting applications are now locked out to keep you hyper-focused."
                    } else {
                        "Pick the applications that break your focus, then lock them immediately with one-tap."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = if (uiState.isFocusModeActive) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Toggle ON / OFF switch Button
                Button(
                    onClick = { onToggleFocusMode() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isFocusModeActive) Color.White else SleekPrimary,
                        contentColor = if (uiState.isFocusModeActive) SleekPrimary else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(52.dp)
                        .testTag("toggle_focus_btn")
                ) {
                    Text(
                        text = if (uiState.isFocusModeActive) "End Focus Session" else "Start Zen Focus",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Apps to Pause",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(uiState.apps, key = { "focus_" + it.packageName }) { app ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        SleekBorder.copy(alpha = 0.4f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val context = LocalContext.current
                        val pm = context.packageManager
                        val iconDrawable = remember(app.packageName) {
                            try {
                                pm.getApplicationIcon(app.packageName)
                            } catch (e: Exception) {
                                null
                            }
                        }

                        if (iconDrawable != null) {
                            AsyncImage(
                                model = iconDrawable,
                                contentDescription = "Focus icon source",
                                modifier = Modifier.size(32.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Android,
                                contentDescription = "Focus default symbol",
                                tint = SleekPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = app.appName,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = SleekTextDark,
                            modifier = Modifier.weight(1f)
                        )

                        Checkbox(
                            checked = app.isFocusSelected,
                            onCheckedChange = { isChecked ->
                                onToggleAppFocus(app.packageName, app.appName, isChecked)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = SleekPrimary,
                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("focus_check_${app.packageName}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimerSettingDialog(
    app: AppUsageInfo,
    onDismiss: () -> Unit,
    onSaveLimit: (Int) -> Unit,
    onRemoveLimit: () -> Unit
) {
    var limitInput by remember {
        val currentLimitMin = (app.limitMs / 1000L / 60L).toInt()
        mutableStateOf(if (currentLimitMin > 0) currentLimitMin.toString() else "30")
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surfaceDim,
            modifier = Modifier.testTag("timer_setting_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.HourglassEmpty,
                    contentDescription = "Timer set icon dialog",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Configure Screen Timer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Set daily access timeout for ${app.appName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { limitInput = it.filter { char -> char.isDigit() } },
                    label = { Text("Daily Timer Limit (Minutes)") },
                    trailingIcon = { Text("min", modifier = Modifier.padding(end = 8.dp)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("timer_input")
                )

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (app.limitMs > 0) {
                        TextButton(
                            onClick = onRemoveLimit,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.testTag("timer_remove_btn")
                        ) {
                            Text("Remove Limit", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val limitMin = limitInput.toIntOrNull() ?: 30
                            onSaveLimit(if (limitMin <= 0) 30 else limitMin)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("timer_save_btn")
                    ) {
                        Text("Set Limit")
                    }
                }
            }
        }
    }
}

@Composable
fun LocalBlockedDialog(
    appLabel: String,
    onCloseApp: () -> Unit,
    onAdd5Minutes: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            tonalElevation = 8.dp,
            modifier = Modifier.testTag("local_blocked_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Screen locked alert icon",
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(54.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Time Limit Exceeded",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )

                Text(
                    text = "You have fully exhausted your allocated daily allowed screen time for $appLabel.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onAdd5Minutes,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add 5 Minutes")
                    }

                    Button(
                        onClick = onCloseApp,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close overlay")
                    }
                }
            }
        }
    }
}
