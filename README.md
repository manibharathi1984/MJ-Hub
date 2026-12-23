# MJ Hub

MJ Hub combines **MJ Player**, **MJ Files**, and **MJ Gallery** into one installable Android application.

## Source modules

The three Android app source trees are vendored in this repository:

- `modules/player` — imported from [MJPlayer](https://github.com/manibharathi1984/MJPlayer)
- `modules/files` — imported from `FileManager/MJApp`
- `modules/gallery` — imported from `FileManager/MJGallery`

After import, builds use the checked-in module sources. No personal access token or external source-repository checkout is required.

## Build output

Debug APK only: `app/build/outputs/apk/debug/app-debug.apk` (CI artifact: `MJHub.apk`). The CI build targets Android API 36 and includes the Android library plugin and AndroidX DocumentFile dependency for the feature modules, with the player packaged as an Android library, and uses Compose-compatible named Text parameters and the player Last.fm BuildConfig field.
