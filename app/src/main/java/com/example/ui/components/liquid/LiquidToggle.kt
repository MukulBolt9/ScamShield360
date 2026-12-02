package com.example.ui.components.liquid

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LiquidToggle(
  selected: () -> Boolean,
  onSelect: (Boolean) -> Unit,
  backdrop: Backdrop,
  modifier: Modifier = Modifier
) {
  val isLightTheme = MaterialTheme.colorScheme.background.red >= 0.5f
  val accentColor =
    if (isLightTheme) Color(0xFF34C759)
    else Color(0xFF30D158)
  val trackColor =
    if (isLightTheme) Color(0xFF787878).copy(0.2f)
    else Color(0xFF787880).copy(0.36f)

  val density = LocalDensity.current
  val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
  val dragWidth = with(density) { 18f.dp.toPx() }
  val animationScope = rememberCoroutineScope()
  val latestSelected by rememberUpdatedState(selected)
  val latestOnSelect by rememberUpdatedState(onSelect)
  var didDrag by remember { mutableStateOf(false) }
  var fraction by remember { mutableFloatStateOf(if (selected()) 1f else 0f) }
  val dampedDragAnimation = remember(animationScope) {
    DampedDragAnimation(
      animationScope = animationScope,
      initialValue = fraction,
      valueRange = 0f..1f,
      visibilityThreshold = 0.001f,
      initialScale = 1f,
      pressedScale = 1.24f,
      onDragStarted = {},
      onDragStopped = {
        if (didDrag) {
          fraction = if (targetValue >= 0.5f) 1f else 0f
          latestOnSelect(fraction == 1f)
          didDrag = false
        } else {
          fraction = if (latestSelected()) 0f else 1f
          latestOnSelect(fraction == 1f)
        }
      },
      onDrag = { _, dragAmount ->
        if (!didDrag) {
          didDrag = dragAmount.x != 0f
        }
        val delta = dragAmount.x / dragWidth
        fraction =
          if (isLtr) (fraction + delta).fastCoerceIn(0f, 1f)
          else (fraction - delta).fastCoerceIn(0f, 1f)
      }
    )
  }
  LaunchedEffect(dampedDragAnimation) {
    snapshotFlow { fraction }
      .collectLatest { value ->
        dampedDragAnimation.updateValue(value)
      }
  }
  LaunchedEffect(dampedDragAnimation) {
    snapshotFlow { latestSelected() }
      .collectLatest { isSelected ->
        val target = if (isSelected) 1f else 0f
        if (target != fraction) {
          fraction = target
          dampedDragAnimation.animateToValue(target)
        }
      }
  }
  val currentSelectedState = latestSelected()
  LaunchedEffect(fraction, currentSelectedState, didDrag) {
    val expected = if (currentSelectedState) 1f else 0f
    if (!didDrag && fraction != expected) {
      kotlinx.coroutines.delay(350)
      val latestExpected = if (latestSelected()) 1f else 0f
      if (fraction != latestExpected) {
        fraction = latestExpected
        dampedDragAnimation.animateToValue(latestExpected)
      }
    }
  }

  val trackBackdrop = rememberLayerBackdrop()

  Box(
    modifier
      .defaultMinSize(minWidth = 54f.dp, minHeight = 48f.dp)
      .semantics(mergeDescendants = true) {
        role = Role.Switch
        toggleableState = ToggleableState(latestSelected())
        onClick {
          val next = !latestSelected()
          fraction = if (next) 1f else 0f
          latestOnSelect(next)
          true
        }
      },
    contentAlignment = Alignment.CenterStart
  ) {
    Box(
      Modifier
        .layerBackdrop(trackBackdrop)
        .clip(Capsule())
        .drawBehind {
          val progress = dampedDragAnimation.value
          drawRect(lerp(trackColor, accentColor, progress))
        }
        .pointerInput(Unit) {
          detectTapGestures {
            val next = !latestSelected()
            fraction = if (next) 1f else 0f
            latestOnSelect(next)
          }
        }
        .size(54f.dp, 32f.dp)
    )

    Box(
      Modifier
        .graphicsLayer {
          val progress = dampedDragAnimation.value
          val padding = 3f.dp.toPx()
          translationX =
            if (isLtr) lerp(padding, padding + dragWidth, progress)
            else lerp(-padding, -(padding + dragWidth), progress)
        }
        .then(dampedDragAnimation.modifier)
        .drawBackdrop(
          backdrop = rememberCombinedBackdrop(
            backdrop,
            rememberBackdrop(trackBackdrop) { drawBackdrop ->
              val progress = dampedDragAnimation.pressProgress
              val scaleX = lerp(2f / 3f, 0.75f, progress)
              val scaleY = lerp(0f, 0.75f, progress)
              scale(scaleX, scaleY) {
                drawBackdrop()
              }
            }
          ),
          shape = { Capsule() },
          effects = {
            val progress = dampedDragAnimation.pressProgress
            blur(8f.dp.toPx() * (1f - progress))
            lens(
              5f.dp.toPx() * progress,
              10f.dp.toPx() * progress,
              chromaticAberration = true
            )
          },
          highlight = {
            val progress = dampedDragAnimation.pressProgress
            Highlight.Ambient.copy(
              width = Highlight.Ambient.width / 1.5f,
              blurRadius = Highlight.Ambient.blurRadius / 1.5f,
              alpha = progress
            )
          },
          shadow = {
            Shadow(
              radius = 4f.dp,
              color = Color.Black.copy(alpha = 0.05f)
            )
          },
          innerShadow = {
            val progress = dampedDragAnimation.pressProgress
            InnerShadow(
              radius = 4f.dp * progress,
              alpha = progress
            )
          },
          layerBlock = {
            scaleX = dampedDragAnimation.scaleX
            scaleY = dampedDragAnimation.scaleY
            val velocity = dampedDragAnimation.velocity / 50f
            scaleX /= 1f - (velocity * 0.4f).fastCoerceIn(-0.12f, 0.12f)
            scaleY *= 1f - (velocity * 0.2f).fastCoerceIn(-0.12f, 0.12f)
          },
          onDrawSurface = {
            val progress = dampedDragAnimation.pressProgress
            drawRect(Color.White.copy(alpha = 1f - progress))
          }
        )
        .size(30f.dp, 26f.dp)
    )
  }
}
