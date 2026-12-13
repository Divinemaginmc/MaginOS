# Performance — Velocity

Magin OS is built for phones with **4 GB of RAM**, where a launcher is opened
dozens of times a day and every frame is felt. This document is the record of what
was optimized, what was measured, and — importantly — what has **not** been
measured yet.

---

## 1. Never measure a debug build

A debug APK is unminified, unshrunk, debuggable, and carries tooling. Its numbers
are not the product's numbers. Magin OS therefore ships a dedicated variant:

| Variant | Minified | Shrunk | Debuggable | Purpose |
|---|---|---|---|---|
| `debug` | ✗ | ✗ | ✓ | development, instrumentation |
| `perf` | ✓ | ✓ | **✗** | **real-device performance testing** |
| `release` | ✓ | ✓ | ✗ | eventual store build (needs your signing identity) |

`perf` is derived from `release` (`initWith`), so it runs the same optimized code
path while remaining directly installable.

### Verified build facts

Measured from the CI artifact on this branch:

| | debug | perf |
|---|---|---|
| APK size | 10.03 MiB (10,517,463 B) | **1.84 MiB** (1,925,814 B) — **−82%** |
| Debuggable | yes | **no** |
| R8 mapping emitted | no | yes (kept out of the APK) |
| `assets/dexopt/baseline.prof` | — | present |

### Build hardening

- R8 **full mode** (`android.enableR8.fullMode=true`) plus
  `proguard-android-optimize.txt`.
- Resource shrinking with `android.r8.optimizedResourceShrinking`.
- Project keeps for Room (`RoomDatabase` impls, `@Query`/`@Insert`/…), DataStore,
  `Parcelable.CREATOR`, enums, coroutines and every manifest entry point — in
  `proguard-rules.pro` and `perf-rules/perf-optimization.pro`.
- `Log.v/d/i` stripped in the optimized build; warnings and errors kept so an
  optimized crash report is still diagnosable.
- ABIs limited to `arm64-v8a` + `armeabi-v7a`.

### Signing — and the honest limitation

A persistent signing identity is what makes perf builds **upgradable**; Android
refuses to install an update signed by a different key. It is never committed:

1. CI reads `MAGIN_PERF_KEYSTORE_B64` + password/alias secrets.
2. Locally, a git-ignored `perf-signing.properties` is used.
3. If neither exists, the build is signed with the standard debug key so it stays
   installable, and CI labels that build **ephemeral / not upgradable**.

To get upgradable perf builds, create the identity once, keep it backed up
offline, and add the four values as repository secrets:

```bash
keytool -genkeypair -v -keystore maginos-perf.jks -alias maginos-perf \
  -keyalg RSA -keysize 4096 -validity 10000
base64 -w0 maginos-perf.jks   # → MAGIN_PERF_KEYSTORE_B64
```

---

## 2. What was optimized, and why

Every item below was a real cost in the shipped code, not a theoretical one.

### Cold check → warm start

- The repository starts on `Dispatchers.IO`; the first frame never waits for the
  app index.
- `LauncherState` previously recomputed the full sort, the A–Z index and the whole
  ecosystem match **on every property read**. On a few hundred apps that is a full
  sort several times per frame with the drawer open. All derived values are now
  computed once per state emission.
- The drawer comparator allocated a lowercased string **per comparison**
  (`O(n log n)` allocations). It now decorates once, sorts, and undecorates.

### Search

- Search runs on every keystroke. It used to fold the label, package name and
  camel-case acronym **per app per keystroke**. Those are now computed once per
  `AppInfo` (`searchFields`) when the index is built.
- `MaginViewModel.searchSections` recomputed the entire search result set on every
  keystroke while **nothing consumed it** — deleted.
- Result sorting uses a precomputed sort key instead of lowercasing inside the
  comparator.

### Icons, bitmap memory and scrolling

- `AppIcon` re-decoded the drawable off-thread on every recomposition, so scrolling
  the drawer re-decoded icons it had just produced. There is now a bounded LRU
  cache keyed by `(app, pixel size)` and sized **in bytes** (~1/16 of heap, clamped
  to 4–12 MB), never in entry count.
- The cache is trimmed on `onTrimMemory(≥ RUNNING_LOW)` and `onLowMemory`.
- Icons are decoded at display size only, never at source resolution.

### Continuous rendering

- `GenesisCoreMark` ran an `InfiniteTransition` at vsync **even though no caller
  enabled the halo**. The animation now starts only when the halo is visible and
  motion is allowed.
