# Agent Guide for Papers

Use ASD-STE100 Simplified Technical English in chat and code comments.

## Project Summary
- **Platform**: Android (Kotlin + Jetpack Compose + Material 3 Expressive).
- **Min SDK**: 29 (Android 10). **Compile/Target SDK**: 36.
- **Privacy**: 100% offline. Zero `<uses-permission>` entries in `AndroidManifest.xml`.
- **Theme**: Signature Lime default (`useDynamicColors = false`). Modes: `SYSTEM`, `LIGHT`, `DARK`, `BLACK`.
- **Fonts**: Bundled offline in `app/src/main/res/font/`. Default is `Google Sans Flex Rounded`. Users can switch to `Plus Jakarta Sans & Inter` (with `JetBrains Mono`) or `System Font`.

## Build & Verify Commands
On Windows PowerShell (uses Android Studio JBR if `JAVA_HOME` is unset):
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat test lintDebug assembleRelease --no-daemon
```
- **Release artifact**: Build APK only (`assembleRelease`). Never run `bundleRelease` (AAB is blocked in `app/build.gradle.kts`).
- **One-command update**: `.\scripts\update-deps.ps1` (Windows) or `./scripts/update-deps.sh` (macOS/Linux).

## Security Rules
- Always use `SafeZipHelper` for ZIP-based Office formats (`DOCX`, `XLSX`, `PPTX`).
- Always sanitize user folder paths with `SafeZipHelper.sanitizeSubfolderPath`.
- Keep `HtmlWebViewer` sandboxed (`javaScriptEnabled = false`, `allowFileAccess = false`, `blockNetworkLoads = true`).
