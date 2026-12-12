# CI notes

- `android.yml` is the only workflow and requires only `contents: read`.
- It runs unit tests, lint, assembles a debug APK, then **verifies the APK**:
  application id, debug signature, `MaginHomeActivity` presence and the
  `android.intent.category.HOME` declaration in the merged manifest.
- Debug APKs are uploaded as the `maginos-debug-apk` artifact for 14 days and are
  never committed to the repository.
- No signing secrets exist in this workflow; release signing is deliberately
  out of scope for Phase One automation.
