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
This creates `apps/<slug>/{shared,android,desktop,ios}` (wired to all 4 Core SDK modules, `BrandThemeConfig`, Koin DI, MVI ViewModel, Roborazzi test, KMP `commonTest`, and XcodeGen `project.yml`) and registers the app in `settings.gradle.kts`.

### Fast Selective Gradle Builds (`-PactiveApp`)
By default, Gradle loads all apps. When working on a single app in a 20+ app portfolio, pass `-PactiveApp` to load only `dexstudio-core-sdk` plus your target app(s):
```bash
./gradlew -PactiveApp=calculator :apps:calculator:android:assembleDebug
./gradlew -PactiveApp=apphide,calculator :apps:apphide:shared:jvmTest :apps:calculator:shared:jvmTest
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

## Continuous Integration
[`.github/workflows/ci.yml`](.github/workflows/ci.yml) runs on every push and pull request:
- **Ubuntu runner**: Core SDK & app `jvmTest`, Desktop `compileKotlin`, Android `assembleDebug`, and Roborazzi visual verification.
- **macOS runner**: iOS simulator `iosSimulatorArm64Test`, XcodeGen project generation, and full `xcodebuild` simulator builds linking the KMP frameworks.
