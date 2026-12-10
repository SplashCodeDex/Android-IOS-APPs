# AppHide iOS Shell

Thin SwiftUI shell embedding `AppHideShared` (exported from `:apps:apphide:shared` via `ComposeUIViewController`).

## Quick Start with XcodeGen (macOS)

1. Install [XcodeGen](https://github.com/yonaskolb/XcodeGen) once (`brew install xcodegen`).
2. Generate the `.xcodeproj` from `project.yml`:
   ```bash
   cd apps/apphide/ios
   xcodegen generate
   open AppHide.xcodeproj
   ```
3. Build and run the `iosApp` scheme on an Apple Silicon iOS Simulator (`iosSimulatorArm64`) or physical iPhone (`iosArm64`).

`project.yml` automatically wires the pre-build script (`./gradlew :apps:apphide:shared:embedAndSignAppleFrameworkForXcode`), `FRAMEWORK_SEARCH_PATHS`, and `ENABLE_USER_SCRIPT_SANDBOXING = NO`.
