package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScamPreset
import com.example.data.model.ThreatAnalysisResult
import com.example.data.model.ThreatLevel
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.CyberIconCircleButton
import com.example.ui.components.NotificationPermissionCard
import com.example.ui.components.OverlayPermissionCard
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious

@Composable
fun ScannerScreen(
  inputText: String,
  inputUrl: String,
  isAnalyzing: Boolean,
  analysisProgress: String,
  currentResult: ThreatAnalysisResult?,
  presets: List<ScamPreset>,
  hasNotificationPermission: Boolean,
  isNotificationBannerDismissed: Boolean,
  isAccessibilityEnabled: Boolean,
  isAccessibilityBannerDismissed: Boolean,
  latestAutoScanResult: ThreatAnalysisResult?,
  onRequestNotificationPermission: () -> Unit,
  onDismissNotificationBanner: () -> Unit,
  onDismissAccessibilityBanner: () -> Unit,
  onInputTextChanged: (String) -> Unit,
  onInputUrlChanged: (String) -> Unit,
  onClearInputs: () -> Unit,
  onLoadPreset: (ScamPreset) -> Unit,
  onAnalyze: () -> Unit,
  onOpenCurrentResult: () -> Unit,
  onOpenAssistantOverlay: () -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .padding(horizontal = 16.dp)
      .testTag("scanner_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Header
    item {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Smart Threat Scanner",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = colors.onBackground
          )
          Text(
            text = "Zero-PII sandbox probe for messages & links",
            fontFamily = SpaceGrotesk,
            fontSize = 12.sp,
            color = colors.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        CyberIconCircleButton(
          icon = Icons.Default.AutoAwesome,
          contentDescription = "Quick Screen Scan Over Any App",
          tint = CyberCyan,
          onClick = onOpenAssistantOverlay,
          modifier = Modifier.testTag("quick_screen_scan_button")
        )
      }
    }

    // Recent Result Quick Open Pill
    if (currentResult != null && !isAnalyzing) {
      item {
        val levelColor = when (currentResult.threatLevel) {
          ThreatLevel.DANGER -> StatusDanger
          ThreatLevel.SUSPICIOUS -> StatusSuspicious
          ThreatLevel.SAFE -> StatusSafe
        }
        CyberGlassCard(
          cornerRadius = 18.dp,
          glowAccent = levelColor,
          onClick = onOpenCurrentResult,
          contentPadding = 14.dp,
          modifier = Modifier.testTag("last_scan_summary_card")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(levelColor.copy(alpha = 0.16f))
                  .border(1.dp, levelColor.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = when (currentResult.threatLevel) {
                    ThreatLevel.DANGER -> Icons.Default.Warning
                    ThreatLevel.SUSPICIOUS -> Icons.Default.Shield
                    ThreatLevel.SAFE -> Icons.Default.CheckCircle
                  },
                  contentDescription = null,
                  tint = levelColor,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Latest: ${currentResult.threatLevel.simpleTitle}",
                  fontFamily = SpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = levelColor,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = currentResult.inputUrl.ifBlank { currentResult.attackVector },
                  fontFamily = JetBrainsMono,
                  fontSize = 10.sp,
                  color = colors.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "View",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = CyberCyan
              )
              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Open Scan Result",
                tint = CyberCyan,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }

    // Proactive Auto-Guard Alert Banner
    if (latestAutoScanResult != null) {
      item {
        val alertBorder = if (latestAutoScanResult.threatLevel == ThreatLevel.DANGER) StatusDanger else StatusSuspicious
        CyberGlassCard(
          cornerRadius = 18.dp,
          glowAccent = alertBorder,
          onClick = {
            onInputUrlChanged(latestAutoScanResult.inputUrl)
            onInputTextChanged(latestAutoScanResult.inputMessage)
            onAnalyze()
          },
          contentPadding = 14.dp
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
                tint = alertBorder,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "PROACTIVE SCREEN ALERT • ${latestAutoScanResult.overallScore}/100",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = alertBorder
              )
            }
            Text(
              text = "Analyze →",
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = CyberCyan
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = latestAutoScanResult.inputUrl,
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    // Optional Notification / Accessibility Permission Cards
    if (!hasNotificationPermission && !isNotificationBannerDismissed) {
      item {
        NotificationPermissionCard(
          onRequestPermission = onRequestNotificationPermission,
          onDismiss = onDismissNotificationBanner
        )
      }
    }

    if (!isAccessibilityEnabled && !isAccessibilityBannerDismissed) {
      item {
        OverlayPermissionCard(
          onDismiss = onDismissAccessibilityBanner
        )
      }
    }

    // Input Card
    item {
      CyberGlassCard(
        cornerRadius = 24.dp,
        glowAccent = CyberCyan.copy(alpha = 0.5f),
        contentPadding = 18.dp
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Analyze Message or Link",
            fontFamily = SpaceGrotesk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
          )

          if (inputText.isNotBlank() || inputUrl.isNotBlank()) {
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClearInputs() }
                .padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = "Clear",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Clear",
                fontFamily = SpaceGrotesk,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = inputText,
          onValueChange = onInputTextChanged,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("message_input"),
          label = {
            Text("Suspicious message or SMS", fontFamily = SpaceGrotesk, fontSize = 12.sp)
          },
          placeholder = {
            Text(
              "e.g. 'USPS: Package held due to incomplete address...'",
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant
            )
          },
          minLines = 2,
          maxLines = 4,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberCyan,
            unfocusedBorderColor = colors.outline,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant,
            unfocusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant
          ),
          shape = RoundedCornerShape(14.dp),
          trailingIcon = {
            IconButton(
              onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val item = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
                if (!item.isNullOrBlank()) {
                  onInputTextChanged(item)
                  Toast.makeText(context, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                }
              }
            ) {
              Icon(
                imageVector = Icons.Default.ContentPaste,
                contentDescription = "Paste message",
                tint = CyberCyan,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = inputUrl,
          onValueChange = onInputUrlChanged,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("url_input"),
          label = {
            Text("Link URL", fontFamily = SpaceGrotesk, fontSize = 12.sp)
          },
          placeholder = {
            Text(
              "https://example.com/verify...",
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant
            )
          },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberCyan,
            unfocusedBorderColor = colors.outline,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant,
            unfocusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant
          ),
          shape = RoundedCornerShape(14.dp),
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Link,
              contentDescription = null,
              tint = CyberCyan,
              modifier = Modifier.size(18.dp)
            )
          }
        )

        Spacer(modifier = Modifier.height(16.dp))

        CyberGradientButton(
          text = if (isAnalyzing) "Scanning Safely..." else "Check Link Safely",
          onClick = onAnalyze,
          enabled = !isAnalyzing && (inputText.isNotBlank() || inputUrl.isNotBlank()),
          icon = Icons.Default.Security,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("analyze_safely_button")
        )

        if (isAnalyzing) {
          Spacer(modifier = Modifier.height(12.dp))
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .clip(CircleShape),
            color = CyberCyan,
            trackColor = colors.outline.copy(alpha = 0.4f)
          )
          if (analysisProgress.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = analysisProgress,
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              color = CyberCyan
            )
          }
        }
      }
    }

    // Preset Scenarios Carousel
    item {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Test Example Scenarios",
            fontFamily = SpaceGrotesk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
          )
          Text(
            text = "Tap to audit",
            fontFamily = SpaceGrotesk,
            fontSize = 11.sp,
            color = colors.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          items(presets) { preset ->
            CyberPresetCard(
              preset = preset,
              onClick = { onLoadPreset(preset) }
            )
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(92.dp))
    }
  }
}

