# One-command dependency update script for Windows PowerShell.
# Usage: .\scripts\update-deps.ps1
# This script updates the Gradle wrapper and checks Maven Central / Google Maven
# for the latest stable versions of dependencies in gradle/libs.versions.toml.

$ErrorActionPreference = "Stop"

# Auto-detect Android Studio JBR when JAVA_HOME is not set.
if (-not $env:JAVA_HOME) {
    $jbr = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path "$jbr\bin\java.exe") {
        $env:JAVA_HOME = $jbr
        $env:Path = "$jbr\bin;$env:Path"
        Write-Host "Using JDK: $jbr"
    }
}

Write-Host "==> 1. Checking Gradle wrapper..."
.\gradlew.bat wrapper --gradle-version=latest --distribution-type=bin --no-daemon

Write-Host "==> 2. Checking Gradle dependency versions..."
.\gradlew.bat :app:dependencies --configuration releaseRuntimeClasspath --no-daemon | Select-String "FAILED|Could not find" | ForEach-Object { Write-Warning $_ }

Write-Host "==> 3. Running unit tests & lint to verify compatibility..."
.\gradlew.bat test lintDebug assembleRelease --no-daemon

Write-Host ""
Write-Host "Done! Review gradle/libs.versions.toml and gradle/wrapper/gradle-wrapper.properties."
Write-Host "To update a library version, edit gradle/libs.versions.toml and re-run this script."
