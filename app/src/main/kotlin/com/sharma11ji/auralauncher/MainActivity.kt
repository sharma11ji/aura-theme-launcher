package com.sharma11ji.auralauncher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.model.LauncherOverlay
import com.sharma11ji.auralauncher.model.SurfacePolarity
import com.sharma11ji.auralauncher.ui.LauncherViewModel
import com.sharma11ji.auralauncher.ui.components.AppContextMenuSheet
import com.sharma11ji.auralauncher.ui.components.AuraBackdrop
import com.sharma11ji.auralauncher.ui.screens.AppDrawerSheet
import com.sharma11ji.auralauncher.ui.screens.HiddenVaultScreen
import com.sharma11ji.auralauncher.ui.screens.HomeScreen
import com.sharma11ji.auralauncher.ui.screens.QuickControlSheet
import com.sharma11ji.auralauncher.ui.screens.ThemeStudioScreen
import com.sharma11ji.auralauncher.ui.theme.ProvideAuraTheme

class MainActivity : ComponentActivity() {

  private val viewModel: LauncherViewModel by viewModels()

  private val roleHomeLauncher =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshTelemetry()
    }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )

    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val prefs = state.preferences
      var selectedContextApp by remember { mutableStateOf<InstalledApp?>(null) }

      LaunchedEffect(prefs.polarity) {
        val isDark = prefs.polarity == SurfacePolarity.DARK
        enableEdgeToEdge(
          statusBarStyle =
            if (isDark) SystemBarStyle.dark(Color.TRANSPARENT)
            else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
          navigationBarStyle =
            if (isDark) SystemBarStyle.dark(Color.TRANSPARENT)
            else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
      }

      BackHandler(enabled = state.overlay != LauncherOverlay.Home) {
        viewModel.returnHome()
      }

      ProvideAuraTheme(
        themeStyle = prefs.themeStyle,
        accentPreset = prefs.accentPreset,
        polarity = prefs.polarity,
        backdropMode = prefs.backdropMode,
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          AuraBackdrop()

          HomeScreen(
            state = state,
            iconLoader = viewModel::loadIcon,
            onLaunchApp = viewModel::launchApp,
            onLongPressApp = { selectedContextApp = it },
            onOpenDrawer = { viewModel.openOverlay(LauncherOverlay.AppDrawer) },
            onOpenQuickPanel = { viewModel.openOverlay(LauncherOverlay.QuickPanel) },
            onOpenThemeStudio = { viewModel.openOverlay(LauncherOverlay.ThemeStudio) },
            onSetDefaultLauncher = { requestDefaultLauncherRole() },
            onDoubleTap = viewModel::handleDoubleTap,
            onToggleTorch = { viewModel.toggleTorch() },
            onWifiClick = viewModel::openWifiPanel,
            onBluetoothClick = viewModel::openBluetoothSettings,
            onToggleFocusMode = viewModel::toggleFocusMode,
            onUpdateFocusText = { text ->
              viewModel.updateWidgets { it.copy(dailyFocusText = text) }
            },
            onClockClick = viewModel::openClock,
            onCalendarClick = viewModel::openCalendar,
          )

          AnimatedVisibility(
            visible = state.overlay == LauncherOverlay.AppDrawer,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
          ) {
            AppDrawerSheet(
              state = state,
              iconLoader = viewModel::loadIcon,
              onLaunchApp = viewModel::launchApp,
              onLongPressApp = { selectedContextApp = it },
              onSearchQueryChange = viewModel::setSearchQuery,
              onCategorySelect = viewModel::setSelectedCategory,
              onWebSearch = viewModel::openWebSearch,
              onOpenHiddenVault = { viewModel.openOverlay(LauncherOverlay.HiddenVault) },
              onOpenThemeStudio = { viewModel.openOverlay(LauncherOverlay.ThemeStudio) },
              onDismiss = viewModel::returnHome,
            )
          }

          AnimatedVisibility(
            visible = state.overlay == LauncherOverlay.QuickPanel,
            enter = slideInVertically { -it / 2 } + fadeIn(),
            exit = slideOutVertically { -it / 2 } + fadeOut(),
          ) {
            QuickControlSheet(
              state = state,
              onSelectTheme = viewModel::setTheme,
              onTogglePolarity = viewModel::togglePolarity,
              onToggleTorch = { viewModel.toggleTorch() },
              onWifiClick = viewModel::openWifiPanel,
              onBluetoothClick = viewModel::openBluetoothSettings,
              onToggleFocusMode = viewModel::toggleFocusMode,
              onOpenWallpaperPicker = viewModel::openWallpaperPicker,
              onOpenSystemSettings = viewModel::openSystemSettings,
              onOpenThemeStudio = { viewModel.openOverlay(LauncherOverlay.ThemeStudio) },
              onOpenSearch = { viewModel.openOverlay(LauncherOverlay.AppDrawer) },
              onDismiss = viewModel::returnHome,
            )
          }

          AnimatedVisibility(
            visible = state.overlay == LauncherOverlay.ThemeStudio,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            ThemeStudioScreen(
              state = state,
              onSelectTheme = viewModel::setTheme,
              onSelectAccent = viewModel::setAccent,
              onSelectPolarity = viewModel::setPolarity,
              onSelectBackdropMode = viewModel::setBackdropMode,
              onSelectIconShape = viewModel::setIconShape,
              onToggleMonochromeIcons = viewModel::setMonochromeIcons,
              onSelectGridColumns = viewModel::setGridColumns,
              onIconScaleChange = viewModel::setIconScale,
              onShowLabelsChange = viewModel::setShowAppLabels,
              onUpdateWidgets = viewModel::updateWidgets,
              onSelectDoubleTapAction = viewModel::setDoubleTapAction,
              onToggleFocusMode = viewModel::toggleFocusMode,
              onOpenVault = { viewModel.openOverlay(LauncherOverlay.HiddenVault) },
              onSetVaultPin = viewModel::setVaultPin,
              onSetDefaultLauncher = { requestDefaultLauncherRole() },
              onOpenWallpaperPicker = viewModel::openWallpaperPicker,
              onBack = viewModel::returnHome,
            )
          }

          AnimatedVisibility(
            visible = state.overlay == LauncherOverlay.HiddenVault,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            HiddenVaultScreen(
              state = state,
              onLaunchApp = viewModel::launchApp,
              onUnhideApp = { app -> viewModel.toggleHidden(app.packageName) },
              onBack = viewModel::returnHome,
            )
          }

          val contextApp = selectedContextApp
          if (contextApp != null) {
            AppContextMenuSheet(
              app = contextApp,
              isPinnedHome = contextApp.packageName in prefs.pinnedHomePackages,
              isPinnedDock = contextApp.packageName in prefs.pinnedDockPackages,
              isHidden = contextApp.packageName in prefs.hiddenPackages,
              onDismiss = { selectedContextApp = null },
              onTogglePinHome = { viewModel.togglePinHome(contextApp.packageName) },
              onTogglePinDock = { viewModel.togglePinDock(contextApp.packageName) },
              onToggleHidden = { viewModel.toggleHidden(contextApp.packageName) },
              onRename = { label -> viewModel.renameApp(contextApp.packageName, label) },
              onOpenAppInfo = { viewModel.openAppInfo(contextApp.packageName) },
              onUninstall = { viewModel.uninstallApp(contextApp.packageName) },
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    viewModel.returnHome()
  }

  override fun onResume() {
    super.onResume()
    viewModel.refreshTelemetry()
  }

  private fun requestDefaultLauncherRole() {
    val intent = viewModel.buildDefaultLauncherIntent(this)
    if (intent != null) {
      runCatching { roleHomeLauncher.launch(intent) }
    }
  }
}
