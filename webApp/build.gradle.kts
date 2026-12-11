// Copyright (c) 2026 shyakdas

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

/*
 * MoneyTrack on the web. For now it is a small page that runs the shared voice parser in the browser
 * through WebAssembly: type a sentence the way you would say it, in any of the 23 languages, and see
 * the expense it becomes. Build the static site with
 *   ./gradlew :webApp:wasmJsBrowserDistribution
 * and serve webApp/build/dist/wasmJs/productionExecutable from any static host once there is a domain.
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.ktlint)
}

// Declared here because the settings repositories give way to project ones (see settings.gradle.kts).
repositories {
    google()
    mavenCentral()
}

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        outputModuleName.set("moneytrack")
        browser {
            commonWebpackConfig {
                outputFileName = "moneytrack.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":shared"))
        }
    }
}
