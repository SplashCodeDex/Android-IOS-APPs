#!/usr/bin/env bash
set -euo pipefail

# DeXStudio App Factory Generator
# Scaffolds a complete 3-platform KMP + Compose Multiplatform app (Android, iOS, Desktop)
# wired to dexstudio-core-sdk (shared-ui, shared-data, shared-preferences, shared-platform).
#
# Usage:
#   ./scripts/new-app.sh <app-slug> "<Display Name>" [accent-hex]
#
# Examples:
#   ./scripts/new-app.sh timer "Focus Timer"
#   ./scripts/new-app.sh fake-call "Fake Call" "#10B981"

if [[ $# -lt 2 ]]; then
    echo "Usage: $0 <app-slug> \"<Display Name>\" [accent-hex]"
    echo "Example: $0 fake-call \"Fake Call\" \"#10B981\""
    exit 1
fi

RAW_SLUG="$1"
DISPLAY_NAME="$2"
ACCENT_HEX="${3:-#0071E3}"

if [[ ! "$RAW_SLUG" =~ ^[a-z][a-z0-9-]*$ ]]; then
    echo "Error: <app-slug> must start with a lowercase letter and contain only [a-z0-9-]."
    exit 1
fi

ACCENT_CLEAN="${ACCENT_HEX#\#}"
if [[ ! "$ACCENT_CLEAN" =~ ^[0-9A-Fa-f]{6}$ ]]; then
    echo "Error: [accent-hex] must be a 6-digit hex color like #10B981."
    exit 1
fi
ACCENT_ARGB="0xFF${ACCENT_CLEAN^^}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
APP_DIR="$ROOT_DIR/apps/$RAW_SLUG"

if [[ -e "$APP_DIR" ]]; then
    echo "Error: Directory already exists: $APP_DIR"
    exit 1
fi

# Derive identifiers:
#   RAW_SLUG  = fake-call
#   PKG_NAME  = fakecall
#   PASCAL    = FakeCall
#   CAMEL     = fakeCall
PKG_NAME="${RAW_SLUG//-/}"
PASCAL=""
IFS='-' read -r -a SLUG_PARTS <<< "$RAW_SLUG"
for part in "${SLUG_PARTS[@]}"; do
    first="${part:0:1}"
    rest="${part:1}"
    PASCAL+="${first^^}${rest}"
done
CAMEL="${PASCAL:0:1}"
CAMEL="${CAMEL,,}${PASCAL:1}"

FRAMEWORK_NAME="${PASCAL}Shared"
PACKAGE_PATH="com/dexstudio/$PKG_NAME"
PACKAGE_DOT="com.dexstudio.$PKG_NAME"

echo "Scaffolding DeXStudio 3-platform KMP app..."
echo "  Slug:       $RAW_SLUG"
echo "  Display:    $DISPLAY_NAME"
echo "  Package:    $PACKAGE_DOT"
echo "  PascalName: $PASCAL"
echo "  Framework:  $FRAMEWORK_NAME"
echo "  Accent:     #$ACCENT_CLEAN ($ACCENT_ARGB)"

mkdir -p \
    "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/di" \
    "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/domain" \
    "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/presentation/ui/screen" \
    "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/presentation/viewmodel" \
    "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/theme" \
    "$APP_DIR/shared/src/iosMain/kotlin/$PACKAGE_PATH" \
    "$APP_DIR/shared/src/commonTest/kotlin/$PACKAGE_PATH/presentation/viewmodel" \
    "$APP_DIR/android/src/main/java/$PACKAGE_PATH" \
    "$APP_DIR/android/src/main/res/values" \
    "$APP_DIR/android/src/test/java/$PACKAGE_PATH" \
    "$APP_DIR/desktop/src/jvmMain/kotlin" \
    "$APP_DIR/ios/iosApp" \
    "$APP_DIR/store/android/en-US" \
    "$APP_DIR/store/android/whatsnew" \
    "$APP_DIR/store/ios/en-US"

# ---------------------------------------------------------------------------
# 1. Shared KMP Module (:apps:<slug>:shared)
# ---------------------------------------------------------------------------
cat > "$APP_DIR/shared/build.gradle.kts" <<EOF
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvm()

    android {
        namespace = "${PACKAGE_DOT}.shared"
        compileSdk { version = release(37) { minorApiLevel = 2 } }
        minSdk = 24
        withHostTest {}

        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64(),
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "${FRAMEWORK_NAME}"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":dexstudio-core-sdk:shared-ui"))
            api(project(":dexstudio-core-sdk:shared-data"))
            api(project(":dexstudio-core-sdk:shared-preferences"))
            api(project(":dexstudio-core-sdk:shared-platform"))

            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)

            implementation(libs.koin.core)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
        }

        jvmMain.dependencies {
            implementation(libs.kotlinx.coroutines.swing)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/theme/${PASCAL}Theme.kt" <<EOF
package ${PACKAGE_DOT}.theme

import androidx.compose.ui.graphics.Color
import com.dexstudio.core.sharedui.designsystem.theme.BrandColorOverrides
import com.dexstudio.core.sharedui.designsystem.theme.BrandThemeConfig

val ${PASCAL}Accent = Color(${ACCENT_ARGB})

val ${PASCAL}BrandTheme = BrandThemeConfig(
    lightColors = BrandColorOverrides(
        primaryAction = ${PASCAL}Accent,
        link = ${PASCAL}Accent,
        focusRing = ${PASCAL}Accent,
    ),
    darkColors = BrandColorOverrides(
        primaryAction = ${PASCAL}Accent,
        link = ${PASCAL}Accent,
        focusRing = ${PASCAL}Accent,
    ),
)
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/domain/${PASCAL}State.kt" <<EOF
package ${PACKAGE_DOT}.domain

data class ${PASCAL}State(
    val title: String = "${DISPLAY_NAME}",
    val actionCount: Int = 0,
    val hapticsEnabled: Boolean = true,
)
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/domain/${PASCAL}Action.kt" <<EOF
package ${PACKAGE_DOT}.domain

sealed interface ${PASCAL}Action {
    data object PrimaryTapped : ${PASCAL}Action
    data object ToggleHaptics : ${PASCAL}Action
    data object ResetCounter : ${PASCAL}Action
}
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/presentation/viewmodel/${PASCAL}ViewModel.kt" <<EOF
package ${PACKAGE_DOT}.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ${PACKAGE_DOT}.domain.${PASCAL}Action
import ${PACKAGE_DOT}.domain.${PASCAL}State
import com.dexstudio.core.sharedplatform.haptics.HapticFeedbackController
import com.dexstudio.core.sharedpreferences.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ${PASCAL}ViewModel(
    private val preferences: AppPreferences,
    private val haptics: HapticFeedbackController,
) : ViewModel() {

    private val _state = MutableStateFlow(${PASCAL}State())
    val state: StateFlow<${PASCAL}State> = _state.asStateFlow()

    init {
        combine(
            preferences.observeInt(KEY_ACTION_COUNT, defaultValue = 0),
            preferences.observeBoolean(KEY_HAPTICS_ENABLED, defaultValue = true),
        ) { count, hapticsEnabled ->
            count to hapticsEnabled
        }.onEach { (count, hapticsEnabled) ->
            _state.update { it.copy(actionCount = count, hapticsEnabled = hapticsEnabled) }
        }.launchIn(viewModelScope)
    }

    fun onAction(action: ${PASCAL}Action) {
        when (action) {
            ${PASCAL}Action.PrimaryTapped -> {
                val nextCount = _state.value.actionCount + 1
                if (_state.value.hapticsEnabled) {
                    haptics.performClick()
                }
                _state.update { it.copy(actionCount = nextCount) }
                viewModelScope.launch { preferences.setInt(KEY_ACTION_COUNT, nextCount) }
            }
            ${PASCAL}Action.ToggleHaptics -> {
                val nextEnabled = !_state.value.hapticsEnabled
                _state.update { it.copy(hapticsEnabled = nextEnabled) }
                viewModelScope.launch { preferences.setBoolean(KEY_HAPTICS_ENABLED, nextEnabled) }
            }
            ${PASCAL}Action.ResetCounter -> {
                _state.update { it.copy(actionCount = 0) }
                viewModelScope.launch { preferences.setInt(KEY_ACTION_COUNT, 0) }
            }
        }
    }

    private companion object {
        const val KEY_ACTION_COUNT = "${PKG_NAME}_action_count"
        const val KEY_HAPTICS_ENABLED = "${PKG_NAME}_haptics_enabled"
    }
}
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/presentation/ui/screen/${PASCAL}Screen.kt" <<EOF
package ${PACKAGE_DOT}.presentation.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ${PACKAGE_DOT}.domain.${PASCAL}Action
import ${PACKAGE_DOT}.domain.${PASCAL}State
import com.dexstudio.core.sharedui.designsystem.component.DarkCTA
import com.dexstudio.core.sharedui.designsystem.component.PrimaryCTA
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.designsystem.token.AppSpacing

@Composable
fun ${PASCAL}Screen(
    state: ${PASCAL}State,
    onAction: (${PASCAL}Action) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DeXStudioTheme.appColors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = AppSpacing.m, vertical = AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = state.title,
                style = DeXStudioTheme.textStyles.sectionHeading,
                color = DeXStudioTheme.appColors.textPrimary,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DeXStudioTheme.appColors.surfaceDefault,
                shape = DeXStudioTheme.appShapes.large,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(AppSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
                ) {
                    Text(
                        text = "Interactions: \${state.actionCount}",
                        style = DeXStudioTheme.textStyles.cardTitle,
                        color = DeXStudioTheme.appColors.textPrimary,
                    )
                    Text(
                        text = "Haptics: \${if (state.hapticsEnabled) "On" else "Off"}",
                        style = DeXStudioTheme.textStyles.body,
                        color = DeXStudioTheme.appColors.textSecondary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.s))

            PrimaryCTA(
                text = "Tap Action",
                onClick = { onAction(${PASCAL}Action.PrimaryTapped) },
                modifier = Modifier.fillMaxWidth(),
            )

            DarkCTA(
                text = if (state.hapticsEnabled) "Disable Haptics" else "Enable Haptics",
                onClick = { onAction(${PASCAL}Action.ToggleHaptics) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/di/${PASCAL}Module.kt" <<EOF
package ${PACKAGE_DOT}.di

import ${PACKAGE_DOT}.presentation.viewmodel.${PASCAL}ViewModel
import com.dexstudio.core.shareddata.di.coreModule
import com.dexstudio.core.sharedpreferences.di.sharedPreferencesModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

val ${CAMEL}Module = module {
    viewModel { ${PASCAL}ViewModel(get(), get()) }
}

fun init${PASCAL}Koin(
    platformModules: List<Module> = emptyList(),
    appDeclaration: KoinAppDeclaration = {},
) {
    if (KoinPlatform.getKoinOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(listOf(coreModule, sharedPreferencesModule, ${CAMEL}Module) + platformModules)
    }
}
EOF

cat > "$APP_DIR/shared/src/commonMain/kotlin/$PACKAGE_PATH/${PASCAL}App.kt" <<EOF
package ${PACKAGE_DOT}

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import ${PACKAGE_DOT}.presentation.ui.screen.${PASCAL}Screen
import ${PACKAGE_DOT}.presentation.viewmodel.${PASCAL}ViewModel
import ${PACKAGE_DOT}.theme.${PASCAL}BrandTheme
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ${PASCAL}App() {
    DeXStudioTheme(brandConfig = ${PASCAL}BrandTheme) {
        val viewModel = koinViewModel<${PASCAL}ViewModel>()
        val state by viewModel.state.collectAsState()
        ${PASCAL}Screen(
            state = state,
            onAction = viewModel::onAction,
        )
    }
}
EOF

cat > "$APP_DIR/shared/src/iosMain/kotlin/$PACKAGE_PATH/MainViewController.kt" <<EOF
package ${PACKAGE_DOT}

import androidx.compose.ui.window.ComposeUIViewController
import ${PACKAGE_DOT}.di.init${PASCAL}Koin
import com.dexstudio.core.shareddata.di.iosCoreModule
import com.dexstudio.core.sharedplatform.di.iosPlatformModule
import com.dexstudio.core.sharedpreferences.di.iosPreferencesModule
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    init${PASCAL}Koin(
        platformModules = listOf(
            iosCoreModule(),
            iosPreferencesModule(fileName = "${PKG_NAME}.preferences_pb"),
            iosPlatformModule(),
        ),
    )
    return ComposeUIViewController {
        ${PASCAL}App()
    }
}
EOF

cat > "$APP_DIR/shared/src/commonTest/kotlin/$PACKAGE_PATH/presentation/viewmodel/${PASCAL}ViewModelTest.kt" <<EOF
package ${PACKAGE_DOT}.presentation.viewmodel

import ${PACKAGE_DOT}.domain.${PASCAL}Action
import com.dexstudio.core.sharedplatform.haptics.HapticStyle
import com.dexstudio.core.sharedplatform.testing.FakeHapticFeedbackController
import com.dexstudio.core.sharedpreferences.testing.InMemoryAppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ${PASCAL}ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun primaryTapIncrementsCountAndTriggersHapticClick() = runTest(testDispatcher) {
        val prefs = InMemoryAppPreferences()
        val haptics = FakeHapticFeedbackController()
        val viewModel = ${PASCAL}ViewModel(prefs, haptics)

        viewModel.onAction(${PASCAL}Action.PrimaryTapped)
        advanceUntilIdle()

        assertEquals(1, viewModel.state.value.actionCount)
        assertEquals(listOf(HapticStyle.Click), haptics.performed)
    }
}
EOF

# ---------------------------------------------------------------------------
# 2. Android Shell (:apps:<slug>:android)
# ---------------------------------------------------------------------------
cat > "$APP_DIR/android/build.gradle.kts" <<EOF
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "${PACKAGE_DOT}"

    defaultConfig {
        applicationId = "${PACKAGE_DOT}"
        versionCode = 1
        versionName = "1.0"
    }
}

apply(from = "\$rootDir/gradle/test-conventions.gradle.kts")

dependencies {
    implementation(project(":apps:${RAW_SLUG}:shared"))

    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.koin.test)
    testImplementation(libs.koin.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
EOF

cat > "$APP_DIR/android/src/main/AndroidManifest.xml" <<EOF
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:name=".${PASCAL}Application"
        android:allowBackup="true"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
EOF

cat > "$APP_DIR/android/src/main/res/values/strings.xml" <<EOF
<resources>
    <string name="app_name">${DISPLAY_NAME}</string>
</resources>
EOF

cat > "$APP_DIR/android/src/main/java/$PACKAGE_PATH/${PASCAL}Application.kt" <<EOF
package ${PACKAGE_DOT}

import android.app.Application
import ${PACKAGE_DOT}.di.init${PASCAL}Koin
import com.dexstudio.core.shareddata.di.androidCoreModule
import com.dexstudio.core.sharedplatform.di.androidPlatformModule
import com.dexstudio.core.sharedpreferences.di.androidPreferencesModule
import org.koin.android.ext.koin.androidContext

class ${PASCAL}Application : Application() {
    override fun onCreate() {
        super.onCreate()
        init${PASCAL}Koin(
            platformModules = listOf(
                androidCoreModule(this@${PASCAL}Application),
                androidPreferencesModule(
                    context = this@${PASCAL}Application,
                    fileName = "${PKG_NAME}.preferences_pb",
                ),
                androidPlatformModule(this@${PASCAL}Application),
            ),
        ) {
            androidContext(this@${PASCAL}Application)
        }
    }
}
EOF

cat > "$APP_DIR/android/src/main/java/$PACKAGE_PATH/MainActivity.kt" <<EOF
package ${PACKAGE_DOT}

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ${PASCAL}App()
        }
    }
}
EOF

