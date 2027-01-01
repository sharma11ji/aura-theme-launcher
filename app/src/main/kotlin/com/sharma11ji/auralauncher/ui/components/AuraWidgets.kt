package com.sharma11ji.auralauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.DeviceTelemetry
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.WidgetConfig
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun AuraCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  val baseModifier =
    modifier
      .fillMaxWidth()
      .clip(tokens.cardShape)
      .background(tokens.cardContainer)
      .border(width = tokens.cardBorderWidth, brush = tokens.cardBorderBrush, shape = tokens.cardShape)

  Box(
    modifier = if (onClick != null) baseModifier.clickable(onClick = onClick) else baseModifier
  ) {
    content()
  }
}

@Composable
fun ThemeClockWidget(
  use24HourClock: Boolean,
  onClockClick: () -> Unit,
  onCalendarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  var now by remember { mutableStateOf(LocalDateTime.now()) }

  LaunchedEffect(Unit) {
    while (true) {
      now = LocalDateTime.now()
      delay(1000L)
    }
  }

  val timePattern = if (use24HourClock) "HH:mm" else "hh:mm"
  val timeText = remember(now.minute, now.hour, use24HourClock) {
    now.format(DateTimeFormatter.ofPattern(timePattern, Locale.getDefault()))
  }
  val amPmText = remember(now.hour, use24HourClock) {
    if (use24HourClock) "" else now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
  }
  val secondsText = remember(now.second) {
    String.format(Locale.US, "%02d", now.second)
  }
  val dateText = remember(now.dayOfYear, now.year) {
    now.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
  }

  AuraCard(modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            when (tokens.themeStyle) {
              LauncherThemeStyle.CYBERPUNK_NEON -> "SYS.CHRONO // ${tokens.themeStyle.tagline}"
              LauncherThemeStyle.MINIMAL_DOT_MATRIX -> "DOT MATRIX OS"
              LauncherThemeStyle.GLASSMORPHISM -> "AURA GLASS"
              LauncherThemeStyle.MATERIAL_YOU -> "TODAY"
            },
          color = tokens.accent,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.4.sp,
          fontFamily = tokens.monoFont,
        )

        Row(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.cardContainerElevated)
              .clickable(onClick = onCalendarClick)
              .padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarMonth,
            contentDescription = "Calendar",
            tint = tokens.accent,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = dateText,
            color = tokens.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = tokens.displayFont,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Box(modifier = Modifier.fillMaxWidth().clickable(onClick = onClockClick)) {
        when (tokens.themeStyle) {
          LauncherThemeStyle.MINIMAL_DOT_MATRIX -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              DotMatrixTimeDisplay(
                timeText = timeText,
                showColon = now.second % 2 == 0,
                dotColor = tokens.textPrimary,
                accentColor = tokens.accent,
                dimDotColor = tokens.textSecondary.copy(alpha = 0.16f),
              )
              if (amPmText.isNotEmpty()) {
                Text(
                  text = amPmText,
                  color = tokens.accent,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = tokens.monoFont,
                )
              }
            }
          }

          LauncherThemeStyle.CYBERPUNK_NEON -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = timeText,
                  color = tokens.textPrimary,
                  fontSize = 48.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontFamily = tokens.monoFont,
                  letterSpacing = (-1).sp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = ":$secondsText $amPmText".trim(),
                  color = tokens.secondaryAccent,
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = tokens.monoFont,
                  modifier = Modifier.padding(bottom = 8.dp),
                )
              }
              Box(
                modifier =
                  Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (now.second % 2 == 0) tokens.accent else tokens.secondaryAccent)
              )
            }
          }

          else -> {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.Bottom) {
                Text(
                  text = timeText,
                  color = tokens.textPrimary,
                  fontSize = 52.sp,
                  fontWeight = FontWeight.Light,
                  fontFamily = tokens.displayFont,
                  letterSpacing = (-2).sp,
                )
                if (amPmText.isNotEmpty()) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = amPmText,
                    color = tokens.textSecondary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 10.dp),
                  )
                }
              }
              Text(
                text = ":$secondsText",
                color = tokens.accent.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = tokens.monoFont,
                modifier = Modifier.padding(bottom = 10.dp),
              )
            }
          }
        }
      }
    }
  }
}

private val DOT_FONT_5X7: Map<Char, List<String>> = mapOf(
  '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
  '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
  '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
  '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
  '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
  '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
  '6' to listOf("01110", "10000", "10000", "11110", "10001", "10001", "01110"),
  '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
  '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
  '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "01110"),
  ':' to listOf("00", "00", "11", "00", "11", "00", "00"),
)

@Composable
fun DotMatrixTimeDisplay(
  timeText: String,
  showColon: Boolean,
  dotColor: Color,
  accentColor: Color,
  dimDotColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.height(52.dp).width(220.dp)) {
    val dotSpacing = size.height / 7.5f
    val dotRadius = dotSpacing * 0.36f
    var cursorX = 0f

    timeText.forEach { ch ->
      val glyph = DOT_FONT_5X7[ch] ?: return@forEach
      val cols = glyph.first().length
      for (row in glyph.indices) {
        val pattern = glyph[row]
        for (col in 0 until cols) {
          val lit = pattern[col] == '1'
          val isColon = ch == ':'
          val color =
            when {
              isColon && lit -> if (showColon) accentColor else dimDotColor
              lit -> dotColor
              else -> dimDotColor
            }
          drawCircle(
            color = color,
            radius = dotRadius,
            center = Offset(
              x = cursorX + (col + 0.5f) * dotSpacing,
              y = (row + 0.7f) * dotSpacing,
            ),
          )
        }
      }
      cursorX += (cols + 1.4f) * dotSpacing
    }
  }
}

