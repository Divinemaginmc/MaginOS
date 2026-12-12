# CI notes

- `android.yml` is the only workflow and requires only `contents: read`.
- It runs unit tests, **lint (treating lint errors as build failures)**, then
  assembles a debug APK and **verifies the APK itself**:
  - `applicationId` is `io.github.divinemaginmc.maginos`
  - the APK is signed (debug certificate)
  - `MaginHomeActivity` is present in the merged manifest
  - the manifest declares `android.intent.category.HOME` **and**
    `android.intent.category.LAUNCHER` (so the app can still be opened as an
    ordinary app for a trial run)
  - no `QUERY_ALL_PACKAGES`, `PACKAGE_USAGE_STATS` or accessibility permission
    is present
- Debug APKs are uploaded as the `maginos-debug-apk` artifact for 14 days and are
  never committed to the repository.
- No signing secrets exist in this workflow; release signing is deliberately
  out of scope for Phase One automation (see `docs/DEVELOPMENT.md`).

## Verified run

The `Magin OS — Validate & Build` workflow has run green on
`arena/e46aa8de-maginos`: unit tests, lint (0 errors, 0 warnings), debug
assembly and the APK contract check all pass, and the resulting
`app-debug.apk` (~11 MB, debug variant) declares exactly one permission — the
auto-generated `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
