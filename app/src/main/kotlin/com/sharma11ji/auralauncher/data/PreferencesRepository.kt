package com.sharma11ji.auralauncher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sharma11ji.auralauncher.model.AccentPreset
import com.sharma11ji.auralauncher.model.BackdropMode
import com.sharma11ji.auralauncher.model.DoubleTapAction
import com.sharma11ji.auralauncher.model.IconShapeStyle
import com.sharma11ji.auralauncher.model.LauncherPreferences
import com.sharma11ji.auralauncher.model.LauncherThemeStyle
import com.sharma11ji.auralauncher.model.SurfacePolarity
import com.sharma11ji.auralauncher.model.WidgetConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.auraDataStore: DataStore<Preferences> by preferencesDataStore(name = "aura_launcher_prefs")

object PreferencesCodec {
  private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  fun encode(prefs: LauncherPreferences): String = json.encodeToString(prefs)

  fun decode(raw: String?): LauncherPreferences {
    if (raw.isNullOrBlank()) return LauncherPreferences()
    return runCatching { json.decodeFromString<LauncherPreferences>(raw) }
      .getOrElse { LauncherPreferences() }
  }
}

interface LauncherPreferencesRepository {
  val preferences: Flow<LauncherPreferences>
  suspend fun update(transform: (LauncherPreferences) -> LauncherPreferences)
  suspend fun setTheme(style: LauncherThemeStyle)
  suspend fun setAccent(accent: AccentPreset)
  suspend fun setPolarity(polarity: SurfacePolarity)
  suspend fun setBackdropMode(mode: BackdropMode)
  suspend fun setIconShape(shape: IconShapeStyle)
  suspend fun setMonochromeIcons(enabled: Boolean)
  suspend fun setGridColumns(columns: Int)
  suspend fun setIconScale(scale: Float)
  suspend fun setShowAppLabels(show: Boolean)
  suspend fun setFocusMode(enabled: Boolean)
  suspend fun setDoubleTapAction(action: DoubleTapAction)
  suspend fun updateWidgets(transform: (WidgetConfig) -> WidgetConfig)
  suspend fun togglePinHome(packageName: String)
  suspend fun togglePinDock(packageName: String)
  suspend fun toggleHidden(packageName: String)
  suspend fun setCustomLabel(packageName: String, customLabel: String?)
  suspend fun setVaultPin(pin: String)
  suspend fun seedDefaultsIfEmpty(defaultHome: List<String>, defaultDock: List<String>)
}

class DataStorePreferencesRepository(
  private val context: Context,
) : LauncherPreferencesRepository {

  private val prefsKey = stringPreferencesKey("launcher_preferences_json")

  override val preferences: Flow<LauncherPreferences> =
    context.auraDataStore.data
      .map { prefs -> PreferencesCodec.decode(prefs[prefsKey]) }
      .catch { emit(LauncherPreferences()) }

  override suspend fun update(transform: (LauncherPreferences) -> LauncherPreferences) {
    context.auraDataStore.edit { store ->
      val current = PreferencesCodec.decode(store[prefsKey])
      val updated = transform(current)
      store[prefsKey] = PreferencesCodec.encode(updated)
    }
  }

  override suspend fun setTheme(style: LauncherThemeStyle) = update {
    it.copy(themeStyle = style)
  }

  override suspend fun setAccent(accent: AccentPreset) = update {
    it.copy(accentPreset = accent)
  }

  override suspend fun setPolarity(polarity: SurfacePolarity) = update {
    it.copy(polarity = polarity)
  }

  override suspend fun setBackdropMode(mode: BackdropMode) = update {
    it.copy(backdropMode = mode)
  }

  override suspend fun setIconShape(shape: IconShapeStyle) = update {
    it.copy(iconShape = shape)
  }

  override suspend fun setMonochromeIcons(enabled: Boolean) = update {
    it.copy(monochromeIcons = enabled)
  }

  override suspend fun setGridColumns(columns: Int) = update {
    it.copy(gridColumns = columns.coerceIn(4, 5))
  }

  override suspend fun setIconScale(scale: Float) = update {
    it.copy(iconScale = scale.coerceIn(0.8f, 1.25f))
  }

  override suspend fun setShowAppLabels(show: Boolean) = update {
    it.copy(showAppLabels = show)
  }

  override suspend fun setFocusMode(enabled: Boolean) = update {
    it.copy(focusModeEnabled = enabled)
  }

  override suspend fun setDoubleTapAction(action: DoubleTapAction) = update {
    it.copy(doubleTapAction = action)
  }

  override suspend fun updateWidgets(transform: (WidgetConfig) -> WidgetConfig) = update {
    it.copy(widgetConfig = transform(it.widgetConfig))
  }

  override suspend fun togglePinHome(packageName: String) = update { prefs ->
    val current = prefs.pinnedHomePackages.toMutableList()
    if (packageName in current) {
      current.remove(packageName)
    } else {
      current.add(packageName)
    }
    prefs.copy(pinnedHomePackages = current)
  }

  override suspend fun togglePinDock(packageName: String) = update { prefs ->
    val current = prefs.pinnedDockPackages.toMutableList()
    if (packageName in current) {
      current.remove(packageName)
    } else {
      if (current.size >= 5) current.removeAt(0)
      current.add(packageName)
    }
    prefs.copy(pinnedDockPackages = current)
  }

  override suspend fun toggleHidden(packageName: String) = update { prefs ->
    val updatedHidden = prefs.hiddenPackages.toMutableSet()
    val updatedHome = prefs.pinnedHomePackages.toMutableList()
    val updatedDock = prefs.pinnedDockPackages.toMutableList()
    if (packageName in updatedHidden) {
      updatedHidden.remove(packageName)
    } else {
      updatedHidden.add(packageName)
      updatedHome.remove(packageName)
      updatedDock.remove(packageName)
    }
    prefs.copy(
      hiddenPackages = updatedHidden,
      pinnedHomePackages = updatedHome,
      pinnedDockPackages = updatedDock,
    )
  }

  override suspend fun setCustomLabel(packageName: String, customLabel: String?) = update { prefs ->
    val updated = prefs.customLabels.toMutableMap()
    val trimmed = customLabel?.trim()
    if (trimmed.isNullOrEmpty()) {
      updated.remove(packageName)
    } else {
      updated[packageName] = trimmed
    }
    prefs.copy(customLabels = updated)
  }

  override suspend fun setVaultPin(pin: String) = update {
    it.copy(vaultPin = pin.filter(Char::isDigit).take(4))
  }

  override suspend fun seedDefaultsIfEmpty(defaultHome: List<String>, defaultDock: List<String>) {
    update { prefs ->
      if (prefs.pinnedHomePackages.isNotEmpty() || prefs.pinnedDockPackages.isNotEmpty()) {
        prefs
      } else {
        prefs.copy(
          pinnedHomePackages = defaultHome,
          pinnedDockPackages = defaultDock,
        )
      }
    }
  }
}
