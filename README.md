<p align="center">
  <img src="docs/logo.png" width="160" alt="PreViz logo">
</p>

<h1 align="center">PreViz Animatic</h1>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android%2010%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img src="https://img.shields.io/badge/language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img src="https://img.shields.io/badge/license-Apache%202.0-blue?style=for-the-badge">
  <a href="https://github.com/UrnedKsueh/PreViz/releases/latest"><img src="https://img.shields.io/github/v/release/UrnedKsueh/PreViz?style=for-the-badge"></a>
</p>

<p align="center">PreViz is free with no ads. If it helps your work, a tip keeps it going.</p>

<p align="center">
  <a href="https://ko-fi.com/urnedksueh"><img src="https://img.shields.io/badge/Support%20me%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=kofi&logoColor=white"></a>
</p>

> [!NOTE]
> PreViz is an early release from a solo developer, so some things may be rough. If something breaks, please open an issue.

PreViz is an Android app for turning a storyboard into an animatic on your phone or tablet. You draw each shot, set how long it lasts, add a camera move and some sound, then press play and see the whole sequence run. When it feels right, you export it.

It started as a way to rough out scenes quickly without moving between a drawing app, a timeline app and an audio recorder. Everything happens in one place, and everything stays on your device unless you choose to sync it.

Version 1.5.5. Kotlin, Jetpack Compose, minSdk 29 (Android 10).

## Screenshots

| Home | New | Shot | Timeline | Profile |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/01-home.jpg" width="160" alt="PreViz home screen with a sample animatic"> | <img src="docs/screenshots/02-new-menu.jpg" width="160" alt="The new storyboard menu"> | <img src="docs/screenshots/03-shot.jpg" width="160" alt="Drawing a shot with transitions and camera moves"> | <img src="docs/screenshots/04-timeline.jpg" width="160" alt="The timeline editor with audio tracks"> | <img src="docs/screenshots/05-profile.jpg" width="160" alt="The profile page with cloud sync"> |

## What it does

**Draw**
- Brush, eraser, smudge, lasso, fill, shapes, gradients, symmetry, perspective guides, a light table and a transform tool with Free, Distort and Warp modes.
- Layers with blend modes, onion skin, selections and filters.
- Brush Studio: tune spacing, scatter, taper, tip, flow and pen pressure with a live preview pad. Brushes can be shared as a QR code or a text file.
- Reads common brush file formats (see NOTICE) so you can bring in brushes you already own. PreViz ships only its own brush presets.

**Time it**
- A shot strip and a multi-track timeline. Drag shot edges to set length, snap to markers and sound.
- Per-shot transitions (cut, dissolve) and camera moves (static, pan, zoom, tilt) with start and end frames, plus dialogue and notes.
- Record voice-over or effects straight onto the timeline, or import audio.

**Share it**
- Export a PDF contact sheet or slideshow, GIF, MP4, JPEG or PNG stills, cut-list (EDL) and timeline XML bundles, or a `.PVF` PreViz project file.
- Optional Google Drive sync (app data folder only) that runs automatically, with sign out whenever you like.
- A profile page with your photo, short bio, stats and recent storyboards.

## Building

1. Unzip, then File > Open in Android Studio and pick this folder.
2. Let Gradle sync. Install the Android 35 SDK if it asks.
3. Run on a phone or emulator with Android 10 or newer.

The Gradle wrapper scripts are not included. Run `gradle wrapper` once, or let Android Studio create them. More detail is in BUILD-NOTES.md.

Building on the phone itself also works: install an on-device Android IDE, install `platforms;android-35` and `build-tools;35.0.0` with `sdkmanager`, copy the project to internal storage and build the debug variant. If it runs out of memory, lower `-Xmx` in `gradle.properties` to 1024m.

**Signing.** No keys are included. Debug builds use the default debug key. For a release build, create your own keystore and keep it out of git (the `.gitignore` already skips common key files).

**Drive sync.** If you build your own copy and want cloud sync to work, create an OAuth client in Google Cloud Console for your package name and signing key. Without one, the app works normally and sync simply fails to sign in.

## Where things are

The code is in `app/src/main/java/com/previz/app`, split into folders by job. `MainActivity` and `PreVizApplication` stay at the top.

| Folder | What is in it |
|---|---|
| `datamodel` | DataModel (Project, Panel, Layer, camera and audio data), LayerBlend, AppMode |
| `datasource` | Storage (ProjectStore, saved as projects.json), AppSettings, Workspace, Profile, Assets, Brushes, PackageIO, Google Drive sync (DriveAuth, DriveApi, DriveSync) |
| `helper` | DrawEngine, Filters, Transform, Exporters, Mp4Encoder, Mp4Exporter, PanelExport, AudioMixer, AudioTools, brush file readers (BrushFormats, BrushArchives, BrushFileImport), Permissions, CrashLog, Images |
| `navigation` | PreVizNavigation (the NavHost and its routes) |
| `screens` | HomeScreen, HomeSheets, EditorScreen, AnimaticScreen, ExportScreen, StructureScreen, ProfilePage, AppViewModel |
| `screens/components` | Reusable UI: timeline, canvas, brush and color panels, docks, menus, dialogs |
| `ui/theme` | Theme, StyleKit |

## Not done yet

Clipping masks, and a two-finger freehand override for snapping.

## License and credits

PreViz is released under the Apache License 2.0. See LICENSE. Third-party code and libraries are credited in NOTICE, including the four files adapted from WishyClip by WishIssue (`Mp4Encoder`, `AudioMixer`, `BrushFormats`, `BrushArchives`), each of which keeps its original notice and says it was modified.

The PreViz name and logo are my own artwork. The Apache License covers the code and does not give permission to use the name or logo to brand a fork or a different app, so please rename your fork.

PreViz is not affiliated with or endorsed by any other app or company. Product and format names belong to their owners and appear only to describe file compatibility.

The change history is in CHANGELOG.md. See also the [Privacy Policy](docs/privacy.md).
