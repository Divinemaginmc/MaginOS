plugins {
    id("com.android.test")
    id("org.jetbrains.kotlin.android")
}

/**
 * Macrobenchmark: measures the `perf` variant — the same optimized code path that
 * ships — instead of debug. Numbers from a debug build are not a performance
 * measurement and are not reported as one.
 */
android {
    namespace = "io.github.divinemaginmc.maginos.macrobenchmark"
    compileSdk = 35

    defaultConfig {
        minSdk = 28
        targetSdk = 35
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    targetProjectPath = ":app"

    buildTypes {
        create("benchmark") {
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release", "perf")
        }
    }
}

dependencies {
    implementation("androidx.benchmark:benchmark-macro-junit4:1.3.3")
    implementation("androidx.test.ext:junit:1.2.1")
    implementation("androidx.test.uiautomator:uiautomator:2.3.0")
}

androidComponents {
    beforeVariants { variant ->
        // Measure the optimized variant, not debug.
        variant.enable = variant.buildType == "benchmark"
    }
}
