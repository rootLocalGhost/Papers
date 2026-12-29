<p align="center">
  <img src="assets/papers-hero.svg" alt="Papers - Modern Material 3 Document Viewer & Page Exporter Hero Banner" width="100%" />
</p>

<p align="center">
  <a href="CHANGELOG.md"><img src="https://img.shields.io/badge/version-v2.0.0-B8F229?style=for-the-badge&logo=android&logoColor=141F0D" alt="Version 2.0.0"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-PolyForm%20Noncommercial%201.0.0-3B6300?style=for-the-badge&logo=open-source-initiative&logoColor=white" alt="License PolyForm Noncommercial 1.0.0"></a>
  <a href="https://developer.android.com/about/versions/10"><img src="https://img.shields.io/badge/platform-Android%2010%2B%20(API%2029--36)-141F0D?style=for-the-badge&logo=android&logoColor=C3FF38" alt="Android Platform"></a>
  <a href=".github/workflows/ci.yml"><img src="https://img.shields.io/badge/CI-Gradle%20%26%20Lint-1E7E34?style=for-the-badge&logo=github-actions&logoColor=white" alt="CI Status"></a>
  <a href="docs/PRIVACY_AND_SECURITY.md"><img src="https://img.shields.io/badge/privacy-100%25%20offline%20%E2%80%A2%200%20permissions-253614?style=for-the-badge&logo=shield&logoColor=C3FF38" alt="Privacy First"></a>
</p>

---

## 📄 About Papers

**Papers** is a modern, privacy-first, local document viewer and high-DPI page-to-image converter built with **Jetpack Compose** and **Material 3 Expressive UI** for Android.

It enables fast, fluid reading and page extraction from **PDF**, **Microsoft Word (.docx)**, **Plain Text / Markdown**, **HTML**, and **Images**. Users can select specific pages, apply custom rotations, scale percentages, or grayscale filters, and export high-resolution images (up to 300 DPI) directly to device storage — completely offline with zero network permissions and zero telemetry.

---

## ✨ Key Features

- 📑 **Multi-Format Document Parsing**: Native rendering for PDF (`PdfRenderer`), Word (`DocxPageRenderer` OpenXML parser), Text/Markdown/CSV/JSON/XML/Log (`TextPageRenderer`), HTML, and Images (`ImagePageRenderer`).
- 🖼️ **High-DPI Page Exporter**: Export selected document pages as high-quality **PNG**, **JPEG**, or **WEBP** images at **150 DPI (Standard)**, **200 DPI (High)**, or **300 DPI (Ultra HD)** into `Pictures/Papers/`.
- 🎨 **Material 3 Expressive UI**: Dynamic color (Monet) theming, spring-driven motion physics, four curated accent palettes (*Indigo Violet*, *Ocean Teal*, *Forest Emerald*, *Terracotta Coral*), and a floating pill navigation bar.
- 📐 **Adaptive Multi-Pane Layouts**: Seamless transition between a floating pill bottom navigation bar on compact phones (`< 600.dp`) and a `NavigationRail` on foldables, tablets, and large screens (`>= 600.dp`).
- 🔤 **Paper & Typography Customization**: Built-in paper presets (*Crisp White*, *Warm Sepia*, *Dark Paper*) with adjustable text sizes (`10–22 sp`) and Light/Dark/System theme modes.
- 📌 **Recent Documents & Exports Browser**: Quick access to recently opened files with pin-to-top, search, and format filtering, plus a dedicated Exports gallery backed by `MediaStore` with share & delete actions.
- ♿ **Expressive Motion & Accessibility Controls**: Supports Reduced Motion mode, toggleable haptic feedback, optional animated splash screen, and LRU thumbnail cache management.
- 🔒 **100% Local Privacy**: Operates entirely on-device with **zero declared Android permissions** and scoped storage safety.

---

## 🎨 Design System & Visual Tokens

Papers adopts the **Material 3 Expressive** design specification for expressive shapes, fluid spring motions, and dynamic surface contrast.

