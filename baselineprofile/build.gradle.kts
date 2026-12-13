plugins {
    id("com.android.test")
    id("org.jetbrains.kotlin.android")
}

/**
 * Baseline Profile generator.
 *
 * Runs on a device/emulator, drives the real Home UI, and emits AOT compilation
 * rules that ship inside the APK (`assets/dexopt/baseline.prof`). On ART this
 * removes interpretation/JIT warm-up from the launch path — the single largest
 * cold-start win available to a Compose launcher without changing any UI code.
 */
android {
    namespace = "io.github.divinemaginmc.maginos.baselineprofile"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"
    // The measured app must be the optimized variant, not debug.
    experimentalProperties["android.experimental.self-instrumenting"] = true

    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }
}

dependencies {
    implementation("androidx.test.ext:junit:1.2.1")
    implementation("androidx.test.uiautomator:uiautomator:2.3.0")
    implementation("androidx.benchmark:benchmark-macro-junit4:1.3.3")
}

androidComponents {
    onVariants { variant ->
        variant.instrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR,DEBUGGABLE"
    }
}
