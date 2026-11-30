# Changelog

All notable changes to **Papers** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-11-30

### Added
- **Multi-Format Document Engine**: Native offline rendering for PDF (`PdfRenderer`), Word (`.docx`/`.doc` OpenXML parser), Text/Markdown/CSV/JSON/XML/Log, HTML, and raster images (`PNG`, `JPEG`, `WEBP`, `BMP`, `GIF`).
- **High-DPI Page Exporter**: Select individual or all pages, rotate in 90° increments, scale (`100%`, `75%`, `50%`), apply grayscale filtering, and export to `Pictures/Papers/` at 150, 200, or 300 DPI in `PNG`, `JPEG`, or `WEBP`.
- **Material 3 Expressive UI**: Dynamic color (Android 12+ Monet) with four tonal fallback palettes (*Indigo Violet*, *Ocean Teal*, *Forest Emerald*, *Terracotta Coral*), spring motion physics, and emphasized typography.
- **Adaptive Navigation3 Shell**: Floating pill bottom navigation bar on compact screens and `NavigationRail` on foldables/tablets (`>= 600.dp`).
- **Paper & Reading Presets**: Configurable paper themes (*Crisp White*, *Warm Sepia*, *Dark Paper*) and text sizing (`10–22 sp`) for text and HTML documents.
- **Recent Documents & Exports Gallery**: Pinned/searchable recent document history and a `MediaStore`-backed Exports gallery with fullscreen zoom preview, sharing via `FileProvider`, and deletion.
- **Privacy-First Architecture**: Zero declared Android permissions (`0 <uses-permission>` entries), 100% on-device processing, and reproducible APK/AAB metadata configuration (`dependenciesInfo.includeInApk = false`).
