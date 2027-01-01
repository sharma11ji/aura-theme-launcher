# Aura Theme Launcher (`com.sharma11ji.auralauncher`)

A modern, customizable **Android Home Screen Theme Launcher** built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **DataStore Preferences** — featuring a Multi-Theme Studio, custom Canvas LED Dot-Matrix & HUD widgets, icon shape packs, monochrome tinting, Focus Mode, gesture shortcuts, Hidden Apps Vault, and automated GitHub Actions APK builds.

---

## Key Features

### 1. Multi-Theme Studio (Instant Switch + Live Preview)
Switch the entire home screen aesthetic in one tap from the **Quick Control Center** or **Theme Studio**:
- **Aura Glass (`GLASSMORPHISM`)**: Frosted translucent cards, luminous gradient borders, floating pill dock, and animated aurora mesh canvas.
- **Cyberpunk HUD (`CYBERPUNK_NEON`)**: Deep obsidian cyber-grid canvas, cut-corner chamfered HUD panels, neon cyan/magenta trim, and tactical monospace telemetry.
- **Dot Matrix (`MINIMAL_DOT_MATRIX`)**: Clean monochrome aesthetic with a custom Canvas-rendered **5x7 LED Dot-Matrix Clock** and crimson signature accent dot.
- **Material You (`MATERIAL_YOU`)**: Wallpaper-adaptive Android 12+ dynamic tonal surfaces and expressive Material 3 shapes.
- Supports **Dark / Light polarity**, **7 Accent Presets**, and **Theme Canvas vs. Transparent System Wallpaper** mode.

### 2. Full Android Home Launcher Experience
- Registered as a real Android Home replacement (`android.intent.category.HOME` + `DEFAULT`) with one-tap **Set as Default Home** via `RoleManager.ROLE_HOME`.
- **2-Page Home Screen**:
  - **Page 1 (Hero Dashboard)**: Adaptive widgets + customizable Pinned Favorites grid (`4` or `5` columns).
  - **Page 2 (Smart Spaces)**: Auto-organized app categories (*Social*, *Work*, *Media*, *Tools*, *Games*).
- **Persistent Floating Dock**: Up to 4 pinned quick-launch apps + App Drawer / Theme Studio shortcut.
- **App Drawer**: Instant search across app names & packages (plus web search fallback), category filter chips, and an **A–Z alphabetical fast-scroller rail**.
- **Long-Press App Context Menu**: Pin/unpin Home or Dock, custom rename label, hide into Vault, App Info, and Uninstall.

### 3. Interactive Widgets & Live Device Telemetry
- **Adaptive Clock & Date Widget**: Standard editorial clock, tactical HUD seconds clock, or 5x7 Canvas LED Dot-Matrix clock (`12h`/`24h` toggleable).
- **Live Device Telemetry**: Real-time Battery %, Charging status, RAM usage %, and Free Storage GB.
- **Quick Hardware Toggles**: Live Flashlight (`CameraManager`), Wi-Fi / Connectivity Panel, Bluetooth Settings, Focus Mode, and Theme Studio shortcut.
- **Editable Daily Focus Card**: Tap to set your daily goal or mantra right on the home screen.

### 4. Gestures, Focus Mode & Hidden Vault
- **Swipe Up**: Open App Drawer
- **Swipe Down**: Open Aura Control Center
- **Double-Tap Empty Space**: Configurable action (Focus Mode, Theme Studio, Quick Search, or Flashlight)
- **Long-Press Empty Space**: Open Theme Studio
- **Focus Mode**: Distraction-free canvas showing only Clock, Daily Focus, and 4 essential apps.
- **Hidden Apps Vault**: Conceal apps from Home & Drawer behind an optional **4-digit PIN**.

---

## Architecture

```text
app/src/main/kotlin/com/sharma11ji/auralauncher/
├── MainActivity.kt                  # Edge-to-edge host, Home intent reset, RoleManager
├── model/LauncherModels.kt          # Themes, icon shapes, widgets, apps, telemetry models
├── data/
│   ├── AppRepository.kt             # PackageManager queries, cached icons, categorizer
│   ├── PreferencesRepository.kt     # DataStore Preferences + Kotlinx Serialization codec
│   └── DeviceTelemetryManager.kt    # Battery, RAM, storage, torch, network panels
└── ui/
    ├── LauncherViewModel.kt         # State reducer & reactive launcher actions
    ├── theme/AuraThemeSystem.kt     # Multi-theme token engine & icon shape factory
    ├── components/                  # Backdrop canvas, app tiles, widgets, context menu
    └── screens/                     # HomeScreen, AppDrawerSheet, QuickControlSheet,
                                     # ThemeStudioScreen, HiddenVaultScreen
```

---

## Build & Download APK

### GitHub Actions Automated APK Builds
Every push to `main` runs unit tests, Android Lint, and produces downloadable APKs under **Actions → Build & Release Aura Launcher APK → Artifacts (`aura-launcher-apks`)**:
- `AuraLauncher-debug.apk`
- `AuraLauncher-release.apk`

Pushing a version tag (e.g. `git tag v1.0.0 && git push origin v1.0.0`) automatically publishes a **GitHub Release** with both APKs attached.

> **Optional Production Signing:** Add `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` to GitHub Repository Secrets to sign release APKs with your Play Store / personal release keystore.

### Build Locally
```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
./gradlew assembleRelease
```

---

## Install on Phone
1. Download `AuraLauncher-release.apk` (or `AuraLauncher-debug.apk`) from GitHub Releases or Actions Artifacts.
2. Enable **Install unknown apps** when prompted by Android.
3. Open **Aura Launcher** and tap **"Set Aura as Default Home"** at the top of the home screen (or in **Theme Studio → System & Vault**).
