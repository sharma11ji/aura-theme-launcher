package com.sharma11ji.auralauncher

import com.sharma11ji.auralauncher.data.AppCategorizer
import com.sharma11ji.auralauncher.data.PreferencesCodec
import com.sharma11ji.auralauncher.model.AccentPreset
import com.sharma11ji.auralauncher.model.AppCategory
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.DeviceTelemetry
import com.sharma11ji.auralauncher.model.DoubleTapAction
import com.sharma11ji.auralauncher.model.IconShapeStyle
import com.sharma11ji.auralauncher.model.InstalledApp
import com.sharma11ji.auralauncher.model.LauncherOverlay
import com.sharma11ji.auralauncher.model.LauncherPreferences
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.SurfacePolarity
import com.sharma11ji.auralauncher.ui.LauncherStateComputation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherStateComputationTest {

  private val sampleApps = listOf(
    InstalledApp("com.whatsapp", "Main", "WhatsApp", category = AppCategory.COMMUNICATION),
    InstalledApp("com.spotify.music", "Main", "Spotify", category = AppCategory.MEDIA),
    InstalledApp("com.android.dialer", "Main", "Phone", category = AppCategory.COMMUNICATION),
    InstalledApp("com.android.chrome", "Main", "Chrome", category = AppCategory.TOOLS),
    InstalledApp("com.google.android.apps.docs", "Main", "Docs", category = AppCategory.PRODUCTIVITY),
    InstalledApp("com.mojang.minecraftpe", "Main", "Minecraft", category = AppCategory.GAMES),
  )

  @Test
  fun hiddenApps_excludedFromVisibleDrawerHomeAndDock() {
    val prefs =
      LauncherPreferences(
        pinnedHomePackages = listOf("com.whatsapp", "com.spotify.music"),
        pinnedDockPackages = listOf("com.android.dialer", "com.whatsapp"),
        hiddenPackages = setOf("com.whatsapp"),
      )

    val state =
      LauncherStateComputation.compute(
        rawApps = sampleApps,
        prefs = prefs,
        searchQuery = "",
        selectedCategory = AppCategory.ALL,
        overlay = LauncherOverlay.Home,
        telemetry = DeviceTelemetry(),
        isLoading = false,
      )

    assertFalse(state.visibleApps.any { it.packageName == "com.whatsapp" })
    assertFalse(state.drawerApps.any { it.packageName == "com.whatsapp" })
    assertFalse(state.homeApps.any { it.packageName == "com.whatsapp" })
    assertFalse(state.dockApps.any { it.packageName == "com.whatsapp" })
    assertEquals(listOf("com.whatsapp"), state.hiddenApps.map { it.packageName })
  }

  @Test
  fun customLabelsAndSearchFilter_workTogether() {
    val prefs =
      LauncherPreferences(
        customLabels = mapOf("com.spotify.music" to "Beats Player")
      )

    val state =
      LauncherStateComputation.compute(
        rawApps = sampleApps,
        prefs = prefs,
        searchQuery = "beats",
        selectedCategory = AppCategory.MEDIA,
        overlay = LauncherOverlay.AppDrawer,
        telemetry = DeviceTelemetry(),
        isLoading = false,
      )

    assertEquals(1, state.drawerApps.size)
    assertEquals("Beats Player", state.drawerApps.first().displayLabel)
  }

  @Test
  fun pickDefaultSeeds_selectsDockAndHomeAppsWithoutDuplicates() {
    val (home, dock) = LauncherStateComputation.pickDefaultSeeds(sampleApps)
    assertEquals(4, dock.size)
    assertTrue(dock.contains("com.android.dialer"))
    assertTrue(dock.contains("com.android.chrome"))
    assertTrue(home.isNotEmpty())
  }

  @Test
  fun preferencesCodec_roundTripsAllThemesAndCustomizations() {
    val original =
      LauncherPreferences(
        themeStyle = LauncherThemeStyle.CYBERPUNK_NEON,
        accentPreset = AccentPreset.CORAL_SUNSET,
        polarity = SurfacePolarity.LIGHT,
        backdropMode = BackdropMode.SYSTEM_WALLPAPER,
        iconShape = IconShapeStyle.CYBER_HEX,
        monochromeIcons = true,
        gridColumns = 5,
        iconScale = 1.1f,
        showAppLabels = false,
        focusModeEnabled = true,
        doubleTapAction = DoubleTapAction.TOGGLE_TORCH,
        pinnedHomePackages = listOf("a", "b"),
        pinnedDockPackages = listOf("c"),
        hiddenPackages = setOf("d"),
        customLabels = mapOf("a" to "Alpha"),
        vaultPin = "1234",
      )

    val encoded = PreferencesCodec.encode(original)
    val decoded = PreferencesCodec.decode(encoded)
    assertEquals(original, decoded)
  }

  @Test
  fun preferencesCodec_handlesCorruptJsonGracefully() {
    val fallback = PreferencesCodec.decode("{invalid-json")
    assertEquals(LauncherPreferences(), fallback)
  }

  @Test
  fun appCategorizer_detectsPopularPackageFamilies() {
    assertEquals(AppCategory.COMMUNICATION, AppCategorizer.categorize("com.whatsapp", -1))
    assertEquals(AppCategory.MEDIA, AppCategorizer.categorize("com.spotify.music", -1))
    assertEquals(AppCategory.PRODUCTIVITY, AppCategorizer.categorize("com.google.android.gm", -1))
    assertEquals(AppCategory.GAMES, AppCategorizer.categorize("com.supercell.game", -1))
  }
}
