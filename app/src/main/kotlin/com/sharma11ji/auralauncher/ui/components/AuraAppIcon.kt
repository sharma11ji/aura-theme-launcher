package com.sharma11ji.auralauncher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.IconShapeStyle
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens
import com.sharma11ji.auralauncher.ui.theme.iconShapeFor

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AuraAppTile(
  app: InstalledApp,
  iconLoader: suspend (String) -> ImageBitmap?,
  iconShapeStyle: IconShapeStyle,
  monochromeIcons: Boolean,
  iconScale: Float,
  showLabel: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
  baseIconSize: Dp = 54.dp,
) {
  val tokens = LocalAuraTokens.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.90f else 1.0f,
    label = "icon_press_scale",
  )

  val iconBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = app.packageName) {
    value = iconLoader(app.packageName)
  }

  val shape = remember(iconShapeStyle) { iconShapeFor(iconShapeStyle) }
  val scaledSize = (baseIconSize.value * iconScale).dp

  val monoFilter =
    remember(monochromeIcons) {
      if (!monochromeIcons) {
        null
      } else {
        val matrix = ColorMatrix().apply { setToSaturation(0f) }
        ColorFilter.colorMatrix(matrix)
      }
    }

  val badgeBorder =
    when (tokens.themeStyle) {
      LauncherThemeStyle.CYBERPUNK_NEON -> tokens.accent.copy(alpha = 0.55f)
      LauncherThemeStyle.MINIMAL_DOT_MATRIX -> tokens.borderPrimary
      else -> tokens.borderPrimary.copy(alpha = 0.45f)
    }

  Column(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .clip(tokens.cardShape)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = onLongClick,
        )
        .padding(vertical = 6.dp, horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier
          .size(scaledSize)
          .clip(shape)
          .background(tokens.cardContainerElevated.copy(alpha = 0.72f))
          .border(width = 1.dp, color = badgeBorder, shape = shape),
      contentAlignment = Alignment.Center,
    ) {
      val bmp = iconBitmap
      if (bmp != null) {
        Image(
          bitmap = bmp,
          contentDescription = app.displayLabel,
          contentScale = ContentScale.Crop,
          colorFilter = monoFilter,
          modifier = Modifier.fillMaxSize().padding(3.dp).clip(shape),
        )
        if (monochromeIcons) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(tokens.accent.copy(alpha = 0.14f))
          )
        }
      } else {
        Text(
          text = app.displayLabel.take(1).uppercase(),
          color = tokens.accent,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = tokens.displayFont,
        )
      }
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = app.displayLabel,
        color = tokens.textPrimary,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        fontFamily =
          if (tokens.themeStyle == LauncherThemeStyle.CYBERPUNK_NEON) {
            tokens.monoFont
          } else {
            tokens.displayFont
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}
