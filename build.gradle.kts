import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.jetbrains.compose) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.google.services) apply false
}

// Centralized DeXStudio App Factory conventions (unified classpath — avoids includeBuild classloader conflicts).
subprojects {
    plugins.withId("com.android.application") {
        val keystorePath = providers.environmentVariable("ANDROID_KEYSTORE_PATH")
            .orElse(providers.environmentVariable("KEYSTORE_PATH"))
            .orNull
            ?.trim()
            .orEmpty()
        val storePasswordValue = providers.environmentVariable("ANDROID_STORE_PASSWORD")
            .orElse(providers.environmentVariable("STORE_PASSWORD"))
            .orNull
        val keyAliasValue = providers.environmentVariable("ANDROID_KEY_ALIAS")
            .orElse(providers.environmentVariable("KEY_ALIAS"))
            .orNull
        val keyPasswordValue = providers.environmentVariable("ANDROID_KEY_PASSWORD")
            .orElse(providers.environmentVariable("KEY_PASSWORD"))
            .orNull

        val hasReleaseSigning = keystorePath.isNotEmpty()
        if (hasReleaseSigning) {
            val keystoreFile = rootProject.file(keystorePath)
            require(keystoreFile.isFile) {
                "Android release keystore not found at: ${keystoreFile.absolutePath}"
            }
            require(!storePasswordValue.isNullOrBlank() && !keyAliasValue.isNullOrBlank() && !keyPasswordValue.isNullOrBlank()) {
                "ANDROID_KEYSTORE_PATH is set, so ANDROID_STORE_PASSWORD, ANDROID_KEY_ALIAS, and ANDROID_KEY_PASSWORD must also be provided."
            }
        }

        extensions.configure<ApplicationExtension> {
            compileSdk { version = release(37) { minorApiLevel = 2 } }

            defaultConfig {
                minSdk = 24
                targetSdk = 37
            }

            if (hasReleaseSigning) {
                signingConfigs {
                    create("release") {
                        storeFile = rootProject.file(keystorePath)
                        storePassword = storePasswordValue
                        keyAlias = keyAliasValue
                        keyPassword = keyPasswordValue
                    }
                }
            }

            buildTypes {
                release {
                    isCrunchPngs = false
                    isMinifyEnabled = false
                    val appProguard = file("proguard-rules.pro")
                    if (appProguard.exists()) {
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            appProguard,
                        )
                    } else {
                        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
                    }
                    if (hasReleaseSigning) {
                        signingConfig = signingConfigs.getByName("release")
                    }
                }
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }

            buildFeatures {
                compose = true
            }

            testOptions {
                unitTests {
                    isIncludeAndroidResources = true
                }
            }
        }

        extensions.configure<ApplicationAndroidComponentsExtension> {
            finalizeDsl { extension ->
                providers.gradleProperty("appVersionCode").orNull?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
                    val code = requireNotNull(raw.toIntOrNull()) {
                        "Invalid -PappVersionCode='$raw': must be a positive integer."
                    }
                    require(code > 0) { "Invalid -PappVersionCode='$raw': must be > 0." }
                    extension.defaultConfig.versionCode = code
                }
                providers.gradleProperty("appVersionName").orNull?.trim()?.takeIf { it.isNotEmpty() }?.let { name ->
                    extension.defaultConfig.versionName = name
                }
            }
        }
    }

    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(17)
            sourceSets.named("main") {
                kotlin.srcDir("src/jvmMain/kotlin")
            }
        }
    }
}
