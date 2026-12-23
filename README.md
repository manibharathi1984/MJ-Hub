# MJ Hub

MJ Hub combines the existing **MJ Player**, **MJ Files**, and **MJ Gallery** Android applications into one installable application.

## Build

The Android CI workflow checks out the three source projects, packages each as an Android library, and builds the single MJ Hub debug APK. The original app source trees are pulled directly from:

- https://github.com/manibharathi1984/MJPlayer
- https://github.com/manibharathi1984/FileManager (MJApp and MJGallery)

Only the hub shell is new; the three feature implementations remain sourced from their existing projects.

## Output

`app/build/outputs/apk/debug/app-debug.apk` (renamed to `MJHub.apk` in CI).
