# Build & Release Guide

This document covers local development setup, release builds, signing configuration, CI/CD pipelines, and Orion Store / GitHub Releases packaging for **Papers**.

---

## 🛠️ Local Development & Build Setup

### System Requirements
- **JDK**: Version 17 (Java 17 toolchain configured in `app/build.gradle.kts`)
- **Android SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 29`
- **Build System**: Gradle `9.9.2` / Android Gradle Plugin `9.5.3`

### Command-Line Compilation

```bash
# Clean build artifacts
./gradlew clean

# Run unit tests
./gradlew test

# Run Android Lint checks
./gradlew lintDebug

# Build Debug APK
./gradlew assembleDebug

# Output location:
# app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔑 Release Signing Configuration

`app/build.gradle.kts` automatically configures the `release` signing config when all four signing environment variables are present, and safely falls back to an unsigned release build when they are omitted.

### Environment Variables
Configure the following environment variables before invoking `./gradlew assembleRelease` or `./gradlew bundleRelease`:

```bash
export KEYSTORE_FILE="/path/to/release.keystore"
export KEYSTORE_PASSWORD="your_keystore_password"
export KEY_ALIAS="your_key_alias"
export KEY_PASSWORD="your_key_password"
```

### Building Release Artifacts

```bash
# Build Release APK
./gradlew assembleRelease

# Build Release Android App Bundle (AAB)
./gradlew bundleRelease
```

---

## 🤖 CI/CD Workflows (`.github/workflows/`)

- **[CI Workflow](../.github/workflows/ci.yml)**: Runs on pushes and pull requests to `main`, executing unit tests (`./gradlew test`), lint (`./gradlew lintDebug`), and debug APK build verification (`./gradlew assembleDebug`), uploading test/lint reports and the debug APK.
- **[Release Workflow](../.github/workflows/release.yml)**: Triggers on `v*` tags (e.g. `v1.0.0`). Validates optional signing secrets (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`), decodes the keystore to a temporary file that is always cleaned up after the build, builds release APK & AAB artifacts, generates `SHA256SUMS.txt`, and publishes a GitHub Release.

---

## 🚀 Orion Store & Fastlane Packaging

Papers includes Fastlane metadata in `fastlane/metadata/android/en-US/`:

```
fastlane/metadata/android/en-US/
├── title.txt                  # App store title
├── short_description.txt      # Short store summary
├── full_description.txt       # Detailed store description
└── changelogs/
    └── 1.txt                  # Version 1.0.0 (versionCode 1) changelog
```

### Reproducible Build Verification
In `app/build.gradle.kts`, `dependenciesInfo.includeInApk = false` and `dependenciesInfo.includeInBundle = false` are configured to omit non-deterministic encrypted dependency metadata blocks from release APKs and AABs.