cat > "$APP_DIR/android/src/test/java/$PACKAGE_PATH/${PASCAL}ScreenshotTest.kt" <<EOF
package ${PACKAGE_DOT}

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import ${PACKAGE_DOT}.domain.${PASCAL}State
import ${PACKAGE_DOT}.presentation.ui.screen.${PASCAL}Screen
import ${PACKAGE_DOT}.theme.${PASCAL}BrandTheme
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [34])
class ${PASCAL}ScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun main_screen_screenshot() {
        composeTestRule.setContent {
            DeXStudioTheme(brandConfig = ${PASCAL}BrandTheme) {
                ${PASCAL}Screen(
                    state = ${PASCAL}State(),
                    onAction = {},
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/${PKG_NAME}_main.png")
    }
}
EOF

# ---------------------------------------------------------------------------
# 3. Desktop Shell (:apps:<slug>:desktop)
# ---------------------------------------------------------------------------
cat > "$APP_DIR/desktop/build.gradle.kts" <<EOF
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
}

dependencies {
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui)
    implementation(project(":apps:${RAW_SLUG}:shared"))
    implementation(libs.koin.core)
}

compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Dmg,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
            )
            packageName = "DeXStudio${PASCAL}"
            packageVersion = providers.gradleProperty("desktopPackageVersion").orElse("1.0.0").get()
        }
    }
}
EOF

