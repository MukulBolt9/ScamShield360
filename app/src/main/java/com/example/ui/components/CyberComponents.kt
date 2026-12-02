package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberBgSecondary
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSafe
import com.example.ui.theme.StatusSuspicious
import com.example.ui.theme.adaptiveCyan
import kotlin.math.PI
import kotlin.math.sin

val CyberBrandGradient = Brush.horizontalGradient(
  colors = listOf(CyberCyan, CyberBlue, CyberPurple)
)

val CyberButtonGradient = Brush.horizontalGradient(
  colors = listOf(CyberCyan, CyberBlue, CyberPurple)
)

@Composable
fun CyberAmbientBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(colors.background)
  ) {
    if (isDark) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        // Subtle atmospheric cyan/teal aurora glow at top matching Cybera aesthetic
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0x3815D9E8),
              Color(0x14287BEA),
              Color.Transparent
            ),
            center = Offset(size.width * 0.55f, -size.height * 0.04f),
            radius = size.width * 0.9f
          ),
          radius = size.width * 0.9f,
          center = Offset(size.width * 0.55f, -size.height * 0.04f)
        )
        // Secondary deep blue ambient mist in mid-right
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0x1A6545E8),
              Color.Transparent
            ),
            center = Offset(size.width * 0.85f, size.height * 0.42f),
            radius = size.width * 0.65f
          ),
          radius = size.width * 0.65f,
          center = Offset(size.width * 0.85f, size.height * 0.42f)
        )
      }
    } else {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              Color(0x1E009CB3),
              Color(0x0D287BEA),
              Color.Transparent
            ),
            center = Offset(size.width * 0.55f, -size.height * 0.04f),
            radius = size.width * 0.9f
          ),
          radius = size.width * 0.9f,
          center = Offset(size.width * 0.55f, -size.height * 0.04f)
        )
      }
    }
    content()
  }
}

@Composable
fun CyberGlassCard(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 22.dp,
  glowAccent: Color? = null,
  onClick: (() -> Unit)? = null,
  contentPadding: Dp = 18.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val cardBrush = if (isDark) {
    Brush.verticalGradient(
      colors = listOf(
        CyberCard.copy(alpha = 0.85f),
        CyberSurface.copy(alpha = 0.94f)
      )
    )
  } else {
    Brush.verticalGradient(
      colors = listOf(
        colors.surface,
        colors.surfaceVariant.copy(alpha = 0.5f)
      )
    )
  }

  val borderBrush = if (glowAccent != null) {
    Brush.linearGradient(
      colors = listOf(
        glowAccent.copy(alpha = 0.55f),
        colors.outline.copy(alpha = 0.6f),
        glowAccent.copy(alpha = 0.25f)
      )
    )
  } else {
    Brush.linearGradient(
      colors = listOf(
        if (isDark) Color(0xFF2B4D6D).copy(alpha = 0.7f) else colors.outline,
        if (isDark) Color(0xFF172E44).copy(alpha = 0.8f) else colors.outline.copy(alpha = 0.6f)
      )
    )
  }

  val shape = RoundedCornerShape(cornerRadius)
  val baseModifier = modifier
    .fillMaxWidth()
    .clip(shape)
    .background(cardBrush)
    .border(1.dp, borderBrush, shape)

  val clickableModifier = if (onClick != null) {
    baseModifier.clickable(onClick = onClick)
  } else {
    baseModifier
  }

  Column(
    modifier = clickableModifier.padding(contentPadding),
    content = content
  )
}

@Composable
fun CyberGradientButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  icon: ImageVector? = null,
  height: Dp = 54.dp
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed && enabled) 0.97f else 1f,
    animationSpec = spring(),
    label = "btn_scale"
  )

  val shape = RoundedCornerShape(height / 2)
  val bgBrush = if (enabled) {
    CyberButtonGradient
  } else if (isDark) {
    Brush.horizontalGradient(listOf(Color(0xFF1D3248), Color(0xFF233952)))
  } else {
    Brush.horizontalGradient(listOf(Color(0xFFD5E1EE), Color(0xFFC5D5E6)))
  }

  val disabledTextColor = if (isDark) CyberTextSecondary else colors.onSurfaceVariant

  Box(
    modifier = modifier
      .scale(scale)
      .height(height)
      .clip(shape)
      .background(bgBrush)
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(color = Color.White),
        enabled = enabled,
        onClick = onClick
      ),
    contentAlignment = Alignment.Center
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
      modifier = Modifier.padding(horizontal = 20.dp)
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (enabled) Color.White else disabledTextColor,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
      }
      Text(
        text = text,
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = if (enabled) Color.White else disabledTextColor
      )
    }
  }
}

