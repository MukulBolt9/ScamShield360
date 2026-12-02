package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberAmbientBackdrop
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.CyberGradientButton
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.adaptiveCyan
import com.example.ui.theme.adaptivePurple
import com.example.ui.theme.adaptiveSafeColor
import com.example.ui.theme.adaptiveWarnColor
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardingPageData(
  val badge: String,
  val titlePrefix: String,
  val titleAccent: String,
  val description: String,
  val accentColor: Color,
  val highlights: List<Pair<String, ImageVector>>
)

@Composable
fun OnboardingScreen(
  onFinishOnboarding: () -> Unit,
  modifier: Modifier = Modifier
) {
  val pages = remember {
    listOf(
      OnboardingPageData(
        badge = "WELCOME • 1 OF 3",
        titlePrefix = "Smart Protection\nfor Your ",
        titleAccent = "Digital Life",
        description = "AI-powered cybersecurity that inspects suspicious SMS, links, and hidden redirects before they ever reach your browser.",
        accentColor = CyberCyan,
        highlights = listOf(
          "Zero-PII Sandbox" to Icons.Default.Security,
          "Gemini AI Agent" to Icons.Default.AutoAwesome,
          "24/7 Protection" to Icons.Default.VerifiedUser
        )
      ),
      OnboardingPageData(
        badge = "INTELLIGENCE • 2 OF 3",
        titlePrefix = "5 Live Threat\nIntelligence ",
        titleAccent = "Sources",
        description = "Every check cross-references VirusTotal (72 vendors), URLhaus, PhishTank, RBI .bank.in registries, and Firebase community reviews in parallel.",
        accentColor = CyberBlue,
        highlights = listOf(
          "VirusTotal (72)" to Icons.Default.Radar,
          "URLhaus & PhishTank" to Icons.Default.GppGood,
          "Firebase Reviews DB" to Icons.Default.CloudDone
        )
      ),
      OnboardingPageData(
        badge = "PRIVACY & TERMS • 3 OF 3",
        titlePrefix = "Banking Privacy &\nReady to ",
        titleAccent = "Protect",
        description = "Automatically pauses screen reading inside banking & UPI apps while redacting personal tokens on-device before external checks.",
        accentColor = CyberPurple,
        highlights = listOf(
          "Banking Privacy Lock" to Icons.Default.Lock,
          "On-Device Redaction" to Icons.Default.VerifiedUser
        )
      )
    )
  }

  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)

  val pagerState = rememberPagerState(pageCount = { pages.size })
  val coroutineScope = rememberCoroutineScope()
  var termsAccepted by remember { mutableStateOf(false) }
  var showTermsError by remember { mutableStateOf(false) }
  var showFullTermsDialog by remember { mutableStateOf(false) }

  if (showFullTermsDialog) {
    TermsAndPrivacyDialog(
      onDismiss = { showFullTermsDialog = false },
      onAccept = {
        termsAccepted = true
        showTermsError = false
        showFullTermsDialog = false
      }
    )
  }

  CyberAmbientBackdrop(modifier = modifier.testTag("onboarding_screen")) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start
      ) {
        // Top Brand Row + Skip Pill
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "SCAMSHIELD360",
            fontFamily = SpaceGrotesk,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 2.2.sp,
            color = cyanAccent
          )

          if (pagerState.currentPage < pages.lastIndex) {
            Box(
              modifier = Modifier
                .defaultMinSize(minHeight = 40.dp)
                .clip(CircleShape)
                .background(if (isDark) CyberCard.copy(alpha = 0.72f) else colors.surface)
                .border(1.dp, if (isDark) Color(0xFF284764) else colors.outline, CircleShape)
                .clickable {
                  coroutineScope.launch {
                    pagerState.animateScrollToPage(pages.lastIndex)
                  }
                }
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .testTag("onboarding_skip_button"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Skip",
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = colors.onSurface
              )
            }
          } else {
            Box(
              modifier = Modifier
                .clip(CircleShape)
                .background(safeAccent.copy(alpha = 0.14f))
                .border(1.dp, safeAccent.copy(alpha = 0.4f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = "Final Step",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = safeAccent
              )
            }
          }
        }

        // Main Pager Content (3 distinct pages)
        HorizontalPager(
          state = pagerState,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        ) { pageIndex ->
          val page = pages[pageIndex]
          val resolvedAccent = when (page.accentColor) {
            CyberCyan -> cyanAccent
            CyberPurple -> adaptivePurple(isDark)
            else -> page.accentColor
          }
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(top = 8.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            // Distinct Hero Visual per page
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
              contentAlignment = Alignment.Center
            ) {
              when (pageIndex) {
                0 -> FuturisticCircuitShieldArtwork(
                  activeAccent = resolvedAccent,
                  modifier = Modifier.fillMaxSize()
                )
                1 -> MultiSourceRadarArtwork(
                  activeAccent = resolvedAccent,
                  modifier = Modifier.fillMaxSize()
                )
                else -> PrivacyShieldCoreArtwork(
                  activeAccent = resolvedAccent,
                  modifier = Modifier.fillMaxSize()
                )
              }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(resolvedAccent.copy(alpha = 0.14f))
                  .border(1.dp, resolvedAccent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                  .padding(horizontal = 10.dp, vertical = 4.dp)
              ) {
                Text(
                  text = page.badge,
                  fontFamily = JetBrainsMono,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  color = resolvedAccent
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = buildAnnotatedString {
                  withStyle(SpanStyle(color = colors.onBackground)) {
                    append(page.titlePrefix)
                  }
                  withStyle(SpanStyle(color = resolvedAccent)) {
                    append(page.titleAccent)
                  }
                },
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp
              )

              Spacer(modifier = Modifier.height(10.dp))

              Text(
                text = page.description,
                fontFamily = SpaceGrotesk,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(14.dp))

              WrapChipsRow(
                horizontalSpacing = 8.dp,
                verticalSpacing = 8.dp
              ) {
                page.highlights.forEach { (label, icon) ->
                  Row(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isDark) CyberCard.copy(alpha = 0.78f) else colors.surface)
                      .border(1.dp, resolvedAccent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                      .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = resolvedAccent,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = label,
                      fontFamily = SpaceGrotesk,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                      color = colors.onSurface
                    )
                  }
                }
              }

              // Accept Terms & Conditions Checkbox Card on Final Page
              if (pageIndex == pages.lastIndex) {
                Spacer(modifier = Modifier.height(16.dp))
                TermsAcceptanceCard(
                  checked = termsAccepted,
                  showError = showTermsError,
                  onCheckedChange = { checked ->
                    termsAccepted = checked
                    if (checked) showTermsError = false
                  },
                  onReadTermsClick = { showFullTermsDialog = true }
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Interactive Pagination Indicators
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            pages.forEachIndexed { index, page ->
              val selected = pagerState.currentPage == index
              val width by animateDpAsState(
                targetValue = if (selected) 28.dp else 10.dp,
                label = "dot_width"
              )
              val dotColor = when {
                selected && page.accentColor == CyberCyan -> cyanAccent
                selected && page.accentColor == CyberPurple -> adaptivePurple(isDark)
                selected -> page.accentColor
                isDark -> Color(0xFF28425B)
                else -> colors.outline
              }
              Box(
                modifier = Modifier
                  .width(width)
                  .height(6.dp)
                  .clip(CircleShape)
                  .background(dotColor)
                  .clickable {
                    coroutineScope.launch {
                      pagerState.animateScrollToPage(index)
                    }
                  }
              )
            }
          }

          Text(
            text = "${pagerState.currentPage + 1} / ${pages.size}",
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = colors.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Navigation CTA Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (pagerState.currentPage > 0) {
            OutlinedButton(
              onClick = {
                coroutineScope.launch {
                  pagerState.animateScrollToPage(pagerState.currentPage - 1)
                }
              },
              shape = CircleShape,
              modifier = Modifier
                .height(54.dp)
                .testTag("onboarding_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Previous page",
                tint = colors.onSurface,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          if (pagerState.currentPage < pages.lastIndex) {
            CyberGradientButton(
              text = "Continue Tour",
              icon = Icons.AutoMirrored.Filled.ArrowForward,
              onClick = {
                coroutineScope.launch {
                  pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("onboarding_next_button"),
              height = 54.dp
            )
          } else {
            CyberGradientButton(
              text = "Get Started",
              onClick = {
                if (termsAccepted) {
                  onFinishOnboarding()
                } else {
                  showTermsError = true
                }
              },
              modifier = Modifier
                .weight(1f)
                .testTag("onboarding_get_started_button"),
              height = 54.dp
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
      }
    }
  }
}

@Composable
private fun TermsAcceptanceCard(
  checked: Boolean,
  showError: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  onReadTermsClick: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)
  val safeAccent = adaptiveSafeColor(isDark)
  val warnAccent = adaptiveWarnColor(isDark)

  val borderColor = when {
    showError && !checked -> warnAccent
    checked -> safeAccent.copy(alpha = 0.6f)
    isDark -> Color(0xFF284764)
    else -> colors.outline
  }

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(if (isDark) CyberCard.copy(alpha = 0.85f) else colors.surface)
      .border(1.dp, borderColor, RoundedCornerShape(16.dp))
      .padding(horizontal = 12.dp, vertical = 10.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable { onCheckedChange(!checked) }
        .padding(end = 4.dp)
        .testTag("onboarding_terms_row"),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = CheckboxDefaults.colors(
          checkedColor = cyanAccent,
          uncheckedColor = if (showError) warnAccent else colors.onSurfaceVariant,
          checkmarkColor = if (isDark) Color(0xFF041322) else Color.White
        ),
        modifier = Modifier.testTag("onboarding_terms_checkbox")
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "I agree to the License, Terms & Conditions, and Privacy Policy",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          color = colors.onSurface,
          lineHeight = 17.sp
        )
        Text(
          text = "Zero-PII link redaction • You control optional background & banking shields",
          fontFamily = SpaceGrotesk,
          fontSize = 11.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 15.sp
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, top = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Read full License, Terms & Privacy Policy →",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = cyanAccent,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .clickable(onClick = onReadTermsClick)
          .padding(vertical = 4.dp)
          .testTag("onboarding_read_terms_button")
      )
    }

    AnimatedVisibility(visible = showError && !checked) {
      Text(
        text = "Please check the box above to agree to the License & Terms before getting started.",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        color = warnAccent,
        modifier = Modifier.padding(start = 12.dp, top = 4.dp)
      )
    }
  }
}

@Composable
private fun TermsAndPrivacyDialog(
  onDismiss: () -> Unit,
  onAccept: () -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "License, Terms & Privacy Policy",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = colors.onSurface
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          text = "1. Software License & Authorized Use",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = cyanAccent
        )
        Text(
          text = "ScamShield 360 grants you a personal, non-exclusive, revocable license to analyze suspicious messages and links for safety. Do not reverse-engineer, abuse community review feeds, or automate bulk queries.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 17.sp
        )
        Text(
          text = "2. Zero-PII Link & Message Analysis",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = cyanAccent
        )
        Text(
          text = "ScamShield 360 strips personal query parameters, phone numbers, and tokens on-device when Privacy Mode is enabled before checking external threat intelligence feeds (VirusTotal, URLhaus, PhishTank, and Gemini AI).",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 17.sp
        )
        Text(
          text = "3. Optional Accessibility & Banking Shield",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = cyanAccent
        )
        Text(
          text = "Proactive Screen Auto-Guard only inspects visible URLs when explicitly enabled by you in Android Accessibility Settings and automatically pauses inside banking and UPI apps.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 17.sp
        )
        Text(
          text = "4. Firebase Community Website Reviews",
          fontFamily = SpaceGrotesk,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = cyanAccent
        )
        Text(
          text = "Website reviews you publish while signed in with Google are stored in Firebase Firestore to help warn other users about phishing domains. ScamShield provides automated risk indicators as decision support and does not guarantee absolute immunity.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 17.sp
        )
      }
    },
    confirmButton = {
      TextButton(onClick = onAccept) {
        Text("Accept & Close", fontFamily = SpaceGrotesk, fontWeight = FontWeight.Bold, color = cyanAccent)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", fontFamily = SpaceGrotesk, color = colors.onSurfaceVariant)
      }
    },
    containerColor = colors.surface,
    shape = RoundedCornerShape(20.dp)
  )
}

