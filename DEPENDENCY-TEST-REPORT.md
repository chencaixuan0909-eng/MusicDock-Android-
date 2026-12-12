# MusicDock Android dependency/build test report

Date: 2026-12-12

## Verified in this environment
- Python source compilation: passed (`compileall`).
- Imported the copied `musicdock.api` module with the host Python environment: passed.
- FastAPI TestClient lifecycle and `/api/health`: HTTP 200.
- Web root `/`: HTTP 200 and HTML response.
- Runtime packages available on this host: FastAPI 0.128.2, Pydantic 2.13.5, Uvicorn 0.48.0, HTTPX 0.28.1, Mutagen installed.

These are host-side smoke tests only. They do NOT prove Android wheel compatibility.

## Android install/build blockers
- `gradle`, `sdkmanager`, and `adb` are not installed in this execution environment.
- Android SDK is not present.
- Outbound DNS/network access is unavailable, so Gradle distributions, Android SDK packages, Maven artifacts, and Chaquopy Android wheels cannot be fetched.
- Therefore the Chaquopy pip install step and `:app:assembleDebug` could not be executed. No APK was produced.

## Android dependency configuration
- Chaquopy plugin: 17.2.0.
- Android Gradle Plugin: 8.11.1.
- Embedded Python: 3.11.
- Pinned application dependencies: FastAPI 0.115.x, Pydantic 1.x, Uvicorn 0.30+, HTTPX 0.27+, Mutagen 1.47+.
- Target ABI: arm64-v8a and x86_64.

Chaquopy's Android-specific wheel repository must be checked during a network-enabled Gradle build. A successful host import is not a substitute for this step.

## Next required build environment
Use a network-enabled machine with JDK 17, Android SDK Platform 35, Android Build Tools, NDK as requested by the plugin, and Gradle 8.13-compatible wrapper/runtime. Then run:

    gradle :app:assembleDebug

Resolve any Chaquopy pip wheel errors individually before treating the APK as buildable.

## Cloud build workflow added
- Added `.github/workflows/android-build.yml` for GitHub Actions.
- Workflow uses Ubuntu 24.04, JDK 17, Android SDK Platform 35 / Build Tools 35.0.0, and Gradle 8.13.
- On push to `main` / `master` or manual dispatch, it runs `gradle :app:assembleDebug` and uploads `app-debug.apk` as a 14-day artifact.
- This workflow has been authored locally but has NOT yet run on GitHub. No APK exists until a GitHub Actions run completes successfully.
