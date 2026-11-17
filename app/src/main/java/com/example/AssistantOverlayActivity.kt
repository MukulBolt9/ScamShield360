package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.ui.components.AssistantOverlaySheet
import com.example.ui.theme.MyApplicationTheme

class AssistantOverlayActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val initialSharedText = intent?.getStringExtra(Intent.EXTRA_TEXT)
      ?: intent?.dataString
      ?: intent?.getStringExtra("scan_text")
      ?: ""

    val prefs = getSharedPreferences("scamshield_user_prefs", android.content.Context.MODE_PRIVATE)
    val isDark = if (prefs.contains("is_dark_theme")) prefs.getBoolean("is_dark_theme", true) else true

    setContent {
      MyApplicationTheme(darkTheme = isDark) {
        AssistantOverlaySheet(
          initialSharedText = initialSharedText,
          onDismiss = { finish() },
          onOpenInFullApp = { url ->
            val intent = Intent(this, MainActivity::class.java).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
              putExtra("extra_auto_analyze_url", url)
            }
            startActivity(intent)
            finish()
          }
        )
      }
    }
  }

  override fun finish() {
    super.finish()
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, android.R.anim.fade_out)
    } else {
      @Suppress("DEPRECATION")
      overridePendingTransition(0, android.R.anim.fade_out)
    }
  }
}
