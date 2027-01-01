package com.sharma11ji.auralauncher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sharma11ji.auralauncher.model.AppCategory
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.components.AuraAppTile
import com.sharma11ji.auralauncher.ui.components.AuraCard
import com.sharma11ji.auralauncher.ui.components.DailyFocusWidget
import com.sharma11ji.auralauncher.ui.components.DeviceTelemetryWidget
import com.sharma11ji.auralauncher.ui.components.QuickTogglesWidget
import com.sharma11ji.auralauncher.ui.components.ThemeClockWidget
import com.sharma11ji.auralauncher.ui.theme.LocalAuraTokens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
  state: LauncherUiState,
  iconLoader: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenQuickPanel: () -> Unit,
  onOpenThemeStudio: () -> Unit,
  onSetDefaultLauncher: () -> Unit,
  onDoubleTap: () -> Unit,
  onToggleTorch: () -> Unit,
  onWifiClick: () -> Unit,
  onBluetoothClick: () -> Unit,
  onToggleFocusMode: () -> Unit,
  onUpdateFocusText: (String) -> Unit,
  onClockClick: () -> Unit,
  onCalendarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val pagerState = rememberPagerState(pageCount = { if (prefs.focusModeEnabled) 1 else 2 })
  var verticalDragDelta by remember { mutableFloatStateOf(0f) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .statusBarsPadding()
        .pointerInput(Unit) {
          detectTapGestures(
            onDoubleTap = { onDoubleTap() },
            onLongPress = { onOpenThemeStudio() },
          )
        }
        .pointerInput(Unit) {
          detectVerticalDragGestures(
            onDragStart = { verticalDragDelta = 0f },
            onVerticalDrag = { _, dragAmount ->
              verticalDragDelta += dragAmount
            },
            onDragEnd = {
              when {
                verticalDragDelta < -90f -> onOpenDrawer()
                verticalDragDelta > 90f -> onOpenQuickPanel()
              }
              verticalDragDelta = 0f
            },
            onDragCancel = { verticalDragDelta = 0f },
          )
        },
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Minimal Status / Pill Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.cardContainer)
              .border(1.dp, tokens.borderPrimary.copy(alpha = 0.5f), tokens.pillShape)
              .clickable(onClick = onOpenThemeStudio)
              .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Palette,
            contentDescription = "Theme Studio",
            tint = tokens.accent,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = prefs.themeStyle.displayName,
            color = tokens.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (prefs.focusModeEnabled) {
            Row(
              modifier =
                Modifier
                  .clip(tokens.pillShape)
                  .background(tokens.accent.copy(alpha = 0.22f))
                  .border(1.dp, tokens.accent, tokens.pillShape)
                  .clickable(onClick = onToggleFocusMode)
                  .padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CenterFocusStrong,
                contentDescription = null,
                tint = tokens.accent,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "Focus On",
                color = tokens.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Row(
            modifier =
              Modifier
                .clip(tokens.pillShape)
                .background(tokens.cardContainer)
                .border(1.dp, tokens.borderPrimary.copy(alpha = 0.5f), tokens.pillShape)
                .clickable(onClick = onOpenQuickPanel)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Tune,
              contentDescription = "Quick Controls",
              tint = tokens.textPrimary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Controls",
              color = tokens.textPrimary,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }

      if (prefs.focusModeEnabled) {
        FocusHomeContent(
          state = state,
          iconLoader = iconLoader,
          onLaunchApp = onLaunchApp,
          onLongPressApp = onLongPressApp,
          onExitFocusMode = onToggleFocusMode,
          onUpdateFocusText = onUpdateFocusText,
          onClockClick = onClockClick,
          onCalendarClick = onCalendarClick,
          modifier = Modifier.weight(1f),
        )
      } else {
        HorizontalPager(
          state = pagerState,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { page ->
          when (page) {
            0 ->
              HeroHomePage(
                state = state,
                iconLoader = iconLoader,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                onOpenThemeStudio = onOpenThemeStudio,
                onToggleTorch = onToggleTorch,
                onWifiClick = onWifiClick,
                onBluetoothClick = onBluetoothClick,
                onToggleFocusMode = onToggleFocusMode,
                onUpdateFocusText = onUpdateFocusText,
                onClockClick = onClockClick,
                onCalendarClick = onCalendarClick,
                onSetDefaultLauncher = onSetDefaultLauncher,
              )

            else ->
              SmartSpacesPage(
                state = state,
                iconLoader = iconLoader,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                onOpenDrawer = onOpenDrawer,
              )
          }
        }

        // Page indicator dots + swipe-up hint
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(2) { idx ->
            val selected = pagerState.currentPage == idx
            Box(
              modifier =
                Modifier
                  .padding(horizontal = 4.dp)
                  .height(6.dp)
                  .width(if (selected) 20.dp else 6.dp)
                  .clip(CircleShape)
                  .background(
                    if (selected) tokens.accent else tokens.textSecondary.copy(alpha = 0.4f)
                  )
            )
          }
        }
      }

      // Persistent Floating Aura Dock
      AuraDock(
        dockApps = state.dockApps,
        iconLoader = iconLoader,
        state = state,
        onLaunchApp = onLaunchApp,
        onLongPressApp = onLongPressApp,
        onOpenDrawer = onOpenDrawer,
        onOpenThemeStudio = onOpenThemeStudio,
      )
    }
  }
}

