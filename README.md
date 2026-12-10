# DeXStudio Multi-App Factory (KMP + Compose Multiplatform)

DeXStudio is a scalable **Kotlin Multiplatform (KMP) + Compose Multiplatform** app factory designed to ship a large portfolio of native **Android, iOS, and Desktop** apps from a shared, reusable Core SDK.

## Featured Apps
- **AppHide** (`apps/apphide`): Secure PIN vault app (Android, iOS, Desktop).
- **Calculator** (`apps/calculator`): Multiplatform edge-to-edge calculation engine (Android, iOS, Desktop).
- **Focus Timer** (`apps/timer`): Multiplatform focus countdown timer with custom keypad presets, DataStore persistence, haptics, sound chimes, local alerts, and sharing (Android, iOS, Desktop).
- **Build more in seconds** with `./scripts/new-app.sh` (Fake Call, Keyboard, Clock, and more).

---

## Architecture Overview

### 1. Core SDK (`dexstudio-core-sdk/`)
Shared building blocks consumed by every app:
- **`shared-ui`**: Reusable Compose Multiplatform design system (`DeXStudioTheme`, per-app `BrandThemeConfig` overrides, spacing/shape/typography tokens, animations, buttons, cards, `DeXSettingsScreen`/`DeXSettingsSection`, `DeXEmptyState`, `DeXBottomSheet`, `DeXNumericKeypad`, and `DeXTimePickerDialer`).
- **`shared-data`**: Multiplatform Ktor HTTP client, Kotlinx Serialization, Room 3.0 + Bundled SQLite driver, and Koin core DI modules (`androidCoreModule`, `iosCoreModule`, `desktopCoreModule`).
- **`shared-preferences`**: Multiplatform Jetpack DataStore Preferences (`1.3.0`) behind an `AppPreferences` contract (`androidPreferencesModule`, `iosPreferencesModule`, `desktopPreferencesModule`) plus an `InMemoryAppPreferences` fake for tests.
- **`shared-platform`**: Platform-native service abstractions behind Koin DI (`HapticFeedbackController`, `SoundFeedbackPlayer`, `ShareController`, `LocalNotificationScheduler`) plus reusable test fakes (`FakePlatformServices`).

### 2. Per-App 3-Platform Shells (`apps/<app>/`)
Every app follows Clean Architecture + MVI with thin platform shells:
- **`shared/`**: KMP + Compose Multiplatform module (`android`, `jvm`, `iosArm64`, `iosSimulatorArm64` — never `iosX64`) holding domain state/actions/use cases, `ViewModel`, Koin DI module, per-app `BrandThemeConfig`, Compose UI screens, iOS `MainViewController()`, and `commonTest` unit tests.
- **`android/`**: Thin edge-to-edge Android shell (`MainActivity.kt` calling `enableEdgeToEdge()`, `windowSoftInputMode="adjustResize"`, centralized Android SDK 37.2 / Java 17 conventions from root `build.gradle.kts`, and `gradle/test-conventions.gradle.kts` for Jacoco & Roborazzi).
- **`desktop/`**: Thin Compose Desktop JVM shell (`Main.kt`, centralized JVM 17 & `src/jvmMain/kotlin` conventions from root `build.gradle.kts`).
- **`ios/`**: Thin SwiftUI shell (`iOSApp.swift`, `ContentView.swift`, `Info.plist`) plus declarative **XcodeGen** `project.yml`.

---

## App Factory Workflow

### Scaffold a New 3-Platform App in 1 Command
```bash
./scripts/new-app.sh fake-call "Fake Call" "#10B981"
./scripts/new-app.sh timer "Focus Timer" "#FF6B00"
```
This creates `apps/<slug>/{shared,android,desktop,ios,store}` (wired to all 4 Core SDK modules, `BrandThemeConfig`, Koin DI, MVI ViewModel, Roborazzi test, KMP `commonTest`, XcodeGen `project.yml`, and Play/App Store metadata). `settings.gradle.kts`, CI, and Release CD auto-discover every app under `apps/` with zero central file edits.

### Fast Selective Gradle Builds (`-PactiveApp`)
By default, Gradle loads all discovered apps. When working on a single app in a 100+ app portfolio, pass `-PactiveApp` to load only `dexstudio-core-sdk` plus your target app(s) (or `-PactiveApp=none` for Core SDK only):
```bash
./gradlew -PactiveApp=calculator :apps:calculator:android:assembleDebug
./gradlew -PactiveApp=apphide,calculator :apps:apphide:shared:jvmTest :apps:calculator:shared:jvmTest
./gradlew -PactiveApp=none :dexstudio-core-sdk:shared-ui:jvmTest
```

### Running Apps

**Android** (install on connected device/emulator):
```bash
./gradlew -PactiveApp=<app_slug> :apps:<app_slug>:android:installDebug
```

**Desktop (macOS / Windows / Linux)**:
```bash
./gradlew -PactiveApp=<app_slug> :apps:<app_slug>:desktop:run
```

**iOS (macOS + XcodeGen)**:
```bash
cd apps/<app_slug>/ios
xcodegen generate
open <AppName>.xcodeproj
```

### Building & Testing
```bash
# Core SDK + shared KMP JVM unit tests
./gradlew :dexstudio-core-sdk:shared-ui:jvmTest \
  :dexstudio-core-sdk:shared-preferences:jvmTest \
  :dexstudio-core-sdk:shared-platform:jvmTest \
  :apps:apphide:shared:jvmTest \
  :apps:calculator:shared:jvmTest

# Desktop compilation & Android debug APKs
./gradlew :apps:apphide:desktop:compileKotlin :apps:calculator:desktop:compileKotlin \
  :apps:apphide:android:assembleDebug :apps:calculator:android:assembleDebug
```

### UI Snapshot Testing (Roborazzi)
```bash
# Record baselines after intentional UI changes
./gradlew :apps:<app_slug>:android:recordRoborazziDebug

# Verify against baselines (enforced in CI)
./gradlew :apps:<app_slug>:android:verifyRoborazziDebug
```

---

## Continuous Integration & Per-App Releases
- **Affected-only CI ([`.github/workflows/ci.yml`](.github/workflows/ci.yml))**: Uses [`scripts/detect-affected.sh`](scripts/detect-affected.sh) to auto-discover apps under `apps/` and run dynamic matrices with `-PactiveApp`. Changing one app tests only that app's affected platform(s); changing `dexstudio-core-sdk/` runs Core SDK tests plus canary apps (or all apps while `<= 5`).
- **Per-app Release CD ([`.github/workflows/release-app.yml`](.github/workflows/release-app.yml))**: Triggered by tag (`apps/<slug>/v1.0.0`) or `workflow_dispatch` to build signed Android `.aab`/`.apk` (with optional Google Play upload), Desktop `.deb`/`.dmg`/`.msi`, and iOS Release / TestFlight builds. See [Releasing & Scaling Guide](docs/releasing.md).
