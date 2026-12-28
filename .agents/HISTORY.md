# Papers Agent History

## 2026-12-28 — v1.1.0 Release Polish
- Configured easy version management (`appVersionMajor`, `appVersionMinor`, `appVersionPatch`) in `app/build.gradle.kts`.
- Enabled R8 minification and resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`) for release APKs.
- Blocked AAB `bundle*` tasks to enforce APK-only releases.
- Added one-command update scripts: `scripts/update-deps.ps1` and `scripts/update-deps.sh`.
- Downloaded and bundled offline TTF fonts in `app/src/main/res/font/`: `google_sans_flex_rounded_*`, `plus_jakarta_sans_regular`, `inter_regular`, `jetbrains_mono_regular`.
- Implemented Signature Lime default theme with `SYSTEM`, `LIGHT`, `DARK`, and `BLACK` (AMOLED) modes.
- Removed 35-color `animateColorScheme` animation loop in `Theme.kt` for faster composition.
- Updated launcher icons, Android 12+ splash themes, Compose `SplashScreen`, `assets/icon.svg`, and animated `assets/papers-hero.svg` (removed version badge).
- Added `SafeZipHelper` for single-pass ZIP parsing, entry limits, size caps, and XXE protection.
- Fixed export subfolder path traversal risk in `ImageExporter.kt`.
- Added offline `XlsxPageRenderer`, `PptxPageRenderer`, and sandboxed `HtmlWebViewer`.
- Made viewer reader-first with an **Extract Images** toggle, **QuickTextEditorDialog** (`Save Copy`), **PageMarkupDialog** (Pen, Highlighter, Note), and page reorder/remove methods.
- Added in-app `ChangelogDialog` (`What's New` in Settings) and Font Family selector.
