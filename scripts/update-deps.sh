#!/usr/bin/env bash
# One-command dependency update script for macOS / Linux.
# Usage: ./scripts/update-deps.sh
set -euo pipefail

echo "==> 1. Updating Gradle wrapper to latest stable..."
./gradlew wrapper --gradle-version=latest --distribution-type=bin --no-daemon

echo "==> 2. Checking release classpath resolution..."
./gradlew :app:dependencies --configuration releaseRuntimeClasspath --no-daemon | grep -iE "FAILED|Could not find" || true

echo "==> 3. Verifying unit tests, lint, and release APK..."
./gradlew test lintDebug assembleRelease --no-daemon

echo ""
echo "Done! Review gradle/libs.versions.toml and gradle/wrapper/gradle-wrapper.properties."