cat > "$APP_DIR/desktop/src/jvmMain/kotlin/Main.kt" <<EOF
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import ${PACKAGE_DOT}.${PASCAL}App
import ${PACKAGE_DOT}.di.init${PASCAL}Koin
import com.dexstudio.core.shareddata.di.desktopCoreModule
import com.dexstudio.core.sharedplatform.di.desktopPlatformModule
import com.dexstudio.core.sharedpreferences.di.desktopPreferencesModule
import org.koin.core.context.stopKoin

fun main() {
    init${PASCAL}Koin(
        platformModules = listOf(
            desktopCoreModule(),
            desktopPreferencesModule(
                appName = "${RAW_SLUG}",
                fileName = "${PKG_NAME}.preferences_pb",
            ),
            desktopPlatformModule(),
        ),
    )

    application {
        Window(
            onCloseRequest = {
                stopKoin()
                exitApplication()
            },
            title = "${DISPLAY_NAME}",
            state = WindowState(size = DpSize(440.dp, 820.dp)),
        ) {
            ${PASCAL}App()
        }
    }
}
EOF

# ---------------------------------------------------------------------------
# 4. iOS Shell (apps/<slug>/ios + XcodeGen project.yml)
# ---------------------------------------------------------------------------
cat > "$APP_DIR/ios/iosApp/iOSApp.swift" <<EOF
import SwiftUI