@Composable
private fun MultiSourceRadarArtwork(
  activeAccent: Color,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
  val sweepAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(3600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "sweep"
  )

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val maxR = size.minDimension * 0.42f

      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(activeAccent.copy(alpha = 0.22f), Color.Transparent),
          center = Offset(cx, cy),
          radius = maxR * 1.2f
        ),
        radius = maxR * 1.2f,
        center = Offset(cx, cy)
      )

      listOf(0.35f, 0.65f, 0.95f).forEach { factor ->
        drawCircle(
          color = activeAccent.copy(alpha = 0.35f),
          radius = maxR * factor,
          center = Offset(cx, cy),
          style = Stroke(width = 1.5.dp.toPx())
        )
      }

      val nodeAngles = listOf(18.0, 90.0, 162.0, 234.0, 306.0)
      nodeAngles.forEachIndexed { idx, deg ->
        val rad = Math.toRadians(deg + sweepAngle * 0.12)
        val nr = maxR * 0.85f
        val pt = Offset(cx + (nr * cos(rad)).toFloat(), cy + (nr * sin(rad)).toFloat())
        drawLine(
          color = activeAccent.copy(alpha = 0.45f),
          start = Offset(cx, cy),
          end = pt,
          strokeWidth = 1.5.dp.toPx()
        )
        drawCircle(
          color = if (idx % 2 == 0) CyberCyan else CyberPurple,
          radius = 7.dp.toPx(),
          center = pt
        )
        drawCircle(
          color = Color(0xFF071426),
          radius = 3.dp.toPx(),
          center = pt
        )
      }

      drawCircle(
        brush = Brush.linearGradient(listOf(CyberCyan, CyberBlue)),
        radius = 18.dp.toPx(),
        center = Offset(cx, cy)
      )
    }

    Icon(
      imageVector = Icons.Default.Radar,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(20.dp)
    )
  }
}

