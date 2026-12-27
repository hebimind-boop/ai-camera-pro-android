# AI Camera Pro (Native Android APK)

Pure OLED Android Camera app built with **Kotlin**, **CameraX**, and **Jetpack Compose**, connected to your Cloudflare Worker backend (`https://ai-camera-pro.hebimind.workers.dev`).

## Build APK Automatically via GitHub Actions

1. Create a new GitHub repository and push all files in this folder to the `main` branch.
2. GitHub Actions (`.github/workflows/build-apk.yml`) automatically runs on every push to `main`, on `v*` tags, or via **Actions -> Build & Release Android APK -> Run workflow**.
3. Download `AICameraPro-v1.0.0.apk` from the workflow **Artifacts** section or from **Releases** (when triggered by a `v*` tag or manual workflow dispatch).

## Publishing In-App APK Updates

1. Bump `versionCode` and `versionName` in `app/build.gradle.kts`, push a new tag (e.g. `git tag v1.0.1 && git push origin v1.0.1`), and copy the GitHub Release APK download URL.
2. Update `GET /api/app-update` on your `ai-camera-pro` Cloudflare Worker with the new `versionCode`, `versionName`, `apkUrl`, and `releaseNotes`.
3. Existing installs will automatically detect the update on launch (or via **Settings -> Check for Updates**) and install it in-app via `FileProvider`.