@Composable
private fun CyberPresetCard(
  preset: ScamPreset,
  onClick: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val chipColor = when (preset.expectedRisk) {
    ThreatLevel.DANGER -> StatusDanger
    ThreatLevel.SUSPICIOUS -> StatusSuspicious
    ThreatLevel.SAFE -> StatusSafe
  }

  val scenarioIcon = when (preset.expectedRisk) {
    ThreatLevel.DANGER -> Icons.Default.Warning
    ThreatLevel.SUSPICIOUS -> Icons.Default.Shield
    ThreatLevel.SAFE -> Icons.Default.CheckCircle
  }

  CyberGlassCard(
    cornerRadius = 18.dp,
    glowAccent = chipColor.copy(alpha = 0.45f),
    onClick = onClick,
    contentPadding = 14.dp,
    modifier = Modifier.width(196.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = preset.category,
        fontFamily = JetBrainsMono,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = CyberBlue
      )
      Box(
        modifier = Modifier
          .size(22.dp)
          .clip(CircleShape)
          .background(chipColor.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = scenarioIcon,
          contentDescription = null,
          tint = chipColor,
          modifier = Modifier.size(13.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
      text = preset.title,
      fontFamily = SpaceGrotesk,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      color = colors.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = preset.snippet,
      fontFamily = SpaceGrotesk,
      fontSize = 11.sp,
      color = colors.onSurfaceVariant,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      lineHeight = 14.sp
    )
  }
}
