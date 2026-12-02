package com.example.ui.screens

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenSearchDesktop
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.BuildConfig
import com.example.R
import com.example.data.analyzer.ApiEndpointHealth
import com.example.data.analyzer.ApiServiceHealthState
import com.example.security.BiometricAuthHelper
import com.example.security.BiometricAvailability
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DevModeAmber
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor

private const val PRIVACY_POLICY_URL = "https://sites.google.com/view/privacypolicyforscamshield360/home"
private const val CONTACT_EMAIL = "mukulbolt9@gmail.com"

@Composable
fun SettingsScreen(
  isDarkTheme: Boolean,
  isDevMode: Boolean,
  isBiometricLockEnabled: Boolean,
  hasNotificationPermission: Boolean,
  isAccessibilityEnabled: Boolean,
  apiHealthReport: List<ApiEndpointHealth> = emptyList(),
  isCheckingApis: Boolean = false,
  onCheckAllApis: () -> Unit = {},
  onToggleTheme: () -> Unit,
  onToggleDevMode: () -> Unit,
  onSetBiometricLockEnabled: (Boolean) -> Unit,
  onSetBiometricPromptInProgress: (Boolean) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onOpenPromotionSettings: () -> Unit,
  onLaunchOverlay: () -> Unit,
  onReplayOnboarding: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val activity = remember(context) { context.findFragmentActivity() }

  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)

  var showPrivacyPolicyDialog by remember { mutableStateOf(false) }

  if (showPrivacyPolicyDialog) {
    val scrollState = rememberScrollState()
    AlertDialog(
      onDismissRequest = { showPrivacyPolicyDialog = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Security,
            contentDescription = null,
            tint = cyanAccent,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "ScamShield 360 Privacy Policy",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = colors.onSurface
          )
        }
      },
      text = {
        Column(
          modifier = Modifier
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp)
        ) {
          Text(
            text = "Last Updated: November 2026\n",
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            color = colors.onSurfaceVariant
          )
          Text(
            text = "1. Financial Privacy Guard (Banking Protection)\nScamShield 360 automatically detects verified financial, UPI, and banking apps. When active, all screen reading and text processing is immediately paused to ensure user balances, credentials, PINs, and personal financial transactions are NEVER captured or processed.\n",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurface,
            lineHeight = 17.sp
          )
          Text(
            text = "2. Zero-PII Redaction Engine\nBefore querying threat intelligence APIs (VirusTotal, PhishTank, urlscan), phone numbers, email addresses, names, and session tokens embedded within extracted text are automatically redacted locally on your device.\n",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurface,
            lineHeight = 17.sp
          )
          Text(
            text = "3. Accessibility Service Usage\nThe optional ScamShield Accessibility Service reads on-screen text solely to extract web links (URLs) for proactive phishing analysis. It never logs keystrokes, personal messages, or user passwords.\n",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurface,
            lineHeight = 17.sp
          )
          Text(
            text = "4. Data Storage & Local Encrypted Vault\nSecurity reports and threat scores are stored locally in an encrypted database on your device. You can clear or delete your audit history at any time from the Vault.\n",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurface,
            lineHeight = 17.sp
          )
          Text(
            text = "5. Contact Information\nFor privacy inquiries or questions, contact: $CONTACT_EMAIL",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = cyanAccent,
            fontWeight = FontWeight.Bold,
            lineHeight = 17.sp
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showPrivacyPolicyDialog = false
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
            context.startActivity(intent)
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color.White)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Open Web Policy", fontFamily = SpaceGrotesk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(imageVector = Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
          }
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showPrivacyPolicyDialog = false }) {
          Text("Close", fontFamily = SpaceGrotesk, fontSize = 12.sp)
        }
      },
      containerColor = colors.surface,
      shape = RoundedCornerShape(20.dp)
    )
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .padding(horizontal = 16.dp)
      .testTag("settings_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    item {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Settings & About",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = colors.onBackground
      )
      Text(
        text = "Theme preferences, system permissions, and privacy disclosures",
        fontFamily = SpaceGrotesk,
        fontSize = 12.sp,
        color = colors.onSurfaceVariant
      )
    }

    // Appearance & Power User Settings
    item {
      CyberGlassCard(cornerRadius = 22.dp, contentPadding = 0.dp) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
              contentDescription = null,
              tint = cyanAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Cyber Dark Theme",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.onSurface
              )
              Text(
                text = if (isDarkTheme) "Saved dark navy interface" else "Clean daylight palette",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          LiquidGlassSwitch(
            checked = isDarkTheme,
            onCheckedChange = { onToggleTheme() },
            modifier = Modifier.testTag("theme_toggle_button"),
            checkedTrackColor = CyberCyan
          )
        }

        SettingsDivider()

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Fingerprint,
              contentDescription = null,
              tint = if (isBiometricLockEnabled) safeAccent else cyanAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Biometric App Lock",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.onSurface
              )
              Text(
                text = if (isBiometricLockEnabled) {
                  "Protected by fingerprint, face, or screen lock"
                } else {
                  "Require fingerprint or face recognition on open"
                },
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          LiquidGlassSwitch(
            checked = isBiometricLockEnabled,
            onCheckedChange = { targetEnabled ->
              val hostActivity = activity
              if (hostActivity == null) {
                Toast.makeText(
                  context,
                  "Unable to launch biometric prompt from this context.",
                  Toast.LENGTH_SHORT
                ).show()
                return@LiquidGlassSwitch
              }
              if (targetEnabled) {
                when (BiometricAuthHelper.checkAvailability(context)) {
                  BiometricAvailability.AVAILABLE -> {
                    onSetBiometricPromptInProgress(true)
                    BiometricAuthHelper.authenticate(
                      activity = hostActivity,
                      title = "Enable Biometric App Lock",
                      subtitle = "Confirm fingerprint, face, or device PIN to lock ScamShield 360",
                      onSuccess = {
                        onSetBiometricPromptInProgress(false)
                        onSetBiometricLockEnabled(true)
                      },
                      onError = { message ->
                        onSetBiometricPromptInProgress(false)
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                      }
                    )
                  }
                  BiometricAvailability.NONE_ENROLLED -> {
                    Toast.makeText(
                      context,
                      "Set up a fingerprint, face unlock, or screen lock in Android Settings first.",
                      Toast.LENGTH_LONG
                    ).show()
                  }
                  BiometricAvailability.NO_HARDWARE,
                  BiometricAvailability.UNAVAILABLE -> {
                    Toast.makeText(
                      context,
                      "Biometric authentication hardware is unavailable on this device.",
                      Toast.LENGTH_LONG
                    ).show()
                  }
                }
              } else {
                if (BiometricAuthHelper.checkAvailability(context) == BiometricAvailability.AVAILABLE) {
                  onSetBiometricPromptInProgress(true)
                  BiometricAuthHelper.authenticate(
                    activity = hostActivity,
                    title = "Disable Biometric App Lock",
                    subtitle = "Verify your identity to turn off app lock",
                    onSuccess = {
                      onSetBiometricPromptInProgress(false)
                      onSetBiometricLockEnabled(false)
                    },
                    onError = { message ->
                      onSetBiometricPromptInProgress(false)
                      Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                  )
                } else {
                  onSetBiometricLockEnabled(false)
                }
              }
            },
            modifier = Modifier.testTag("settings_biometric_lock_switch"),
            checkedTrackColor = StatusSafe
          )
        }

        SettingsDivider()

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Build,
              contentDescription = null,
              tint = if (isDevMode) warnAccent else colors.onSurfaceVariant,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Developer Telemetry Mode",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.onSurface
              )
              Text(
                text = "Show raw IP, ASN routing, and layer risk matrix",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          LiquidGlassSwitch(
            checked = isDevMode,
            onCheckedChange = { onToggleDevMode() },
            modifier = Modifier.testTag("settings_dev_mode_switch"),
            checkedTrackColor = DevModeAmber
          )
        }
      }
    }

    // System Permissions & Screen Overlay
    item {
      CyberGlassCard(cornerRadius = 22.dp, contentPadding = 0.dp) {
        SettingsActionRow(
          icon = Icons.Default.CloudDone,
          iconTint = if (hasNotificationPermission) safeAccent else warnAccent,
          title = "Live Notification Permission",
          subtitle = if (hasNotificationPermission) "Granted • Live alerts enabled" else "Tap to allow live protection notifications",
          onClick = {
            if (!hasNotificationPermission) onRequestNotificationPermission() else onOpenPromotionSettings()
          }
        )
        SettingsDivider()
        SettingsActionRow(
          icon = Icons.Default.ScreenSearchDesktop,
          iconTint = if (isAccessibilityEnabled) safeAccent else warnAccent,
          title = "Accessibility Screen Reader",
          subtitle = if (isAccessibilityEnabled) "Active • Scanning visible URLs safely" else "Disabled • Tap to open Android Accessibility Settings",
          onClick = {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
              flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
          }
        )
        SettingsDivider()
        SettingsActionRow(
          icon = Icons.Default.AutoAwesome,
          iconTint = cyanAccent,
          title = "Launch Screen Scan Overlay",
          subtitle = "Open floating link scanner over your current screen",
          onClick = onLaunchOverlay
        )
      }
    }

    // Live API & Threat Intelligence Diagnostics
    item {
      CyberGlassCard(cornerRadius = 22.dp, glowAccent = cyanAccent.copy(alpha = 0.25f), contentPadding = 16.dp) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.NetworkCheck,
              contentDescription = null,
              tint = cyanAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Live API & Feed Diagnostics",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.onSurface
              )
              Text(
                text = "Verify Gemini AI, ML Classifier, OpenPhish & urlscan",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = onCheckAllApis,
            enabled = !isCheckingApis,
            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.testTag("run_api_health_check_button")
          ) {
            if (isCheckingApis) {
              CircularProgressIndicator(
                modifier = Modifier.size(14.dp),
                color = Color.White,
                strokeWidth = 2.dp
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Checking", fontFamily = SpaceGrotesk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            } else {
              Text("Check APIs", fontFamily = SpaceGrotesk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        if (apiHealthReport.isNotEmpty()) {
          Spacer(modifier = Modifier.height(12.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            apiHealthReport.forEach { itemHealth ->
              val badgeColor = when (itemHealth.state) {
                ApiServiceHealthState.ONLINE -> safeAccent
                ApiServiceHealthState.DEGRADED,
                ApiServiceHealthState.KEY_OPTIONAL_NOT_SET -> warnAccent
                ApiServiceHealthState.OFFLINE -> Color(0xFFEF4444)
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
                  .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = itemHealth.name,
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = colors.onSurface
                  )
                  Text(
                    text = itemHealth.detail,
                    fontFamily = SpaceGrotesk,
                    fontSize = 10.sp,
                    color = colors.onSurfaceVariant,
                    lineHeight = 13.sp
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = itemHealth.statusLabel,
                  fontFamily = JetBrainsMono,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = badgeColor
                )
              }
            }
          }
        }
      }
    }

    // Legal, Privacy Policy & Contact
    item {
      CyberGlassCard(cornerRadius = 22.dp, contentPadding = 0.dp) {
        SettingsActionRow(
          icon = Icons.Default.Description,
          iconTint = cyanAccent,
          title = "Official Privacy Policy",
          subtitle = "Read Zero-PII & Banking Privacy Guard policy",
          onClick = { showPrivacyPolicyDialog = true },
          testTag = "privacy_policy_button"
        )
        SettingsDivider()
        SettingsActionRow(
          icon = Icons.AutoMirrored.Filled.OpenInNew,
          iconTint = CyberBlue,
          title = "Web Privacy Policy",
          subtitle = PRIVACY_POLICY_URL,
          onClick = {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL)))
          }
        )
        SettingsDivider()
        SettingsActionRow(
          icon = Icons.Default.Email,
          iconTint = safeAccent,
          title = "Privacy & Support Contact",
          subtitle = CONTACT_EMAIL,
          onClick = {
            val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")).apply {
              putExtra(Intent.EXTRA_SUBJECT, "ScamShield 360 Inquiry")
            }
            context.startActivity(Intent.createChooser(emailIntent, "Contact Developer"))
          }
        )
      }
    }

    // About ScamShield360 & Onboarding Replay
    item {
      CyberGlassCard(cornerRadius = 22.dp, contentPadding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
              .border(1.dp, CyberBrandGradient, RoundedCornerShape(14.dp))
              .padding(6.dp),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_scamshield_logo),
              contentDescription = "ScamShield 360 Icon",
              modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "ScamShield 360",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.onSurface
              )
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(cyanAccent.copy(alpha = 0.16f))
                  .border(1.dp, cyanAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp)
                  .testTag("app_version_badge")
              ) {
                val isPreRelease = BuildConfig.VERSION_NAME.contains("beta", ignoreCase = true) ||
                  BuildConfig.VERSION_NAME.contains("alpha", ignoreCase = true) ||
                  BuildConfig.VERSION_NAME.contains("rc", ignoreCase = true)
                Text(
                  text = if (isPreRelease) "v${BuildConfig.VERSION_NAME}" else "v${BuildConfig.VERSION_NAME} Stable",
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = cyanAccent
                )
              }
            }
            Text(
              text = "AI-Powered Phishing & Fraud Defense Engine • Build ${BuildConfig.VERSION_CODE}",
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              color = colors.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
            .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
            .clickable(onClick = onReplayOnboarding)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("replay_onboarding_button"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              tint = cyanAccent,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Replay Welcome Onboarding",
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = colors.onSurface
            )
          }
          Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(92.dp))
    }
  }
}

@Composable
private fun SettingsActionRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String? = null
) {
  val colors = MaterialTheme.colorScheme
  val mod = Modifier
    .fillMaxWidth()
    .clickable(onClick = onClick)
    .padding(horizontal = 16.dp, vertical = 14.dp)
    .let { if (testTag != null) it.testTag(testTag) else it }

  Row(
    modifier = mod,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
      modifier = Modifier.size(20.dp)
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = colors.onSurface
      )
      Text(
        text = subtitle,
        fontFamily = SpaceGrotesk,
        fontSize = 11.sp,
        color = colors.onSurfaceVariant,
        maxLines = 1
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Icon(
      imageVector = Icons.Default.ChevronRight,
      contentDescription = null,
      tint = colors.onSurfaceVariant,
      modifier = Modifier.size(18.dp)
    )
  }
}

@Composable
private fun SettingsDivider() {
  val isDark = MaterialTheme.colorScheme.background.red < 0.5f
  HorizontalDivider(
    modifier = Modifier.padding(horizontal = 16.dp),
    thickness = 1.dp,
    color = if (isDark) CyberBorder.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  )
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
  is FragmentActivity -> this
  is ContextWrapper -> baseContext.findFragmentActivity()
  else -> null
}
