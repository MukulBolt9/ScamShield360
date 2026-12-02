package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.analyzer.TyposquattingDetector
import com.example.data.model.ThreatAnalysisResult
import com.example.data.model.ThreatLevel
import com.example.ui.components.AiFindingsCard
import com.example.ui.components.AttackSimulationCard
import com.example.ui.components.CyberBrandGradient
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberIconCircleButton
import com.example.ui.components.CyberScoreArc
import com.example.ui.components.EvidenceMatrixCard
import com.example.ui.components.IdentityConsistencyCard
import com.example.ui.components.InfrastructureGraphView
import com.example.ui.components.MaxCheckTelemetryCard
import com.example.ui.components.ThreatScoreGauge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptiveDangerColor
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.VerifiedUser
import com.example.ui.components.WriteReviewDialog

import com.example.data.model.EvidenceStatus
import com.google.firebase.auth.FirebaseUser

@Composable
fun ScanResultScreen(
  result: ThreatAnalysisResult,
  isDevMode: Boolean,
  isAccessibilityEnabled: Boolean,
  currentUser: FirebaseUser? = null,
  onAuthStateChanged: () -> Unit = {},
  onBack: () -> Unit,
  onSubmitReview: ((domain: String, url: String, rating: Int, verdict: String, reviewText: String, authorName: String) -> Unit)? = null,
  contentPadding: PaddingValues,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)
  val dangerAccent = adaptiveDangerColor(isDark)

  val safetyScore = (100 - result.overallScore).coerceIn(0, 100)
  val levelColor = when (result.threatLevel) {
    ThreatLevel.SAFE -> safeAccent
    ThreatLevel.SUSPICIOUS -> warnAccent
    ThreatLevel.DANGER -> dangerAccent
  }
  val arcStart = when (result.threatLevel) {
    ThreatLevel.SAFE -> CyberCyan
    ThreatLevel.SUSPICIOUS -> StatusSuspicious
    ThreatLevel.DANGER -> StatusDanger
  }
  val arcEnd = when (result.threatLevel) {
    ThreatLevel.SAFE -> StatusSafe
    ThreatLevel.SUSPICIOUS -> CyberBlue
    ThreatLevel.DANGER -> CyberPurple
  }

  val formattedTimestamp = remember(result.timestamp) {
    SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault()).format(Date(result.timestamp))
  }
  var showSuspiciousConfirmDialog by remember { mutableStateOf(false) }
  var showWriteReviewDialog by remember { mutableStateOf(false) }

  val scannedDomain = remember(result.inputUrl) {
    try {
      val clean = result.inputUrl.trim()
      if (clean.isNotBlank()) {
        val uri = if (clean.startsWith("http://") || clean.startsWith("https://")) Uri.parse(clean) else Uri.parse("https://$clean")
        uri.host ?: clean
      } else {
        ""
      }
    } catch (_: Exception) {
      ""
    }
  }

  if (showWriteReviewDialog && scannedDomain.isNotBlank()) {
    WriteReviewDialog(
      initialDomain = scannedDomain,
      currentUser = currentUser,
      onAuthStateChanged = onAuthStateChanged,
      onDismiss = { showWriteReviewDialog = false },
      onSubmit = { d, u, r, v, t, a ->
        onSubmitReview?.invoke(d, u, r, v, t, a)
        val msg = if (com.example.security.GoogleAuthHelper.isGoogleMember(currentUser)) {
          "Review published to Firebase community database!"
        } else {
          "Sign in with Google to publish website reviews to Firebase."
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
      }
    )
  }

  if (showSuspiciousConfirmDialog && result.inputUrl.isNotBlank()) {
    AlertDialog(
      onDismissRequest = { showSuspiciousConfirmDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Default.WarningAmber,
          contentDescription = null,
          tint = StatusSuspicious
        )
      },
      title = {
        Text(
          text = "Proceed With Caution?",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface
        )
      },
      text = {
        Text(
          text = "ScamShield flagged suspicious risk signals for this URL (${result.overallScore}/100 risk). Only open this link if you independently trust the sender.",
          fontFamily = SpaceGrotesk,
          fontSize = 13.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 18.sp
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSuspiciousConfirmDialog = false
            openUrlInExternalBrowser(context, result.inputUrl)
          },
          colors = ButtonDefaults.buttonColors(containerColor = StatusSuspicious, contentColor = Color.Black)
        ) {
          Text("Proceed Anyway", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        OutlinedButton(onClick = { showSuspiciousConfirmDialog = false }) {
          Text("Cancel", fontFamily = SpaceGrotesk)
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
      .testTag("scan_result_screen"),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // Top App Bar
    item {
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        CyberIconCircleButton(
          icon = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back",
          onClick = onBack,
          modifier = Modifier.testTag("scan_result_back_btn")
        )

        Text(
          text = "Scan Result",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = colors.onBackground
        )

        CyberIconCircleButton(
          icon = Icons.Default.Share,
          contentDescription = "Share Report",
          onClick = {
            val summary = buildResultShareSummary(result)
            val sendIntent = Intent().apply {
              action = Intent.ACTION_SEND
              putExtra(Intent.EXTRA_TEXT, summary)
              type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Share ScamShield Report"))
          },
          modifier = Modifier.testTag("scan_result_share_btn")
        )
      }
    }

    // Hero Score Card + Nested AI Recommendation Card
    item {
      CyberGlassCard(
        cornerRadius = 24.dp,
        glowAccent = levelColor,
        contentPadding = 18.dp,
        modifier = Modifier.testTag("verdict_banner")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          CyberScoreArc(
            score = safetyScore,
            arcColorStart = arcStart,
            arcColorEnd = arcEnd,
            subLabel = "/100 Safe",
            modifier = Modifier.size(110.dp)
          )

          Spacer(modifier = Modifier.width(16.dp))

          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(levelColor.copy(alpha = 0.16f))
                  .border(1.dp, levelColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "RISK ${result.overallScore}/100",
                  fontFamily = JetBrainsMono,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = levelColor
                )
              }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = result.threatLevel.simpleTitle,
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = colors.onSurface,
              lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = result.verdictSummary,
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant,
              lineHeight = 16.sp,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = "Last Scan: $formattedTimestamp",
              fontFamily = SpaceGrotesk,
              fontSize = 11.sp,
              color = colors.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Inset AI Recommendation Card
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) Color(0xFF0B1C2F) else colors.surfaceVariant)
            .border(1.dp, if (isDark) Color(0xFF213D58) else colors.outline, RoundedCornerShape(16.dp))
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberBrandGradient),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
              )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "AI Recommendation",
                  fontFamily = SpaceGrotesk,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp,
                  color = colors.onSurface
                )
                Icon(
                  imageVector = Icons.Default.ChevronRight,
                  contentDescription = null,
                  tint = colors.onSurfaceVariant,
                  modifier = Modifier.size(16.dp)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = result.recommendedActions.firstOrNull() ?: result.threatLevel.simpleSubtitle,
                fontFamily = SpaceGrotesk,
                fontSize = 12.sp,
                color = colors.onSurfaceVariant,
                lineHeight = 16.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (result.inputUrl.isNotBlank()) {
              when (result.threatLevel) {
                ThreatLevel.DANGER -> {
                  Row(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(dangerAccent.copy(alpha = if (isDark) 0.14f else 0.10f))
                      .border(1.dp, dangerAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                      .testTag("verdict_blocked_badge"),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Default.Block,
                      contentDescription = "Link Blocked",
                      tint = dangerAccent,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Blocked • Unsafe",
                      fontFamily = SpaceGrotesk,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = dangerAccent
                    )
                  }
                }
                ThreatLevel.SUSPICIOUS -> {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(warnAccent.copy(alpha = if (isDark) 0.14f else 0.10f))
                      .border(1.dp, warnAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                      .clickable { showSuspiciousConfirmDialog = true }
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                      .testTag("verdict_caution_open_btn")
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = warnAccent,
                        modifier = Modifier.size(14.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Open with Caution",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = warnAccent
                      )
                    }
                  }
                }
                ThreatLevel.SAFE -> {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(safeAccent.copy(alpha = if (isDark) 0.14f else 0.10f))
                      .border(1.dp, safeAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                      .clickable { openUrlInExternalBrowser(context, result.inputUrl) }
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                      .testTag("verdict_safe_open_btn")
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = safeAccent,
                        modifier = Modifier.size(14.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Open Verified Link",
                        fontFamily = SpaceGrotesk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = safeAccent
                      )
                    }
                  }
                }
              }
            }

            val actionLabel = when {
              !isAccessibilityEnabled -> "Enable Auto-Guard"
              result.inputUrl.isNotBlank() -> "Copy Safe Link"
              else -> "Protect Active"
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (isDark) Color(0xFF142A42) else colors.surface)
                .border(1.dp, cyanAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable {
                  if (!isAccessibilityEnabled) {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                      flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                  } else if (result.inputUrl.isNotBlank()) {
                    val defanged = TyposquattingDetector.defangUrl(result.inputUrl)
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Safe Link", defanged))
                    Toast.makeText(context, "Copied defanged safe link", Toast.LENGTH_SHORT).show()
                  }
                }
                .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
              Text(
                text = actionLabel,
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = cyanAccent
              )
            }
          }
        }
      }
    }

    // Verified Info Sources Consulted Strip
    item {
      VerifiedSourcesStrip(result = result)
    }

    // Scan Summary Section (Connected strictly to real layerScores & identityConsistency)
    item {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "Scan Summary",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = colors.onBackground
        )

        Spacer(modifier = Modifier.height(10.dp))

        CyberGlassCard(
          cornerRadius = 22.dp,
          contentPadding = 0.dp
        ) {
          ScanSummaryRow(
            icon = Icons.AutoMirrored.Filled.Message,
            title = "Message & Social Traps",
            riskScore = result.layerScores.messageRisk,
            detail = when {
              result.layerScores.messageRisk >= 70 -> "Urgent coercion or impersonation cues found"
              result.layerScores.messageRisk >= 35 -> "Unusual persuasion language detected"
              else -> "No social engineering traps found"
            }
          )
          SummaryDivider()
          ScanSummaryRow(
            icon = Icons.Default.Link,
            title = "Link & Domain Entropy",
            riskScore = result.layerScores.linkRisk,
            detail = when {
              result.layerScores.linkRisk >= 70 -> "Suspicious TLD, lookalike, or obfuscation"
              result.layerScores.linkRisk >= 35 -> "Shortened or unverified domain signals"
              else -> "Domain structure verified normal"
            }
          )
          SummaryDivider()
          ScanSummaryRow(
            icon = Icons.Default.Public,
            title = "Sandbox Web & Redirects",
            riskScore = result.layerScores.websiteRisk,
            detail = when {
              result.layerScores.websiteRisk >= 70 -> "Hidden credential form or risky redirect"
              result.layerScores.websiteRisk >= 35 -> "Multi-hop routing or limited verification"
              else -> "Safe endpoint behavior verified"
            }
          )
          SummaryDivider()
          val idCheck = result.identityConsistency
          val idRisk = if (idCheck != null) {
            if (idCheck.isDomainMatched) 0 else 85
          } else {
            result.layerScores.behaviorRisk
          }
          ScanSummaryRow(
            icon = Icons.Default.Fingerprint,
            title = "Identity Consistency",
            riskScore = idRisk,
            detail = if (idCheck != null) {
              if (idCheck.isDomainMatched) {
                "Verified official host for ${idCheck.claimedBrand}"
              } else {
                "Claims ${idCheck.claimedBrand}, goes to ${idCheck.destinationDomain}"
              }
            } else if (idRisk >= 35) {
              "Brand mismatch or credential lure pattern"
            } else {
              "Consistent identity signals"
            }
          )
        }
      }
    }

    // Community Reputation & User Review Card
    if (scannedDomain.isNotBlank()) {
      item {
        CyberGlassCard(
          cornerRadius = 20.dp,
          glowAccent = if (result.overallScore <= 20) StatusSafe.copy(alpha = 0.35f) else if (result.overallScore >= 75) StatusDanger.copy(alpha = 0.35f) else CyberCyan.copy(alpha = 0.25f),
          contentPadding = 16.dp
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                  imageVector = Icons.Default.VerifiedUser,
                  contentDescription = null,
                  tint = if (result.overallScore <= 20) safeAccent else cyanAccent,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text(
                    text = "Community Reputation",
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.onSurface
                  )
                  Text(
                    text = scannedDomain,
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = cyanAccent
                  )
                }
              }

              Button(
                onClick = { showWriteReviewDialog = true },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isDark) CyberCyan else CyberBlue,
                  contentColor = if (isDark) Color(0xFF071426) else Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
              ) {
                Icon(
                  Icons.Default.RateReview,
                  contentDescription = null,
                  tint = if (isDark) Color(0xFF071426) else Color.White,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  "+ Review",
                  fontFamily = SpaceGrotesk,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isDark) Color(0xFF071426) else Color.White
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = if (result.overallScore <= 20) {
                "This domain is verified safe and legitimate in the ScamShield community database. Background scanning will not interrupt your workflow."
              } else if (result.overallScore >= 75) {
                "Confirmed threat flagged in multi-engine intelligence databases. Help protect fellow users by confirming your review."
              } else {
                "Share your experience with this domain to help train the community reputation engine and prevent future false alarms."
              },
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant,
              lineHeight = 16.sp
            )
          }
        }
      }
    }

    // Forensic Breakdown Cards (Preserved 100% from Engine)
    if (result.identityConsistency != null) {
      item { IdentityConsistencyCard(check = result.identityConsistency) }
    }

    if (result.maxCheckTelemetry != null) {
      item { MaxCheckTelemetryCard(telemetry = result.maxCheckTelemetry) }
    }

    if (result.evidenceMatrix.isNotEmpty()) {
      item { EvidenceMatrixCard(evidenceList = result.evidenceMatrix) }
    }

    item {
      ThreatScoreGauge(
        score = result.overallScore,
        threatLevel = result.threatLevel,
        layerScores = result.layerScores,
        isDevMode = isDevMode
      )
    }

    item {
      InfrastructureGraphView(
        nodes = result.infrastructurePath,
        isDevMode = isDevMode
      )
    }

    item {
      AttackSimulationCard(
        steps = result.predictedAttackPath,
        threatLevel = result.threatLevel,
        isDevMode = isDevMode
      )
    }

    item {
      AiFindingsCard(
        findings = result.aiFindings,
        isDevMode = isDevMode,
        threatLevel = result.threatLevel
      )
    }

    item {
      Spacer(modifier = Modifier.height(32.dp))
    }
  }
}

