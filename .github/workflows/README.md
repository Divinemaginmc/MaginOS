# CI notes

## `android.yml` — fast gate (every push and PR)

Requires only `contents: read`. Runs unit tests, **lint (errors fail the
build)**, assembles a debug APK, then **verifies the APK itself**:

- `applicationId` is `io.github.divinemaginmc.maginos`
- the APK is signed (debug certificate)
- `MaginHomeActivity` is present in the merged manifest
- the manifest declares `android.intent.category.HOME` **and**
  `android.intent.category.LAUNCHER` (so the app can still be opened as an
  ordinary app for a trial run)
- no `QUERY_ALL_PACKAGES`, `PACKAGE_USAGE_STATS` or accessibility permission

Debug APKs are uploaded as the `maginos-debug-apk` artifact.

## `device.yml` — real launch gate

Boots an x86_64 emulator (API 34) and runs `connectedDebugAndroidTest`, which
includes `HomeLaunchSmokeTest`: it **starts the real activity** and requires
Home to reach `RESUMED`. This exists because Phase One shipped a build where
every static gate passed while the launcher crashed on a real phone; only
running the app catches that class of defect.

The job publishes `device-failure.md` (instrumentation output plus any
`FATAL EXCEPTION` from logcat) so a failure is diagnosable without log access.
It runs on pull requests and can be dispatched manually.

## Why two workflows

The emulator job takes minutes; the fast gate is what developers wait on. The
device gate is the one that proves the product actually opens.
