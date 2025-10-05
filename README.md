# MP3 Player (Android, Kotlin)

A minimal Android app that lets you pick and play an MP3 (or other audio) using the Storage Access Framework and MediaPlayer.

## Features
- Pick audio via system picker (ACTION_OPEN_DOCUMENT)
- Play/Pause/Stop using MediaPlayer
- Beginner-friendly comments in code

## Requirements
- Android Studio Ladybug or newer
- Android SDK 34 (compile/target)
- JDK 17
- Min SDK 24

## Build & Run
- Open in Android Studio and let Gradle sync.
- Connect a device or start an emulator.
- Run the `app` configuration.
- Tap "Pick MP3" and choose a file. Use Play/Pause/Stop to control playback.

## Project Structure
- `settings.gradle.kts`: Gradle settings
- `build.gradle.kts`: Root plugins
- `app/build.gradle.kts`: App module configuration
- `app/src/main/AndroidManifest.xml`: App and activity declarations
- `app/src/main/java/.../MainActivity.kt`: Main screen logic
- `app/src/main/res/layout/activity_main.xml`: UI layout
- `app/src/main/res/values/*`: Strings, themes, colors

## How it works
- `MainActivity` inflates `activity_main.xml` via ViewBinding.
- The "Pick MP3" button launches the system picker with ACTION_OPEN_DOCUMENT.
- On selection, we get a content URI and feed it to MediaPlayer.
- MediaPlayer prepares asynchronously and starts playback when ready.
- Buttons manage play/pause/stop; stop releases resources.

See `docs/CONCEPTS.md` for deeper explanations of Activities, Intents, SAF, URIs, MediaPlayer, and ViewBinding.

