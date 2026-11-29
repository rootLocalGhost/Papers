# Papers Architecture & Technical Design

This document details the architectural layout, rendering pipeline, storage mechanisms, theming system, and design patterns used in **Papers**.

---

## 🏗️ Directory & Package Structure

```
app/src/main/java/com/example/papers/
├── MainActivity.kt                  # Single Activity with edge-to-edge window configuration & Intent handling
├── Navigation.kt                    # Navigation3 display, backstack manager & adaptive tab/rail shell
├── NavigationKeys.kt                # Serializable NavKey route definitions (SplashKey, HomeKey, SettingsKey, ViewerKey)
│
├── model/                           # Domain Data Models & Core Enums
│   ├── AppSettings.kt               # App preferences data model, ThemeMode, AccentPalette, ViewerLayout
│   └── DocumentModels.kt            # DocumentInfo, PageItem, ConversionSettings, RecentDoc, ExportedImageItem
│
├── engine/                          # Document Processing & Page Rendering Engines
│   ├── DocumentEngine.kt            # Unified document engine controller & MIME/extension detection
│   ├── PdfPageRenderer.kt           # Native Android PdfRenderer wrapper
│   ├── DocxPageRenderer.kt          # OpenXML zip parsing & page composition engine
│   ├── TextPageRenderer.kt          # Text / Markdown / Code / HTML document renderer
│   ├── ImagePageRenderer.kt         # Raster image canvas renderer
│   └── ThumbnailCache.kt            # High-performance LRU memory cache for page thumbnails
│
├── storage/                         # Local Storage & Persistence Layer
│   ├── ImageExporter.kt             # High-DPI MediaStore export worker, FileProvider share & gallery scanner
│   ├── SettingsStore.kt             # SharedPreferences wrapper with StateFlow exposure
│   └── RecentDocumentsStore.kt      # JSON-backed history store for recent documents
│
├── theme/                           # Material 3 Expressive Design System
│   ├── Color.kt                     # Expressive M3 tonal palettes (Indigo, Teal, Emerald, Coral)
│   ├── Type.kt                      # Baseline Typography & EmphasizedTypography scales
│   ├── ExpressiveShapes.kt          # M3 Expressive container, card & cookie shapes
│   ├── ExpressiveMotion.kt          # Spatial & effects spring motion specs + reduced motion fallback
│   └── Theme.kt                     # PapersTheme composable wrapper with animated colors & dynamic color
│
└── ui/                              # UI Layer (Jetpack Compose)
    ├── components/                  # Reusable Compose components
    │   ├── DynamicAppIcon.kt        # Animated vector stacked-papers brand icon
    │   ├── ExpressiveToolbar.kt     # Floating expressive action toolbar
    │   ├── PageCard.kt              # Document page grid/list item card
    │   ├── SettingsBottomSheet.kt   # Conversion settings modal bottom sheet
    │   └── ZoomableImagePreview.kt  # Fullscreen pinch-to-zoom page preview dialog
    ├── home/                        # Home Screen (Recent docs, search, type filter chips, SAF picker)
    │   ├── HomeScreen.kt
    │   └── HomeScreenViewModel.kt
    ├── viewer/                      # Document Viewer Screen (Grid/List, page rotation, export trigger)
    │   ├── DocumentViewerScreen.kt
    │   └── DocumentViewerViewModel.kt
    ├── exports/                     # Recent Exports Screen (MediaStore image browser)
    │   ├── ExportsScreen.kt
    │   └── ExportsViewModel.kt
    ├── settings/                    # Settings Screen (Theming, export/viewer defaults, cache & history clear)
    │   ├── SettingsScreen.kt
    │   └── SettingsViewModel.kt
    └── splash/                      # Expressive Animated Splash Screen
        └── SplashScreen.kt
```

---

## 🔄 State & Data Flow (Unidirectional UDF Pattern)

Papers strictly implements **Unidirectional Data Flow (UDF)** using Kotlin `StateFlow` and Compose `collectAsStateWithLifecycle`:

```mermaid
flowchart TD
    UI[Jetpack Compose UI Screens] -->|User Actions / Intents| VM[AndroidViewModel]
    VM -->|Execute Work| Engine[DocumentEngine / Storage Stores]
    Engine -->|Update State| VM
    VM -->|Expose StateFlow| UI
```

