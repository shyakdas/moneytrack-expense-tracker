// Copyright (c) 2026 shyakdas

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    // PREFER_PROJECT, not FAIL_ON_PROJECT_REPOS: the Kotlin/Wasm toolchain registers its own Node.js, Yarn and
    // Binaryen download repositories on the root project. Modules that declare no repositories (app, DesignSystem)
    // still resolve only from the list below.
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MoneyTrack"
include(":app")
include(":shared")
include(":webApp")
include(":DesignSystem")
project(":DesignSystem").projectDir = file("designsystem")
