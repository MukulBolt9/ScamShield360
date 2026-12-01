package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.credentials.CredentialManager
import com.example.security.BiometricAuthHelper
import com.example.security.BiometricAvailability
import com.example.security.GoogleAuthHelper
import com.example.security.configureAppCheck
import com.example.ui.ScamShieldApp
import com.example.ui.ScamShieldViewModel
import com.example.ui.components.CyberAmbientBackdrop
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberGradientButton
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusSuspicious

class MainActivity : FragmentActivity() {

  private val viewModel: ScamShieldViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    configureAppCheck(this, intent)
    enableEdgeToEdge()

    intent?.let { handleIntent(it) }

    setContent {
      val isDarkThemePreference by viewModel.isDarkTheme.collectAsStateWithLifecycle()
      val isDark = isDarkThemePreference ?: true
      val isBiometricLockEnabled by viewModel.isBiometricLockEnabled.collectAsStateWithLifecycle()
      val isAppUnlocked by viewModel.isAppUnlocked.collectAsStateWithLifecycle()
      var authErrorMessage by remember { mutableStateOf<String?>(null) }

      val launchBiometricUnlock: () -> Unit = {
        val availability = BiometricAuthHelper.checkAvailability(this@MainActivity)
        if (availability == BiometricAvailability.AVAILABLE) {
          authErrorMessage = null
          viewModel.setBiometricPromptInProgress(true)
          BiometricAuthHelper.authenticate(
            activity = this@MainActivity,
            title = getString(R.string.biometric_prompt_title),
            subtitle = getString(R.string.biometric_prompt_subtitle),
            onSuccess = {
              viewModel.setBiometricPromptInProgress(false)
              authErrorMessage = null
              viewModel.unlockApp()
            },
            onError = { error ->
              viewModel.setBiometricPromptInProgress(false)
              authErrorMessage = error
            }
          )
        } else {
          // Device credential/biometrics removed in OS settings while locked — fail open safely so user isn't permanently locked out
          authErrorMessage = null
          viewModel.unlockApp()
        }
      }

      // Runtime Notification Permission Request on Open (Android 13+)
      val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
      ) { isGranted ->
        viewModel.onNotificationPermissionResult(isGranted, this)
      }

      LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            viewModel.onNotificationPermissionResult(true, this@MainActivity)
          } else {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
          }
        } else {
          // Pre-Android 13 permissions are granted at install time
          viewModel.onNotificationPermissionResult(true, this@MainActivity)
        }
        val credentialManager = CredentialManager.create(this@MainActivity)
        GoogleAuthHelper.attemptAutoSignIn(
          context = this@MainActivity,
          credentialManager = credentialManager,
          scope = this,
          onAuthSuccess = { viewModel.refreshCurrentUser() },
          onUnauthenticated = {
            GoogleAuthHelper.ensureAnonymousSessionAsync(scope = this) {
              viewModel.refreshCurrentUser()
            }
          }
        )
      }

      LaunchedEffect(isBiometricLockEnabled, isAppUnlocked) {
        if (isBiometricLockEnabled && !isAppUnlocked) {
          launchBiometricUnlock()
        }
      }

      MyApplicationTheme(darkTheme = isDark) {
        if (isBiometricLockEnabled && !isAppUnlocked) {
          BiometricLockGate(
            errorMessage = authErrorMessage,
            onUnlockClick = launchBiometricUnlock
          )
        } else {
          ScamShieldApp(viewModel = viewModel)
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshPermissions(this)
    try {
      val notificationManager = getSystemService(android.content.Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
      notificationManager?.cancel(com.example.service.NotificationHelper.AUTO_ALERT_NOTIFICATION_ID)
    } catch (_: Exception) {}
  }

  override fun onStop() {
    super.onStop()
    if (!isChangingConfigurations) {
      viewModel.lockAppIfEnabled()
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleIntent(intent)
  }

  private fun handleIntent(intent: Intent) {
    val autoUrl = intent.getStringExtra("extra_auto_analyze_url")
      ?: intent.dataString?.takeIf { intent.action == Intent.ACTION_VIEW }
      ?: intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { intent.action == Intent.ACTION_SEND }
    if (!autoUrl.isNullOrBlank()) {
      viewModel.completeOnboarding()
      viewModel.selectTab(2)
      viewModel.onInputUrlChanged(autoUrl)
      viewModel.analyzeCurrentPayload(showDelay = true, openResultScreen = true)
    }
  }
}

@Composable
private fun BiometricLockGate(
  errorMessage: String?,
  onUnlockClick: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  CyberAmbientBackdrop {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp)
        .testTag("biometric_lock_gate"),
      contentAlignment = Alignment.Center
    ) {
      CyberGlassCard(
        modifier = Modifier.widthIn(max = 420.dp),
        cornerRadius = 24.dp,
        glowAccent = CyberCyan.copy(alpha = 0.45f),
        contentPadding = 24.dp
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
              .border(1.5.dp, CyberBrandGradient, RoundedCornerShape(18.dp))
              .padding(8.dp),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_scamshield_logo),
              contentDescription = stringResource(id = R.string.app_name),
              modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
            )
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = stringResource(id = R.string.biometric_lock_gate_title),
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = colors.onSurface,
            textAlign = TextAlign.Center
          )

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = stringResource(id = R.string.biometric_lock_gate_subtitle),
            fontFamily = SpaceGrotesk,
            fontSize = 13.sp,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
          )

          if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = errorMessage,
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = StatusSuspicious,
              textAlign = TextAlign.Center
            )
          }

          Spacer(modifier = Modifier.height(22.dp))

          CyberGradientButton(
            text = stringResource(id = R.string.biometric_unlock_button),
            onClick = onUnlockClick,
            icon = Icons.Default.Fingerprint,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("biometric_unlock_button")
          )
        }
      }
    }
  }
}
