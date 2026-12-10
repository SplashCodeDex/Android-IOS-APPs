pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AppHide"

// Auto-discover 3-platform apps under apps/<slug>/ so scaling to 100+ apps requires zero central registry edits.
val allApps = file("apps")
    .listFiles()
    ?.filter { dir ->
        dir.isDirectory &&
            file("apps/${dir.name}/shared/build.gradle.kts").isFile &&
            file("apps/${dir.name}/android/build.gradle.kts").isFile &&
            file("apps/${dir.name}/desktop/build.gradle.kts").isFile
    }
    ?.map { it.name }
    ?.sorted()
    ?: emptyList()

// Selective app loading: pass -PactiveApp=calculator (or comma-separated list, or -PactiveApp=none for Core SDK only)
// to include only the Core SDK + chosen app(s) for fast sync at 100+ apps.
val activeAppProperty = providers.gradleProperty("activeApp").orNull?.trim().orEmpty()
val appsToInclude = when {
    activeAppProperty.isBlank() -> allApps
    activeAppProperty.equals("none", ignoreCase = true) -> emptyList()
    else -> {
        val requested = activeAppProperty.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val unknown = requested - allApps.toSet()
        require(unknown.isEmpty()) {
            "Unknown app(s) in -PactiveApp=$activeAppProperty: $unknown. Available apps: $allApps"
        }
        requested
    }
}

appsToInclude.forEach { app ->
    include(":apps:$app:shared")
    include(":apps:$app:android")
    include(":apps:$app:desktop")
}

// Flat monorepo inclusion avoids Gradle includeBuild classloader conflicts with KMP SwiftPM/Configuration Cache.
val useLocalCore = true
if (useLocalCore) {
    include(":dexstudio-core-sdk:shared-ui")
    include(":dexstudio-core-sdk:shared-data")
    include(":dexstudio-core-sdk:shared-preferences")
    include(":dexstudio-core-sdk:shared-platform")
}
