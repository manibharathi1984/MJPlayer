# MJ Player — Windows Edition

This is an independent Windows desktop application module. It does not modify the Android app module or the `main` branch.

## Build
Run on a Windows 10/11 machine with JDK 17 installed:

```powershell
cd desktop
..\gradlew.bat packageExe
```

The installer is generated under `desktop/build/compose/binaries/main/exe/`.

## Current implementation scope
- Native Windows installer packaging via Compose Desktop / jpackage.
- Dark MJ Player desktop shell, local media import, audio/video library filtering, and playback controls.
- Media decoding is limited to formats supported by the JavaFX Media runtime on Windows.

This is an initial desktop port, not yet full Android feature parity. Android-only Cast, Android Media3 effects/equalizer, Room data migration, Android notifications, and the full Android lyrics/playlist/statistics experience require separate Windows implementations and validation.