### Navigation & Adaptive Layout Shell
- **`Navigation3`**: Uses `rememberNavBackStack` and `entryProvider` from `androidx.navigation3` with serializable `NavKey` destinations (`SplashKey`, `HomeKey`, `SettingsKey`, `ViewerKey`).
- **Top-Level Navigation Shell**: `MainTabShell` manages top-level tabs (`DOCUMENTS`, `EXPORTS`, `SETTINGS`). On compact screens (`< 600.dp`), a floating pill bottom bar (`FloatingBottomNavigationBar`) is displayed. On foldables and tablets (`>= 600.dp`), a `NavigationRail` is automatically rendered.

---

## 📄 Rendering Engine Architecture (`DocumentEngine`)

`DocumentEngine` acts as a unified facade routing documents to format-specific page renderers:

```mermaid
flowchart LR
    Uri[Document Content Uri] --> Engine[DocumentEngine]
    Engine -->|PDF| Pdf[PdfPageRenderer]
    Engine -->|DOCX / DOC| Docx[DocxPageRenderer]
    Engine -->|TXT / MD / JSON / CSV / XML| Text[TextPageRenderer]
    Engine -->|HTML / HTM| Html[TextPageRenderer - HTML Mode]
    Engine -->|PNG / JPG / WEBP / BMP / GIF| Img[ImagePageRenderer]

    Pdf --> ThumbCache[ThumbnailCache LRU]
    Docx --> ThumbCache
    Text --> ThumbCache
    Html --> ThumbCache
    Img --> ThumbCache
```

1. **PDF Renderer (`PdfPageRenderer`)**: Uses native Android `android.graphics.pdf.PdfRenderer` via `ParcelFileDescriptor`.
2. **DOCX Renderer (`DocxPageRenderer`)**: Parses OpenXML ZIP structures (`word/document.xml`), extracts text paragraphs and formatting, and calculates dynamic page splits based on virtual page heights.
3. **Text Renderer (`TextPageRenderer`)**: Handles plain text, markdown, CSV, JSON, XML, log, and HTML formatting, rendering text onto a virtual canvas with configurable paper backgrounds (`Crisp White`, `Warm Sepia`, `Dark Paper`) and font sizes (`10–22 sp`).
4. **Image Renderer (`ImagePageRenderer`)**: Decodes local bitmap images and scales them cleanly to target DPI bounds.
5. **Thumbnail Cache (`ThumbnailCache`)**: Memory-managed `LruCache<String, Bitmap>` (1/6th of max JVM heap, minimum 1024 KB) holding rendered thumbnails with automatic bitmap recycling on eviction.

---

## 💾 Storage & Persistence Layer

- **`SettingsStore`**: Persistent application preferences saved in `SharedPreferences` (`"papers_settings_prefs"`), exposed reactively as a `StateFlow<AppSettings>`.
- **`RecentDocumentsStore`**: Manages up to 25 recent document history entries serialized as JSON in `SharedPreferences` (`"recent_docs_prefs"`), supporting pin-to-top and removal.
- **`ImageExporter`**: Renders selected document pages into Bitmaps at requested DPI resolutions (150, 200, 300 DPI) with optional rotation, downscaling, and grayscale filtering, and saves them into public media storage (`Pictures/Papers/`) via `MediaStore.Images.Media`.

---

## 🎨 Theming & Expressive Motion Pipeline

- **Material 3 Expressive**: Configured via `PapersTheme` in `Theme.kt` with animated `ColorScheme` transitions.
- **Dynamic Color**: Leverages Monet dynamic colors on Android 12+ (API 31+) with fallback to four curated accent palettes (*Indigo Violet*, *Ocean Teal*, *Forest Emerald*, *Terracotta Coral*).
- **Expressive Motion Specs**: `ExpressiveMotion` defines spatial springs (`dampingRatio = 0.6f–0.8f`, `stiffness = 200f–800f`) for scale/position/bounds and critically damped effects springs (`dampingRatio = 1.0f`) for color/opacity.
- **Accessibility & Reduced Motion**: Automatically switches spatial springs to `snap()` when `AppSettings.reducedMotion` is enabled.
