# MJ Player — Windows Edition

Independent Windows desktop target. Android sources and the `main` branch remain unchanged.

## Windows architecture added

- Compose Desktop application module and Windows `.exe` packaging configuration.
- Desktop-specific media model and recursive local media scanner.
- SQLite persistence for the media library, playlists, playlist membership, favorites,
  play history, playback queue, lyrics cache and application settings.
- Desktop settings model for Dark, Light, System and Glass modes.
- Tamil Nadu internet radio station catalogue ported from the Android app's station list.
- Local `.lrc` discovery and LRCLIB online lookup adapter.
- A desktop playback-engine interface so the UI can be separated from platform media APIs.

## Current state — work in progress

The current screen is still an early shell. Local media import is now connected to the desktop
scanner and SQLite library, and play events are persisted. The visible player still uses the
temporary JavaFX media adapter; it is not yet the final Windows playback implementation.

Not yet complete or validated:
- Replace the temporary JavaFX playback with a Windows-capable engine and wire it to the UI.
- Video surface and full transport controls (seek, next/previous, shuffle, repeat, AB loop, speed).
- Complete playlist, favorites, queue, history and statistics screens and interactions.
- Wire FM streaming and station favorites/recents to the UI.
- Lyrics screen, timed lyric synchronization, metadata and embedded artwork.
- Full MJ Player visual parity, theme/background settings and persistent preferences.
- Windows-specific keyboard/media keys, error handling, packaging and end-to-end testing.

## Build policy

Do not run the installer workflow while the Windows port is incomplete. The final installer should
be generated only after implementation and validation are complete. The intended target is
Windows 10/11 with a JDK 17 build environment.
