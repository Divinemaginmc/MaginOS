# Testing Magin OS

This document is deliberately blunt: it separates **what CI proves**, **what was
verified in this environment**, and **what only you can verify on a device**.

---

## 1. What CI proves (per push)

`.github/workflows/android.yml` runs, on `ubuntu-latest` with JDK 17:

| Step | Proves |
|---|---|
| `:app:testDebugUnitTest` | 26 pure-logic tests: search ranking, ecosystem resolution, dock/favorites reconciliation, work-profile ordering, seeder behavior, app-key parsing |
| `:app:lintDebug` | Manifest/API correctness, public-SDK usage, resource references, backup-policy validity. Errors fail the build; the current tree is at **0 errors / 0 warnings**. |
| `:app:assembleDebug` | The full Kotlin + Compose + Room + DataStore graph compiles and packages |
| APK contract check | `applicationId == io.github.divinemaginmc.maginos`, debug signature present, `MaginHomeActivity` in the merged manifest, `android.intent.category.HOME` **and** `LAUNCHER` declared, and no `QUERY_ALL_PACKAGES` / usage-access / accessibility permission |
| Artifact upload | The debug APK is downloadable as `maginos-debug-apk` |
| `device.yml` → `connectedDebugAndroidTest` | `HomeLaunchSmokeTest` **starts the real activity** on an API 34 emulator and requires it to reach `RESUMED`, twice (cold start and stop/restart) |

Unit tests are the only tests executed automatically. They are meaningful:
they caught three real defects during development (drawer ordering across
profiles, an out-of-range persisted grid value, and duplicate dock entries).

The workflow has been executed end-to-end on this branch and passes every step.
The produced APK was also inspected: ~11 MB debug build, `compileSdk`/`targetSdk`
35 with `minSdk` 26, and exactly one manifest permission — Android's
auto-generated `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. No dangerous
permission, no `QUERY_ALL_PACKAGES`, no accessibility service.

---

## 2. What was verified while building Phase One

- Kotlin sources were compiled with an official Kotlin compiler (2.5.0) against
  Android/AndroidX stubs for the pure layers, and all 26 unit tests were
  executed and passed.
- The full Android compilation (RenderScript-free Kotlin + Compose + Room/KSP +
  DataStore) was validated by the CI workflow, and every Kotlin compile error it
  surfaced was fixed rather than suppressed. The final CI run has zero compile
  errors, zero lint errors and zero lint warnings.
- Artwork was rendered, optimized to WebP, and visually reviewed as a contact
  sheet.
- The Gradle wrapper (script + wrapper jar) is taken from the official Gradle
  8.9 distribution and pinned in `gradle/wrapper/gradle-wrapper.properties`.

An Android SDK / emulator was **not** available in the authoring environment, so
the APK itself was produced by CI, not locally. That distinction matters and is
reported honestly.

### The bug the device gate found

The first APK installed and closed instantly. Instrumentation reproduced it with a
precise stack trace: `LauncherApps.registerCallback()` builds a `Handler`
internally, so it is illegal off a `Looper` thread, and `AppRepository` had
wrapped it in `flowOn(Dispatchers.Default)` during `Application.onCreate`.
Fixed with the documented `registerCallback(callback, handler)` overload, a
contained observer coroutine, and an application-scope
`CoroutineExceptionHandler`. Six instrumentation tests then passed on the
emulator. Every static gate had been green while the app could not open — which
is why the device job is now a permanent check and not a one-off.

---

## 3. Manual device checklist (please run before calling Phase One done)

Test on a real phone (ideally one 4–5 GB RAM device plus one small screen).
Record the Android version and OEM skin for each row.

### A. Install and trial, without changing your launcher
- [ ] Install the debug APK from the CI artifact.
- [ ] Open **Magin OS** from your existing launcher's app drawer (it has a
      LAUNCHER entry, so it opens as a normal app).
- [ ] Confirm the clock matches system time and the date line is locale-correct.
- [ ] Launch three ordinary apps from Home; confirm they open, and confirm the
      "Recently opened from Home" row shows them on return.
- [ ] Press Home from another app **before** making Magin OS default: confirm
      your existing launcher still appears (Magin OS must not hijack Home).

### B. Becoming Home, and returning
- [ ] Settings → *Set Magin OS as Home* → accept the system role prompt (API 29+).
- [ ] Android 8/9: confirm the button opens system **Home settings** instead.
- [ ] From an app, press Home repeatedly: Magin OS appears instantly, no flicker,
      no re-index spinner.
- [ ] Switch back to your previous launcher in the system Home settings, then
      press Home: confirm the previous launcher returns and Magin OS is intact
      when reopened from the drawer.

### C. Drawer and search
- [ ] Swipe up on Home opens the drawer; swipe down (or Back) closes it.
- [ ] Scroll with 150+ apps installed: no dropped frames, icons appear without
      blocking, no placeholder flashes after first paint.
- [ ] Type a partial name, an initialism (e.g. `gm` for Gmail), and a package
      fragment; confirm results and ordering.
- [ ] Tap a result: app launches, keyboard closes.
- [ ] Rotate the device with the keyboard open: no clipped rows, no lost query.

### D. Favorites and dock persistence
- [ ] Long-press an app → *Pin to dock*; reorder by … **not yet implemented**
      (dock order is stable; reorder gesture is Phase Two) — confirm pin/unpin.
- [ ] Long-press → *Add to Home*; confirm the tile appears.
- [ ] Force-stop Magin OS (Settings → Apps), reopen: dock and favorites persist.
- [ ] Uninstall one pinned app, reopen Home: the item is removed from the dock and
      no crash or phantom tile appears.

### E. Ecosystem
- [ ] Ecosystem rail reflects only apps actually installed; count reads `n/10`.
- [ ] Tap a missing entry → sheet → *LINK* → assign an installed app → confirm the
      entry becomes installed with a *Manual link* badge and opens that app.
- [ ] Clear the manual link: entry returns to *Not installed*.
- [ ] Confirm *OpenCity-Magin* and *Magin Links* are labelled as planned products
      and offer no fake download.

### F. Layout resilience
- [ ] Font size at maximum in system settings: Home, drawer, sheets, Settings do
      not clip; clock shrinks gracefully.
- [ ] Small screen (≤ 5.0" / 720p): dock shows 5 apps without overflow.
- [ ] Landscape or split-screen: no crash; Home remains usable.
- [ ] Reduced motion toggle: Core halo stops, no shimmer, transitions remain short.

### G. Performance
- [ ] Cold start to interactive Home ≤ ~1s on your device.
- [ ] Battery/`dumpsys gfxinfo`: idle Home should be essentially static.
- [ ] Memory after 5 minutes of drawer scrolling does not grow unbounded.

---

## 4. Instrumented tests (present, run manually for now)

`app/src/androidTest/.../HomeContractTest.kt` asserts the pieces that only exist
on a device:

- the HOME intent resolves to `MaginHomeActivity` when Magin OS holds the role;
- `LauncherApps` returns at least one launchable activity on a real device;
- DataStore round-trips dock order.

Run with:

```bash
./gradlew :app:connectedDebugAndroidTest
```

They are not part of CI yet because the emulator matrix adds ~20 minutes per run;
that is a Phase Two improvement, not a claim of coverage today.
