package com.sharma11ji.auralauncher.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sharma11ji.auralauncher.data.AppRepository
import com.sharma11ji.auralauncher.data.DataStorePreferencesRepository
import com.sharma11ji.auralauncher.data.DeviceTelemetryManager
import com.sharma11ji.auralauncher.data.LauncherPreferencesRepository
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
import com.sharma11ji.auralauncher.model.WidgetConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
  val isLoading: Boolean = true,
  val preferences: LauncherPreferences = LauncherPreferences(),
  val allApps: List<InstalledApp> = emptyList(),
  val visibleApps: List<InstalledApp> = emptyList(),
  val drawerApps: List<InstalledApp> = emptyList(),
  val homeApps: List<InstalledApp> = emptyList(),
  val dockApps: List<InstalledApp> = emptyList(),
  val hiddenApps: List<InstalledApp> = emptyList(),
  val categorizedApps: Map<AppCategory, List<InstalledApp>> = emptyMap(),
  val searchQuery: String = "",
  val selectedCategory: AppCategory = AppCategory.ALL,
  val overlay: LauncherOverlay = LauncherOverlay.Home,
  val telemetry: DeviceTelemetry = DeviceTelemetry(),
)

object LauncherStateComputation {
  fun compute(
    rawApps: List<InstalledApp>,
    prefs: LauncherPreferences,
    searchQuery: String,
    selectedCategory: AppCategory,
    overlay: LauncherOverlay,
    telemetry: DeviceTelemetry,
    isLoading: Boolean,
  ): LauncherUiState {
    val labeledApps =
      rawApps
        .map { app ->
          app.copy(customLabel = prefs.customLabels[app.packageName])
        }
        .sortedBy { it.displayLabel.lowercase() }

    val byPackage = labeledApps.associateBy { it.packageName }
    val hiddenSet = prefs.hiddenPackages

    val visibleApps = labeledApps.filter { it.packageName !in hiddenSet }
    val hiddenApps = labeledApps.filter { it.packageName in hiddenSet }

    val query = searchQuery.trim().lowercase()
    val drawerApps =
      visibleApps.filter { app ->
        val matchesCategory =
          selectedCategory == AppCategory.ALL || app.category == selectedCategory
        val matchesQuery =
          query.isEmpty() ||
            app.displayLabel.lowercase().contains(query) ||
            app.packageName.lowercase().contains(query)
        matchesCategory && matchesQuery
      }

    val homeApps =
      prefs.pinnedHomePackages
        .mapNotNull { pkg -> byPackage[pkg]?.takeIf { it.packageName !in hiddenSet } }
        .ifEmpty { visibleApps.take(8) }

    val dockApps =
      prefs.pinnedDockPackages
        .mapNotNull { pkg -> byPackage[pkg]?.takeIf { it.packageName !in hiddenSet } }
        .take(5)
        .ifEmpty { visibleApps.take(4) }

    val categorized =
      visibleApps
        .groupBy { it.category }
        .filterValues { it.isNotEmpty() }

    return LauncherUiState(
      isLoading = isLoading,
      preferences = prefs,
      allApps = labeledApps,
      visibleApps = visibleApps,
      drawerApps = drawerApps,
      homeApps = homeApps,
      dockApps = dockApps,
      hiddenApps = hiddenApps,
      categorizedApps = categorized,
      searchQuery = searchQuery,
      selectedCategory = selectedCategory,
      overlay = overlay,
      telemetry = telemetry,
    )
  }

  fun pickDefaultSeeds(apps: List<InstalledApp>): Pair<List<String>, List<String>> {
    val dockCandidates =
      listOf("dialer", "phone", "messaging", "mms", "sms", "chrome", "browser", "camera")
    val pickedDock = mutableListOf<String>()
    for (keyword in dockCandidates) {
      val match =
        apps.firstOrNull { app ->
          app.packageName !in pickedDock &&
            (app.packageName.lowercase().contains(keyword) ||
              app.defaultLabel.lowercase().contains(keyword))
        }
      if (match != null && pickedDock.size < 4) {
        pickedDock.add(match.packageName)
      }
    }
    for (app in apps) {
      if (pickedDock.size >= 4) break
      if (app.packageName !in pickedDock) pickedDock.add(app.packageName)
    }

    val pickedHome =
      apps
        .filter { it.packageName !in pickedDock }
        .take(8)
        .map { it.packageName }
        .ifEmpty { apps.take(8).map { it.packageName } }

    return pickedHome to pickedDock
  }
}

