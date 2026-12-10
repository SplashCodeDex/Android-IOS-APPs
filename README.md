# DeXStudio Apps Collection

Welcome to the DeXStudio Multi-App workspace. This repository houses a collection of 15+ powerful, specialized applications built on a shared Kotlin Multiplatform engine.

## 🌟 Featured Apps
- **AppHide**: A secure vault for hiding your applications.
- **Calculator**: A multiplatform edge-to-edge calculation engine.
- **Passport Picture Generator**: An AI-powered tool to generate perfectly formatted passport photos.
- **WhatsApp Status Saver**: A quick utility to save and manage WhatsApp statuses.
- **Resume & Cover Letter Builder**: An AI-driven text generator with exportable templates for job applications.
- **Reverse To-Do List**: An app that logs what you accomplished today, rather than just what you need to do.
- **Receipt Scanner & Organizer**: Extracts data from receipts to track monthly spending.
- *...and many more to come!*

## 🏗 Architecture Overview

This project uses a highly modular **Kotlin Multiplatform (KMP) + Compose Multiplatform** architecture. The structure is separated into a **Core SDK** and isolated **App Repositories**.

### 1. The Core Engine (`dexstudio-core-sdk`)
Contains the foundational, generic building blocks shared across all applications.
- **`shared-ui`**: Design system tokens (colors, typography, spacing) and generic UI components (buttons, nav bars).
- **`shared-data`**: Core infrastructure (Ktor networking, Room databases, authentications).

### 2. The Application Shells (`apps/`)
Each individual app (`apphide`, `calculator`) is an isolated 3-platform feature ecosystem built on top of `dexstudio-core-sdk`:
- **`shared/`**: KMP + Compose Multiplatform module containing the app's Clean Architecture domain use cases, MVI/MVVM `ViewModel`, Koin DI module, Compose UI screens, and iOS `MainViewController()` entry point (`android`, `iosArm64`, `iosSimulatorArm64`, `jvm`).
- **`android/`**: Thin Android edge-to-edge execution shell (`MainActivity.kt`, Roborazzi screenshot tests).
- **`desktop/`**: Thin Compose Desktop JVM execution shell (`Main.kt`).
- **`ios/`**: Thin SwiftUI iOS execution shell (`iOSApp.swift`, `ContentView.swift`) embedding `ComposeUIViewController`.

---

## 🚀 Commands & Development Workflow

### 🟢 Running Apps

**Android** (install on connected device/emulator):
```bash
./gradlew :apps:<app_name>:android:installDebug
```
*(Replace `<app_name>` with `apphide` or `calculator`. For Hot Reload/Live Edit, launch directly from Android Studio.)*

**Desktop (Windows / macOS / Linux)**:
```bash
./gradlew :apps:<app_name>:desktop:run
```

**iOS (macOS + Xcode)**:
See `apps/<app_name>/ios/README.md` to link `:apps:<app_name>:shared:embedAndSignAppleFrameworkForXcode` into Xcode.

### 🔨 Building & Testing
To compile Android APKs, Desktop JVM apps, and run shared KMP unit tests:
```bash
./gradlew :apps:apphide:android:assembleDebug :apps:apphide:desktop:compileKotlin :apps:apphide:shared:jvmTest
./gradlew :apps:calculator:android:assembleDebug :apps:calculator:desktop:compileKotlin :apps:calculator:shared:jvmTest
```

### 📸 UI Testing (Roborazzi Screenshots)
We use Roborazzi for blazing-fast, automated UI snapshot testing on the JVM (no emulator required).

**1. Record Baseline Screenshots** (Run this when you intentionally change an app's UI):
```bash
./gradlew :apps:<app_name>:android:recordRoborazziDebug
```
*Screenshots are saved locally in the app module's `src/test/screenshots/` directory.*

**2. Verify UI against Baseline** (Run this in CI to ensure no accidental UI regressions):
```bash
./gradlew :apps:<app_name>:android:verifyRoborazziDebug
```

---

## 💻 Run Locally in Android Studio

**Prerequisites:** [Android Studio](https://developer.android.com/studio) (Latest Stable or Ladybug)

1. Open Android Studio.
2. Select **Open** and choose the `Android-IOS-APPs` root directory.
3. Allow Android Studio to run Gradle Sync and download dependencies.
4. In the top toolbar, select your desired app from the Run Configurations dropdown (e.g., `apps.calculator.android`).
5. Hit the **Play** button to build and launch the app on your emulator or physical device!
