# Developing Magin OS

## Requirements

| Tool | Version |
|---|---|
| JDK | 17 (CI uses Temurin 17; JDK 21 also works for local Gradle) |
| Android SDK | Platform 35, Build-Tools 35.0.0 |
| Gradle | via the committed wrapper (8.9) |
| Kotlin | 1.9.24 (via Kotlin Gradle plugin) |
| AGP | 8.6.1 |

`local.properties` is intentionally not committed. Create it locally:

```properties
sdk.dir=/path/to/Android/Sdk
```

## Build

```bash
./gradlew :app:assembleDebug          # debug APK → app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest      # pure logic tests (no device needed)
./gradlew :app:lintDebug              # manifest/resource/API lint
./gradlew :app:connectedDebugAndroidTest  # instrumented tests (device/emulator)
./scripts/check.sh                    # local pre-flight mirroring CI
```

## Architecture

```
launcher/         MaginHomeActivity (HOME), HomeRoleRequestActivity, app container
home/             HomeRoute, hero clock, favorites, dock, sheets, ViewModel
drawer/           App drawer with local search + A–Z index
search/           SearchEngine (pure ranking) + SearchOverlay seam
spaces/           reserved for Phase Two
widgets/          reserved for Phase Two
ecosystem/        seams for ecosystem contracts (registry lives in data/model)
personalization/  reserved for Phase Two (icon packs, themes)
settings/         SettingsOverlay + MaginSettingsActivity
designsystem/     palette, type, materials, Genesis Core, icon rendering, sheets
data/
  model/          AppInfo, AppKey, MaginEntry registry, LauncherPrefs
  repo/           AppRepository (LauncherApps), LauncherRepository, RecentsRepository, LauncherState
  prefs/          DataStore personalization
  db/             Room (launch history only)
```

Key rules:

- UI never talks to the platform directly; it talks to `MaginViewModel` →
  `LauncherRepository` → `AppRepository`.
- `LauncherState` is a pure function of (prefs, apps, syncing) and is unit tested.
- No Compose state is persisted; no DataStore access happens on the main thread
  (the Flow is collected by the repository's application scope).

## Signing without touching the repo

Release signing is intentionally unconfigured. Create a local (ignored) file —
**never commit it**:

```properties
# ~/.maginos/keystore.properties   (outside the repository)
storeFile=/home/you/secure/maginos-release.jks
storePassword=…
keyAlias=maginos
keyPassword=…
```

Then wire it in a *local* Gradle init script or a private CI secret store:

```kotlin
// build.gradle.kts (only when the properties file exists — omit from commits)
val signingProps = java.util.Properties().apply {
    val f = File(System.getProperty("user.home"), ".maginos/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
```

The `.gitignore` already blocks `*.jks`, `*.keystore`, `keystore.properties`,
`signing.properties` and `secrets.properties`. Keep a **separate, offline backup**
of the release keystore and its passwords: losing an upload-key alias is not
recoverable.

## Repository protection (recommended setup)

- Protect `main`: require PRs, require the `build` check, no force pushes.
- Keep a second, independent mirror of the repository (GitHub mirror or a private
  remote) — belt and braces against deletion. Use **rename**, never delete, when
  a repository name changes.
- Never commit generated APKs. The CI artifact is the delivery channel.

## CI

`.github/workflows/android.yml` requires only `contents: read`, uploads the debug
APK for 14 days and fails the build if the application id or HOME category is
missing from the packaged APK.

## Replacing placeholder artwork

`icon_opencity_magin.xml` and `icon_magin_links.xml` are interim vector marks.
When the dimensional renders exist, drop them in `res/drawable-nodpi` as
`icon_opencity_magin.webp` / `icon_magin_links.webp` and delete the XML: resource
names must stay unique. No code changes are required.