@main
struct iOSApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
EOF

cat > "$APP_DIR/ios/iosApp/ContentView.swift" <<EOF
import SwiftUI
import ${FRAMEWORK_NAME}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all, edges: .bottom)
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
EOF

cat > "$APP_DIR/ios/iosApp/Info.plist" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>CFBundleDevelopmentRegion</key>
    <string>\$(DEVELOPMENT_LANGUAGE)</string>
    <key>CFBundleDisplayName</key>
    <string>${DISPLAY_NAME}</string>
    <key>CFBundleExecutable</key>
    <string>\$(EXECUTABLE_NAME)</string>
    <key>CFBundleIdentifier</key>
    <string>\$(PRODUCT_BUNDLE_IDENTIFIER)</string>
    <key>CFBundleInfoDictionaryVersion</key>
    <string>6.0</string>
    <key>CFBundleName</key>
    <string>\$(PRODUCT_NAME)</string>
    <key>CFBundlePackageType</key>
    <string>\$(PRODUCT_BUNDLE_PACKAGE_TYPE)</string>
    <key>CFBundleShortVersionString</key>
    <string>1.0</string>
    <key>CFBundleVersion</key>
    <string>1</string>
    <key>CADisableMinimumFrameDurationOnPhone</key>
    <true/>
    <key>UILaunchScreen</key>
    <dict/>
