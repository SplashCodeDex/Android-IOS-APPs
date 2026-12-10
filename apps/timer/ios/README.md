# Focus Timer iOS Shell

Thin SwiftUI shell embedding `TimerShared` (exported from `:apps:timer:shared` via `ComposeUIViewController`).

## Quick Start with XcodeGen (macOS)

1. Install [XcodeGen](https://github.com/yonaskolb/XcodeGen) once (`brew install xcodegen`).
2. Generate the `.xcodeproj` from `project.yml`:
   ```bash
   cd apps/timer/ios
   xcodegen generate
   open Timer.xcodeproj
   ```
3. Build and run the `iosApp` scheme on an Apple Silicon iOS Simulator (`iosSimulatorArm64`) or physical iPhone (`iosArm64`).