@Composable
private fun PrivacyShieldCoreArtwork(
  activeAccent: Color,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f
  val cyanAccent = adaptiveCyan(isDark)

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    CyberGlassCard(
      cornerRadius = 24.dp,
      glowAccent = activeAccent.copy(alpha = 0.55f),
      contentPadding = 20.dp,
      modifier = Modifier
        .fillMaxWidth(0.86f)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(activeAccent.copy(alpha = 0.16f))
            .border(1.5.dp, activeAccent.copy(alpha = 0.6f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = cyanAccent,
            modifier = Modifier.size(28.dp)
          )
        }
        Text(
          text = "ZERO-PII PRIVACY VAULT",
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = cyanAccent
        )
        Text(
          text = "Sensitive tokens redacted on-device.\nBanking & UPI screens stay strictly private.",
          fontFamily = SpaceGrotesk,
          fontSize = 12.sp,
          color = colors.onSurfaceVariant,
          lineHeight = 16.sp
        )
      }
    }
  }
}

@Composable
private fun FuturisticCircuitShieldArtwork(
  activeAccent: Color,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()
  val infiniteTransition = rememberInfiniteTransition(label = "circuit_pulse")
  val glowPulse by infiniteTransition.animateFloat(
    initialValue = 0.55f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(2200, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "glow_pulse"
  )

  val binaryLines = listOf(
    "01 100101 00 101 00101 10",
    "101001 001101 00 01 1001",
    "100101 001101 00 01 10010",
    "1 00 100101 001101 00 01",
    "01 001101 00 01 100101 001",
    "001101 00 01 100101 00 101",
    "100101 00 01 100101 00 01",
    "1 00 01 100101 00 100101 0",
    "01 100101 001101 00 01 100",
    "00 100101 001101 00 01 1001",
    "100101 00 01 100101 001101"
  )

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val shieldW = size.minDimension * 0.54f
    val shieldH = size.minDimension * 0.62f

    // Radial halo glow behind shield
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          activeAccent.copy(alpha = 0.24f * glowPulse),
          CyberBlue.copy(alpha = 0.12f),
          Color.Transparent
        ),
        center = Offset(cx, cy),
        radius = size.minDimension * 0.48f
      ),
      radius = size.minDimension * 0.48f,
      center = Offset(cx, cy)
    )

    // Radiating PCB circuit traces + terminal nodes around shield perimeter
    val rayCount = 24
    for (i in 0 until rayCount) {
      val angle = (i.toDouble() / rayCount) * (2.0 * Math.PI)
      val innerR = shieldW * 0.52f
      val midR = shieldW * (0.76f + (i % 3) * 0.10f)
      val outerR = shieldW * (0.94f + (i % 4) * 0.08f)

      val start = Offset(
        cx + (innerR * cos(angle)).toFloat(),
        cy + (innerR * sin(angle)).toFloat()
      )
      val elbowAngle = angle + if (i % 2 == 0) 0.14 else -0.14
      val elbow = Offset(
        cx + (midR * cos(angle)).toFloat(),
        cy + (midR * sin(angle)).toFloat()
      )
      val end = Offset(
        cx + (outerR * cos(elbowAngle)).toFloat(),
        cy + (outerR * sin(elbowAngle)).toFloat()
      )

      val tracePath = Path().apply {
        moveTo(start.x, start.y)
        lineTo(elbow.x, elbow.y)
        lineTo(end.x, end.y)
      }

      val traceAlpha = if (i % 2 == 0) 0.65f * glowPulse else 0.35f
      drawPath(
        path = tracePath,
        color = activeAccent.copy(alpha = traceAlpha),
        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
      )

      val nodeRadius = if (i % 3 == 0) 3.dp.toPx() else 2.dp.toPx()
      drawCircle(
        color = if (i % 4 == 0) activeAccent else CyberBlue.copy(alpha = 0.85f),
        radius = nodeRadius,
        center = end
      )
      if (i % 3 == 0) {
        drawCircle(
          color = Color(0xFF071426),
          radius = nodeRadius * 0.48f,
          center = end
        )
      }
    }

    // Main futuristic shield silhouette
    val top = cy - shieldH * 0.5f
    val bottom = cy + shieldH * 0.52f
    val left = cx - shieldW * 0.52f
    val right = cx + shieldW * 0.52f

    val shieldPath = Path().apply {
      moveTo(cx, top)
      lineTo(right, top + shieldH * 0.16f)
      cubicTo(
        right, cy + shieldH * 0.18f,
        cx + shieldW * 0.28f, bottom - shieldH * 0.08f,
        cx, bottom
      )
      cubicTo(
        cx - shieldW * 0.28f, bottom - shieldH * 0.08f,
        left, cy + shieldH * 0.18f,
        left, top + shieldH * 0.16f
      )
      close()
    }

    drawPath(
      path = shieldPath,
      brush = Brush.verticalGradient(
        colors = listOf(
          CyberCyan.copy(alpha = 0.18f),
          CyberBlue.copy(alpha = 0.14f),
          Color(0xFF071C32).copy(alpha = 0.85f)
        ),
        startY = top,
        endY = bottom
      )
    )

    clipPath(shieldPath) {
      binaryLines.forEachIndexed { rowIdx, line ->
        val yPos = top + 10.dp.toPx() + rowIdx * 12.dp.toPx()
        val measured = textMeasurer.measure(
          text = line,
          style = TextStyle(
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            color = CyberCyan.copy(alpha = 0.55f - (rowIdx % 3) * 0.12f)
          )
        )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(cx - measured.size.width / 2f, yPos)
        )
      }
    }

    drawPath(
      path = shieldPath,
      brush = Brush.linearGradient(
        colors = listOf(CyberCyan, CyberBlue, CyberCyan.copy(alpha = 0.7f))
      ),
      style = Stroke(width = 2.2.dp.toPx(), join = StrokeJoin.Round)
    )

    val keyholeCenterY = cy - shieldH * 0.05f
    val circleRadius = shieldW * 0.14f
    val keyholePath = Path().apply {
      addOval(
        Rect(
          left = cx - circleRadius,
          top = keyholeCenterY - circleRadius,
          right = cx + circleRadius,
          bottom = keyholeCenterY + circleRadius
        )
      )
      moveTo(cx - circleRadius * 0.52f, keyholeCenterY + circleRadius * 0.65f)
      lineTo(cx + circleRadius * 0.52f, keyholeCenterY + circleRadius * 0.65f)
      lineTo(cx + circleRadius * 0.78f, keyholeCenterY + shieldH * 0.24f)
      lineTo(cx - circleRadius * 0.78f, keyholeCenterY + shieldH * 0.24f)
      close()
    }

    drawPath(path = keyholePath, color = Color(0xFF040D1B))
    drawPath(
      path = keyholePath,
      color = CyberCyan.copy(alpha = 0.85f),
      style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
    )
  }
}