</dict>
</plist>
EOF

cat > "$APP_DIR/ios/project.yml" <<EOF
name: ${PASCAL}
options:
  bundleIdPrefix: com.dexstudio
  deploymentTarget:
    iOS: "15.0"
  createIntermediateGroups: true

targets:
  iosApp:
    type: application
    platform: iOS
    sources:
      - path: iosApp
    info:
      path: iosApp/Info.plist
    settings:
      base:
        PRODUCT_BUNDLE_IDENTIFIER: ${PACKAGE_DOT}
        PRODUCT_NAME: ${PASCAL}
        SWIFT_VERSION: "5.0"
        ENABLE_USER_SCRIPT_SANDBOXING: NO
        "EXCLUDED_ARCHS[sdk=iphonesimulator*]": x86_64
        FRAMEWORK_SEARCH_PATHS:
          - "\$(inherited)"
          - "\$(SRCROOT)/../shared/build/xcode-frameworks/\$(CONFIGURATION)/\$(SDK_NAME)"
        OTHER_LDFLAGS:
          - "\$(inherited)"
          - "-framework"
          - "${FRAMEWORK_NAME}"
    preBuildScripts:
      - name: Compile Kotlin Multiplatform Framework
        basedOnDependencyAnalysis: false
        script: |
          if [ "YES" = "\$OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" ]; then
            echo "Skipping Gradle build task invocation due to OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED environment variable set to \"YES\""
            exit 0
          fi
          cd "\$SRCROOT/../../.."
          ./gradlew -PactiveApp=${RAW_SLUG} :apps:${RAW_SLUG}:shared:embedAndSignAppleFrameworkForXcode
