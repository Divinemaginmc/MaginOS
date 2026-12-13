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
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MaginOS"
include(":app")

// Baseline-profile generation is opt-in: it needs a connected device and
// downloads benchmark artifacts, so normal builds stay unaffected.
if (providers.gradleProperty("enableBaselineProfile").orNull == "true") {
    include(":baselineprofile")
    include(":macrobenchmark")
}
