# Magin OS — Development Roadmap

Phase One is **not** the whole ecosystem. It is a foundation: an exceptionally
crafted, reliable, beautiful, functional Android launcher. Later phases build on
this contract without breaking Phase One installs.

---

## Phase One — Foundation & Visual Identity *(this delivery)*

**Scope**

- Kotlin + Jetpack Compose project, real Gradle wrapper, minSdk 26, compileSdk 35.
- Native HOME activity with separate `MAIN/HOME/DEFAULT` and `MAIN/LAUNCHER`
  filters, RoleManager request flow (API 29+) and system Home settings fallback.
- GENESIS visual identity: original wallpaper and dimensional artwork, bespoke
  Magin icon family, Genesis Core brand object, materials & type system.
- Working clock / date, favorites, editable dock, real launching, local search,
  swipe-up drawer, long-press sheets, persistent preferences.
- Real app discovery via `LauncherApps` with install/update/remove callbacks and
  package-visibility-friendly manifest; no broad installed-app permission.
- Magin ecosystem collection with installed / missing / future / manual-link states.
- Performance: bounded icon decoding at display size, one bounded local recents
  table, no continuous rendering, reduced-motion support.
- GitHub Actions: unit tests → lint → debug APK → APK contract verification.

**Explicitly out of scope in Phase One**

- Spaces (multiple independent home canvases).
- Widgets host surface.
- Notification badges / dots (no legitimate data source).
- Ask Magin network integration (entry point reserved, disabled by default).
- Tablet / foldable-specific layouts beyond responsive Compose basics.
- Release signing, Play publishing, AAB distribution.

**Known gaps tracked at the end of Phase One**

- `OpenCity-Magin` and `Magin Links` ship interim vector marks; their dimensional
  renders land in Phase Two.
- Instrumented tests exist but are not wired into CI (needs an emulator matrix).
- `scripts/check.sh` is the local pre-flight; CI is the source of truth.

---

## Phase Two — Depth

1. **Notification dots** with a user-granted Notification Listener — strictly
   opt-in, clearly explained, with a one-tap revoke that drops all derived state.
2. **Spaces** — independent canvases (Work, Focus, Personal) with per-space dock
   intent and fast switching from the Core.
3. **Widget host** — standard `AppWidgetHost` with a restrained GENESIS frame.
4. **Icon shape & label options** — user choice, never silently overridden.
5. **Ask Magin** — explicit user-configured endpoint, nothing sent automatically,
   per-query preview of the exact payload.
6. **Deep-link capability manifest** so ecosystem apps can expose actions to Home.
7. **Magin Links** and **OpenCity-Magin** artwork + registry promotion.

## Phase Three — Ambient

- Sky/weather layer rendered on demand (no always-on animation).
- Focus modes with honest, user-defined schedules.
- Backup/restore of the personalization document (local file export).
- Accessibility audit with TalkBack and Switch Access on device.

## Phase Four — Ecosystem

- Cross-app hand-off contracts (Ask → app, app → Home panel).
- Optional shared memory surface with a permissioned contract (**no** silent data
  access; requires explicit review).
- Tablet/foldable layouts, desktop-mode windowing checks.

---

## Engineering guardrails carried forward

- No Accessibility / Device Admin / Usage Access / root to deliver core launcher
  behavior.
- No fake badges, fake activity, fake installs, or invented usage statistics.
- No secrets in the repository. Signing material lives outside source control.
- Every new surface ships with tests and a docs update in the same change.
- Performance budget: cold Home to interactive ≤ 700ms on a 4GB mid-range device;
  search keystroke to results ≤ 50ms for 400 apps.
