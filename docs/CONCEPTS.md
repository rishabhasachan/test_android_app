# Android Concepts Explained (Used in this App)

This guide explains the core Android concepts used in the MP3 Player app.

## Activity
An Activity (here: `MainActivity`) represents a single screen. It owns the UI and lifecycle (created, started, resumed, paused, stopped, destroyed). We clean up resources in `onDestroy()`.

## Intent and Activity Result API
- An Intent describes an action to perform. We use `Intent(ACTION_OPEN_DOCUMENT)` to launch the system file picker.
- The modern Activity Result API (`registerForActivityResult`) replaces the old `onActivityResult`. It is lifecycle-aware and safer.

## Storage Access Framework (SAF)
`ACTION_OPEN_DOCUMENT` lets the user pick a file from various providers (Downloads, Drive, etc.). Your app gets a `content://` URI and permission to read it. Optionally, you can persist that permission so it survives restarts.

## Content URI
A `content://` URI references data provided by a `ContentProvider`. You do not get a raw file path; instead, you access the data through the `ContentResolver` (which `MediaPlayer` can use directly).

## MediaPlayer
`MediaPlayer` is a framework class for basic audio/video playback.
- Configure audio with `AudioAttributes` to inform the system you are playing media.
- Call `setDataSource(context, uri)` to play from a content URI.
- Use `prepareAsync()` to avoid blocking the UI; start playback in the `onPrepared` callback.
- Always `stop()`, `reset()`, and `release()` when done.

## ViewBinding
ViewBinding generates a binding class (`ActivityMainBinding`) for each XML layout. It gives type-safe references to views (e.g., `binding.buttonPick`) without `findViewById`.

## Layout XML
`activity_main.xml` is a simple `LinearLayout` containing:
- `TextView` for the title
- `Button` to pick a file
- `Button` to play/pause
- `Button` to stop

## The Manifest
`AndroidManifest.xml` declares your application and its components. We declare `MainActivity` and mark it as the launcher activity using an intent filter with `MAIN` and `LAUNCHER`.

## Next Steps (beyond this sample)
- Handle audio focus and interruptions.
- Use a `Service` (or `ForegroundService`) to keep playing in the background with a notification.
- Add a seek bar and show elapsed/remaining time.
- Display the selected file name by querying the `ContentResolver`.
