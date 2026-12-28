# Changelog

All notable changes to **Papers** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2026-12-28

### Added & Redesigned
- **Ground-Up Material 3 Expressive Redesign**: Removed banner cards on Home, Settings top, and About for a calm, high-clarity interface.
- **2-Column Format Grid**: Larger tactile cards on Home for PDF, Word, Sheets, Slides, HTML, Text & MD, Images, and All files.
- **Signature Lime Sliding Pill Navbar**: M3 Expressive floating bottom bar with spring-animated lime active indicator and icon scale bounce.
- **Expandable Changelog Bottom Sheet**: Replaced the popup dialog with a draggable `ModalBottomSheet` inside Settings.
- **Modern Settings Controls**: Visual Theme preview tiles (`Auto`, `Light`, `Dark`, `Black`), live typeface preview cards, pill `FilterChip` selectors, and expressive icon badges.

### Fixed
- **OS Splash Logo Colors**: Replaced static `@android:color/system_accent*` colors in `ic_splash_icon.xml` (light and night) with Signature Lime logo colors.

## [1.1.0] - 2026-12-28

### Added
- **Signature Lime Theme & Black Mode**: Default Signature Lime palette (`useDynamicColors = false`) with `System`, `Light`, `Dark`, and pure `Black` (AMOLED) modes. Users can enable Dynamic Colors in Settings.
- **Bundled Offline Fonts**: Local TTF files in `app/src/main/res/font/` for `Google Sans Flex Rounded` (default), `Plus Jakarta Sans`, `Inter`, and `JetBrains Mono`, plus a `System Font` option.
- **XLSX & PPTX Renderers**: Offline single-pass parsers and renderers for Excel spreadsheets (`.xlsx`/`.xls`) and PowerPoint slides (`.pptx`/`.ppt`).
- **Sandboxed HTML WebView**: Renders `.html`/`.htm` files as web pages with JavaScript, file access, content access, and network loading disabled.
- **Reader-First Viewer & Quick Editing**: Documents open in Reader mode first with an **Extract Images** button, live **Quick Text Editor** (`Save Copy`), **Page Markup** (Pen, Highlighter, Text Notes), and page reorder/remove actions.
- **In-App Changelog**: Tap **What's New** in Settings to view release history inside the app.
- **One-Command Dependency Update**: Added `scripts/update-deps.ps1` and `scripts/update-deps.sh`.
- **Easy Version Management & APK-Only Guardrail**: Centralized version constants in `app/build.gradle.kts`, enabled R8 minification/shrinking for release APKs, and blocked AAB `bundle*` tasks.

### Fixed & Improved
- **Security**: Added `SafeZipHelper` with entry count limits, size caps, Zip Slip checks, and XXE protection for DOCX, XLSX, and PPTX.
- **Security**: Sanitized export subfolder names in `ImageExporter.kt` to block path traversal (`../`).
- **Performance**: Converted `DocxPageRenderer` to single-pass ZIP reading instead of reading the archive twice.
- **Performance**: Removed the 35-color `animateColorScheme` loop in `Theme.kt`.
- **Design**: Updated launcher icon, Android 12+ splash themes, Compose splash screen, and animated `assets/papers-hero.svg` (removed version badge).

## [1.0.0] - 2026-11-30

### Added
- **Multi-Format Document Engine**: Native offline rendering for PDF (`PdfRenderer`), Word (`.docx`/`.doc` OpenXML parser), Text/Markdown/CSV/JSON/XML/Log, HTML, and raster images (`PNG`, `JPEG`, `WEBP`, `BMP`, `GIF`).
- **High-DPI Page Exporter**: Select individual or all pages, rotate in 90° increments, scale (`100%`, `75%`, `50%`), apply grayscale filtering, and export to `Pictures/Papers/` at 150, 200, or 300 DPI in `PNG`, `JPEG`, or `WEBP`.
- **Material 3 Expressive UI**: Dynamic color (Android 12+ Monet) with four tonal fallback palettes (*Indigo Violet*, *Ocean Teal*, *Forest Emerald*, *Terracotta Coral*), spring motion physics, and emphasized typography.
- **Adaptive Navigation3 Shell**: Floating pill bottom navigation bar on compact screens and `NavigationRail` on foldables/tablets (`>= 600.dp`).
- **Paper & Reading Presets**: Configurable paper themes (*Crisp White*, *Warm Sepia*, *Dark Paper*) and text sizing (`10–22 sp`) for text and HTML documents.
- **Recent Documents & Exports Gallery**: Pinned/searchable recent document history and a `MediaStore`-backed Exports gallery with fullscreen zoom preview, sharing via `FileProvider`, and deletion.
- **Privacy-First Architecture**: Zero declared Android permissions (`0 <uses-permission>` entries), 100% on-device processing, and reproducible APK/AAB metadata configuration (`dependenciesInfo.includeInApk = false`).
