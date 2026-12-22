# VideoSaver (starter project)

## Build without Android Studio
1. Upload the contents of this folder to the root of a GitHub repository.
2. Commit to the `main` branch.
3. Open Actions -> Build APK. The workflow also runs on each push.
4. Download the `VideoSaver-APK` artifact from a successful run and extract `app-debug.apk`.

## Current scope
- Downloads direct HTTP/HTTPS video-file URLs to the Android Downloads folder using Android DownloadManager.
- No broad storage permission is requested. Android manages the Downloads destination.
- Social platform share URLs are detected and explained, but this starter does not extract videos from YouTube, Instagram, Facebook, TikTok, X, or Pinterest.
- Only download content you own or are authorized to save. Use platform-provided download options where available.

## Technical
- Java Android app, minSdk 23, targetSdk 35.
- Android Gradle Plugin 8.7.3; GitHub Actions installs Gradle 8.9.
