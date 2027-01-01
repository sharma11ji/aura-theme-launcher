package com.sharma11ji.auralauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.BuildConfig
import com.sharma11ji.auralauncher.model.AccentPreset
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.DoubleTapAction
import com.sharma11ji.auralauncher.model.IconShapeStyle
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.SurfacePolarity
import com.sharma11ji.auralauncher.model.WidgetConfig
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.components.AuraCard
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens
import com.sharma11ji.auralauncher.ui.theme.iconShapeFor

@Composable
fun ThemeStudioScreen(
  state: LauncherUiState,
  onSelectTheme: (LauncherThemeStyle) -> Unit,
  onSelectAccent: (AccentPreset) -> Unit,
  onSelectPolarity: (SurfacePolarity) -> Unit,
  onSelectBackdropMode: (BackdropMode) -> Unit,
  onSelectIconShape: (IconShapeStyle) -> Unit,
  onToggleMonochromeIcons: (Boolean) -> Unit,
  onSelectGridColumns: (Int) -> Unit,
  onIconScaleChange: (Float) -> Unit,
  onShowLabelsChange: (Boolean) -> Unit,
  onUpdateWidgets: ((WidgetConfig) -> WidgetConfig) -> Unit,
  onSelectDoubleTapAction: (DoubleTapAction) -> Unit,
  onToggleFocusMode: () -> Unit,
  onOpenVault: () -> Unit,
  onSetVaultPin: (String) -> Unit,
  onSetDefaultLauncher: () -> Unit,
  onOpenWallpaperPicker: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  var activeTab by remember { mutableIntStateOf(0) }
  var showPinDialog by remember { mutableStateOf(false) }

  val tabs = listOf("Themes", "Icons & Grid", "Widgets", "System & Vault")

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(tokens.backgroundPrimary.copy(alpha = 0.94f))
        .statusBarsPadding()
        .navigationBarsPadding(),
  ) {
    // Top App Bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Back",
            tint = tokens.textPrimary,
          )
        }
        Column {
          Text(
            text = "Theme Studio",
            color = tokens.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${prefs.themeStyle.displayName} • v${BuildConfig.VERSION_NAME}",
            color = tokens.accent,
            fontSize = 11.5.sp,
            fontFamily = tokens.monoFont,
          )
        }
      }

      Row(
        modifier =
          Modifier
            .clip(tokens.pillShape)
            .background(tokens.cardContainerElevated)
            .border(1.dp, tokens.borderPrimary.copy(alpha = 0.6f), tokens.pillShape)
            .clickable {
              onSelectPolarity(
                if (prefs.polarity == SurfacePolarity.DARK) SurfacePolarity.LIGHT else SurfacePolarity.DARK
              )
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = if (tokens.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
          contentDescription = null,
          tint = tokens.accent,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = prefs.polarity.displayName,
          color = tokens.textPrimary,
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }

    // Live Mini Preview Banner
    LiveThemeMiniPreview(
      state = state,
      modifier = Modifier.padding(horizontal = 16.dp),
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Studio Category Tabs
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      tabs.forEachIndexed { idx, title ->
        val selected = activeTab == idx
        Box(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(if (selected) tokens.accent else tokens.cardContainer)
              .border(
                1.dp,
                if (selected) tokens.accent else tokens.borderPrimary.copy(alpha = 0.5f),
                tokens.pillShape,
              )
              .clickable { activeTab = idx }
              .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
          Text(
            text = title,
            color = if (selected) (if (tokens.isDark) Color.Black else Color.White) else tokens.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Column(
      modifier =
        Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      when (activeTab) {
        0 -> {
          SectionLabel("SELECT LAUNCHER THEME")
          LauncherThemeStyle.entries.forEach { style ->
            val selected = prefs.themeStyle == style
            AuraCard(onClick = { onSelectTheme(style) }) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = style.displayName,
                    color = if (selected) tokens.accent else tokens.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = style.subtitle,
                    color = tokens.textSecondary,
                    fontSize = 12.5.sp,
                  )
                }
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Active",
                    tint = tokens.accent,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }

          SectionLabel("ACCENT COLOR")
          AuraCard {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              AccentPreset.entries.forEach { preset ->
                val selected = prefs.accentPreset == preset
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.clickable { onSelectAccent(preset) },
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                          if (preset == AccentPreset.THEME_DEFAULT) tokens.accent
                          else Color(preset.hexArgb)
                        )
                        .border(
                          width = if (selected) 3.dp else 1.dp,
                          color = if (selected) tokens.textPrimary else tokens.borderPrimary,
                          shape = CircleShape,
                        ),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = preset.displayName.split(" ").first(),
                    color = if (selected) tokens.accent else tokens.textSecondary,
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                  )
                }
              }
            }
          }

          SectionLabel("BACKDROP & WALLPAPER")
          AuraCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                BackdropMode.entries.forEach { mode ->
                  val selected = prefs.backdropMode == mode
                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                          if (selected) tokens.accent.copy(alpha = 0.22f)
                          else tokens.cardContainerElevated
                        )
                        .border(
                          1.dp,
                          if (selected) tokens.accent else tokens.borderPrimary.copy(alpha = 0.4f),
                          RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectBackdropMode(mode) }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = mode.displayName,
                      color = if (selected) tokens.accent else tokens.textPrimary,
                      fontSize = 12.5.sp,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
              }
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(tokens.cardContainerElevated)
                    .clickable(onClick = onOpenWallpaperPicker)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Wallpaper,
                  contentDescription = null,
                  tint = tokens.accent,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Choose Android Device Wallpaper",
                  color = tokens.textPrimary,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        1 -> {
          SectionLabel("ICON SHAPE PACK")
          AuraCard {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              IconShapeStyle.entries.forEach { shapeStyle ->
                val selected = prefs.iconShape == shapeStyle
                val shape = iconShapeFor(shapeStyle)
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.clickable { onSelectIconShape(shapeStyle) },
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(46.dp)
                        .clip(shape)
                        .background(
                          if (selected) tokens.accent.copy(alpha = 0.28f)
                          else tokens.cardContainerElevated
                        )
                        .border(
                          width = if (selected) 2.dp else 1.dp,
                          color = if (selected) tokens.accent else tokens.borderPrimary,
                          shape = shape,
                        ),
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = shapeStyle.displayName,
                    color = if (selected) tokens.accent else tokens.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  )
                }
              }
            }
          }

          SectionLabel("ICON APPEARANCE & GRID")
          AuraCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              StudioSwitchRow(
                title = "Monochrome Theme-Tinted Icons",
                subtitle = "Unified aesthetic icon filter across apps",
                checked = prefs.monochromeIcons,
                onCheckedChange = onToggleMonochromeIcons,
              )
              StudioSwitchRow(
                title = "Show App Labels",
                subtitle = "Turn off for clean icon-only home screen",
                checked = prefs.showAppLabels,
                onCheckedChange = onShowLabelsChange,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text(
                    text = "Home & Drawer Grid",
                    color = tokens.textPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "${prefs.gridColumns} columns per row",
                    color = tokens.textSecondary,
                    fontSize = 12.sp,
                  )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  listOf(4, 5).forEach { cols ->
                    val selected = prefs.gridColumns == cols
                    Box(
                      modifier =
                        Modifier
                          .clip(RoundedCornerShape(10.dp))
                          .background(
                            if (selected) tokens.accent.copy(alpha = 0.25f)
                            else tokens.cardContainerElevated
                          )
                          .border(
                            1.dp,
                            if (selected) tokens.accent else tokens.borderPrimary,
                            RoundedCornerShape(10.dp),
                          )
                          .clickable { onSelectGridColumns(cols) }
                          .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                      Text(
                        text = "$cols Cols",
                        color = if (selected) tokens.accent else tokens.textPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                      )
                    }
                  }
                }
              }

              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = "Icon Size Scale",
                    color = tokens.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "${(prefs.iconScale * 100).toInt()}%",
                    color = tokens.accent,
                    fontSize = 13.sp,
                    fontFamily = tokens.monoFont,
                  )
                }
                Slider(
                  value = prefs.iconScale,
                  onValueChange = onIconScaleChange,
                  valueRange = 0.85f..1.20f,
                  colors =
                    SliderDefaults.colors(
                      thumbColor = tokens.accent,
                      activeTrackColor = tokens.accent,
                    ),
                )
              }
            }
          }
        }

        2 -> {
          val w = prefs.widgetConfig
          SectionLabel("HOME SCREEN WIDGETS")
          AuraCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              StudioSwitchRow(
                title = "Theme Clock & Date Widget",
                subtitle = "Adapts automatically (Dot-Matrix LED, Cyber HUD, Glass)",
                checked = w.showClock,
                onCheckedChange = { checked -> onUpdateWidgets { it.copy(showClock = checked) } },
              )
              StudioSwitchRow(
                title = "24-Hour Clock Format",
                subtitle = "Use 24h digital format instead of AM/PM",
                checked = w.use24HourClock,
                onCheckedChange = { checked ->
                  onUpdateWidgets { it.copy(use24HourClock = checked) }
                },
              )
              StudioSwitchRow(
                title = "Device Telemetry Strip",
                subtitle = "Live Battery %, RAM usage, and Free Storage",
                checked = w.showTelemetry,
                onCheckedChange = { checked ->
                  onUpdateWidgets { it.copy(showTelemetry = checked) }
                },
              )
              StudioSwitchRow(
                title = "Quick Toggles Strip",
                subtitle = "Flashlight, Wi-Fi, Bluetooth, Focus Mode & Studio",
                checked = w.showQuickToggles,
                onCheckedChange = { checked ->
                  onUpdateWidgets { it.copy(showQuickToggles = checked) }
                },
              )
              StudioSwitchRow(
                title = "Daily Focus Card",
                subtitle = "Personal goal & focus mantra on Home screen",
                checked = w.showDailyFocus,
                onCheckedChange = { checked ->
                  onUpdateWidgets { it.copy(showDailyFocus = checked) }
                },
              )
            }
          }
        }

        else -> {
          SectionLabel("DEFAULT HOME LAUNCHER")
          AuraCard(onClick = onSetDefaultLauncher) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = tokens.accent,
                modifier = Modifier.size(24.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text =
                    if (state.telemetry.isDefaultLauncher) "Aura Launcher is Default Home"
                    else "Set Aura as Default Home App",
                  color = tokens.textPrimary,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text =
                    if (state.telemetry.isDefaultLauncher) "Active on Home gesture/button"
                    else "Tap to open Android Default Home selection",
                  color = tokens.textSecondary,
                  fontSize = 12.sp,
                )
              }
            }
          }

          SectionLabel("GESTURES & FOCUS")
          AuraCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              StudioSwitchRow(
                title = "Minimal Focus Mode",
                subtitle = "Hide distractions & show essential apps only",
                checked = prefs.focusModeEnabled,
                onCheckedChange = { onToggleFocusMode() },
              )
              Text(
                text = "Double-Tap Home Action",
                color = tokens.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
              )
              DoubleTapAction.entries.forEach { action ->
                val selected = prefs.doubleTapAction == action
                Row(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(
                        if (selected) tokens.accent.copy(alpha = 0.2f)
                        else tokens.cardContainerElevated.copy(alpha = 0.6f)
                      )
                      .clickable { onSelectDoubleTapAction(action) }
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = action.displayName,
                    color = if (selected) tokens.accent else tokens.textPrimary,
                    fontSize = 13.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                  )
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = null,
                      tint = tokens.accent,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }

          SectionLabel("HIDDEN APPS VAULT")
          AuraCard {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenVault),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(20.dp),
                  )
                  Column {
                    Text(
                      text = "Open Hidden Vault (${state.hiddenApps.size} apps)",
                      color = tokens.textPrimary,
                      fontSize = 14.5.sp,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text =
                        if (prefs.vaultPin.isEmpty()) "No PIN set (open directly)"
                        else "Protected by 4-digit PIN",
                      color = tokens.textSecondary,
                      fontSize = 12.sp,
                    )
                  }
                }
                Text(
                  text = "OPEN",
                  color = tokens.accent,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = tokens.monoFont,
                )
              }

              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.cardContainerElevated)
                    .clickable { showPinDialog = true }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.Center,
              ) {
                Text(
                  text = if (prefs.vaultPin.isEmpty()) "Set 4-Digit Vault PIN" else "Change / Clear Vault PIN",
                  color = tokens.secondaryAccent,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showPinDialog) {
    var draftPin by remember(prefs.vaultPin) { mutableStateOf(prefs.vaultPin) }
    AlertDialog(
      onDismissRequest = { showPinDialog = false },
      title = { Text("Hidden Vault PIN") },
      text = {
        OutlinedTextField(
          value = draftPin,
          onValueChange = { draftPin = it.filter(Char::isDigit).take(4) },
          singleLine = true,
          label = { Text("4 digits (leave empty to remove PIN)") },
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            if (draftPin.isEmpty() || draftPin.length == 4) {
              onSetVaultPin(draftPin)
              showPinDialog = false
            }
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPinDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun LiveThemeMiniPreview(
  state: LauncherUiState,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val iconShape = iconShapeFor(prefs.iconShape)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(tokens.cardShape)
        .background(tokens.backgroundSecondary)
        .border(tokens.cardBorderWidth, tokens.cardBorderBrush, tokens.cardShape)
        .padding(14.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "LIVE PREVIEW • ${prefs.themeStyle.tagline}",
          color = tokens.accent,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = tokens.monoFont,
        )
        Text(
          text = "10:42",
          color = tokens.textPrimary,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold,
          fontFamily = tokens.displayFont,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        val sampleCount = prefs.gridColumns.coerceIn(4, 5)
        val previewColors =
          listOf(
            tokens.accent,
            tokens.secondaryAccent,
            Color(0xFF4ADE80),
            Color(0xFFFBBF24),
            Color(0xFFF472B6),
          )
        repeat(sampleCount) { idx ->
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier =
                Modifier
                  .size((32 * prefs.iconScale).dp)
                  .clip(iconShape)
                  .background(
                    if (prefs.monochromeIcons) tokens.cardContainerElevated
                    else previewColors[idx % previewColors.size].copy(alpha = 0.28f)
                  )
                  .border(1.dp, tokens.borderPrimary, iconShape),
            )
            if (prefs.showAppLabels) {
              Spacer(modifier = Modifier.height(3.dp))
              Box(
                modifier =
                  Modifier
                    .width(24.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(tokens.textSecondary.copy(alpha = 0.55f))
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionLabel(text: String) {
  val tokens = LocalAuraTokens.current
  Text(
    text = text,
    color = tokens.accent,
    fontSize = 11.sp,
    fontWeight = FontWeight.Bold,
    letterSpacing = 1.3.sp,
    fontFamily = tokens.monoFont,
    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
  )
}

@Composable
private fun StudioSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val tokens = LocalAuraTokens.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        color = tokens.textPrimary,
        fontSize = 14.5.sp,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = subtitle,
        color = tokens.textSecondary,
        fontSize = 12.sp,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = if (tokens.isDark) Color.Black else Color.White,
          checkedTrackColor = tokens.accent,
        ),
    )
  }
}
