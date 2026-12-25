# Dynamic Island Android

Native Android starter project for POCO X6 Pro and Android 8.0+.

## Current MVP
- Native Kotlin + Jetpack Compose settings screen
- Overlay service with foreground notification
- Overlay ON/OFF
- Position X/Y and size controls
- GitHub Actions APK build

## Build
GitHub Actions builds `app-debug.apk` on push or manual workflow dispatch.

## Install
Download the `DynamicIsland-debug` artifact from Actions, extract the APK, and install it.
Grant "Display over other apps" permission, return to the app, then switch Island ON.

## Notes
This is the first core build, not the full iPhone feature set yet. Notification access, media controls,
battery events, timer/live activities, and advanced gestures are planned for later iterations.
Android/HyperOS may apply battery restrictions to background services.