@Composable
fun CyberIconCircleButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color? = null,
  showBadgeDot: Boolean = false
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  Box(
    modifier = modifier
      .size(48.dp)
      .clip(CircleShape)
      .background(if (isDark) Color(0xFF102236) else colors.surface)
      .border(1.dp, if (isDark) Color(0xFF223E59) else colors.outline, CircleShape)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = tint ?: colors.onSurface,
      modifier = Modifier.size(20.dp)
    )
    if (showBadgeDot) {
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp)
          .size(8.dp)
          .clip(CircleShape)
          .background(adaptiveCyan(isDark))
          .border(1.dp, colors.background, CircleShape)
      )
    }
  }
}

@Composable
fun CyberCircularHalo(
  score: Int,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "halo_pulse")
  val pulse by infiniteTransition.animateFloat(
    initialValue = 0.94f,
    targetValue = 1.04f,
    animationSpec = infiniteRepeatable(
      animation = tween(2600, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse"
  )
  val rotation by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(14000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "rotation"
  )

  val primaryRingColor = when {
    score >= 70 -> CyberCyan
    score >= 45 -> StatusSuspicious
    else -> StatusDanger
  }

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = (size.minDimension / 2f)

    // Outer ambient bloom
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          primaryRingColor.copy(alpha = 0.35f),
          CyberBlue.copy(alpha = 0.16f),
          Color.Transparent
        ),
        center = Offset(cx, cy),
        radius = maxR * pulse
      ),
      radius = maxR * pulse,
      center = Offset(cx, cy)
    )

    // Dotted outer glow ring
    drawCircle(
      brush = Brush.sweepGradient(
        colors = listOf(
          primaryRingColor.copy(alpha = 0.95f),
          CyberBlue.copy(alpha = 0.7f),
          CyberPurple.copy(alpha = 0.55f),
          primaryRingColor.copy(alpha = 0.95f)
        )
      ),
      radius = maxR * 0.74f,
      center = Offset(cx, cy),
      style = Stroke(width = maxR * 0.12f)
    )

    // Mid electric blue/purple ring
    drawCircle(
      brush = Brush.sweepGradient(
        colors = listOf(
          CyberBlue.copy(alpha = 0.85f),
          CyberPurple.copy(alpha = 0.85f),
          CyberCyan.copy(alpha = 0.6f),
          CyberBlue.copy(alpha = 0.85f)
        )
      ),
      radius = maxR * 0.52f,
      center = Offset(cx, cy),
      style = Stroke(width = maxR * 0.08f)
    )

    // Spinning highlighted arc accent
    drawArc(
      color = primaryRingColor,
      startAngle = rotation,
      sweepAngle = 95f,
      useCenter = false,
      topLeft = Offset(cx - maxR * 0.74f, cy - maxR * 0.74f),
      size = Size(maxR * 1.48f, maxR * 1.48f),
      style = Stroke(width = maxR * 0.05f, cap = StrokeCap.Round)
    )

    // Deep obsidian core
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFF040D1A),
          Color(0xFF0A1B33),
          CyberPurple.copy(alpha = 0.25f)
        ),
        center = Offset(cx, cy),
        radius = maxR * 0.42f
      ),
      radius = maxR * 0.42f,
      center = Offset(cx, cy)
    )
  }
}

@Composable
fun CyberAnimatedWaveform(
  accentColor: Color = StatusSafe,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "wave")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(4200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "phase"
  )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val midY = h * 0.55f

    val wavePath = Path()
    val steps = 48
    for (i in 0..steps) {
      val progress = i.toFloat() / steps
      val x = progress * w
      val envelope = sin(progress * PI).toFloat()
      val yOffset = sin(progress * 3.8 * PI + phase).toFloat() * (h * 0.32f) * envelope
      val y = midY - yOffset
      if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
    }

    drawPath(
      path = wavePath,
      brush = Brush.horizontalGradient(
        colors = listOf(
          accentColor.copy(alpha = 0.25f),
          accentColor,
          CyberCyan,
          CyberBlue.copy(alpha = 0.4f)
        )
      ),
      style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )
  }
}

