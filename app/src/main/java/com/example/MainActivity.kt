package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.DashboardViewModel
import com.example.ui.MainScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

  private val viewModel: DashboardViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Inspect if launched from background service to enforce a mock-block overlay
    handleBlockedIntent(intent)

    setContent {
      MyApplicationTheme {
        MainScreen(viewModel = viewModel)
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleBlockedIntent(intent)
  }

  private fun handleBlockedIntent(intent: Intent?) {
    val blockedPkg = intent?.getStringExtra("BLOCKED_PACKAGE")
    val blockedLabel = intent?.getStringExtra("BLOCKED_LABEL")
    if (blockedPkg != null && blockedLabel != null) {
      viewModel.showBlockedDialog(blockedPkg, blockedLabel)
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshUsageData()
  }
}
