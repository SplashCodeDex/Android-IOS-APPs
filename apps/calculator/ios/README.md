# Calculator iOS Shell

Thin SwiftUI shell embedding `CalculatorShared` (exported from `:apps:calculator:shared` via `ComposeUIViewController`).

## Xcode Setup (macOS)
1. Create or open an iOS SwiftUI App target in Xcode inside `apps/calculator/ios/` using `iosApp/iOSApp.swift`, `iosApp/ContentView.swift`, and `iosApp/Info.plist`.
2. Add a **Run Script** Build Phase *before* **Compile Sources**:
   ```bash
   cd "$SRCROOT/../../.."
   ./gradlew :apps:calculator:shared:embedAndSignAppleFrameworkForXcode
   ```
3. Add `$(SRCROOT)/../shared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` to **Framework Search Paths** (`FRAMEWORK_SEARCH_PATHS`) and set **User Script Sandboxing** (`ENABLE_USER_SCRIPT_SANDBOXING`) to `NO`.
4. Build and run on an Apple Silicon iOS Simulator (`iosSimulatorArm64`) or physical iPhone (`iosArm64`).
