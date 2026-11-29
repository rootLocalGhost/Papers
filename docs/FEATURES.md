# Papers Feature Guide & User Manual

This document provides a detailed walkthrough of all features in **Papers**.

---

## 📚 1. Document Import & Viewer

### Multi-Format Document Support
Papers natively reads and parses a wide range of document types:
- **PDF Documents** (`.pdf`): Multi-page rendering via native Android `PdfRenderer`.
- **Microsoft Word** (`.docx`, `.doc`): OpenXML structure parser for headings, lists, and paragraphs.
- **Plain Text & Markdown** (`.txt`, `.md`, `.markdown`): Paginated text rendering with configurable paper background styles and font sizing.
- **Structured Code & Data** (`.json`, `.csv`, `.xml`, `.log`): Clean paginated text rendering.
- **Web Pages** (`.html`, `.htm`): Formatted HTML document text rendering.
- **Images** (`.png`, `.jpg`, `.jpeg`, `.webp`, `.bmp`, `.gif`): Converts raster images into inspectable and exportable page cards.

### Document Open Workflows
- **Storage Access Framework (SAF)**: Tap **Open Document** on the Home tab to pick any file from internal storage, SD card, or installed document providers.
- **Intent Integration (`ACTION_VIEW`)**: Tap any supported document in system file managers and select **Papers** to open directly.
- **Share Target (`ACTION_SEND`)**: Receive documents or images shared from other Android apps.

---

## 🖼️ 2. High-DPI Page Exporter

### Page Selection & Control
- **Individual Page Selection**: Tap page cards/checkboxes to toggle export selection for specific pages.
- **Select All / Deselect All**: One-tap selection controls in the viewer toolbar.
- **Page Rotation**: Rotate individual pages in 90° increments prior to export.
- **Zoom & Preview**: Tap to open a fullscreen pinch-to-zoom and pan preview before exporting.
- **Grid / List Layout**: Toggle between multi-column Grid view and single-column List view.

### Export Customization Settings
- **Image Format**:
  - `PNG` (Lossless, default)
  - `JPEG` (Compressed, configurable quality 50%–100%)
  - `WEBP` (Modern efficient format)
- **Quality / DPI Resolution**:
  - `Standard`: 150 DPI (`1.5x` scale factor)
  - `High`: 200 DPI (`2.0x` scale factor)
  - `Ultra HD`: 300 DPI (`3.0x` scale factor)
- **Scale Percentage**: Export at `100%`, `75%`, or `50%` dimensions.
- **Color Filter**: Toggle **Grayscale** mode to convert full-color document pages into grayscale images.
- **Page Number Padding**: Zero-pad page numbers in output filenames (`doc_p001.png`, `doc_p002.png` vs `doc_page_1.png`).
- **Custom Subfolder**: Export directly into a custom subfolder inside `Pictures/Papers/<Subfolder>/`.
- **Direct Share**: Share selected rendered pages immediately via `FileProvider` without saving permanently to public storage.

---

## 🎨 3. Material 3 Expressive UI & Appearance

### Adaptive Layout Shell
- **Phones (`< 600.dp`)**: Floating pill bottom navigation bar with spring-animated active pill indicator.
- **Foldables & Tablets (`>= 600.dp`)**: Vertical `NavigationRail` utilizing side screen real estate.

### Appearance Presets
- **Theme Modes**: System Default, Light Mode, Dark Mode.
- **Dynamic Color**: Monet wallpaper-based colors on Android 12+ (API 31+).
- **Accent Palettes**: Indigo Violet (default), Ocean Teal, Forest Emerald, Terracotta Coral.
- **Paper Presets** (for Text & HTML documents):
  - *Crisp White* (`#FFFFFF`): Clean white paper background with dark text.
  - *Warm Sepia* (`#FBF3E4`): Eye-friendly cream paper with warm brown text.
  - *Dark Paper* (`#1A1B1E`): Dark paper background for low-light reading.
- **Text Font Size**: Adjustable base text size (`10 sp` to `22 sp`).

---

## ♿ 4. Motion, Viewer Defaults & History

- **Reduced Motion**: Replaces spatial spring animations with instant transitions for motion sensitivity.
- **Haptic Feedback**: Toggle subtle tactile feedback on navigation and selection actions.
- **Animated Splash Screen**: Optional expressive splash screen featuring fanning stacked paper sheets (`DynamicAppIcon`).
- **Default Viewer Preferences**: Configure default Grid/List layout and whether all pages are auto-selected on open.
- **Recent Documents Store**: Remembers up to 25 recently opened documents with open timestamps, page counts, search, type filtering, and pin-to-top support.
- **Exports Gallery**: Browse, fullscreen preview, share, and delete images exported to `Pictures/Papers/` directly from the Exports tab.
- **Cache & History Controls**: Clear the in-memory LRU thumbnail cache, clear recent document history, or reset all settings to factory defaults from Settings.
