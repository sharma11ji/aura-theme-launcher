package com.sharma11ji.auralauncher.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AuraBackdrop(
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val infiniteTransition = rememberInfiniteTransition(label = "aura_backdrop_anim")
  val phase by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = (2f * Math.PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 16000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "phase",
  )

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (tokens.backdropMode == BackdropMode.SYSTEM_WALLPAPER) {
        // Transparent overlay scrim so real Android wallpaper shines behind frosted cards
        val scrimTop = if (tokens.isDark) Color.Black.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.22f)
        val scrimBottom = if (tokens.isDark) Color.Black.copy(alpha = 0.56f) else Color.White.copy(alpha = 0.38f)
        drawRect(
          brush = Brush.verticalGradient(listOf(scrimTop, scrimBottom))
        )
        return@Canvas
      }

      // Built-in theme-crafted backdrops
      drawRect(
        brush = Brush.verticalGradient(
          listOf(tokens.backgroundPrimary, tokens.backgroundSecondary, tokens.backgroundPrimary)
        )
      )

      when (tokens.themeStyle) {
        LauncherThemeStyle.GLASSMORPHISM -> {
          val w = size.width
          val h = size.height
          val c1 = Offset(
            x = w * (0.28f + 0.14f * cos(phase)),
            y = h * (0.22f + 0.08f * sin(phase)),
          )
          val c2 = Offset(
            x = w * (0.78f + 0.12f * sin(phase * 0.8f)),
            y = h * (0.45f + 0.12f * cos(phase * 0.8f)),
          )
          val c3 = Offset(
            x = w * (0.45f + 0.16f * sin(phase + 1.5f)),
            y = h * (0.82f + 0.08f * cos(phase + 1.5f)),
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.accent.copy(alpha = 0.38f), Color.Transparent),
              center = c1,
              radius = w * 0.72f,
            ),
            center = c1,
            radius = w * 0.72f,
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.secondaryAccent.copy(alpha = 0.35f), Color.Transparent),
              center = c2,
              radius = w * 0.68f,
            ),
            center = c2,
            radius = w * 0.68f,
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color(0xFFFF4D94).copy(alpha = 0.20f), Color.Transparent),
              center = c3,
              radius = w * 0.58f,
            ),
            center = c3,
            radius = w * 0.58f,
          )
        }

        LauncherThemeStyle.CYBERPUNK_NEON -> {
          val w = size.width
          val h = size.height
          val gridStep = 38.dp.toPx()
          val lineColor = tokens.accent.copy(alpha = if (tokens.isDark) 0.11f else 0.14f)
          var x = 0f
          while (x <= w) {
            drawLine(color = lineColor, start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
            x += gridStep
          }
          var y = 0f
          while (y <= h) {
            drawLine(color = lineColor, start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
            y += gridStep
          }
          val horizonGlow = Offset(w * 0.5f, h * 0.24f)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.secondaryAccent.copy(alpha = 0.24f), Color.Transparent),
              center = horizonGlow,
              radius = w * 0.75f,
            ),
            center = horizonGlow,
            radius = w * 0.75f,
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.accent.copy(alpha = 0.22f), Color.Transparent),
              center = Offset(w * 0.2f, h * 0.85f),
              radius = w * 0.65f,
            ),
            center = Offset(w * 0.2f, h * 0.85f),
            radius = w * 0.65f,
          )
        }

        LauncherThemeStyle.MINIMAL_DOT_MATRIX -> {
          val w = size.width
          val h = size.height
          val step = 22.dp.toPx()
          val dotColor = tokens.textSecondary.copy(alpha = if (tokens.isDark) 0.16f else 0.20f)
          var y = step * 0.5f
          while (y < h) {
            var x = step * 0.5f
            while (x < w) {
              drawCircle(color = dotColor, radius = 1.25.dp.toPx(), center = Offset(x, y))
              x += step
            }
            y += step
          }
        }

        LauncherThemeStyle.MATERIAL_YOU -> {
          val w = size.width
          val h = size.height
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.accent.copy(alpha = 0.22f), Color.Transparent),
              center = Offset(w * 0.85f, h * 0.15f),
              radius = w * 0.75f,
            ),
            center = Offset(w * 0.85f, h * 0.15f),
            radius = w * 0.75f,
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(tokens.secondaryAccent.copy(alpha = 0.18f), Color.Transparent),
              center = Offset(w * 0.15f, h * 0.82f),
              radius = w * 0.70f,
            ),
            center = Offset(w * 0.15f, h * 0.82f),
            radius = w * 0.70f,
          )
        }
      }
    }
  }
}
