package com.sharma11ji.auralauncher.model

import kotlinx.serialization.Serializable

@Serializable
enum class LauncherThemeStyle(
  val displayName: String,
  val subtitle: String,
  val tagline: String,
) {
  GLASSMORPHISM(
    displayName = "Aura Glass",
    subtitle = "Frosted translucent layers & aurora glow",
    tagline = "GLASS // FROST",
  ),
  CYBERPUNK_NEON(
    displayName = "Cyberpunk HUD",
    subtitle = "Obsidian grid, neon edges & tactical telemetry",
    tagline = "SYS // NEON-09",
  ),
  MINIMAL_DOT_MATRIX(
    displayName = "Dot Matrix",
    subtitle = "Monochrome precision with 5x7 LED clock",
    tagline = "DOT // MINIMAL",
  ),
  MATERIAL_YOU(
    displayName = "Material You",
    subtitle = "Dynamic wallpaper-adaptive tonal surfaces",
    tagline = "M3 // DYNAMIC",
  ),
}

@Serializable
enum class AccentPreset(
  val displayName: String,
  val hexArgb: Long,
) {
  THEME_DEFAULT("Auto", 0xFF00E5FF),
  CYAN_PULSE("Cyan Pulse", 0xFF00F0FF),
  ELECTRIC_VIOLET("Electric Violet", 0xFF9D5CFF),
  CORAL_SUNSET("Coral Sunset", 0xFFFF5E7E),
  EMERALD_MINT("Emerald Mint", 0xFF2CE59B),
  SOLAR_AMBER("Solar Amber", 0xFFFFB830),
  CRIMSON_DOT("Crimson Dot", 0xFFD71921),
}

@Serializable
enum class IconShapeStyle(val displayName: String) {
  SQUIRCLE("Squircle"),
  CIRCLE("Circle"),
  ROUNDED_SQUARE("Rounded"),
  CYBER_HEX("Cyber Cut"),
  PILL("Soft Pill"),
}

@Serializable
enum class BackdropMode(val displayName: String) {
  THEME_STUDIO("Theme Canvas"),
  SYSTEM_WALLPAPER("System Wallpaper"),
}

@Serializable
enum class SurfacePolarity(val displayName: String) {
  DARK("Dark"),
  LIGHT("Light"),
}

@Serializable
enum class DoubleTapAction(val displayName: String) {
  FOCUS_MODE("Toggle Focus Mode"),
  THEME_STUDIO("Open Theme Studio"),
  QUICK_SEARCH("Quick App Search"),
  TOGGLE_TORCH("Toggle Flashlight"),
  NONE("Disabled"),
}

@Serializable
enum class AppCategory(val displayName: String) {
  ALL("All"),
  COMMUNICATION("Social"),
  MEDIA("Media"),
  PRODUCTIVITY("Work"),
  GAMES("Games"),
  TOOLS("Tools"),
}

@Serializable
data class WidgetConfig(
  val showClock: Boolean = true,
  val showTelemetry: Boolean = true,
  val showQuickToggles: Boolean = true,
  val showDailyFocus: Boolean = true,
  val use24HourClock: Boolean = false,
  val dailyFocusText: String = "Deep work & clean mind • Stay intentional",
)

@Serializable
data class LauncherPreferences(
  val themeStyle: LauncherThemeStyle = LauncherThemeStyle.GLASSMORPHISM,
  val accentPreset: AccentPreset = AccentPreset.THEME_DEFAULT,
  val polarity: SurfacePolarity = SurfacePolarity.DARK,
  val backdropMode: BackdropMode = BackdropMode.THEME_STUDIO,
  val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
  val monochromeIcons: Boolean = false,
  val gridColumns: Int = 4,
  val iconScale: Float = 1.0f,
  val showAppLabels: Boolean = true,
  val focusModeEnabled: Boolean = false,
  val doubleTapAction: DoubleTapAction = DoubleTapAction.FOCUS_MODE,
  val widgetConfig: WidgetConfig = WidgetConfig(),
  val pinnedHomePackages: List<String> = emptyList(),
  val pinnedDockPackages: List<String> = emptyList(),
  val hiddenPackages: Set<String> = emptySet(),
  val customLabels: Map<String, String> = emptyMap(),
  val vaultPin: String = "",
)

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val defaultLabel: String,
  val customLabel: String? = null,
  val category: AppCategory = AppCategory.TOOLS,
  val isSystemApp: Boolean = false,
  val firstInstallTime: Long = 0L,
) {
  val displayLabel: String
    get() = customLabel?.takeIf { it.isNotBlank() } ?: defaultLabel

  val initialChar: Char
    get() {
      val first = displayLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
      return if (first in 'A'..'Z') first else '#'
    }
}

data class DeviceTelemetry(
  val batteryPercent: Int = 85,
  val isCharging: Boolean = false,
  val ramUsedPercent: Int = 48,
  val ramAvailableMb: Long = 2048L,
  val storageFreeGb: Int = 64,
  val storageTotalGb: Int = 128,
  val isTorchOn: Boolean = false,
  val isWifiConnected: Boolean = true,
  val isBluetoothEnabled: Boolean = false,
  val isDefaultLauncher: Boolean = false,
)

sealed interface LauncherOverlay {
  data object Home : LauncherOverlay
  data object AppDrawer : LauncherOverlay
  data object QuickPanel : LauncherOverlay
  data object ThemeStudio : LauncherOverlay
  data object HiddenVault : LauncherOverlay
}