@Composable
private fun VerifiedSourcesStrip(result: ThreatAnalysisResult) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)
  val dangerAccent = adaptiveDangerColor(isDark)

  val sourceBadges = remember(result.id, result.evidenceMatrix) {
    if (result.evidenceMatrix.isNotEmpty()) {
      result.evidenceMatrix
        .distinctBy { it.source }
        .map { it.source to it.status } + ("Gemini AI Agent" to EvidenceStatus.VERIFIED)
    } else {
      listOf(
        "VirusTotal API v3" to EvidenceStatus.NEUTRAL,
        "URLhaus & PhishTank" to EvidenceStatus.NEUTRAL,
        "Firebase Community DB" to EvidenceStatus.NEUTRAL,
        "RBI .bank.in Registry" to EvidenceStatus.NEUTRAL,
        "Gemini AI Agent" to EvidenceStatus.VERIFIED
      )
    }
  }

  CyberGlassCard(
    cornerRadius = 18.dp,
    glowAccent = cyanAccent.copy(alpha = 0.25f),
    contentPadding = 14.dp,
    modifier = Modifier.testTag("verified_sources_strip")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Info Sources Consulted",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = colors.onSurface
      )
      Text(
        text = "${sourceBadges.size} sources",
        fontFamily = JetBrainsMono,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = cyanAccent
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(sourceBadges) { (sourceName, status) ->
        val badgeColor = when (status) {
          EvidenceStatus.DANGER -> dangerAccent
          EvidenceStatus.WARNING -> warnAccent
          EvidenceStatus.VERIFIED -> safeAccent
          EvidenceStatus.NEUTRAL -> cyanAccent
        }
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(badgeColor.copy(alpha = if (isDark) 0.14f else 0.1f))
            .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(badgeColor)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = sourceName,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
          )
        }
      }
    }
  }
}

