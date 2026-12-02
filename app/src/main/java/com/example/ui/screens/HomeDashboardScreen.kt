package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ThreatAnalysisResult
import com.example.data.model.ThreatLevel
import com.example.ui.DashboardSecurityMetrics
import com.example.ui.components.CyberAnimatedWaveform
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberCircularHalo
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberIconCircleButton
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.DevModeAmber
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptiveDangerColor
import com.example.ui.theme.adaptivePurple
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor

@Composable
fun HomeDashboardScreen(
  metrics: DashboardSecurityMetrics,
  isDevMode: Boolean,
  isBankingPrivacyActive: Boolean,
  hasNotificationPermission: Boolean,
  latestAutoScanResult: ThreatAnalysisResult?,
  savedReportsCount: Int,
  onNotificationClick: () -> Unit,
  onOpenSmartScan: () -> Unit,
  onLaunchScreenOverlay: () -> Unit,
  onOpenDomainAudit: () -> Unit,
  onOpenPrivacyShields: () -> Unit,
  onOpenVault: () -> Unit,
  onInspectLatestAlert: (ThreatAnalysisResult) -> Unit,
  onToggleDevMode: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val safeColor = adaptiveSafeColor(isDark)
  val warnColor = adaptiveWarnColor(isDark)
  val dangerColor = adaptiveDangerColor(isDark)
  val cyanColor = adaptiveCyan(isDark)

  val scoreColor = when {
    metrics.postureScore >= 75 -> safeColor
    metrics.postureScore >= 45 -> warnColor
    else -> dangerColor
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .padding(horizontal = 16.dp)
      .testTag("home_dashboard_screen"),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // Header
    item {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(if (isDark) Color(0xFF102438) else colors.surface)
              .border(1.5.dp, CyberBrandGradient, CircleShape)
              .padding(6.dp),
            contentAlignment = Alignment.Center
          ) {
            Image(
              painter = painterResource(id = R.drawable.ic_scamshield_logo),
              contentDescription = "ScamShield 360",
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column {
            Text(
              text = "Welcome back,",
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "ScamShield 360",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colors.onBackground
              )
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(
                    if (isDevMode) {
                      Brush.horizontalGradient(listOf(DevModeAmber, StatusDanger))
                    } else {
                      CyberBrandGradient
                    }
                  )
                  .clickable(onClick = onToggleDevMode)
                  .padding(horizontal = 8.dp, vertical = 2.dp)
                  .testTag("dev_mode_toggle")
              ) {
                Text(
                  text = if (isDevMode) "DEV" else "SHIELD",
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.sp,
                  color = Color.White
                )
              }
            }
          }
        }

        CyberIconCircleButton(
          icon = Icons.Outlined.Notifications,
          contentDescription = "Alerts & Notifications",
          onClick = onNotificationClick,
          showBadgeDot = !hasNotificationPermission || latestAutoScanResult != null,
          modifier = Modifier.testTag("dashboard_notification_btn")
        )
      }
    }

    // Hero Security Score Card
    item {
      CyberGlassCard(
        cornerRadius = 24.dp,
        glowAccent = scoreColor,
        contentPadding = 18.dp,
        modifier = Modifier.testTag("security_score_card")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Security Score",
              fontFamily = SpaceGrotesk,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
              Text(
                text = "${metrics.postureScore}",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp,
                lineHeight = 46.sp,
                color = colors.onSurface
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "/100",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 7.dp)
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = metrics.statusLabel,
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = scoreColor
            )
            Spacer(modifier = Modifier.height(8.dp))
            CyberAnimatedWaveform(
              accentColor = scoreColor,
              modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(28.dp)
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          CyberCircularHalo(
            score = metrics.postureScore,
            modifier = Modifier.size(116.dp)
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Three Inset Statistics Tiles
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          DashboardStatTile(
            title = "Threats Blocked",
            value = "${metrics.threatsBlockedCount}",
            badge = if (metrics.threatsBlockedCount > 0) "Flagged" else "Clean",
            badgeColor = if (metrics.threatsBlockedCount > 0) dangerColor else safeColor,
            modifier = Modifier.weight(1f)
          )
          DashboardStatTile(
            title = "Active Guards",
            value = "${metrics.activeGuardsCount}/${metrics.totalGuardsCount}",
            badge = if (metrics.activeGuardsCount >= 3) "Strong" else "Setup",
            badgeColor = if (metrics.activeGuardsCount >= 3) safeColor else warnColor,
            modifier = Modifier.weight(1f)
          )
          DashboardStatTile(
            title = "Scans Done",
            value = "${metrics.totalScansCount}",
            badge = "${metrics.safeChecksCount} Safe",
            badgeColor = cyanColor,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // Live Alert Banner if Banking Shield paused or Auto-Guard intercepted a suspicious screen link
    if (isBankingPrivacyActive) {
      item {
        CyberGlassCard(
          cornerRadius = 16.dp,
          glowAccent = safeColor,
          contentPadding = 14.dp
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Lock,
              contentDescription = null,
              tint = safeColor,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "FINANCIAL PRIVACY GUARD ACTIVE",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = safeColor
              )
              Text(
                text = "Screen reading paused automatically inside banking or UPI app.",
                fontFamily = SpaceGrotesk,
                fontSize = 12.sp,
                color = colors.onSurface
              )
            }
          }
        }
      }
    }

    if (latestAutoScanResult != null) {
      item {
        val alertTint = if (latestAutoScanResult.threatLevel == ThreatLevel.DANGER) dangerColor else warnColor
        CyberGlassCard(
          cornerRadius = 16.dp,
          glowAccent = alertTint,
          onClick = { onInspectLatestAlert(latestAutoScanResult) },
          contentPadding = 14.dp
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = alertTint,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "AUTO-GUARD INTERCEPTED LINK • ${latestAutoScanResult.overallScore}/100",
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = alertTint
                )
                Text(
                  text = latestAutoScanResult.inputUrl.ifBlank { latestAutoScanResult.verdictTitle },
                  fontFamily = SpaceGrotesk,
                  fontSize = 12.sp,
                  color = colors.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
            Icon(
              imageVector = Icons.Default.ChevronRight,
              contentDescription = "Inspect Alert",
              tint = alertTint
            )
          }
        }
      }
    }

    // Quick Actions Section
    item {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Quick Actions",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = colors.onBackground
          )
          Text(
            text = "View All",
            fontFamily = SpaceGrotesk,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable(onClick = onOpenSmartScan)
              .padding(horizontal = 6.dp, vertical = 4.dp)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        CyberGlassCard(
          cornerRadius = 22.dp,
          contentPadding = 0.dp
        ) {
          QuickActionRow(
            icon = Icons.Default.QrCodeScanner,
            iconTint = cyanColor,
            title = "Smart Scan",
            subtitle = "Inspect suspicious SMS messages or URLs safely",
            onClick = onOpenSmartScan,
            testTag = "quick_action_smart_scan"
          )
          ActionDivider()
          QuickActionRow(
            icon = Icons.Default.AutoAwesome,
            iconTint = CyberBlue,
            title = "Screen Scan Overlay",
            subtitle = "Verify visible links over WhatsApp, Mail & Chrome",
            onClick = onLaunchScreenOverlay,
            testTag = "quick_screen_scan_button"
          )
          ActionDivider()
          QuickActionRow(
            icon = Icons.Default.Dns,
            iconTint = adaptivePurple(isDark),
            title = "Lookalike Domain Audit",
            subtitle = "Detect homoglyphs & safely defang URLs",
            onClick = onOpenDomainAudit,
            testTag = "quick_action_domain_audit"
          )
          ActionDivider()
          QuickActionRow(
            icon = Icons.Default.Shield,
            iconTint = safeColor,
            title = "Privacy & Banking Shield",
            subtitle = "${metrics.activeGuardsCount} of ${metrics.totalGuardsCount} real-time shields active",
            onClick = onOpenPrivacyShields,
            testTag = "quick_action_privacy_shield"
          )
          ActionDivider()
          QuickActionRow(
            icon = Icons.Default.FolderOpen,
            iconTint = warnColor,
            title = "Threat Vault & History",
            subtitle = "$savedReportsCount saved local security reports",
            onClick = onOpenVault,
            testTag = "quick_action_vault"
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
private fun DashboardStatTile(
  title: String,
  value: String,
  badge: String,
  badgeColor: Color,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Column(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
      .border(1.dp, if (isDark) Color(0xFF1D354D) else colors.outline, RoundedCornerShape(14.dp))
      .padding(horizontal = 10.dp, vertical = 10.dp)
  ) {
    Text(
      text = title,
      fontFamily = SpaceGrotesk,
      fontSize = 10.sp,
      color = colors.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = value,
      fontFamily = SpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 17.sp,
      color = colors.onSurface,
      maxLines = 1
    )
    Spacer(modifier = Modifier.height(2.dp))
    Text(
      text = badge,
      fontFamily = JetBrainsMono,
      fontSize = 9.sp,
      fontWeight = FontWeight.SemiBold,
      color = badgeColor,
      maxLines = 1
    )
  }
}

@Composable
private fun QuickActionRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 14.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (isDark) Color(0xFF183149) else colors.surfaceVariant)
        .border(1.dp, if (isDark) Color(0xFF284867) else colors.outline, RoundedCornerShape(12.dp)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(19.dp)
      )
    }

    Spacer(modifier = Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = colors.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Spacer(modifier = Modifier.height(1.dp))
      Text(
        text = subtitle,
        fontFamily = SpaceGrotesk,
        fontSize = 11.sp,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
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
private fun ActionDivider() {
  val isDark = MaterialTheme.colorScheme.background.red < 0.5f
  HorizontalDivider(
    modifier = Modifier.padding(horizontal = 16.dp),
    thickness = 1.dp,
    color = if (isDark) CyberBorder.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  )
}