@Composable
private fun HeroHomePage(
  state: LauncherUiState,
  iconLoader: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenThemeStudio: () -> Unit,
  onToggleTorch: () -> Unit,
  onWifiClick: () -> Unit,
  onBluetoothClick: () -> Unit,
  onToggleFocusMode: () -> Unit,
  onUpdateFocusText: (String) -> Unit,
  onClockClick: () -> Unit,
  onCalendarClick: () -> Unit,
  onSetDefaultLauncher: () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val widgets = prefs.widgetConfig

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (!state.telemetry.isDefaultLauncher) {
      AuraCard(onClick = onSetDefaultLauncher) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Home,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(20.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Set Aura as Default Home",
              color = tokens.textPrimary,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Tap to activate full Home replacement",
              color = tokens.textSecondary,
              fontSize = 11.5.sp,
            )
          }
          Text(
            text = "ACTIVATE",
            color = tokens.accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = tokens.monoFont,
          )
        }
      }
    }

    if (widgets.showClock) {
      ThemeClockWidget(
        use24HourClock = widgets.use24HourClock,
        onClockClick = onClockClick,
        onCalendarClick = onCalendarClick,
      )
    }

    if (widgets.showTelemetry) {
      DeviceTelemetryWidget(telemetry = state.telemetry)
    }

    if (widgets.showQuickToggles) {
      QuickTogglesWidget(
        telemetry = state.telemetry,
        focusModeEnabled = prefs.focusModeEnabled,
        onToggleTorch = onToggleTorch,
        onWifiClick = onWifiClick,
        onBluetoothClick = onBluetoothClick,
        onToggleFocus = onToggleFocusMode,
        onOpenStudio = onOpenThemeStudio,
      )
    }

    if (widgets.showDailyFocus) {
      DailyFocusWidget(
        widgetConfig = widgets,
        onUpdateFocusText = onUpdateFocusText,
      )
    }

    // Pinned Home Favorites Grid
    if (state.homeApps.isNotEmpty()) {
      Spacer(modifier = Modifier.height(2.dp))
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "PINNED APPS",
          color = tokens.textSecondary,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.3.sp,
          fontFamily = tokens.monoFont,
        )
        Text(
          text = "Hold icon to customize",
          color = tokens.textSecondary.copy(alpha = 0.78f),
          fontSize = 11.sp,
        )
      }

      val cols = prefs.gridColumns.coerceIn(4, 5)
      val rows = state.homeApps.chunked(cols)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowApps ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            rowApps.forEach { app ->
              AuraAppTile(
                app = app,
                iconLoader = iconLoader,
                iconShapeStyle = prefs.iconShape,
                monochromeIcons = prefs.monochromeIcons,
                iconScale = prefs.iconScale,
                showLabel = prefs.showAppLabels,
                onClick = { onLaunchApp(app) },
                onLongClick = { onLongPressApp(app) },
                modifier = Modifier.weight(1f),
              )
            }
            repeat(cols - rowApps.size) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun SmartSpacesPage(
  state: LauncherUiState,
  iconLoader: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenDrawer: () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val categoryList =
    remember(state.categorizedApps) {
      listOf(
        AppCategory.COMMUNICATION,
        AppCategory.PRODUCTIVITY,
        AppCategory.MEDIA,
        AppCategory.TOOLS,
        AppCategory.GAMES,
      ).mapNotNull { cat ->
        val apps = state.categorizedApps[cat]
        if (apps.isNullOrEmpty()) null else cat to apps
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
    contentPadding = PaddingValues(bottom = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "SMART SPACES",
            color = tokens.accent,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            fontFamily = tokens.monoFont,
          )
          Text(
            text = "Auto-organized app folders",
            color = tokens.textSecondary,
            fontSize = 12.sp,
          )
        }
        Row(
          modifier =
            Modifier
              .clip(tokens.pillShape)
              .background(tokens.cardContainer)
              .border(1.dp, tokens.borderPrimary.copy(alpha = 0.5f), tokens.pillShape)
              .clickable(onClick = onOpenDrawer)
              .padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "All ${state.visibleApps.size}",
            color = tokens.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    items(categoryList, key = { it.first.name }) { (category, apps) ->
      AuraCard {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = category.displayName.uppercase(),
              color = tokens.accent,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp,
              fontFamily = tokens.monoFont,
            )
            Text(
              text = "${apps.size} apps",
              color = tokens.textSecondary,
              fontSize = 11.sp,
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          val cols = 4
          val previewApps = apps.take(8)
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            previewApps.chunked(cols).forEach { row ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                row.forEach { app ->
                  AuraAppTile(
                    app = app,
                    iconLoader = iconLoader,
                    iconShapeStyle = prefs.iconShape,
                    monochromeIcons = prefs.monochromeIcons,
                    iconScale = 0.9f,
                    showLabel = prefs.showAppLabels,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onLongPressApp(app) },
                    baseIconSize = 48.dp,
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(cols - row.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FocusHomeContent(
  state: LauncherUiState,
  iconLoader: suspend (String) -> ImageBitmap?,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onExitFocusMode: () -> Unit,
  onUpdateFocusText: (String) -> Unit,
  onClockClick: () -> Unit,
  onCalendarClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences
  val focusApps = state.homeApps.take(4)

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      ThemeClockWidget(
        use24HourClock = prefs.widgetConfig.use24HourClock,
        onClockClick = onClockClick,
        onCalendarClick = onCalendarClick,
      )
      DailyFocusWidget(
        widgetConfig = prefs.widgetConfig,
        onUpdateFocusText = onUpdateFocusText,
      )
    }

    AuraCard {
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "ESSENTIAL FOCUS APPS",
          color = tokens.accent,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 1.3.sp,
          fontFamily = tokens.monoFont,
        )
        focusApps.forEach { app ->
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tokens.cardContainerElevated.copy(alpha = 0.6f))
                .clickable { onLaunchApp(app) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = app.displayLabel,
              color = tokens.textPrimary,
              fontSize = 16.sp,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "OPEN →",
              color = tokens.accent,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = tokens.monoFont,
            )
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
    ) {
      Row(
        modifier =
          Modifier
            .clip(tokens.pillShape)
            .background(tokens.cardContainerElevated)
            .border(1.dp, tokens.accent.copy(alpha = 0.7f), tokens.pillShape)
            .clickable(onClick = onExitFocusMode)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.CenterFocusStrong,
          contentDescription = null,
          tint = tokens.accent,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = "Exit Focus Mode",
          color = tokens.textPrimary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@Composable
private fun AuraDock(
  dockApps: List<InstalledApp>,
  iconLoader: suspend (String) -> ImageBitmap?,
  state: LauncherUiState,
  onLaunchApp: (InstalledApp) -> Unit,
  onLongPressApp: (InstalledApp) -> Unit,
  onOpenDrawer: () -> Unit,
  onOpenThemeStudio: () -> Unit,
) {
  val tokens = LocalAuraTokens.current
  val prefs = state.preferences

  Column(
    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier =
        Modifier
          .clip(tokens.pillShape)
          .clickable(onClick = onOpenDrawer)
          .padding(horizontal = 14.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.KeyboardArrowUp,
        contentDescription = "Swipe up for drawer",
        tint = tokens.textSecondary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = "Swipe up for all apps",
        color = tokens.textSecondary,
        fontSize = 11.sp,
      )
    }

    Spacer(modifier = Modifier.height(6.dp))

    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(tokens.dockShape)
          .background(tokens.dockContainer)
          .border(tokens.cardBorderWidth, tokens.cardBorderBrush, tokens.dockShape)
          .padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      dockApps.take(4).forEach { app ->
        AuraAppTile(
          app = app,
          iconLoader = iconLoader,
          iconShapeStyle = prefs.iconShape,
          monochromeIcons = prefs.monochromeIcons,
          iconScale = 0.92f,
          showLabel = false,
          onClick = { onLaunchApp(app) },
          onLongClick = { onLongPressApp(app) },
          baseIconSize = 50.dp,
          modifier = Modifier.weight(1f),
        )
      }

      // Dedicated App Drawer + Theme Studio quick button in dock
      Column(
        modifier =
          Modifier
            .weight(1f)
            .clip(tokens.cardShape)
            .combinedClickable(
              onClick = onOpenDrawer,
              onLongClick = onOpenThemeStudio,
            )
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier =
            Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(tokens.accent.copy(alpha = 0.22f))
              .border(1.dp, tokens.accent.copy(alpha = 0.8f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = "App Drawer",
            tint = tokens.accent,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}
