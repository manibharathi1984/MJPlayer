<div align="center">

<img src=".github/icon.png" alt="MJ Player logo" width="96"/>

# MJ Player

### An offline player for music and video on your phone

Play MP3, FLAC, M4A, OGG, Opus and WAV audio plus common video files from your own folders on Android. No ads, no accounts, no telemetry.

[![Release](https://img.shields.io/github/v/release/manibharathi1964/MJPlayer?include_prereleases&label=Release&labelColor=27303D&color=0877d2)](https://github.com/manibharathi1964/MJPlayer/releases)
[![Build](https://img.shields.io/github/actions/workflow/status/manibharathi1964/MJPlayer/build-and-release.yml?labelColor=27303D)](https://github.com/manibharathi1964/MJPlayer/actions/workflows/build-and-release.yml)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3DDC84?labelColor=27303D)](#download)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?labelColor=27303D)](LICENSE)

<img src=".github/assets/screenshots/player.webp" alt="The player with a large cover, the song's format and a row of playback controls" width="160"/>
<img src=".github/assets/screenshots/lyrics.webp" alt="Synced lyrics in place of the cover, with Original, Romaji and Translation pills" width="160"/>
<img src=".github/assets/screenshots/queue.webp" alt="The queue with the song now playing and what's up next" width="160"/>
<img src=".github/assets/screenshots/stats.webp" alt="Listening stats with total time, plays and top artists" width="160"/>
<img src=".github/assets/screenshots/settings.webp" alt="Settings, Lyrics tab: source order, LRCLIB and display options" width="160"/>

</div>

## Download

Grab the newest signed APK from [Releases](https://github.com/manibharathi1964/MJPlayer/releases/latest). Tagged versions (such as 0.2) are full releases; every merge to `main` also publishes a pre-release, **MJ Player Alpha N**. Each installs over the previous one.

_Requires Android 7.0 (API 24) or higher._

## Features

- **Your folders, nothing else.** Pick one or more folders with Android's folder picker and MJ Player finds every song inside them, subfolders included. No storage permission, and the library loads instantly from its saved scan.
- **Player:** a full-screen Material 3 now-playing surface with softly blurred album artwork, translucent glass controls, a warm accent seek bar, large transport buttons, volume, lyrics, shuffle and repeat. Playback, queue, song info, equalizer and sleep timer remain connected to the existing media session. The accent colour follows each album cover, or pick a preset or your wallpaper colour (Android 12+).
- **Synced lyrics:** tap the cover to swap it for lyrics that follow the song; tap a line to jump there. Scroll away and an arrow brings you back to the line being sung. Lyrics come from a `.lrc` file next to the song, from lyrics stored in the song file itself (MP3, M4A, FLAC, Ogg, Opus), or, if you allow it, from [LRCLIB](https://lrclib.net/). Songs can switch between Original, Romaji and Translation. When a song has lyrics from several places, the line under them says which one is shown; tap it to pick another for that song. Synced lyrics win by default, then the source order you set in Settings › Lyrics.
- **Internet Radio:** browse Tamil Nadu FM stations by name, city and frequency, then open a dedicated live Internet-streaming player with play/pause and station switching. Radio uses its own ExoPlayer instance and does not alter the local audio engine or video playback.
- **Queue:** swipe up from the player. Drag (long-press the handle) to reorder, Play Next from a song's menu, played songs fold away, and the whole queue can be saved as a playlist.
- **Playlists:** your own playlists with drag-to-reorder, plus every library folder as a live playlist that always matches its contents.
- **Browse:** all songs, albums, artists, folders, favorites and recently played. A song tagged with several artists ("A, B" or "A/B") is listed under each; well-known names like Earth, Wind & Fire stay whole, and any name can be split or joined from its artist page (⋮ › How this name splits). A mini player with previous, play/pause and next sits under every screen.
- **Sound:** 5-band equalizer with presets matching Android's own curves, bass boost, playback speed and A–B loop controls in both the audio and video players' ⋮ menus.
- **Sleep timer:** stop after a set time or at the end of the current song.
- **Statistics:** audio listening time and plays plus dedicated video statistics, including video playback time, video plays, video library count and top played videos. Optionally, the stats your scrobbler sends to Last.fm or Libre.fm, from just your username.
- **Plays well with Android:** media notification and lock-screen controls with cover art, headset buttons, pausing when headphones disconnect, and resuming your last queue on launch. Scrobblers such as [Pano Scrobbler](https://github.com/kawaiiDango/pano-scrobbler) pick up what's playing.

## Supported formats

| Format                     | Status       |
| :------------------------- | :----------- |
| `.mp3`                     | ✅ Supported |
| `.flac`                    | ✅ Supported |
| `.m4a`, `.aac`             | ✅ Supported |
| `.ogg`, `.oga`, `.opus`    | ✅ Supported |
| `.wav`                     | ✅ Supported |\n| `.mp4`, `.mkv`, `.webm`, `.avi`, `.mov`, `.m4v`, `.3gp`, `.ts`, `.m2ts`, `.mts`, `.flv`, `.wmv`, `.vob` | ✅ Supported |

Cover art is read from the file's embedded artwork, or a `cover.jpg` (or similar) in its folder.

## Lyrics files

To use your own lyrics, put a `.lrc` file with the same name next to the song:

```text
Music/
└── J-pop/
    ├── Yoru ni Kakeru.mp3
    └── Yoru ni Kakeru.lrc
```

By default a `.lrc` file comes first, then LRCLIB, then lyrics stored in the song file, and synced lyrics win over unsynced ones; both can be changed in Settings › Lyrics. Plain text without timestamps is shown as unsynced lyrics.

## Privacy

- Folder access is limited to the folders you pick. The app never requests a storage permission.
- The app goes online for two optional things only:
  - **Lyrics lookups**, chosen at first start: off, only when you tap Look up, or automatically (and changeable in Settings › Lyrics). A lookup sends the song's title, artist, album and length to LRCLIB, nothing else.
  - **Internet Radio**, only while you choose a station to stream. Radio streams connect directly to the listed public stream hosts.
  - **Scrobble stats**, only if you connect a Last.fm or Libre.fm username. They're read from that account's public profile; MJ Player never logs in or scrobbles.
- Your library, playlists, favorites, statistics and saved lyrics stay on the device.
- No analytics, ads or crash reporting.

## Building from source

You need JDK 17 or newer and an Android SDK with platform 37. The Gradle wrapper (Gradle 9.9.0) is included.

```sh
git clone https://github.com/manibharathi1964/MJPlayer.git
cd MJPlayer
./gradlew :app:testDebugUnitTest   # unit tests
./gradlew :app:assembleDebug       # debug APK (needs debug.keystore at the repo root)
```

Create the debug keystore once with:

```sh
keytool -genkeypair -keystore debug.keystore -alias androiddebugkey -storepass android \
  -keypass android -keyalg RSA -validity 10000 -dname "CN=Android Debug"
```

Release builds are signed with the key at `KEYSTORE_PATH` (alias `upload`), using `STORE_PASSWORD` and `KEY_PASSWORD` from the environment.

Built with Kotlin, Jetpack Compose (Material 3), Media3 ExoPlayer, Room and Coil.

## Contributing

Pull requests are welcome; for larger changes, open an issue first. Development happens on `dev`, and `main` is release-only since every merge to it ships a build. Commits follow [Conventional Commits](https://www.conventionalcommits.org/).

## License

Distributed under the [MIT License](LICENSE).