@Composable
fun CyberScoreArc(
  score: Int,
  arcColorStart: Color,
  arcColorEnd: Color,
  modifier: Modifier = Modifier,
  subLabel: String = "/100"
) {
  val colors = MaterialTheme.colorScheme
  val animScore = remember { Animatable(0f) }
  LaunchedEffect(score) {
    animScore.animateTo(
      targetValue = score.coerceIn(0, 100).toFloat(),
      animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
    )
  }

  Box(
    modifier = modifier,
    contentAlignment = Alignment.Center
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokeWidth = 10.dp.toPx()
      val inset = strokeWidth / 2f
      val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
      val topLeft = Offset(inset, inset)

      // Background track ring
      drawArc(
        color = colors.outline.copy(alpha = 0.45f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
      )

      // Active gradient sweep
      val sweep = (animScore.value / 100f) * 360f
      drawArc(
        brush = Brush.sweepGradient(
          colors = listOf(arcColorStart, arcColorEnd, arcColorStart)
        ),
        startAngle = -90f,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = topLeft,
        size = arcSize,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
      )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "${animScore.value.toInt()}",
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        color = colors.onSurface
      )
      Text(
        text = subLabel,
        fontFamily = SpaceGrotesk,
        fontSize = 11.sp,
        color = colors.onSurfaceVariant
      )
    }
  }
}

@Composable
fun CyberFloatingBottomBar(
  selectedTab: Int,
  onSelectTab: (Int) -> Unit,
  backdrop: Backdrop,
  modifier: Modifier = Modifier
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val items = listOf(
    Triple(0, "Home", Pair(Icons.Filled.Home, Icons.Outlined.Home)),
    Triple(1, "Analytics", Pair(Icons.AutoMirrored.Filled.ShowChart, Icons.AutoMirrored.Filled.ShowChart)),
    Triple(2, "Scanner", Pair(Icons.Filled.AutoAwesome, Icons.Filled.AutoAwesome)),
    Triple(3, "Protection", Pair(Icons.Filled.Shield, Icons.Outlined.Shield)),
    Triple(4, "Settings", Pair(Icons.Filled.Settings, Icons.Outlined.Settings))
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(68.dp)
        .drawBackdrop(
          backdrop = backdrop,
          shape = { RoundedCornerShape(34.dp) },
          effects = {
            vibrancy()
            blur(5.dp.toPx())
            lens(
              refractionHeight = 20.dp.toPx(),
              refractionAmount = 42.dp.toPx(),
              depthEffect = true,
              chromaticAberration = true
            )
          },
          highlight = { Highlight.Default },
          shadow = {
            Shadow(
              radius = 18.dp,
              color = if (isDark) CyberCyan.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.14f)
            )
          },
          onDrawSurface = {
            drawRect(
              color = if (isDark) Color(0x26132E4D) else Color(0xCCF7FAFE)
            )
          }
        )
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(
            listOf(
              if (isDark) Color.White.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.95f),
              if (isDark) CyberCyan.copy(alpha = 0.22f) else colors.outline.copy(alpha = 0.85f),
              if (isDark) Color.White.copy(alpha = 0.14f) else colors.outline.copy(alpha = 0.55f)
            )
          ),
          shape = RoundedCornerShape(34.dp)
        )
        .padding(horizontal = 8.dp)
        .testTag("bottom_nav_bar"),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      val centerAccent = adaptiveCyan(isDark)
      items.forEach { (tabIndex, label, icons) ->
        val isSelected = selectedTab == tabIndex
        val isCenterScanner = tabIndex == 2

        val iconVector = if (isSelected) icons.first else icons.second
        val iconTint by animateColorAsState(
          targetValue = when {
            isSelected -> Color.White
            isCenterScanner -> centerAccent
            else -> colors.onSurfaceVariant
          },
          label = "nav_tint"
        )

        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(
              if (isSelected) {
                Modifier
                  .background(CyberBrandGradient)
                  .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
              } else if (isCenterScanner) {
                Modifier
                  .background(centerAccent.copy(alpha = if (isDark) 0.16f else 0.12f))
                  .border(1.dp, centerAccent.copy(alpha = 0.6f), CircleShape)
              } else {
                Modifier.background(
                  if (isDark) Color.White.copy(alpha = 0.06f) else colors.surfaceVariant.copy(alpha = 0.65f)
                )
              }
            )
            .clickable { onSelectTab(tabIndex) }
            .testTag("nav_tab_$label"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = iconVector,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(if (isCenterScanner) 22.dp else 21.dp)
          )
        }
      }
    }
  }
}