class LauncherViewModel(
  application: Application,
) : AndroidViewModel(application) {

  private val appRepository = AppRepository(application)
  private val prefsRepository: LauncherPreferencesRepository = DataStorePreferencesRepository(application)
  private val telemetryManager = DeviceTelemetryManager(application, appRepository)

  private val searchQuery = MutableStateFlow("")
  private val selectedCategory = MutableStateFlow(AppCategory.ALL)
  private val overlay = MutableStateFlow<LauncherOverlay>(LauncherOverlay.Home)
  private val isLoading = MutableStateFlow(true)

  val uiState: StateFlow<LauncherUiState> =
    combine(
      appRepository.installedApps,
      prefsRepository.preferences,
      searchQuery,
      selectedCategory,
      overlay,
      telemetryManager.telemetry,
      isLoading,
    ) { values ->
      @Suppress("UNCHECKED_CAST")
      LauncherStateComputation.compute(
        rawApps = values[0] as List<InstalledApp>,
        prefs = values[1] as LauncherPreferences,
        searchQuery = values[2] as String,
        selectedCategory = values[3] as AppCategory,
        overlay = values[4] as LauncherOverlay,
        telemetry = values[5] as DeviceTelemetry,
        isLoading = values[6] as Boolean,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = LauncherUiState(),
    )

  init {
    appRepository.startObserving()
    telemetryManager.start()
    viewModelScope.launch {
      val apps = appRepository.loadApps()
      val (defaultHome, defaultDock) = LauncherStateComputation.pickDefaultSeeds(apps)
      prefsRepository.seedDefaultsIfEmpty(defaultHome, defaultDock)
      isLoading.value = false
    }
  }

  override fun onCleared() {
    appRepository.stopObserving()
    telemetryManager.stop()
    super.onCleared()
  }

  fun refreshTelemetry() {
    telemetryManager.refreshSnapshot()
  }

  suspend fun loadIcon(packageName: String): ImageBitmap? = appRepository.getAppIcon(packageName)

  fun launchApp(app: InstalledApp) {
    appRepository.launchApp(app.packageName, app.activityName)
  }

  fun openAppInfo(packageName: String) = appRepository.openAppInfo(packageName)

  fun uninstallApp(packageName: String) = appRepository.uninstallApp(packageName)

  fun openWebSearch(query: String) = appRepository.openWebSearch(query)

  fun openCalendar() = appRepository.openCalendarApp()

  fun openClock() = appRepository.openClockApp()

  fun buildDefaultLauncherIntent(activity: Activity): Intent? =
    appRepository.buildDefaultLauncherIntent(activity)

  fun toggleTorch() = telemetryManager.toggleTorch()

  fun openWifiPanel() = telemetryManager.openWifiPanel()

  fun openBluetoothSettings() = telemetryManager.openBluetoothSettings()

  fun openSystemSettings() = telemetryManager.openSystemSettings()

  fun openWallpaperPicker() = telemetryManager.openWallpaperPicker()

  fun openOverlay(target: LauncherOverlay) {
    if (target != LauncherOverlay.AppDrawer) {
      searchQuery.value = ""
    }
    overlay.value = target
    telemetryManager.refreshSnapshot()
  }

  fun returnHome() {
    searchQuery.value = ""
    overlay.value = LauncherOverlay.Home
  }

  fun setSearchQuery(query: String) {
    searchQuery.value = query
  }

  fun setSelectedCategory(category: AppCategory) {
    selectedCategory.value = category
  }

  fun handleDoubleTap() {
    when (uiState.value.preferences.doubleTapAction) {
      DoubleTapAction.FOCUS_MODE -> toggleFocusMode()
      DoubleTapAction.THEME_STUDIO -> openOverlay(LauncherOverlay.ThemeStudio)
      DoubleTapAction.QUICK_SEARCH -> openOverlay(LauncherOverlay.AppDrawer)
      DoubleTapAction.TOGGLE_TORCH -> toggleTorch()
      DoubleTapAction.NONE -> Unit
    }
  }

  fun setTheme(style: LauncherThemeStyle) {
    viewModelScope.launch { prefsRepository.setTheme(style) }
  }

  fun setAccent(accent: AccentPreset) {
    viewModelScope.launch { prefsRepository.setAccent(accent) }
  }

  fun setPolarity(polarity: SurfacePolarity) {
    viewModelScope.launch { prefsRepository.setPolarity(polarity) }
  }

  fun togglePolarity() {
    val current = uiState.value.preferences.polarity
    setPolarity(if (current == SurfacePolarity.DARK) SurfacePolarity.LIGHT else SurfacePolarity.DARK)
  }

  fun setBackdropMode(mode: BackdropMode) {
    viewModelScope.launch { prefsRepository.setBackdropMode(mode) }
  }

  fun setIconShape(shape: IconShapeStyle) {
    viewModelScope.launch { prefsRepository.setIconShape(shape) }
  }

  fun setMonochromeIcons(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setMonochromeIcons(enabled) }
  }

  fun setGridColumns(columns: Int) {
    viewModelScope.launch { prefsRepository.setGridColumns(columns) }
  }

  fun setIconScale(scale: Float) {
    viewModelScope.launch { prefsRepository.setIconScale(scale) }
  }

  fun setShowAppLabels(show: Boolean) {
    viewModelScope.launch { prefsRepository.setShowAppLabels(show) }
  }

  fun toggleFocusMode() {
    val next = !uiState.value.preferences.focusModeEnabled
    viewModelScope.launch { prefsRepository.setFocusMode(next) }
  }

  fun setDoubleTapAction(action: DoubleTapAction) {
    viewModelScope.launch { prefsRepository.setDoubleTapAction(action) }
  }

  fun updateWidgets(transform: (WidgetConfig) -> WidgetConfig) {
    viewModelScope.launch { prefsRepository.updateWidgets(transform) }
  }

  fun togglePinHome(packageName: String) {
    viewModelScope.launch { prefsRepository.togglePinHome(packageName) }
  }

  fun togglePinDock(packageName: String) {
    viewModelScope.launch { prefsRepository.togglePinDock(packageName) }
  }

  fun toggleHidden(packageName: String) {
    viewModelScope.launch { prefsRepository.toggleHidden(packageName) }
  }

  fun renameApp(packageName: String, customLabel: String?) {
    viewModelScope.launch { prefsRepository.setCustomLabel(packageName, customLabel) }
  }

  fun setVaultPin(pin: String) {
    viewModelScope.launch { prefsRepository.setVaultPin(pin) }
  }
}
