# Magin Ecosystem — Integration Contracts

Phase One ships an **honest, local registry**. Magin OS never assumes that a
package identifier proves an app is a Magin-branded build, never installs
anything silently, and never reads another app's private data.

Everything in this document is implemented in
`data/model/MaginEntry.kt` (`MaginRegistry`) and
`data/repo/LauncherState.kt` (`EcosystemSlot`).

---

## 1. The registry

Each product is one `MaginEntry`:

| Field | Meaning |
|---|---|
| `id` | Stable internal id, used by manual assignments (`magin_x`, `magincut`, …) |
| `displayName` | Canonical product name |
| `role` | One-line positioning shown in the ecosystem sheet |
| `iconRes` | Bespoke dimensional artwork |
| `packageIds` | Release identifiers we *believe* belong to the product |
| `debugPackageIds` | Debug-only identifiers, accepted but flagged |
| `accent` | Aurora / Mint / Violet / Pearl anchor for the rail |
| `future` | Announced but unreleased product |

### Current entries

| Product | Release identifier | Status |
|---|---|---|
| Magin X | `io.github.divinemaginmc.maginx` | Active |
| maginx-Agent | `io.github.divinemaginmc.maginx.agent` (+ `.debug`) | Active |
| MaginCut | `io.github.divinemaginmc.magincut` | Active |
| MaginPlay | `io.github.divinemaginmc.maginplay` | Active |
| MaginMemory | `io.github.divinemaginmc.maginmemory` | Active |
| MaginXLinux | `io.github.divinemaginmc.maginxlinux` | Active |
| Absolution | `io.github.divinemaginmc.absolution` | Active |
| Magin Ground | `io.github.divinemaginmc.maginground` | Active |
| OpenCity-Magin | `io.github.divinemaginmc.opencity` | Future |
| Magin Links | — | Future |

> **Adding a product** means adding one `MaginEntry` and, when the package is
> known, one `<package>` line to the `<queries>` block in `AndroidManifest.xml`
> so `getPackageInfo` works under package-visibility rules. Do not add
> `QUERY_ALL_PACKAGES`.

---

## 2. Matching precedence

Implemented by `MaginRegistry.Matcher.resolve`:

1. **Manual assignment** — `LauncherPrefs.ecosystemAssignments[entryId] → AppKey`.
   Explicit user intent is authoritative.
2. **Release identifier** — the app whose package matches a `packageIds` entry.
3. **Debug identifier** — matches `debugPackageIds` only; result is
   `Match.RegistryDebug`, surfaced in the UI as a `DEBUG` badge.
4. **Nothing** — the entry is rendered as *not installed*.

An app is never shown twice in the ecosystem. A registry entry with no match
never invents an "installed" state.

### Persistence format

Assignments are stored as `entryId → "package|activity|userSerial"` in
DataStore. `AppKey.parse` is total (returns `null` for malformed values), so a
corrupt or stale assignment degrades to "not installed" rather than crashing.

---

## 3. UI contract

| State | Rail | Sheet | Action |
|---|---|---|---|
| Installed via registry | Full color + mint presence dot | Name, role, `Installed · package` | Open |
| Installed via manual link | Full color + mint dot + `Manual link` badge | Same | Open + change link |
| Debug match | Full color + `DEBUG` badge | Same | Open |
| Not installed | Icon at 45% opacity, no dot | `Not installed`, hint text | `LINK` → assignment sheet |
| Future | Icon at 45% opacity | `Planned product in the Magin ecosystem` | none |

---

## 4. Contract for Magin application authors

To integrate cleanly with Magin OS in Phase One, an application should:

1. **Ship a launchable activity** with `MAIN` + `LAUNCHER` intent filters.
   The launcher discovers apps through `LauncherApps`, so a missing launcher
   activity means the product cannot appear.
2. **Keep the package identifier stable** once published. Renaming the package
   is indistinguishable from uninstalling one app and installing another.
3. **Provide an adaptive launcher icon** (all density buckets optional). Magin
   OS uses the OS-reported icon for the drawer and the bespoke Genesis icon only
   where the user enables *Magin dimensional icons*.
4. **Do not rely on intents from Magin OS yet.** Phase One launches the main
   activity only. Deep-link contracts are reserved for Phase Two (see roadmap).
5. **Never assume notification access.** Magin OS shows no notification badges
   in Phase One because it has no legitimate source for them.

Future contract (Phase Two, not implemented):

- A capability manifest (`io.github.divinemaginmc.maginos.CAPABILITY` receiver)
  declaring supported intents, e.g. `OPEN_ASK`, `OPEN_RECENT`, `NEW_CAPTURE`.
- An optional AIDL/ContentProvider surface would require explicit user consent
  and a security review; it is **not** part of Phase One.

---

## 5. Privacy & security boundaries

Magin OS **does not**:

- install or update applications;
- read private databases or content providers of other apps;
- request Accessibility, Device Admin, Usage Access, or root;
- upload search queries, app lists, or launch history;
- include API keys, signing passwords, or analytics SDKs.

Magin OS **does**:

- call `LauncherApps` (the launcher-role API) and `RoleManager` (the Home role);
- open Android's own app-info / Home settings screens for privileged actions;
- store launch history locally (Room) solely to offer a truthful "recently
  opened from Home" row; that table is device-local by design;
- store personalization in DataStore, which Phase One does not auto-back up —
  layout transfer is an explicit local export (see ROADMAP).

---

## 6. Testing the registry

`app/src/test/.../LauncherStateTest.kt` covers:

- installed/missing honesty per entry;
- manual assignment precedence;
- debug match flags;
- dock/favorite resolution with vanished apps;
- deterministic drawer ordering and section letters.

Instrumented coverage on a real device is listed in `docs/TESTING.md`.
