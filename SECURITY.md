# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.0.x   | :white_check_mark: |

## Security & Privacy Architecture

Papers is built as an offline-only, local-first Android application:

- **Zero Network Permissions**: `AndroidManifest.xml` declares no `INTERNET` or network state permissions.
- **Scoped Storage & SAF**: Documents are opened through Android Storage Access Framework (`content://` URIs) and exported via `MediaStore.Images.Media` to `Pictures/Papers/`.
- **Secure Sharing**: Temporary exported pages are shared strictly through `androidx.core.content.FileProvider` (`android:exported="false"`) with scoped read grants.

## Reporting a Vulnerability

If you discover a security issue (for example, malformed PDF/DOCX/XML parsing crashes, path traversal in file naming, or URI/Intent handling vulnerabilities):

1. **Do not** open a public GitHub issue with exploit details.
2. Report the issue privately via GitHub Security Advisories (**Security -> Advisories -> Report a vulnerability**) or contact the maintainer privately.
3. Please include:
   - App version (`versionName` / `versionCode`) and Android version.
   - Steps to reproduce or a minimal proof-of-concept file.
   - Expected vs. actual behavior.

We aim to acknowledge reports within 72 hours and provide a fix or mitigation plan as soon as verified.