| Token Category | Specification / Palette | Description |
| :--- | :--- | :--- |
| **Accent Palettes** | `Indigo Violet` (`#4F378B`, default) • `Ocean Teal` (`#006874`) • `Forest Emerald` (`#2B6B46`) • `Terracotta Coral` (`#9C4234`) | Android 12+ Monet dynamic color support with four curated light/dark M3 tonal fallback schemes. |
| **Paper Styles** | `Crisp White` (`#FFFFFF`) • `Warm Sepia` (`#FBF3E4`) • `Dark Paper` (`#1A1B1E`) | Customizable paper background & text contrast presets for text/HTML reading comfort. |
| **Motion Physics** | Spatial: `damping = 0.6f–0.8f, stiffness = 200f–800f` • Effects: `damping = 1.0f` | `ExpressiveMotion` spatial springs for fanning sheets & transitions, with snap fallback for Reduced Motion. |
| **Typography** | `Typography` + `EmphasizedTypography` (15 baseline + 15 emphasized styles) | Official Material 3 Expressive scale with emphasized Medium/Bold weights for key UI headers and pills. |
| **Shapes & Containers** | `ExpressiveShapes` • `LargeIncreased (20.dp)` • `ExtraLargeIncreased (32.dp)` • `CircleShape` • `ExpressiveCookieShape` | Rounded floating containers, pill chips, cookie icon containers, and morphing page cards. |

---

## 🔐 Android Manifest & Permission Audit

<details>
<summary><b>Click to expand Android Manifest &amp; Capabilities Audit (0 declared permissions)</b></summary>

<br />

Papers adheres strictly to privacy-by-design guidelines. `app/src/main/AndroidManifest.xml` declares **zero `<uses-permission>` entries**, relying entirely on Android's Storage Access Framework (SAF) and scoped `MediaStore` APIs.

| Permission / Component | Status / Config | Purpose & Scope |
| :--- | :--- | :--- |
| `android.permission.INTERNET` | Not Declared | Zero network connectivity; all rendering and exporting happens offline on-device. |
| Storage / Media Permissions | Not Declared | Uses SAF (`ACTION_OPEN_DOCUMENT`) for reading documents and scoped `MediaStore` (`Pictures/Papers/`) on Android 10+ (API 29+). |
| `FileProvider` | `exported="false"`, `grantUriPermissions="true"` | Securely shares exported images via temporary `content://` URIs without exposing raw file paths. |
| `ACTION_VIEW` | Intent Filter (`MainActivity`) | Opens PDF, DOCX/DOC, TXT, MD, HTML, CSV, JSON, XML, and image files from file managers. |
| `ACTION_SEND` | Intent Filter (`MainActivity`) | Accepts shared document or image streams directly from other Android apps. |

> [!NOTE]
> `dependenciesInfo.includeInApk = false` is enabled in `app/build.gradle.kts` to ensure clean, reproducible release APKs without embedded dependency metadata blocks.

</details>

---

## 🛠️ Architecture & Tech Stack

