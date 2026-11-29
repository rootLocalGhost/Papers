# Privacy & Security Model

This document outlines the privacy guarantees, security architecture, and manifest permission audit for **Papers**.

---

## 🔒 Offline & Local-First Privacy Guarantees

### 1. Zero Network Access
- Papers declares **zero network permissions** (`android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are absent from `AndroidManifest.xml`).
- The application cannot open network sockets, contact remote servers, or upload document contents or metadata under any circumstances.

### 2. 100% Local On-Device Processing
- All document parsing (PDF rendering, Word OpenXML processing, text/HTML canvas pagination, raster image decoding) executes locally in-process on the device.
- Temporary page thumbnails are kept strictly in an isolated in-memory `LruCache` (`ThumbnailCache`) and are automatically recycled when evicted or cleared.

### 3. Zero Analytics / Telemetry
- Papers contains no third-party analytics SDKs, crash reporting trackers, advertising libraries, or remote configuration services.

---

## 🛡️ File Access & Scoped Storage

### 1. Storage Access Framework (SAF)
- Papers opens user documents via Android's native Storage Access Framework (`ActivityResultContracts.OpenDocument`) and incoming `ACTION_VIEW` / `ACTION_SEND` `content://` URIs.
- It does not declare or request `READ_EXTERNAL_STORAGE` or `MANAGE_EXTERNAL_STORAGE`.

### 2. Scoped MediaStore Integration
- Exported page images are written to `Pictures/Papers/` via Android's `MediaStore.Images.Media` API (`IS_PENDING` atomic writes on Android 10+ / API 29+, `minSdk = 29`).
- Because `minSdk = 29` and Papers queries and manages its own exported media under `Pictures/Papers/`, it operates cleanly without `READ_MEDIA_IMAGES` or legacy storage permissions.

### 3. Secure Sharing via FileProvider
- When sharing pages directly from the viewer, Papers writes temporary images to its private `cacheDir/shared_images/` directory and issues scoped `content://` URIs through `androidx.core.content.FileProvider` (`android:exported="false"`, `FLAG_GRANT_READ_URI_PERMISSION`).

---

## 📋 Comprehensive Manifest & Permission Audit

| Permission / Component | Declared in Manifest | Purpose | Risk Assessment |
| :--- | :--- | :--- | :--- |
| `android.permission.INTERNET` | ❌ NO | None | Zero risk of network data exfiltration. |
| `READ_EXTERNAL_STORAGE` / `MANAGE_EXTERNAL_STORAGE` | ❌ NO | None | Zero broad filesystem access; SAF grants per-file URI access only. |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VISUAL_USER_SELECTED` | ❌ NO | None | Scoped `MediaStore` access handles app-exported items without media permissions. |
| `FileProvider` (`${applicationId}.fileprovider`) | ✅ YES (`exported="false"`) | Secure temporary URI sharing via `ACTION_SEND` / `ACTION_SEND_MULTIPLE`. | Low risk (`exported="false"`, temporary `grantUriPermissions="true"`). |
| `MainActivity` (`ACTION_VIEW`, `ACTION_SEND`) | ✅ YES (`exported="true"`) | Opens or receives supported documents/images selected by the user. | Standard Android intent entrypoint; input streams parsed defensively in-process. |

> [!NOTE]
> `app/build.gradle.kts` sets `dependenciesInfo.includeInApk = false` and `dependenciesInfo.includeInBundle = false` so Google-encrypted dependency metadata blocks are omitted from release packages for clean, verifiable open-source builds.