@Composable
private fun WrapChipsRow(
  horizontalSpacing: Dp,
  verticalSpacing: Dp,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Layout(
    content = content,
    modifier = modifier
  ) { measurables, constraints ->
    val hSpacePx = horizontalSpacing.roundToPx()
    val vSpacePx = verticalSpacing.roundToPx()
    val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
    val maxLineWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE

    val rows = mutableListOf<List<Placeable>>()
    val rowHeights = mutableListOf<Int>()
    var currentRow = mutableListOf<Placeable>()
    var currentRowWidth = 0
    var currentRowHeight = 0
    var maxUsedWidth = 0

    for (measurable in measurables) {
      val placeable = measurable.measure(childConstraints)
      val nextWidth = if (currentRow.isEmpty()) placeable.width else currentRowWidth + hSpacePx + placeable.width
      if (currentRow.isNotEmpty() && nextWidth > maxLineWidth) {
        rows.add(currentRow)
        rowHeights.add(currentRowHeight)
        maxUsedWidth = maxOf(maxUsedWidth, currentRowWidth)
        currentRow = mutableListOf(placeable)
        currentRowWidth = placeable.width
        currentRowHeight = placeable.height
      } else {
        currentRow.add(placeable)
        currentRowWidth = nextWidth
        currentRowHeight = maxOf(currentRowHeight, placeable.height)
      }
    }
    if (currentRow.isNotEmpty()) {
      rows.add(currentRow)
      rowHeights.add(currentRowHeight)
      maxUsedWidth = maxOf(maxUsedWidth, currentRowWidth)
    }

    val totalHeight = if (rowHeights.isEmpty()) {
      0
    } else {
      rowHeights.sum() + (rowHeights.size - 1) * vSpacePx
    }
    val layoutWidth = maxUsedWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
    val layoutHeight = totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)

    layout(layoutWidth, layoutHeight) {
      var y = 0
      rows.forEachIndexed { rowIndex, row ->
        var x = 0
        val rowHeight = rowHeights[rowIndex]
        for (placeable in row) {
          placeable.placeRelative(x = x, y = y + (rowHeight - placeable.height) / 2)
          x += placeable.width + hSpacePx
        }
        y += rowHeight + vSpacePx
      }
    }
  }
}

