package com.sharma11ji.auralauncher

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.model.LauncherPreferences
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.SurfacePolarity
import com.sharma11ji.auralauncher.ui.LauncherUiState
import com.sharma11ji.auralauncher.ui.screens.HomeScreen
import com.sharma11ji.auralauncher.ui.theme.ProvideAuraTheme
import org.junit.Rule
import org.junit.Test

class AuraLauncherUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun homeScreen_rendersThemeBadgeAndPinnedApps() {
    val prefs = LauncherPreferences(themeStyle = LauncherThemeStyle.CYBERPUNK_NEON)
    val apps = listOf(
      InstalledApp("com.example.phone", "Main", "Phone"),
      InstalledApp("com.example.camera", "Main", "Camera"),
    )
    val state =
      LauncherUiState(
        isLoading = false,
        preferences = prefs,
        allApps = apps,
        visibleApps = apps,
        drawerApps = apps,
        homeApps = apps,
        dockApps = apps,
      )

    composeTestRule.setContent {
      ProvideAuraTheme(
        themeStyle = prefs.themeStyle,
        accentPreset = prefs.accentPreset,
        polarity = SurfacePolarity.DARK,
        backdropMode = BackdropMode.THEME_STUDIO,
      ) {
        HomeScreen(
          state = state,
          iconLoader = { null },
          onLaunchApp = {},
          onLongPressApp = {},
          onOpenDrawer = {},
          onOpenQuickPanel = {},
          onOpenThemeStudio = {},
          onSetDefaultLauncher = {},
          onDoubleTap = {},
          onToggleTorch = {},
          onWifiClick = {},
          onBluetoothClick = {},
          onToggleFocusMode = {},
          onUpdateFocusText = {},
          onClockClick = {},
          onCalendarClick = {},
        )
      }
    }

    composeTestRule.onNodeWithText("Cyberpunk HUD").assertIsDisplayed()
    composeTestRule.onNodeWithText("Phone").assertIsDisplayed()
    composeTestRule.onNodeWithText("Camera").assertIsDisplayed()
  }
}