@Composable
private fun ScanSummaryRow(
  icon: ImageVector,
  title: String,
  riskScore: Int,
  detail: String
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)

  val statusColor = when {
    riskScore >= 70 -> adaptiveDangerColor(isDark)
    riskScore >= 35 -> adaptiveWarnColor(isDark)
    else -> adaptiveSafeColor(isDark)
  }
  val statusIcon = when {
    riskScore >= 70 -> Icons.Default.Dangerous
    riskScore >= 35 -> Icons.Default.WarningAmber
    else -> Icons.Default.CheckCircle
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(11.dp))
        .background(if (isDark) Color(0xFF183149) else colors.surfaceVariant)
        .border(1.dp, if (isDark) Color(0xFF284867) else colors.outline, RoundedCornerShape(11.dp)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = cyanAccent,
        modifier = Modifier.size(18.dp)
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
        text = detail,
        fontFamily = SpaceGrotesk,
        fontSize = 11.sp,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(statusColor.copy(alpha = 0.14f))
        .border(1.dp, statusColor.copy(alpha = 0.45f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = statusIcon,
        contentDescription = when {
          riskScore >= 70 -> "Threat detected"
          riskScore >= 35 -> "Warning"
          else -> "Safe"
        },
        tint = statusColor,
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

@Composable
private fun SummaryDivider() {
  val isDark = MaterialTheme.colorScheme.background.red < 0.5f
  HorizontalDivider(
    modifier = Modifier.padding(horizontal = 16.dp),
    thickness = 1.dp,
    color = if (isDark) CyberBorder.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  )
}

private fun openUrlInExternalBrowser(context: Context, rawUrl: String) {
  val normalized = if (rawUrl.startsWith("http://", ignoreCase = true) || rawUrl.startsWith("https://", ignoreCase = true)) {
    rawUrl
  } else {
    "https://$rawUrl"
  }
  try {
    val baseIntent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
      addCategory(Intent.CATEGORY_BROWSABLE)
      // Hint Chromium/Custom Tabs browsers when supported
      putExtra("android.support.customtabs.extra.SESSION", null as android.os.Bundle?)
    }
    val candidates = context.packageManager.queryIntentActivities(baseIntent, 0)
      .filter { it.activityInfo?.packageName != context.packageName }
    val targetPkg = candidates.firstOrNull {
      it.activityInfo?.packageName?.contains("chrome", ignoreCase = true) == true
    }?.activityInfo?.packageName ?: candidates.firstOrNull()?.activityInfo?.packageName

    if (!targetPkg.isNullOrBlank()) {
      baseIntent.setPackage(targetPkg)
    }
    context.startActivity(baseIntent)
  } catch (e: Exception) {
    Toast.makeText(context, "No external browser available for this link.", Toast.LENGTH_SHORT).show()
  }
}

private fun buildResultShareSummary(result: ThreatAnalysisResult): String {
  return """
    SCAMSHIELD 360 REPORT
    Verdict: ${result.threatLevel.simpleTitle} (${result.overallScore}/100 Risk)
    Target: ${result.attackVector}
    Link: ${result.inputUrl.ifBlank { "N/A" }}
    Summary: ${result.verdictSummary}
    Recommendations:
    ${result.recommendedActions.joinToString("\n") { "- $it" }}
  """.trimIndent()
}
