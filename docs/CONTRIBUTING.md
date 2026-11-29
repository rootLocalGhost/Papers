# Contributing Guidelines

Thank you for contributing to **Papers**! We welcome bug fixes, documentation improvements, feature additions, and performance enhancements.

---

## 🌿 Branch & Pull Request Workflow

1. **Fork & Clone** the repository:
   ```bash
   git clone <repository-url>
   cd Papers
   ```
2. **Create a Feature Branch**:
   ```bash
   git checkout -b feat/your-feature-name
   # or for bug fixes:
   git checkout -b fix/your-bug-fix
   ```
3. **Commit Changes using Conventional Commits**:
   - `feat: add PDF thumbnail pinch preview`
   - `fix: resolve page offset calculation in DocxPageRenderer`
   - `docs: update ARCHITECTURE.md diagram`
   - `test: add unit test for SettingsStore defaults`
4. **Run Local Verification**:
   Make sure all unit tests, Android Lint checks, and the debug APK compile before opening a PR:
   ```bash
   ./gradlew test
   ./gradlew lintDebug
   ./gradlew assembleDebug
   ```
5. **Submit a Pull Request**:
   - Fill out the PR template in `.github/PULL_REQUEST_TEMPLATE.md`.
   - Ensure CI checks pass.

---

## ✅ Pre-PR Verification Checklist

- [ ] All unit tests pass (`./gradlew test`).
- [ ] Android Lint passes (`./gradlew lintDebug`).
- [ ] Debug APK builds without errors (`./gradlew assembleDebug`).
- [ ] Code follows Kotlin style guidelines and Material 3 Expressive guidelines.
- [ ] Zero network permissions or remote analytics introduced.