EOF

cat > "$APP_DIR/ios/README.md" <<EOF
# ${DISPLAY_NAME} iOS Shell

Thin SwiftUI shell embedding \`${FRAMEWORK_NAME}\` (exported from \`:apps:${RAW_SLUG}:shared\` via \`ComposeUIViewController\`).

## Quick Start with XcodeGen (macOS)

1. Install [XcodeGen](https://github.com/yonaskolb/XcodeGen) once (\`brew install xcodegen\`).
2. Generate the \`.xcodeproj\` from \`project.yml\`:
   \`\`\`bash
   cd apps/${RAW_SLUG}/ios
   xcodegen generate
   open ${PASCAL}.xcodeproj
   \`\`\`
3. Build and run the \`iosApp\` scheme on an Apple Silicon iOS Simulator (\`iosSimulatorArm64\`) or physical iPhone (\`iosArm64\`).
EOF

# ---------------------------------------------------------------------------
# 5. Store Metadata-as-Code (apps/<slug>/store/)
# ---------------------------------------------------------------------------
cat > "$APP_DIR/store/android/en-US/title.txt" <<EOF
${DISPLAY_NAME}
EOF

cat > "$APP_DIR/store/android/en-US/short_description.txt" <<EOF
Fast, focused ${DISPLAY_NAME} built with the DeXStudio multiplatform engine.
EOF

cat > "$APP_DIR/store/android/en-US/full_description.txt" <<EOF
${DISPLAY_NAME} delivers a clean, responsive experience built on the DeXStudio Kotlin Multiplatform and Compose Multiplatform stack.

Key features:
- Fast, distraction-free interface with adaptive light and dark themes
- Offline-first local preferences persistence
- Native tactile feedback and reliable performance across Android, iOS, and Desktop
EOF

cat > "$APP_DIR/store/android/whatsnew/whatsnew-en-US" <<EOF
- Initial release of ${DISPLAY_NAME} on the DeXStudio multiplatform engine.
- Clean adaptive interface with persistent local preferences.
EOF

cat > "$APP_DIR/store/ios/en-US/name.txt" <<EOF
${DISPLAY_NAME}
EOF

cat > "$APP_DIR/store/ios/en-US/subtitle.txt" <<EOF
Fast & Focused Everyday App
EOF

cat > "$APP_DIR/store/ios/en-US/description.txt" <<EOF
${DISPLAY_NAME} delivers a clean, responsive experience built with the DeXStudio Kotlin Multiplatform engine.

Key features:
- Clean, distraction-free interface with adaptive light and dark themes
- Offline-first local preferences persistence
- Native tactile feedback and smooth everyday performance
EOF

cat > "$APP_DIR/store/ios/en-US/release_notes.txt" <<EOF
- Initial release of ${DISPLAY_NAME}.
EOF

echo ""
echo "Done! Created 3-platform KMP app at: apps/${RAW_SLUG}"
echo "Auto-discovery: settings.gradle.kts, .github/workflows/ci.yml, and .github/workflows/release-app.yml pick up apps/${RAW_SLUG} automatically (zero central edits needed)."
echo "Next steps:"
echo "  ./gradlew -PactiveApp=${RAW_SLUG} :apps:${RAW_SLUG}:shared:jvmTest :apps:${RAW_SLUG}:desktop:compileKotlin :apps:${RAW_SLUG}:android:assembleDebug"
echo "  ./gradlew -PactiveApp=${RAW_SLUG} :apps:${RAW_SLUG}:android:recordRoborazziDebug"
echo "  (macOS) cd apps/${RAW_SLUG}/ios && xcodegen generate && open ${PASCAL}.xcodeproj"
