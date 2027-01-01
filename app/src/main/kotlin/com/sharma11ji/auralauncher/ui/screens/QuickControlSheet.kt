package com.sharma11ji.auralauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.components.AuraCard
import com.sharma11ji.auralauncher.ui.components.DeviceTelemetryWidget
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens

@Composable
fun QuickControlSheet(
  state: LauncherUiState,
  onSelectTheme: (LauncherThemeStyle) -> Unit,
  onTogglePolarity: () -> Unit,
  onToggleTorch: () -> Unit,
  onWifiClick: () -> Unit,
  onBluetoothClick: () -> Unit,
  onToggleFocusMode: () -> Unit,
  onOpenWallpaperPicker: () -> Unit,
  onOpenSystemSettings: () -> Unit,
  onOpenThemeStudio: () -> Unit,
  onOpenSearch: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(tokens.backgroundPrimary.copy(alpha = 0.86f))
        .clickable(onClick = onDismiss)
        .statusBarsPadding()
        .navigationBarsPadding()
        .padding(horizontal = 18.dp, vertical = 12.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().clickable(enabled = false) {},
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "AURA CONTROL CENTER",
            color = tokens.accent,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            fontFamily = tokens.monoFont,
          )
          Text(
            text = "Instant theme & device controls",
            color = tokens.textSecondary,
            fontSize = 12.sp,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          IconButton(
            onClick = onTogglePolarity,
            modifier = Modifier.size(38.dp).clip(CircleShape).background(tokens.cardContainerElevated),
          ) {
            Icon(
              imageVector = if (tokens.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = "Toggle Dark/Light",
              tint = tokens.accent,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(38.dp).clip(CircleShape).background(tokens.cardContainerElevated),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = tokens.textPrimary,
            )
          }
        }
      }

      // Quick App Search Bar Shortcut
      AuraCard(onClick = onOpenSearch) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Search installed apps or web…",
            color = tokens.textSecondary,
            fontSize = 14.sp,
          )
        }
      }

      // Instant Theme Switcher Pills
      AuraCard {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "QUICK THEME SWITCH",
              color = tokens.accent,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp,
              fontFamily = tokens.monoFont,
            )
            Text(
              text = "Open Studio →",
              color = tokens.secondaryAccent,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.clickable(onClick = onOpenThemeStudio),
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LauncherThemeStyle.entries.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                pair.forEach { style ->
                  val selected = prefs.themeStyle == style
                  Column(
                    modifier =
                      Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                          if (selected) tokens.accent.copy(alpha = 0.22f)
                          else tokens.cardContainerElevated.copy(alpha = 0.65f)
                        )
                        .border(
                          1.dp,
                          if (selected) tokens.accent else tokens.borderPrimary.copy(alpha = 0.45f),
                          RoundedCornerShape(16.dp),
                        )
                        .clickable { onSelectTheme(style) }
                        .padding(12.dp),
                  ) {
                    Text(
                      text = style.displayName,
                      color = if (selected) tokens.accent else tokens.textPrimary,
                      fontSize = 13.5.sp,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = style.tagline,
                      color = tokens.textSecondary,
                      fontSize = 10.sp,
                      fontFamily = tokens.monoFont,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Live Telemetry Card
      DeviceTelemetryWidget(telemetry = state.telemetry)

      // Hardware & System Control Tiles
      AuraCard {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ControlGridTile(
              icon = if (state.telemetry.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
              title = "Flashlight",
              subtitle = if (state.telemetry.isTorchOn) "ON" else "OFF",
              active = state.telemetry.isTorchOn,
              onClick = onToggleTorch,
              modifier = Modifier.weight(1f),
            )
            ControlGridTile(
              icon = Icons.Rounded.Wifi,
              title = "Wi-Fi & Net",
              subtitle = if (state.telemetry.isWifiConnected) "Connected" else "Open panel",
              active = state.telemetry.isWifiConnected,
              onClick = onWifiClick,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ControlGridTile(
              icon = Icons.Rounded.Bluetooth,
              title = "Bluetooth",
              subtitle = if (state.telemetry.isBluetoothEnabled) "Enabled" else "Settings",
              active = state.telemetry.isBluetoothEnabled,
              onClick = onBluetoothClick,
              modifier = Modifier.weight(1f),
            )
            ControlGridTile(
              icon = Icons.Rounded.CenterFocusStrong,
              title = "Focus Mode",
              subtitle = if (prefs.focusModeEnabled) "Active" else "Off",
              active = prefs.focusModeEnabled,
              onClick = onToggleFocusMode,
              modifier = Modifier.weight(1f),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ControlGridTile(
              icon = Icons.Rounded.Wallpaper,
              title = "Wallpaper",
              subtitle = "Pick system",
              active = false,
              onClick = onOpenWallpaperPicker,
              modifier = Modifier.weight(1f),
            )
            ControlGridTile(
              icon = Icons.Rounded.Settings,
              title = "System",
              subtitle = "Android settings",
              active = false,
              onClick = onOpenSystemSettings,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
      ) {
        Row(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.cardContainerElevated)
              .border(1.dp, tokens.borderPrimary.copy(alpha = 0.5f), tokens.pillShape)
              .clickable(onClick = onOpenThemeStudio)
              .padding(horizontal = 18.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "Customize Everything in Theme Studio",
            color = tokens.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun ControlGridTile(
  icon: ImageVector,
  title: String,
  subtitle: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(
          if (active) tokens.accent.copy(alpha = 0.22f)
          else tokens.cardContainerElevated.copy(alpha = 0.65f)
        )
        .border(
          1.dp,
          if (active) tokens.accent else tokens.borderPrimary.copy(alpha = 0.4f),
          RoundedCornerShape(16.dp),
        )
        .clickable(onClick = onClick)
        .padding(12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = if (active) tokens.accent else tokens.textPrimary,
      modifier = Modifier.size(22.dp),
    )
    Column {
      Text(
        text = title,
        color = tokens.textPrimary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = subtitle,
        color = tokens.textSecondary,
        fontSize = 11.sp,
      )
    }
  }
}
