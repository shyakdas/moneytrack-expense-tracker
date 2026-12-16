// Copyright (c) 2026 shyakdas

import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.paparazzi)
    alias(libs.plugins.ksp)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.hilt.android)
    id("com.google.gms.google-services")
    alias(libs.plugins.firebase.crashlytics)
    jacoco
}

// A flavor whose google-services.json still holds a placeholder API key (the dev file in a fresh clone,
// a fork or the CI emulator) can't reach Firebase. Performance Monitoring crashes on start with such a
// key, so the manifest switches its collection off for that flavor.
fun hasRealFirebaseKey(flavor: String): Boolean {
    val config = file("src/$flavor/google-services.json")
    return config.exists() && Regex("\"current_key\"\\s*:\\s*\"AIza").containsMatchIn(config.readText())
}

android {
    namespace = "com.moneytrack"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.github.shyakdas.moneytrack"
        minSdk = 24
        targetSdk = 37
        // Play Release passes -PversionCode / -PversionName; local builds stay 1 / 1.0.
        versionCode = providers.gradleProperty("versionCode").orNull?.toInt() ?: 1
        versionName = providers.gradleProperty("versionName").orNull ?: "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("KEYSTORE_PATH")
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            // Uploads the R8 mapping file, so Crashlytics shows readable stack traces for release crashes.
            configure<com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension> {
                mappingFileUploadEnabled = true
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    androidResources {
        // Lists the app's translations so Android 13+ shows them in the per-app language setting.
        generateLocaleConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        abortOnError = true
        warningsAsErrors = true
        disable +=
            setOf(
                "AndroidGradlePluginVersion",
                "GradleDependency",
                "NewerVersionAvailable",
                "OldTargetApi",
            )
    }

    flavorDimensions += "environment"

    productFlavors {

        create("dev") {
            dimension = "environment"
            // Dev keeps its original id so its Firebase app (moneytrack-dev) still matches.
            applicationId = "com.moneytrack.dev"
            versionNameSuffix = "-dev"
            buildConfigField("String", "ENVIRONMENT", "\"DEV\"")
            manifestPlaceholders["firebasePerformanceDeactivated"] = !hasRealFirebaseKey("dev")
        }

        create("prod") {
            dimension = "environment"
            buildConfigField("String", "ENVIRONMENT", "\"PROD\"")
            manifestPlaceholders["firebasePerformanceDeactivated"] = !hasRealFirebaseKey("prod")
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

jacoco {
    toolVersion = "0.8.11"
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDevDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val fileFilter =
        listOf(
            "**/R.class",
            "**/R$*.class",
            "**/BuildConfig.*",
            "**/Manifest*.*",
            "**/*Test*.*",
            "**/Hilt_*.*",
            "**/*_Factory*.*",
            "**/*_Provide*Factory*.*",
            "**/*_MembersInjector*.*",
            "**/*_GeneratedInjector*.*",
            "**/*HiltModules*.*",
            "**/hilt_aggregated_deps/**",
            "**/dagger/hilt/**",
        )

    val coverageIncludes =
        listOf(
            "com/moneytrack/feature/**",
            "com/moneytrack/navigation/AppDestination*",
            "com/moneytrack/startup/AppEntryUiState*",
            "com/moneytrack/startup/AppEntryViewModel*",
            "com/moneytrack/onboarding/domain/**",
            "com/moneytrack/onboarding/data/repository/**",
            "com/moneytrack/onboarding/presentation/OnboardingAction*",
            "com/moneytrack/onboarding/presentation/OnboardingViewModel*",
        )

    val debugTree =
        fileTree(
            layout.buildDirectory.dir(
                "intermediates/javac/devDebug",
            ),
        ) {
            include(coverageIncludes)
            exclude(fileFilter)
        }

    val kotlinDebugTree =
        fileTree(
            layout.buildDirectory.dir(
                "intermediates/built_in_kotlinc/devDebug/compileDevDebugKotlin/classes",
            ),
        ) {
            include(coverageIncludes)
            exclude(fileFilter)
        }

    classDirectories.setFrom(
        files(
            debugTree,
            kotlinDebugTree,
        ),
    )

    sourceDirectories.setFrom(
        files(
            "src/main/java",
            "src/main/kotlin",
        ),
    )

    executionData.setFrom(
        fileTree(
            layout.buildDirectory,
        ) {
            include(
                "jacoco/testDevDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/devDebugUnitTest/testDevDebugUnitTest.exec",
            )
        },
    )
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
}

dependencies {
    implementation(project(":DesignSystem"))
    implementation(project(":shared"))

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    // Newer native path library that is safe on 16 KB memory page devices (see libs.versions.toml).
    implementation(libs.androidx.graphics.path)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Unit Tests
    testImplementation(libs.junit)
    testImplementation(kotlin("test"))
    testImplementation(libs.mockk)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.paparazzi)

    // UI Tests
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Debug
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    // Splash
    implementation(libs.androidx.core.splashscreen)

    // Google Play in-app review
    implementation(libs.play.review)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.config)
    implementation(libs.firebase.perf)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)

    // Receipt scan: Google's document scanner and on-device text recognition (Latin and Devanagari)
    implementation(libs.mlkit.document.scanner)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.text.recognition.devanagari)

    // Google Play in-app updates: the "new version" banner
    implementation(libs.play.app.update)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
}