- The `0.2.dp` blur on the brand artwork was removed: it forced a full
  graphics-layer pass for no visible difference.
- The decorative aurora wash is skipped entirely under reduced motion rather than
  drawn and ignored.

### Background work

- No polling, no timers beyond one clock coroutine that sleeps to the next minute
  boundary.
- Platform listeners are registered through `LauncherApps` callbacks (push, not
  poll), with a main-`Looper` handler.
- Nothing runs while the launcher is not visible.

### Preserved, not removed

The premium look is intact: the original wallpaper, the Genesis Core artwork and
the bespoke dimensional icon family are all still shipped, just decoded once and
cached instead of repeatedly.

---

## 3. Validation tooling (in the repository)

| Tool | Location | What it does |
|---|---|---|
| Baseline Profile generator | `:baselineprofile` | Drives cold start + drawer + search on a device, emits AOT rules |
| Startup benchmark | `:macrobenchmark` `StartupBenchmark` | Cold and warm `StartupTimingMetric` over 10 iterations |
| Scroll/jank benchmark | `:macrobenchmark` `DrawerScrollBenchmark` | `FrameTimingMetric` while scrolling the full drawer |
| Compile-time profile | APK `assets/dexopt/baseline.prof` | Verified present in every perf APK |

Both modules are **opt-in** so normal builds are unaffected:

```bash
./gradlew :app:assemblePerf                       # the artifact you install
./gradlew -PenableBaselineProfile=true \
    :baselineprofile:pixel6Api34BaselineProfile   # regenerate the profile
./gradlew -PenableBaselineProfile=true \
    :macrobenchmark:pixel6Api34Benchmark          # startup + jank numbers
```

Profiling is done with **Android Studio Profiler / Perfetto** on a physical
device. No synthetic or simulated media/perf engines are used anywhere.

---

## 4. Status: measured vs. not measured

**It is important not to overstate this.**

| Claim | Status |
|---|---|
| Perf APK is optimized, non-debuggable, shrunk, signed, installable | ✅ verified from the CI artifact |
| Baseline profile ships inside the APK (`baseline.prof` + `.profm`) | ✅ verified in the APK |
| Optimized APK runs on a device | ⚠️ **not verified in CI** — see below |
| R8 mapping emitted for crash deobfuscation | ✅ verified in CI |
| Home launches and reaches RESUMED on an emulator (debug build) | ✅ 6 instrumentation tests |
| **Startup milliseconds on a physical 4 GB phone** | ❌ **not measured** |
| **Frame jank (%) while scrolling a full drawer** | ❌ **not measured** |
| **Memory high-water mark** | ❌ **not measured** |

The benchmark module exists precisely so these numbers can be produced on real
hardware. They are not reported here because no such run has happened, and an
emulator's numbers would be misleading.

### Why the perf APK is not exercised in CI

It was attempted: the device workflow installed the signed perf APK on the
emulator and asserted the process stayed alive. That proved unreliable — the
emulator step intermittently returns without booting the AVD, which is a runner
capacity problem rather than a product signal. Rather than ship a flaky gate (or
quietly claim a pass that was not observed), the perf APK is verified as a
**build artifact** and the device gate verifies the debug build's instrumentation.

Consequence, stated plainly: R8 could in principle break something
reflection-based that only shows at runtime. The keeps are explicit and the
mapping is emitted, but **the first real-hardware install is the true test.** If
the perf APK misbehaves on your phone, the R8 mapping artifact lets us deobfuscate
the stack trace immediately.

### To produce the real numbers

1. Install `maginos-perf-apk` from the `Perf build` workflow on the target phone.
2. Run the macrobenchmarks from a workstation with the device attached, or run
   `adb shell am start -W -n io.github.divinemaginmc.maginos/.launcher.MaginHomeActivity`
   for a quick cold-start figure.
3. Capture a Perfetto trace for the drawer scroll and check for dropped frames.

---

## 5. Not applicable to this project

- **Native Rust/C++ optimisation** — Magin OS contains no native code (there is no
  `jni`, `CMakeLists.txt` or `.so` in the repository), so there is nothing to
  compile with release flags.
- **JNI / JNA / UniFFI preservation** — no native bridge exists to preserve.
- **Adaptive preview resolution, proxy previews, waveform generation, hardware
  -accelerated media engines** — these apply to MaginCut (a video editor). This
  repository is the launcher; there is no media pipeline here, simulated or
  otherwise.
- **Network requests** — the launcher performs no network I/O in Phase One.
