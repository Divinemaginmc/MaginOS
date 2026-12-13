import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

/**
 * Signing for optimized test builds.
 *
 * The identity is deliberately NOT in source control. It is read from, in order:
 *   1. environment variables (CI secret path), or
 *   2. `perf-signing.properties` at the repository root (developer path, git-ignored).
 *
 * A *persistent* identity matters: Android refuses to update an installed app when
 * the signing certificate changes, so performance test builds must keep the same
 * key to remain safely upgradable.
 */
val perfSigning = Properties().apply {
    val f = rootProject.file("perf-signing.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun perfSecret(env: String, prop: String): String? =
    System.getenv(env) ?: perfSigning.getProperty(prop)

val perfStoreFile = perfSecret("MAGIN_PERF_STORE_FILE", "storeFile")
val perfStorePassword = perfSecret("MAGIN_PERF_STORE_PASSWORD", "storePassword")
val perfKeyAlias = perfSecret("MAGIN_PERF_KEY_ALIAS", "keyAlias")
val perfKeyPassword = perfSecret("MAGIN_PERF_KEY_PASSWORD", "keyPassword")
val hasPerfSigning = perfStoreFile != null && perfStorePassword != null &&
    perfKeyAlias != null && perfKeyPassword != null &&
    rootProject.file(perfStoreFile).exists()

/**
 * Without a dedicated identity we still produce an *installable* optimized APK by
 * signing with the standard debug key. That is honest and useful for performance
 * testing, but such a build is not upgradable to a differently-signed one, so CI
 * labels it explicitly.
 */
val perfSigningConfigName = if (hasPerfSigning) "perfTest" else "debug"

android {
    namespace = "io.github.divinemaginmc.maginos"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.divinemaginmc.maginos"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    buildTypes {
        debug {
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
            isDebuggable = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Release signing is intentionally NOT configured in source control.
            // See docs/DEVELOPMENT.md — "Signing without touching the repo".
        }

        /**
         * Release-derived build for real-device performance testing.
         *
         * This exists because a debug APK is not a performance measurement: it is
         * unminified, unshrunk, debuggable, and carries tooling. `perf` runs the
         * same optimized code path as `release` while remaining directly
         * installable with a separate test signing identity.
         */
        create("perf") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")

            applicationIdSuffix = ""
            versionNameSuffix = ""
            isDebuggable = false
            isJniDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            isPseudoLocalesEnabled = false
            isTestCoverageEnabled = false
            // Keep the mapping for readable crash reports, but never ship it in the APK.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
                "perf-rules/perf-optimization.pro",
            )
            signingConfig = signingConfigs.getByName(perfSigningConfigName)
        }
    }

    signingConfigs {
        if (hasPerfSigning) {
            create("perfTest") {
                storeFile = rootProject.file(perfStoreFile!!)
                storePassword = perfStorePassword
                keyAlias = perfKeyAlias
                keyPassword = perfKeyPassword
                // v1 is not needed at minSdk 26; v2/v3 let modern devices verify fast.
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        // Material3's ModalBottomSheet (the GENESIS sheet material) is still marked
        // experimental in the pinned Compose BOM; opt in once, project-wide.
        freeCompilerArgs = freeCompilerArgs + "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    /*
     * Instrumentation still targets `debug`.
     *
     * Macrobenchmarks deliberately do NOT rely on this: they install the `perf`
     * APK themselves and pass its package name to measureRepeated, because
     * measuring a debuggable build would be meaningless. Pointing testBuildType at
     * `perf` made Gradle R8-minify the androidTest APK (minifyPerfAndroidTestWithR8
     * failed), and test infrastructure must stay unminified.
     */
    testBuildType = "debug"

    composeOptions {
        // Must match Kotlin 1.9.24. Without this, AGP's default (1.3.2) is used and
        // the Compose compiler refuses to run against Kotlin 1.9.x.
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "META-INF/DEPENDENCIES",
            "META-INF/LICENSE*",
            "META-INF/NOTICE*"
        )
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = false
        warningsAsErrors = false
        disable += setOf(
            "GradleDependency",
            "NewerVersionAvailable",
            "AndroidGradlePluginVersion",
            "OldTargetApi",
            "IconLauncherShape",
            "IconMissingDensityFolder",
            "IconDuplicates"
        )
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
}