```
Papers (Android App)
├── com.example.papers
│   ├── MainActivity.kt               # Single Activity with Edge-to-Edge windowing & Intent handling
│   ├── Navigation.kt                 # Navigation3 stack display & adaptive tab/rail shell
│   ├── NavigationKeys.kt             # Serializable NavKey route definitions
│   ├── ui/
│   │   ├── home/                     # Home tab: Recent docs, search, type filters, SAF picker
│   │   ├── viewer/                   # Document Viewer: Grid/list, zoom, rotation, export sheet
│   │   ├── exports/                  # Recent Exports gallery & MediaStore browser
│   │   ├── settings/                 # Appearance, export defaults, viewer prefs, cache management
│   │   ├── splash/                   # Expressive animated splash screen with fanning paper sheets
│   │   └── components/               # Dynamic vector icon, toolbar, page card, export sheet, zoom dialog
│   ├── engine/
│   │   ├── DocumentEngine.kt         # Unified document router & MIME/extension detector
│   │   ├── PdfPageRenderer.kt        # Native Android PdfRenderer integration
│   │   ├── DocxPageRenderer.kt       # OpenXML zip & document.xml paragraph/page layout engine
│   │   ├── TextPageRenderer.kt       # Dynamic text/markdown/HTML canvas pagination renderer
│   │   ├── ImagePageRenderer.kt      # High-DPI raster image canvas renderer
│   │   └── ThumbnailCache.kt         # In-memory LRU bitmap thumbnail cache
│   ├── storage/
│   │   ├── ImageExporter.kt          # MediaStore high-DPI exporter, FileProvider share & query
│   │   ├── SettingsStore.kt          # SharedPreferences settings persistence StateFlow
│   │   └── RecentDocumentsStore.kt   # JSON-backed recent documents history store
│   ├── model/                        # Immutable domain data models & enums
│   └── theme/                        # M3 Expressive colors, typography, shapes, and motion specs
```

### Key Libraries & Dependencies
- **Kotlin**: `2.3.20`
- **Android SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 29` (Android 10+)
- **UI Framework**: `Jetpack Compose BOM 2026.03.01` with `Material 3`
- **Navigation**: `androidx.navigation3:navigation3-ui:1.0.1` & `navigation3-runtime`
- **Image Loading**: `io.coil-kt:coil-compose:2.6.0`
- **Concurrency**: `kotlinx-coroutines:1.10.2`

---

## 📱 Screenshots

<p align="center">
  <img src="assets/screenshots/home.png" alt="Papers Home Screen" width="24%" />
  <img src="assets/screenshots/export.png" alt="Papers Export Screen" width="24%" />
  <img src="assets/screenshots/settings.png" alt="Papers Settings Screen" width="24%" />
  <img src="assets/screenshots/working.png" alt="Papers Settings Screen" width="24%" />
</p>

---

## 🛠️ Build & Update Commands

```powershell
# Windows: Build release APK only (no AAB)
.\gradlew.bat test lintDebug assembleRelease

# Windows: Update Gradle wrapper and verify dependencies in one command
.\scripts\update-deps.ps1
```

```bash
# macOS / Linux: Update Gradle wrapper and verify dependencies in one command
./scripts/update-deps.sh
```

---

## 🚀 Building & Running Locally

### Prerequisites
- **JDK**: Version 17 (Java 17 toolchain configured in `app/build.gradle.kts`)
- **Android Studio**: Android Studio Meerkat / Narwhal or newer with Android SDK 36
- **Android Device / Emulator**: Running Android 10+ (API Level 29+)

### Build Commands

```bash
# Run unit tests
./gradlew test

# Run Android Lint checks
./gradlew lintDebug

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (uses KEYSTORE_* env vars if configured)
./gradlew assembleRelease
```

---

## 📚 Documentation

For complete developer guides and specifications, refer to the `docs/` directory:

- 🏗️ **[Architecture Guide](docs/ARCHITECTURE.md)** — Package breakdown, rendering pipelines, data flow, and caching strategy.
- ✨ **[Features Guide](docs/FEATURES.md)** — Deep dive into user-facing capabilities and export settings.
- 🔒 **[Privacy & Security](docs/PRIVACY_AND_SECURITY.md)** — Offline architecture, zero-permission audit, and security guarantees.
- 📦 **[Build & Release Guide](docs/BUILD_AND_RELEASE.md)** — CI/CD workflows, signing configuration, and Orion Store packaging.
- 🤝 **[Contributing Guidelines](docs/CONTRIBUTING.md)** — Pull request workflow, branch conventions, and quality checklists.

---

## 📄 Governance & License

This project is licensed under the terms of the **[PolyForm Noncommercial License 1.0.0](LICENSE)** (`PolyForm-Noncommercial-1.0.0`).

See [CHANGELOG.md](CHANGELOG.md) for version release notes and [SECURITY.md](SECURITY.md) for reporting vulnerabilities.
