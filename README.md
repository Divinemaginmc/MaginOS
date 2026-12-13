# Magin OS

**GENESIS · Phase One**
*One home. Every Magin.*

Magin OS is an original, native Android **Home** application written in Kotlin and
Jetpack Compose. It is not a ROM, does not touch system partitions, does not clone
another launcher, and does not merge application repositories. It installs like an
ordinary app and becomes Home only when **you** choose it through Android's
official Home selection.

This repository is the flagship home experience for the Magin application
ecosystem — and the foundation it will grow from.

---

## What exists today (honest status)

| Area | State |
|---|---|
| Kotlin + Compose project, committed Gradle wrapper | ✅ |
| Native HOME activity (`MAIN/HOME/DEFAULT` + separate `MAIN/LAUNCHER`) | ✅ |
| Official Home role request (RoleManager, API 29+) + system settings fallback | ✅ |
| Original Genesis wallpaper, Genesis Core brand object, app icon | ✅ |
| Bespoke dimensional icon family for 8 Magin products | ✅ (2 interim vector marks) |
| Live clock, date, greeting, optional seconds | ✅ |
| Favorites on Home, editable dock, long-press actions | ✅ |
| Real app launching through `LauncherApps` | ✅ |
| Instant local search + A–Z drawer with swipe-up | ✅ |
| Magin ecosystem registry with installed / missing / future / manual-link states | ✅ |
| Persistent preferences (DataStore), real recent launches (Room) | ✅ |
| Reduced motion, large-font and small-screen handling | ✅ |
| Unit tests (26) · lint · debug APK in CI with APK contract verification | ✅ green |
| Spaces, widgets, notifications dots, Ask Magin network, icon packs | ⏳ Phase Two (documented seams only) |

**What has actually been proven, and what has not:**

- ✅ **CI builds a real APK.** The `Magin OS — Validate & Build` workflow passes
  unit tests, lint with **zero errors and zero warnings**, `assembleDebug`, and a
  contract check run against the packaged APK (application id, debug signature,
  `MaginHomeActivity`, `CATEGORY_HOME` **and** `CATEGORY_LAUNCHER`, and an
  assertion that no privileged permission ships).
- ✅ **The APK was inspected.** ~11 MB debug build, targeting SDK 35 with
  minSdk 26, declaring exactly one permission: Android's auto-generated
  `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- ✅ **Home actually launches.** The `Device smoke test` workflow boots an
  API 34 emulator and runs instrumentation that starts the real activity and
  requires it to reach `RESUMED`. This gate exists because it caught a genuine
  startup crash that every static check had passed (see below).
- ⏳ **Not yet exercised on a physical phone**, and the older-hardware questions
  (4 GB RAM scrolling, OEM Home choosers, work profiles) are still open. The
  checklist is in [`docs/TESTING.md`](docs/TESTING.md).

### A crash that static checks could not catch

The first build installed fine and closed immediately. The cause was real, not a
packaging problem:

```
Can't create handler inside thread Thread[DefaultDispatcher-worker-1,5,main]
that has not called Looper.prepare()
    at android.content.pm.LauncherApps.registerCallback(LauncherApps.java:1677)
    at AppRepository$observeChanges$1.invokeSuspend(AppRepository.kt:249)
```

`LauncherApps.registerCallback()` builds a `Handler` internally and therefore must
run on a thread with a `Looper`; the repository had wrapped it in
`.flowOn(Dispatchers.Default)`. It ran during `Application.onCreate`, so the
exception was fatal before the first frame. It is fixed by passing a
main-`Looper` `Handler` (the documented overload), containing the observer
coroutine, and adding an application-scope `CoroutineExceptionHandler` so no
background failure can ever kill the launcher again.

### Design preview

![GENESIS Home composition](docs/assets/genesis-home-preview.webp)

*Illustrative composition render built from the product's own wallpaper, artwork,
palette, type and measurements — see `docs/DESIGN_SYSTEM.md` §10b. Not a device
screenshot.*

---

## Security & privacy posture

- **No** Accessibility Service, Device Administrator, Usage Access, root, or
  overlay permission.
- **No** broad installed-app permission: discovery uses `LauncherApps` plus a
  narrowly scoped `<queries>` intent declaration.
- **No** silent installs, **no** reading other apps' private data.
- **No** secrets, API keys, signing material or generated APKs in the repository.
- Search and app indexing stay on the device. Nothing is uploaded.
- Launch history is local-only (Room), bounded and pruned after 60 days.
- Phase One backs up **nothing** automatically: launcher state is derived from
  what is installed on the device, so restoring it elsewhere could show apps
  that are not there. Local export is the intended transfer path (ROADMAP).

---

## Build

```bash
# Debug APK for development (needs JDK 17 and Android SDK platform 35)
./gradlew :app:assembleDebug

