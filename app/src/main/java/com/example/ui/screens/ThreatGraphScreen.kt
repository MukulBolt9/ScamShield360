package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.analyzer.DomainAnalysis
import com.example.data.model.ThreatAnalysisResult
import com.example.data.model.ThreatLevel
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EvidenceMatrixCard
import com.example.ui.components.IdentityConsistencyCard
import com.example.ui.components.InfrastructureGraphView
import com.example.ui.theme.CyberBlue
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
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor

@Composable
fun ThreatGraphScreen(
  currentResult: ThreatAnalysisResult?,
  savedReports: List<ThreatAnalysisResult>,
  defangInput: String,
  defangOutput: String,
  typosquatInput: String,
  typosquatResult: DomainAnalysis?,
  isDevMode: Boolean,
  onDefangInputChanged: (String) -> Unit,
  onDefangText: () -> Unit,
  onRefangText: () -> Unit,
  onTyposquatInputChanged: (String) -> Unit,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)
  val dangerAccent = adaptiveDangerColor(isDark)

  val totalScans = savedReports.size
  val dangerCount = savedReports.count { it.threatLevel == ThreatLevel.DANGER }
  val suspiciousCount = savedReports.count { it.threatLevel == ThreatLevel.SUSPICIOUS }
  val safeCount = savedReports.count { it.threatLevel == ThreatLevel.SAFE }
  val avgRisk = if (totalScans > 0) savedReports.map { it.overallScore }.average().toInt() else 0

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(contentPadding)
      .padding(horizontal = 16.dp)
      .testTag("analytics_screen"),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Header + Real Telemetry Overview
    item {
      Spacer(modifier = Modifier.height(6.dp))
      Column {
        Text(
          text = if (isDevMode) "Threat Telemetry & Forensics" else "Analytics & Link Tools",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          color = colors.onBackground
        )
        Text(
          text = "Real local audit metrics, lookalike detection, and URL sanitizer",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant
        )
      }
    }

    // Real Aggregate Threat Analytics Card (Zero fake metrics)
    item {
      CyberGlassCard(
        cornerRadius = 22.dp,
        glowAccent = CyberBlue.copy(alpha = 0.5f),
        contentPadding = 18.dp
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isDevMode) Icons.Default.Build else Icons.AutoMirrored.Filled.ShowChart,
              contentDescription = null,
              tint = if (isDevMode) warnAccent else cyanAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Local Audit Telemetry",
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
              color = colors.onSurface
            )
          }
          Text(
            text = "Avg Risk $avgRisk/100",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = when {
              avgRisk >= 70 -> dangerAccent
              avgRisk >= 35 -> warnAccent
              else -> safeAccent
            }
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          AnalyticsCounterTile("Scans", "$totalScans", cyanAccent, Modifier.weight(1f))
          AnalyticsCounterTile("Danger", "$dangerCount", dangerAccent, Modifier.weight(1f))
          AnalyticsCounterTile("Warn", "$suspiciousCount", warnAccent, Modifier.weight(1f))
          AnalyticsCounterTile("Safe", "$safeCount", safeAccent, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Real proportional distribution bar
        val denom = totalScans.coerceAtLeast(1).toFloat()
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
        ) {
          if (totalScans > 0) {
            if (safeCount > 0) {
              Box(
                modifier = Modifier
                  .weight(safeCount / denom)
                  .fillMaxSize()
                  .background(StatusSafe)
              )
            }
            if (suspiciousCount > 0) {
              Box(
                modifier = Modifier
                  .weight(suspiciousCount / denom)
                  .fillMaxSize()
                  .background(StatusSuspicious)
              )
            }
            if (dangerCount > 0) {
              Box(
                modifier = Modifier
                  .weight(dangerCount / denom)
                  .fillMaxSize()
                  .background(StatusDanger)
              )
            }
          }
        }
      }
    }

    // Tool 1: Fake Lookalike Domain Checker
    item {
      CyberGlassCard(
        cornerRadius = 22.dp,
        glowAccent = StatusSuspicious.copy(alpha = 0.4f),
        contentPadding = 18.dp,
        modifier = Modifier.testTag("typosquat_checker_card")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Dns,
            contentDescription = null,
            tint = warnAccent,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Lookalike Domain Checker",
            fontFamily = SpaceGrotesk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
          )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Checks if a web address disguises characters (e.g. Cyrillic 'а' or '0' for 'o') to spoof trusted brands.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = typosquatInput,
          onValueChange = onTyposquatInputChanged,
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Enter Website Address", fontFamily = SpaceGrotesk, fontSize = 12.sp) },
          placeholder = { Text("e.g. paypa1.com, sbi-kyc.top", fontFamily = SpaceGrotesk, fontSize = 11.sp) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = warnAccent,
            unfocusedBorderColor = colors.outline,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant,
            unfocusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant
          ),
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = null,
              tint = warnAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        )

        if (typosquatResult != null) {
          val resultColor = when {
            typosquatResult.riskScore > 40 -> dangerAccent
            typosquatResult.riskScore > 15 -> warnAccent
            else -> safeAccent
          }

          Spacer(modifier = Modifier.height(12.dp))

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(if (isDark) Color(0xFF0B1B2D) else colors.surfaceVariant)
              .border(1.dp, resultColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .padding(14.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${typosquatResult.riskScore}/100 Risk",
                fontFamily = JetBrainsMono,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = resultColor
              )
              if (typosquatResult.targetBrandImpersonated != null) {
                Text(
                  text = "Spoofing: ${typosquatResult.targetBrandImpersonated}",
                  fontFamily = SpaceGrotesk,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = dangerAccent
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            if (typosquatResult.redFlags.isEmpty()) {
              Text(
                text = "No lookalike characters or brand spoofing detected.",
                fontFamily = SpaceGrotesk,
                fontSize = 12.sp,
                color = safeAccent
              )
            } else {
              typosquatResult.redFlags.forEach { flag ->
                Text(
                  text = "• $flag",
                  fontFamily = SpaceGrotesk,
                  fontSize = 12.sp,
                  color = resultColor,
                  modifier = Modifier.padding(vertical = 1.dp)
                )
              }
            }
          }
        }
      }
    }

    // Tool 2: URL Defanger & Sanitizer
    item {
      CyberGlassCard(
        cornerRadius = 22.dp,
        glowAccent = CyberPurple.copy(alpha = 0.4f),
        contentPadding = 18.dp,
        modifier = Modifier.testTag("url_defanger_card")
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = cyanAccent,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Safe Link Defanger",
            fontFamily = SpaceGrotesk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
          )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Neutralizes clickable URLs into safe non-clickable text (hxxp://evil[.]com) for reporting.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = defangInput,
          onValueChange = onDefangInputChanged,
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Input URL", fontFamily = SpaceGrotesk, fontSize = 12.sp) },
          placeholder = { Text("https://suspicious-site.com", fontFamily = SpaceGrotesk, fontSize = 11.sp) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = cyanAccent,
            unfocusedBorderColor = colors.outline,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            focusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant,
            unfocusedContainerColor = if (isDark) Color(0xFF0A192A) else colors.surfaceVariant
          )
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          CyberGradientButton(
            text = "Defang [ . ]",
            onClick = onDefangText,
            height = 48.dp,
            icon = Icons.Default.Shield,
            modifier = Modifier.weight(1f)
          )

          OutlinedButton(
            onClick = onRefangText,
            modifier = Modifier
              .weight(1f)
              .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface)
          ) {
            Icon(
              imageVector = Icons.Default.Lan,
              contentDescription = null,
              tint = colors.onSurfaceVariant,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Restore URL", fontFamily = SpaceGrotesk, fontSize = 12.sp)
          }
        }

        if (defangOutput.isNotBlank()) {
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(if (isDark) Color(0xFF0B1B2D) else colors.surfaceVariant)
              .border(1.dp, cyanAccent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = defangOutput,
              fontFamily = JetBrainsMono,
              fontSize = 12.sp,
              color = cyanAccent,
              modifier = Modifier.weight(1f)
            )
            IconButton(
              onClick = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Defanged URL", defangOutput))
                Toast.makeText(context, "Copied safe link text", Toast.LENGTH_SHORT).show()
              },
              modifier = Modifier.size(48.dp)
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy defanged link",
                tint = cyanAccent,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }

    // Active Investigation Forensics
    if (currentResult != null && currentResult.identityConsistency != null) {
      item { IdentityConsistencyCard(check = currentResult.identityConsistency) }
    }
    if (currentResult != null && currentResult.evidenceMatrix.isNotEmpty()) {
      item { EvidenceMatrixCard(evidenceList = currentResult.evidenceMatrix) }
    }
    if (currentResult != null) {
      item { InfrastructureGraphView(nodes = currentResult.infrastructurePath, isDevMode = isDevMode) }
    }

    item {
      Spacer(modifier = Modifier.height(92.dp))
    }
  }
}

@Composable
private fun AnalyticsCounterTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(if (isDark) Color(0xFF0A192A) else colors.surfaceVariant)
      .border(1.dp, if (isDark) Color(0xFF1D354D) else colors.outline, RoundedCornerShape(12.dp))
      .padding(horizontal = 8.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = value,
      fontFamily = SpaceGrotesk,
      fontWeight = FontWeight.Bold,
      fontSize = 17.sp,
      color = accent
    )
    Text(
      text = label,
      fontFamily = SpaceGrotesk,
      fontSize = 10.sp,
      color = colors.onSurfaceVariant
    )
  }
}