@Composable
fun LiquidGlassSwitch(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  checkedTrackColor: Color = CyberCyan,
  uncheckedTrackColor: Color? = null,
  enabled: Boolean = true
) {
  val colors = MaterialTheme.colorScheme
  val isDark = colors.background.red < 0.5f

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val resolvedCheckedTrack = if (!isDark && checkedTrackColor == CyberCyan) {
    Color(0xFF0096B4)
  } else {
    checkedTrackColor
  }
  val resolvedUncheckedTrack = uncheckedTrackColor ?: if (isDark) {
    Color(0xFF1A3148)
  } else {
    Color(0xFFB3C5D9)
  }

  val trackColor by animateColorAsState(
    targetValue = if (checked) resolvedCheckedTrack else resolvedUncheckedTrack,
    animationSpec = tween(durationMillis = 220),
    label = "liquid_switch_track"
  )

  val thumbProgress by animateFloatAsState(
    targetValue = if (checked) 1f else 0f,
    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
    label = "liquid_switch_thumb"
  )

  val thumbWidthFactor by animateFloatAsState(
    targetValue = if (isPressed && enabled) 1.12f else 1f,
    animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
    label = "liquid_switch_scale"
  )

  val trackBackdrop = rememberLayerBackdrop()

  Box(
    modifier = modifier
      .defaultMinSize(minWidth = 58.dp, minHeight = 48.dp)
      .toggleable(
        value = checked,
        enabled = enabled,
        role = Role.Switch,
        interactionSource = interactionSource,
        indication = null,
        onValueChange = onCheckedChange
      ),
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .size(width = 58.dp, height = 32.dp)
        .clip(CircleShape)
    ) {
      // Track layer captured by LayerBackdrop so the refractive glass droplet visibly distorts the track & rim
      Box(
        modifier = Modifier
          .fillMaxSize()
          .layerBackdrop(trackBackdrop)
          .background(trackColor.copy(alpha = if (enabled) 0.92f else 0.42f), CircleShape)
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
              listOf(
                Color.White.copy(alpha = if (checked) 0.45f else 0.24f),
                if (checked) checkedTrackColor.copy(alpha = 0.85f) else colors.outline.copy(alpha = 0.65f)
              )
            ),
            shape = CircleShape
          )
      )

      // Refractive Liquid Glass capsule droplet thumb
      Box(
        modifier = Modifier
          .align(Alignment.CenterStart)
          .offset {
            val travelPx = 22.dp.roundToPx()
            IntOffset(x = (3.dp.roundToPx() + (travelPx * thumbProgress)).toInt(), y = 0)
          }
          .size(width = 30.dp, height = 26.dp)
          .scale(scaleX = thumbWidthFactor, scaleY = if (isPressed && enabled) 0.94f else 1f)
          .drawBackdrop(
            backdrop = trackBackdrop,
            shape = { CircleShape },
            effects = {
              vibrancy()
              blur(1.5.dp.toPx())
              lens(
                refractionHeight = 8.dp.toPx(),
                refractionAmount = 16.dp.toPx(),
                depthEffect = true,
                chromaticAberration = true
              )
            },
            highlight = { Highlight.Default },
            shadow = {
              Shadow(
                radius = 6.dp,
                color = Color.Black.copy(alpha = 0.25f)
              )
            },
            onDrawSurface = {
              // Translucent crystal droplet tint so the colored track & rim refract noticeably inside the glass
              drawRect(
                if (isDark) Color.White.copy(alpha = if (checked) 0.34f else 0.30f)
                else Color.White.copy(alpha = if (checked) 0.72f else 0.85f)
              )
            }
          )
          .border(
            width = 0.9.dp,
            brush = Brush.verticalGradient(
              listOf(
                Color.White.copy(alpha = 0.95f),
                if (isDark) Color.White.copy(alpha = 0.22f) else colors.outline.copy(alpha = 0.65f),
                if (isDark) Color.White.copy(alpha = 0.55f) else colors.outline.copy(alpha = 0.45f)
              )
            ),
            shape = CircleShape
          )
      )
    }
  }
}
