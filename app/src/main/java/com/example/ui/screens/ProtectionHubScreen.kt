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
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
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
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor

import com.example.data.model.DomainTrustSummary
import com.example.data.model.FirestoreWebsiteReview
import com.example.ui.components.AppFeedbackDialog
import com.example.ui.components.DomainTrustSummaryCard
import com.example.ui.components.ReviewCard
import com.example.ui.components.WriteReviewDialog
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import android.widget.Toast
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.security.GoogleAuthHelper
import com.google.firebase.auth.FirebaseUser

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
  communityReviews: List<FirestoreWebsiteReview> = emptyList(),
  votedHelpfulIds: Set<String> = emptySet(),
  domainSearchQuery: String = "",
  activeDomainSummary: DomainTrustSummary? = null,
  currentUser: FirebaseUser? = null,
  isCloudSynced: Boolean = false,
  onAuthStateChanged: () -> Unit = {},
  onUpdateDomainSearch: (String) -> Unit = {},
  onSubmitWebsiteReview: (domain: String, url: String, rating: Int, verdict: String, reviewText: String, authorName: String) -> Unit = { _, _, _, _, _, _ -> },
  onSubmitAppFeedback: (rating: Int, feedbackText: String, authorName: String) -> Unit = { _, _, _ -> },
  onMarkReviewHelpful: (String) -> Unit = {},
  onDeleteReview: (String) -> Unit = {},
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
                  listOf(Color(0xFFE3ECF6), Color(0xFFFFFFFF), Color(0xFFE3ECF6))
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
                drawRect(if (isDark) Color(0x220E243D) else Color(0xB3FFFFFF))
              }
            )
            .border(
              width = 1.dp,
              brush = Brush.verticalGradient(
                listOf(
                  if (isDark) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.95f),
                  if (isDark) CyberCyan.copy(alpha = 0.22f) else colors.outline.copy(alpha = 0.8f)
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
            2 to "Reviews (${communityReviews.size})",
            3 to "Academy"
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
                fontSize = 11.sp,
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

      2 -> CommunityReviewsTabContent(
        reviews = communityReviews,
        votedHelpfulIds = votedHelpfulIds,
        searchQuery = domainSearchQuery,
        domainSummary = activeDomainSummary,
        currentUser = currentUser,
        isCloudSynced = isCloudSynced,
        onAuthStateChanged = onAuthStateChanged,
        onUpdateSearch = onUpdateDomainSearch,
        onSubmitReview = onSubmitWebsiteReview,
        onSubmitFeedback = onSubmitAppFeedback,
        onMarkHelpful = onMarkReviewHelpful,
        onDeleteReview = onDeleteReview
      )

      3 -> ScamAcademyScreen(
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
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)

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
        subtitle = "Audits incoming links continuously via lightweight threat APIs. No annoying popups or false alarms for clean links.",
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
              tint = cyanAccent,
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
              .background(cyanAccent.copy(alpha = 0.14f))
              .border(1.dp, cyanAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
              .clickable(onClick = onOpenPromotionSettings)
              .padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Promotions",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = cyanAccent
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open Promotion Settings",
                tint = cyanAccent,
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
              tint = cyanAccent,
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
                color = if (isAccessibilityEnabled) safeAccent else warnAccent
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
          text = "Extracts and audits links visible inside SMS, WhatsApp & Chrome using fast threat APIs. Safe links stay silent; alerts only on confirmed threats.",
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
              .background(warnAccent.copy(alpha = 0.14f))
              .border(1.dp, warnAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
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
              color = warnAccent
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
  val isDark = colors.background.red < 0.5f
  val resolvedAccent = when (accent) {
    CyberCyan -> adaptiveCyan(isDark)
    StatusSafe -> adaptiveSafeColor(isDark)
    StatusSuspicious -> adaptiveWarnColor(isDark)
    else -> accent
  }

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
            tint = if (checked) resolvedAccent else colors.onSurfaceVariant,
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
              .background(if (checked) resolvedAccent.copy(alpha = 0.16f) else colors.outline.copy(alpha = 0.3f))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text(
              text = badge,
              fontFamily = JetBrainsMono,
              fontSize = 8.sp,
              fontWeight = FontWeight.Bold,
              color = if (checked) resolvedAccent else colors.onSurfaceVariant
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
            color = adaptiveSafeColor(isDark)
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

@Composable
private fun CommunityReviewsTabContent(
  reviews: List<FirestoreWebsiteReview>,
  votedHelpfulIds: Set<String>,
  searchQuery: String,
  domainSummary: DomainTrustSummary?,
  currentUser: FirebaseUser?,
  isCloudSynced: Boolean,
  onAuthStateChanged: () -> Unit,
  onUpdateSearch: (String) -> Unit,
  onSubmitReview: (String, String, Int, String, String, String) -> Unit,
  onSubmitFeedback: (Int, String, String) -> Unit,
  onMarkHelpful: (String) -> Unit,
  onDeleteReview: (String) -> Unit
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)
  val lifecycleScope = LocalLifecycleOwner.current.lifecycleScope
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val isGoogleMember = GoogleAuthHelper.isGoogleMember(currentUser)

  var showWriteReviewDialog by remember { mutableStateOf(false) }
  var showFeedbackDialog by remember { mutableStateOf(false) }
  var selectedFilter by remember { mutableStateOf("ALL") }
  var isSigningIn by remember { mutableStateOf(false) }

  val filteredReviews = remember(reviews, selectedFilter, searchQuery) {
    var list = reviews
    if (searchQuery.isNotBlank()) {
      val q = searchQuery.trim().lowercase()
      list = list.filter {
        it.domain.lowercase().contains(q) ||
          it.url.lowercase().contains(q) ||
          it.reviewText.lowercase().contains(q)
      }
    }
    when (selectedFilter) {
      "SAFE" -> list.filter { it.verdict.equals("SAFE", ignoreCase = true) }
      "SCAM" -> list.filter { it.verdict.equals("SCAM", ignoreCase = true) || it.verdict.equals("PHISHING", ignoreCase = true) }
      "SUSPICIOUS" -> list.filter { it.verdict.equals("SUSPICIOUS", ignoreCase = true) }
      else -> list
    }
  }

  if (showWriteReviewDialog) {
    WriteReviewDialog(
      initialDomain = searchQuery.trim(),
      currentUser = currentUser,
      onAuthStateChanged = onAuthStateChanged,
      onDismiss = { showWriteReviewDialog = false },
      onSubmit = { d, u, r, v, t, a ->
        onSubmitReview(d, u, r, v, t, a)
        Toast.makeText(context.applicationContext, "Review published to Firebase community database!", Toast.LENGTH_SHORT).show()
      }
    )
  }

  if (showFeedbackDialog) {
    AppFeedbackDialog(
      onDismiss = { showFeedbackDialog = false },
      onSubmit = { r, t, a ->
        if (!isGoogleMember) {
          Toast.makeText(context.applicationContext, "Please sign in with Google to submit feedback.", Toast.LENGTH_SHORT).show()
        } else {
          onSubmitFeedback(r, t, a)
          Toast.makeText(context.applicationContext, "Thank you! App feedback sent to ScamShield.", Toast.LENGTH_SHORT).show()
        }
      }
    )
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Firebase Cloud Sync & Google Sign-In Card
    item {
      CyberGlassCard(
        cornerRadius = 16.dp,
        glowAccent = if (isGoogleMember) StatusSafe.copy(alpha = 0.35f) else StatusSuspicious.copy(alpha = 0.3f),
        contentPadding = 14.dp,
        modifier = Modifier.testTag("firebase_reviews_sync_card")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = if (isGoogleMember || isCloudSynced) Icons.Default.CloudDone else Icons.Default.CloudOff,
              contentDescription = null,
              tint = if (isGoogleMember) safeAccent else if (isCloudSynced) cyanAccent else warnAccent,
              modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = when {
                  isGoogleMember -> "Google Member • Posting Active"
                  else -> "Firebase Community Database"
                },
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = colors.onSurface
              )
              Text(
                text = when {
                  isGoogleMember -> currentUser?.email ?: currentUser?.displayName ?: "Authenticated with Google"
                  currentUser?.isAnonymous == true -> "You can vote helpful. Sign in with Google to post & delete."
                  else -> "Sign in with Google to post or delete website reviews"
                },
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          if (!isGoogleMember) {
            Button(
              enabled = !isSigningIn,
              onClick = {
                isSigningIn = true
                GoogleAuthHelper.onGoogleSignInClicked(
                  context = context,
                  credentialManager = credentialManager,
                  scope = lifecycleScope,
                  onAuthSuccess = {
                    isSigningIn = false
                    onAuthStateChanged()
                    Toast.makeText(context.applicationContext, "Signed in! You can now post & delete reviews.", Toast.LENGTH_SHORT).show()
                  },
                  onAuthError = { err ->
                    isSigningIn = false
                    Toast.makeText(context.applicationContext, err, Toast.LENGTH_LONG).show()
                  },
                  onAuthCancelled = {
                    isSigningIn = false
                  }
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("google_signin_reviews_btn")
            ) {
              Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isSigningIn) "Signing in..." else "Sign In",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = Color.Black
              )
            }
          } else {
            OutlinedButton(
              onClick = {
                GoogleAuthHelper.signOut(
                  credentialManager = credentialManager,
                  scope = lifecycleScope,
                  context = context,
                  onSignOutComplete = {
                    onAuthStateChanged()
                    Toast.makeText(context.applicationContext, "Signed out of Google", Toast.LENGTH_SHORT).show()
                  }
                )
              },
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("google_signout_reviews_btn")
            ) {
              Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Sign Out",
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                color = colors.onSurfaceVariant
              )
            }
          }
        }
      }
    }

    // Action Buttons Row
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Button(
          onClick = { showWriteReviewDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("add_review_button")
        ) {
          Icon(Icons.Default.RateReview, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("+ Review Site", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 13.sp)
        }

        Button(
          onClick = { showFeedbackDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .testTag("rate_app_button")
        ) {
          Icon(Icons.Default.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Rate App", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }
      }
    }

    // Domain Search Bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onUpdateSearch,
        leadingIcon = {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = cyanAccent, modifier = Modifier.size(18.dp))
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { onUpdateSearch("") }) {
              Icon(Icons.Default.Close, contentDescription = "Clear", tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
            }
          }
        },
        placeholder = {
          Text("Search domain (e.g. google.com, sbi-kyc-verify.xyz)...", fontSize = 12.sp, fontFamily = SpaceGrotesk)
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = cyanAccent,
          unfocusedBorderColor = colors.outline.copy(alpha = 0.5f),
          focusedContainerColor = if (isDark) Color(0x22132D4A) else colors.surface,
          unfocusedContainerColor = if (isDark) Color(0x18132D4A) else colors.surface
        ),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("domain_reviews_search_input")
      )
    }

    // Active Domain Consensus Summary Card if search matches
    if (domainSummary != null) {
      item {
        DomainTrustSummaryCard(
          summary = domainSummary,
          onAddReviewClick = { showWriteReviewDialog = true }
        )
      }
    }

    // Filter Chips
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("ALL" to "All Reviews", "SAFE" to "Verified Safe", "SCAM" to "Scams & Phishing").forEach { (key, label) ->
          val selected = selectedFilter == key
          FilterChip(
            selected = selected,
            onClick = { selectedFilter = key },
            label = {
              Text(
                text = label,
                fontFamily = SpaceGrotesk,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = cyanAccent.copy(alpha = if (isDark) 0.2f else 0.14f),
              selectedLabelColor = cyanAccent,
              containerColor = Color.Transparent,
              labelColor = colors.onSurfaceVariant
            ),
            border = FilterChipDefaults.filterChipBorder(
              borderColor = if (selected) cyanAccent else colors.outline.copy(alpha = 0.5f),
              selectedBorderColor = cyanAccent,
              borderWidth = 1.dp,
              selectedBorderWidth = 1.dp,
              enabled = true,
              selected = selected
            ),
            shape = RoundedCornerShape(10.dp)
          )
        }
      }
    }

    // Review Items
    if (filteredReviews.isEmpty()) {
      item {
        CyberGlassCard(
          cornerRadius = 16.dp,
          contentPadding = 24.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = if (searchQuery.isNotBlank()) "No community reviews found for '$searchQuery'" else "No reviews found in this filter",
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Be the first to submit a review for this domain and help protect the community!",
              fontFamily = SpaceGrotesk,
              fontSize = 12.sp,
              color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = { showWriteReviewDialog = true },
              colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Write Review", color = Color.Black, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    } else {
      items(
        count = filteredReviews.size,
        key = { idx -> filteredReviews[idx].id.ifEmpty { "rev_$idx" } }
      ) { idx ->
        val rev = filteredReviews[idx]
        val isPoster = isGoogleMember && currentUser?.uid == rev.userId
        ReviewCard(
          review = rev,
          canDelete = isPoster,
          hasVotedHelpful = votedHelpfulIds.contains(rev.id),
          onHelpfulClick = { onMarkHelpful(rev.id) },
          onDeleteClick = { onDeleteReview(rev.id) }
        )
      }
    }

    item {
      Spacer(modifier = Modifier.height(96.dp))
    }
  }
}
