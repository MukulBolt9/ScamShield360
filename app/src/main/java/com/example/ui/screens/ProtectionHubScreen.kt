package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.example.data.model.ThreatAnalysisResult
import com.example.data.repository.RadarTrend
import com.example.ui.QuizQuestion
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LiquidGlassSwitch
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious

@Composable
fun ProtectionHubScreen(
  selectedSubTab: Int,
  onSelectSubTab: (Int) -> Unit,
  isBackgroundGuardian: Boolean,
  isSamsungNowbarEnabled: Boolean,
  isPrivacyMode: Boolean,
  isAutomationMode: Boolean,
  isAccessibilityEnabled: Boolean,
  isBankingPrivacyShield: Boolean,
  isBankingAppCurrentlyActive: Boolean,
  detectedBankingAppName: String?,
  savedReports: List<ThreatAnalysisResult>,
  radarAlerts: List<RadarTrend>,
  quizQuestions: List<QuizQuestion>,
  userQuizAnswers: Map<Int, Int>,
  onToggleBackgroundGuardian: () -> Unit,
  onToggleSamsungNowbar: () -> Unit,
  onOpenPromotionSettings: () -> Unit,
  onTogglePrivacyMode: () -> Unit,
  onToggleAutomationMode: () -> Unit,
  onToggleBankingPrivacyShield: () -> Unit,
  onSelectReport: (ThreatAnalysisResult) -> Unit,
  onDeleteReport: (String) -> Unit,
  onClearAllReports: () -> Unit,
  onAnswerQuiz: (Int, Int) -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .testTag("protection_hub_screen")
  ) {
    // Header + Segmented Pill Selector
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
    ) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Protection & Vault",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = colors.onBackground
      )
      Text(
        text = "Real-time shields, encrypted reports & defense training",
        fontFamily = SpaceGrotesk,
        fontSize = 12.sp,
        color = colors.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(12.dp))

      val tabBarBackdrop = rememberLayerBackdrop()
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
      ) {
        Box(
          modifier = Modifier
            .matchParentSize()
            .layerBackdrop(tabBarBackdrop)
            .background(
              brush = Brush.horizontalGradient(
                colors = if (isDark) {
                  listOf(
                    Color(0xFF0A243C),
                    Color(0xFF144268),
                    Color(0xFF282058),
                    Color(0xFF0C2238)
                  )
                } else {
                  listOf(colors.surfaceVariant, Color.White, colors.surfaceVariant)
                }
              )
            )
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .drawBackdrop(
              backdrop = tabBarBackdrop,
              shape = { RoundedCornerShape(16.dp) },
              effects = {
                vibrancy()
                blur(4.dp.toPx())
                lens(
                  refractionHeight = 14.dp.toPx(),
                  refractionAmount = 32.dp.toPx(),
                  depthEffect = true,
                  chromaticAberration = true
                )
              },
              highlight = { Highlight.Default },
              onDrawSurface = {
                drawRect(if (isDark) Color(0x220E243D) else Color.White.copy(alpha = 0.42f))
              }
            )
            .border(
              width = 1.dp,
              brush = Brush.verticalGradient(
                listOf(
                  if (isDark) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.85f),
                  if (isDark) CyberCyan.copy(alpha = 0.22f) else colors.outline.copy(alpha = 0.45f)
                )
              ),
              shape = RoundedCornerShape(16.dp)
            )
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          val subTabs = listOf(
            0 to "Shields",
            1 to "Vault (${savedReports.size})",
            2 to "Academy"
          )
          subTabs.forEach { (idx, label) ->
            val active = selectedSubTab == idx
            Box(
              modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .then(
                  if (active) {
                    Modifier
                      .background(CyberBrandGradient)
                      .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                  } else {
                    Modifier.background(Color.Transparent)
                  }
                )
                .clickable { onSelectSubTab(idx) }
                .testTag("protection_subtab_$idx"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = label,
                fontFamily = SpaceGrotesk,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) Color.White else colors.onSurface
              )
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
    }

    when (selectedSubTab) {
      0 -> ShieldsTabContent(
        isBackgroundGuardian = isBackgroundGuardian,
        isSamsungNowbarEnabled = isSamsungNowbarEnabled,
        isPrivacyMode = isPrivacyMode,
        isAutomationMode = isAutomationMode,
        isAccessibilityEnabled = isAccessibilityEnabled,
        isBankingPrivacyShield = isBankingPrivacyShield,
        isBankingAppCurrentlyActive = isBankingAppCurrentlyActive,
        detectedBankingAppName = detectedBankingAppName,
        onToggleBackgroundGuardian = onToggleBackgroundGuardian,
        onToggleSamsungNowbar = onToggleSamsungNowbar,
        onOpenPromotionSettings = onOpenPromotionSettings,
        onTogglePrivacyMode = onTogglePrivacyMode,
        onToggleAutomationMode = onToggleAutomationMode,
        onToggleBankingPrivacyShield = onToggleBankingPrivacyShield
      )

      1 -> ThreatVaultScreen(
        reports = savedReports,
        radarAlerts = radarAlerts,
        onSelectReport = onSelectReport,
        onDeleteReport = onDeleteReport,
        onClearAll = onClearAllReports,
        contentPadding = PaddingValues(0.dp)
      )

      2 -> ScamAcademyScreen(
        questions = quizQuestions,
        userAnswers = userQuizAnswers,
        onAnswerSelected = onAnswerQuiz,
        contentPadding = PaddingValues(0.dp)
      )
    }
  }
}

