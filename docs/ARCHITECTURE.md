# Architecture

Magin OS is a single-module Android application, intentionally: a launcher must
be small, fast and easy to audit. Complexity is deferred until a surface exists,
not scaffolded ahead of it.

## Runtime graph

```
MaginLauncherApp (Application)
   └── LauncherRepository (application scope)
         ├── AppRepository ── LauncherApps + PackageManager, callbacks
         ├── LauncherPreferences ── DataStore (personalization)
         └── RecentsRepository ── Room (launch history only)

MaginHomeActivity (HOME)
   └── MaginViewModel (shared, activity-scoped)
         └── LauncherRepository.state : StateFlow<LauncherState>

HomeRoute
   ├── AppDrawer ── SearchEngine (pure)
   ├── AppActionSheet / EcosystemSheet / AssignEcosystemSheet
   └── SettingsOverlay  ← identical content rendered by MaginSettingsActivity
```

## Why this shape

- **Pure state assembly.** `LauncherState` recomputes derived lists from three
  inputs and is covered by unit tests. No screen owns reconciliation logic.
- **One repository, two stores.** Android app index = platform-owned, always
  re-read on resume. Personalization = DataStore. Launch history = Room, bounded
  and pruned. Each has exactly one owner.
- **Icons are platform-owned.** We never maintain an icon bitmap cache. Drawables
  are converted at display size off the main thread per composable instance and
  released with composition. On a 4GB device this keeps the drawer flat.
- **Settings is a surface, not a destination.** In-place overlay for speed; the
  standalone activity exists only for deep links and renders the same composable.
- **Honest failure.** Every launch returns `LaunchResult`; the UI shows a real
  message and re-indexes rather than pretending success.

## Threading

| Work | Where |
|---|---|
| App index rebuild | `Dispatchers.IO` in `AppRepository` |
| DataStore read/write | DataStore's own IO |
| Room | `Dispatchers.IO` |
| Search ranking | called from Compose, O(n) over ≤ ~400 items |
| Icon decode | `Dispatchers.IO` via `produceState` |
| Clock tick | one coroutine aligned to the next minute boundary |

## Configuration changes

`MaginHomeActivity` declares `configChanges` for orientation, screen size, UI
mode, density and navigation, and `stateNotNeeded="true"` — a launcher must never
restart on rotation. Compose still re-measures for the new size.

## Package visibility

The manifest declares an intent query for `MAIN/LAUNCHER` plus explicit
`<package>` entries for known Magin identifiers. This is the narrow, policy-aligned
way to see launchable apps; `QUERY_ALL_PACKAGES` is not used.

## Profiles and public SDK boundaries

App identity is the triple `package | activity | userSerial`. The serial comes
from `UserManager.getSerialNumberForUser(UserHandle)`, which is documented public
API, and profiles are enumerated with `LauncherApps.getProfiles()` intersected
with that. Two tempting shortcuts are deliberately **not** used because they are
not part of the public SDK and would break on stricter ROMs:

- `UserHandle.getIdentifier()` — hidden system API (verified against AOSP
  `core/api/current.txt`).
- `LauncherApps.getApplicationIcon(...)` — not public; icons come from
  `LauncherActivityInfo.getBadgedIcon(density)`, which also applies the
  platform's work-profile badge.

A profile mismatch never blocks the launcher: if a serial can no longer be
resolved, the launch target falls back to the current user and a failure is
reported honestly rather than silently retried.

## Failure modes and responses

| Failure | Response |
|---|---|
| DataStore file corrupt | Flow falls back to defaults; Home still renders |
| App uninstalled while pinned | Key retained in prefs, hidden from dock, re-appears if reinstalled |
| Room DB corrupt | destructive migration (history only; prefs untouched) |
| Launch denied/missing | Toast explains, index refreshes |
| No LauncherApps service | PackageManager fallback, still no broad permission |