# Optimized APK for real-device performance testing — install THIS to judge speed.
# R8 full mode, resource shrinking, non-debuggable, 1.84 MiB instead of 10.03 MiB.
./gradlew :app:assemblePerf

# Tests and lint
./gradlew :app:testDebugUnitTest :app:lintDebug

# Local pre-flight (mirrors CI and verifies the APK contract)
./scripts/check.sh
```

Do not benchmark a debug APK; it is unminified, unshrunk and debuggable. The
`perf` variant runs the same optimized code path as release and is the build to
install on a real phone. See [`docs/PERFORMANCE.md`](docs/PERFORMANCE.md).

### Workflows

| Workflow | What it proves |
|---|---|
| `android.yml` | unit tests, lint, debug APK builds, APK contract check (id, signature, HOME + LAUNCHER, no privileged permissions) |
| `perf.yml` | the optimized `perf` APK builds, is **signed and non-debuggable**, R8 mapping is emitted, baseline profile is packaged — then publishes the APK to a prerelease |
| `device.yml` | Home actually launches on an emulator and reaches `RESUMED` |

`android.yml` and `device.yml` use `contents: read` only. `perf.yml` needs
`contents: write` for one thing: attaching the finished APK to a prerelease so it
can be downloaded without a GitHub login. It never pushes to a branch.

### Install a perf build

Every perf run publishes `maginos-os-perf.apk` plus a `.sha256` to one permanent
release tag, `perf-latest` (the asset is replaced each run, the URL never changes):

```bash
# from the phone, or download it from the Releases page
curl -LO https://github.com/Divinemaginmc/MaginOS/releases/download/perf-latest/maginos-os-perf.apk
```

The build is signed with the debug key unless a persistent perf identity is
configured, so **uninstall any existing install first** — a differently-signed
APK cannot upgrade over it.

Signing: release signing is deliberately unconfigured in source. The `perf`
variant uses a separate test identity from environment variables or a git-ignored
`perf-signing.properties`, and can never commit credentials. See
[`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) and
[`docs/PERFORMANCE.md`](docs/PERFORMANCE.md).

---

## Documentation

- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md) — GENESIS color, materials, type, motion, art direction
- [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — runtime graph, threading, failure modes
- [`docs/ECOSYSTEM.md`](docs/ECOSYSTEM.md) — registry, matching precedence, contracts for Magin apps
- [`docs/ROADMAP.md`](docs/ROADMAP.md) — phases, scope boundaries, engineering guardrails
- [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) — build, signing, repository protection
- [`docs/TESTING.md`](docs/TESTING.md) — what CI proves, device checklist, instrumented tests
- [`docs/PERFORMANCE.md`](docs/PERFORMANCE.md) — the optimized `perf` build, runtime optimizations, benchmark tooling, and what remains unmeasured

---

## Project layout

```
app/src/main/java/io/github/divinemaginmc/maginos/
  launcher/        HOME activity, role handling, application container
  home/            Home surface, hero clock, dock, sheets, ViewModel
  drawer/          App drawer + search field + A–Z index
  search/          Pure ranking engine and search surface seam
  spaces/          Phase Two seam (no fake UI)
  widgets/         Phase Two seam (no fake UI)
  ecosystem/       Integration contracts (registry is in data/model)
  personalization/ Phase Two seam
  settings/        In-place Settings overlay + deep-link activity
  designsystem/    GENESIS palette, type, materials, Core, icon rendering
  data/            model · repo · prefs (DataStore) · db (Room)
```

---

## A note on the ecosystem

Magin X, maginx-Agent, MaginCut, MaginPlay, MaginMemory, MaginXLinux, Absolution,
Magin Ground, OpenCity-Magin and future Magin apps remain **independent
applications**. Magin OS knows about them through a versioned registry, links them
honestly, and never claims to contain them.

*GENESIS is the foundation. Make it extraordinary — then build on it.*