@Composable
private fun ShieldsTabContent(
  isBackgroundGuardian: Boolean,
  isSamsungNowbarEnabled: Boolean,
  isPrivacyMode: Boolean,
  isAutomationMode: Boolean,
  isAccessibilityEnabled: Boolean,
  isBankingPrivacyShield: Boolean,
  isBankingAppCurrentlyActive: Boolean,
  detectedBankingAppName: String?,
  onToggleBackgroundGuardian: () -> Unit,
  onToggleSamsungNowbar: () -> Unit,
  onOpenPromotionSettings: () -> Unit,
  onTogglePrivacyMode: () -> Unit,
  onToggleAutomationMode: () -> Unit,
  onToggleBankingPrivacyShield: () -> Unit
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // 1. Live Background Protection
    item {
      ShieldToggleCard(
        icon = Icons.Default.NotificationsActive,
        accent = CyberCyan,
        title = "Live Background Protection",
        badge = if (isBackgroundGuardian) "ACTIVE" else "OFF",
        subtitle = "Audits incoming links continuously in the foreground service with low battery impact.",
        checked = isBackgroundGuardian,
        onCheckedChange = { onToggleBackgroundGuardian() }
      )
    }

    // 2. Android 16 Live Update & Samsung Now Bar
    item {
      CyberGlassCard(
        cornerRadius = 20.dp,
        glowAccent = CyberPurple.copy(alpha = 0.5f),
        contentPadding = 16.dp
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Smartphone,
              contentDescription = null,
              tint = CyberCyan,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Android 16 Live Update & Now Bar",
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = colors.onSurface
            )
          }

          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(CyberCyan.copy(alpha = 0.14f))
              .border(1.dp, CyberCyan.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
              .clickable(onClick = onOpenPromotionSettings)
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Promotions",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open Promotion Settings",
                tint = CyberCyan,
                modifier = Modifier.size(12.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Uses native Android Platform Live Updates for Pixel status chips and Samsung One UI Now Bar on lock screen & AOD.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Now Bar Meter Mode",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = colors.onSurface
          )
          LiquidGlassSwitch(
            checked = isSamsungNowbarEnabled,
            onCheckedChange = { onToggleSamsungNowbar() },
            checkedTrackColor = CyberPurple
          )
        }
      }
    }

    // 3. Banking & UPI Privacy Shield
    item {
      ShieldToggleCard(
        icon = Icons.Default.Security,
        accent = StatusSafe,
        title = "Banking & UPI Privacy Shield",
        badge = if (isBankingPrivacyShield) "PROTECTED" else "OFF",
        subtitle = "Automatically pauses screen reading inside GPay, PhonePe, YONO, HDFC, ICICI & SBI apps so balances and PINs stay strictly private.",
        extraNote = if (isBankingAppCurrentlyActive) "Shielding ${detectedBankingAppName ?: "Banking Suite"} right now" else null,
        checked = isBankingPrivacyShield,
        onCheckedChange = { onToggleBankingPrivacyShield() }
      )
    }

    // 4. Proactive Screen Auto-Guard
    item {
      CyberGlassCard(
        cornerRadius = 20.dp,
        glowAccent = if (isAccessibilityEnabled && isAutomationMode) CyberBlue.copy(alpha = 0.5f) else null,
        contentPadding = 16.dp
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = CyberCyan,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = "Proactive Screen Auto-Guard",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = colors.onSurface
              )
              Text(
                text = if (isAccessibilityEnabled) "Accessibility Service Connected" else "Accessibility Permission Needed",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = if (isAccessibilityEnabled) StatusSafe else StatusSuspicious
              )
            }
          }
          LiquidGlassSwitch(
            checked = isAutomationMode,
            onCheckedChange = { onToggleAutomationMode() },
            checkedTrackColor = CyberBlue
          )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Extracts and audits links visible inside SMS, WhatsApp & Chrome before you tap them.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )

        if (!isAccessibilityEnabled) {
          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(StatusSuspicious.copy(alpha = 0.14f))
              .border(1.dp, StatusSuspicious.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
              .clickable {
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                  flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
              }
              .padding(horizontal = 12.dp, vertical = 8.dp)
          ) {
            Text(
              text = "Open Accessibility Settings →",
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = StatusSuspicious
            )
          }
        }
      }
    }

    // 5. Zero-PII Local Redaction Engine
    item {
      ShieldToggleCard(
        icon = Icons.Default.Lock,
        accent = StatusSafe,
        title = "Zero-PII Redaction Engine",
        badge = if (isPrivacyMode) "STRICT" else "OFF",
        subtitle = "Strips phone numbers, emails, and query tokens on-device before querying external threat feeds.",
        checked = isPrivacyMode,
        onCheckedChange = { onTogglePrivacyMode() }
      )
    }

    item {
      Spacer(modifier = Modifier.height(92.dp))
    }
  }
}

@Composable
private fun ShieldToggleCard(
  icon: ImageVector,
  accent: Color,
  title: String,
  badge: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  extraNote: String? = null
) {
  val colors = MaterialTheme.colorScheme

  CyberGlassCard(
    cornerRadius = 20.dp,
    glowAccent = if (checked) accent.copy(alpha = 0.45f) else null,
    contentPadding = 16.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) accent else colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = title,
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = colors.onSurface,
            modifier = Modifier.weight(1f, fill = false)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (checked) accent.copy(alpha = 0.16f) else colors.outline.copy(alpha = 0.3f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = badge,
              fontFamily = JetBrainsMono,
              fontSize = 8.sp,
              fontWeight = FontWeight.Bold,
              color = if (checked) accent else colors.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = subtitle,
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )

        if (extraNote != null) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = extraNote,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = StatusSafe
          )
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      LiquidGlassSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        checkedTrackColor = accent
      )
    }
  }
}
