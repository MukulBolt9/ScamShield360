package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberAmbientBackdrop
import com.example.ui.components.CyberGradientButton
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSuccess
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardingPageData(
  val titlePrefix: String,
  val titleAccent: String,
  val description: String,
  val accentColor: Color
)

@Composable
fun OnboardingScreen(
  onFinishOnboarding: () -> Unit,
  modifier: Modifier = Modifier
) {
  val pages = listOf(
    OnboardingPageData(
      titlePrefix = "Smart Protection\nfor Your ",
      titleAccent = "Digital Life",
      description = "AI-powered security that inspects links, messages, and redirects 24/7 to keep you safe.",
      accentColor = CyberCyan
    ),
    OnboardingPageData(
      titlePrefix = "Zero-Trust Link\n& Domain ",
      titleAccent = "Forensics",
      description = "Unmasks multi-hop shorteners, typosquatting brand traps, and credential forms before you tap.",
      accentColor = CyberBlue
    ),
    OnboardingPageData(
      titlePrefix = "Banking Privacy &\nLive ",
      titleAccent = "Status Shield",
      description = "Automatically pauses screen reading inside banking apps while surfacing live security updates.",
      accentColor = CyberPurple
    )
  )

  val pagerState = rememberPagerState(pageCount = { pages.size })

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
          .padding(horizontal = 24.dp, vertical = 16.dp),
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
            color = CyberCyan
          )

          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(CyberCard.copy(alpha = 0.72f))
              .border(1.dp, Color(0xFF284764), CircleShape)
              .clickable { onFinishOnboarding() }
              .padding(horizontal = 18.dp, vertical = 8.dp)
              .testTag("onboarding_skip_button")
          ) {
            Text(
              text = "Skip",
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
              color = CyberTextPrimary
            )
          }
        }

        // Hero Shield Illustration + Pager
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center
        ) {
          FuturisticCircuitShieldArtwork(
            activeAccent = pages[pagerState.currentPage].accentColor,
            modifier = Modifier
              .fillMaxWidth()
              .height(340.dp)
          )
        }

        // Slide Headline + Supporting Copy Pager
        HorizontalPager(
          state = pagerState,
          modifier = Modifier.fillMaxWidth()
        ) { pageIndex ->
          val page = pages[pageIndex]
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = buildAnnotatedString {
                withStyle(SpanStyle(color = CyberTextPrimary)) {
                  append(page.titlePrefix)
                }
                withStyle(SpanStyle(color = page.accentColor)) {
                  append(page.titleAccent)
                }
              },
              fontFamily = SpaceGrotesk,
              fontWeight = FontWeight.Bold,
              fontSize = 31.sp,
              lineHeight = 38.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
              text = page.description,
              fontFamily = SpaceGrotesk,
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = CyberTextSecondary
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pagination Indicators
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          pages.forEachIndexed { index, _ ->
            val selected = pagerState.currentPage == index
            val width by animateDpAsState(
              targetValue = if (selected) 26.dp else 10.dp,
              label = "dot_width"
            )
            Box(
              modifier = Modifier
                .width(width)
                .height(5.dp)
                .clip(CircleShape)
                .background(if (selected) CyberCyan else Color(0xFF28425B))
            )
          }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Cyan-to-Purple Gradient Get Started CTA Button
        CyberGradientButton(
          text = "Get Started",
          onClick = onFinishOnboarding,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_get_started_button"),
          height = 56.dp
        )

        Spacer(modifier = Modifier.height(8.dp))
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
    "100101 00 01 100101 001101",
    "01 00 100101 00 01 100101",
    "001101 00 01 100101 0011",
    "01 100101 00 01 100101"
  )

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val shieldW = size.minDimension * 0.50f
    val shieldH = size.minDimension * 0.56f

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
    val rayCount = 28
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
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
      )

      // Terminal circle node
      val nodeRadius = if (i % 3 == 0) 3.2.dp.toPx() else 2.2.dp.toPx()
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

    // Translucent glass fill inside shield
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

    // Binary matrix texture clipped cleanly inside shield shape
    clipPath(shieldPath) {
      binaryLines.forEachIndexed { rowIdx, line ->
        val yPos = top + 10.dp.toPx() + rowIdx * 13.dp.toPx()
        val measured = textMeasurer.measure(
          text = line,
          style = TextStyle(
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            color = CyberCyan.copy(alpha = 0.55f - (rowIdx % 3) * 0.12f)
          )
        )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(cx - measured.size.width / 2f, yPos)
        )
      }
    }

    // Crisp neon shield outline
    drawPath(
      path = shieldPath,
      brush = Brush.linearGradient(
        colors = listOf(CyberCyan, CyberBlue, CyberCyan.copy(alpha = 0.7f))
      ),
      style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round)
    )

    // Central Keyhole Silhouette (reproducing reference shield core)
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

    drawPath(
      path = keyholePath,
      color = Color(0xFF040D1B)
    )
    drawPath(
      path = keyholePath,
      color = CyberCyan.copy(alpha = 0.85f),
      style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
    )
  }
}