@Composable
fun DeviceTelemetryWidget(
  telemetry: DeviceTelemetry,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val storageUsedPercent =
    if (telemetry.storageTotalGb > 0) {
      (((telemetry.storageTotalGb - telemetry.storageFreeGb).toFloat() / telemetry.storageTotalGb) * 100f)
        .toInt()
        .coerceIn(0, 100)
    } else 50

  AuraCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      TelemetryTile(
        icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
        title = "Battery",
        value = "${telemetry.batteryPercent}%",
        progress = telemetry.batteryPercent / 100f,
        tint = if (telemetry.batteryPercent <= 20) tokens.danger else tokens.accent,
        modifier = Modifier.weight(1f),
      )
      TelemetryTile(
        icon = Icons.Rounded.Memory,
        title = "RAM",
        value = "${telemetry.ramUsedPercent}%",
        progress = telemetry.ramUsedPercent / 100f,
        tint = tokens.secondaryAccent,
        modifier = Modifier.weight(1f),
      )
      TelemetryTile(
        icon = Icons.Rounded.Storage,
        title = "Free",
        value = "${telemetry.storageFreeGb}GB",
        progress = storageUsedPercent / 100f,
        tint = tokens.accent,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun TelemetryTile(
  icon: ImageVector,
  title: String,
  value: String,
  progress: Float,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(tokens.cardContainerElevated.copy(alpha = 0.65f))
        .padding(horizontal = 10.dp, vertical = 10.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = tint,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = title,
        color = tokens.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = value,
      color = tokens.textPrimary,
      fontSize = 16.sp,
      fontWeight = FontWeight.Bold,
      fontFamily = tokens.monoFont,
    )
    Spacer(modifier = Modifier.height(6.dp))
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
      color = tint,
      trackColor = tokens.borderPrimary.copy(alpha = 0.35f),
      strokeCap = StrokeCap.Round,
    )
  }
}

@Composable
fun QuickTogglesWidget(
  telemetry: DeviceTelemetry,
  focusModeEnabled: Boolean,
  onToggleTorch: () -> Unit,
  onWifiClick: () -> Unit,
  onBluetoothClick: () -> Unit,
  onToggleFocus: () -> Unit,
  onOpenStudio: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  AuraCard(modifier = modifier) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      QuickTogglePill(
        icon = if (telemetry.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
        label = "Torch",
        active = telemetry.isTorchOn,
        onClick = onToggleTorch,
        modifier = Modifier.weight(1f),
      )
      QuickTogglePill(
        icon = Icons.Rounded.Wifi,
        label = "Wi-Fi",
        active = telemetry.isWifiConnected,
        onClick = onWifiClick,
        modifier = Modifier.weight(1f),
      )
      QuickTogglePill(
        icon = Icons.Rounded.Bluetooth,
        label = "BT",
        active = telemetry.isBluetoothEnabled,
        onClick = onBluetoothClick,
        modifier = Modifier.weight(1f),
      )
      QuickTogglePill(
        icon = Icons.Rounded.CenterFocusStrong,
        label = "Focus",
        active = focusModeEnabled,
        onClick = onToggleFocus,
        modifier = Modifier.weight(1f),
      )
      QuickTogglePill(
        icon = Icons.Rounded.Palette,
        label = "Themes",
        active = false,
        onClick = onOpenStudio,
        accentOverride = tokens.secondaryAccent,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun QuickTogglePill(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  accentOverride: Color? = null,
) {
  val tokens = LocalAuraTokens.current
  val activeColor = accentOverride ?: tokens.accent
  val bgColor =
    if (active) activeColor.copy(alpha = 0.24f) else tokens.cardContainerElevated.copy(alpha = 0.55f)
  val borderColor = if (active) activeColor else tokens.borderPrimary.copy(alpha = 0.45f)

  Column(
    modifier =
      modifier
        .padding(horizontal = 3.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(bgColor)
        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 10.dp, horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (active) activeColor else tokens.textPrimary,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      color = if (active) tokens.textPrimary else tokens.textSecondary,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun DailyFocusWidget(
  widgetConfig: WidgetConfig,
  onUpdateFocusText: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  var editing by remember { mutableStateOf(false) }

  AuraCard(
    modifier = modifier,
    onClick = { editing = true },
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(tokens.accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = tokens.accent,
          modifier = Modifier.size(18.dp),
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "DAILY FOCUS",
          color = tokens.accent,
          fontSize = 10.5.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.2.sp,
          fontFamily = tokens.monoFont,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = widgetConfig.dailyFocusText,
          color = tokens.textPrimary,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Medium,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Icon(
        imageVector = Icons.Rounded.Edit,
        contentDescription = "Edit focus note",
        tint = tokens.textSecondary,
        modifier = Modifier.size(16.dp),
      )
    }
  }

  if (editing) {
    var draft by remember(widgetConfig.dailyFocusText) { mutableStateOf(widgetConfig.dailyFocusText) }
    AlertDialog(
      onDismissRequest = { editing = false },
      title = { Text("Update Daily Focus") },
      text = {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          singleLine = false,
          maxLines = 3,
          label = { Text("Today's focus note") },
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onUpdateFocusText(draft.trim().ifEmpty { "Deep work & clean mind • Stay intentional" })
            editing = false
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { editing = false }) {
          Text("Cancel")
        }
      },
    )
  }
}
