# Nova Mobile

> A modern, cross-platform media hub built on Kotlin Multiplatform and Jetpack Compose.

<div align="center">

[![Build APK](../../actions/workflows/build-apk.yml/badge.svg)](../../actions/workflows/build-apk.yml)
[![PR Check](../../actions/workflows/pr-check.yml/badge.svg)](../../actions/workflows/pr-check.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-purple.svg)](./LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-24%2B-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![Media3](https://img.shields.io/badge/Media3-1.5.1-FFB300.svg)](https://developer.android.com/jetpack/androidx/releases/media3)
[![Compose Multiplatform](https://img.shields.io/badge/Compose-1.7.1-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/lp/compose-multiplatform/)

</div>

---

**Nova Mobile** is a unified media center that lets you browse, stream, track, and download content from any [Stremio-compatible](https://stremio.com) addon — all from one beautifully designed, performance-first app that runs on Android and iOS from a single Kotlin codebase.

> **بالعربية**: نوفا موبايل هو مركز وسائط عصري مبني على Kotlin Multiplatform وJetpack Compose، يتيح لك تصفح وبث وتتبع وتنزيل المحتوى من أي إضافة متوافقة مع Stremio — كل ذلك من تطبيق واحد أنيق وعالي الأداء يعمل على Android وiOS من قاعدة كود Kotlin واحدة.

## Preview

| Home | Detail | Player |
|------|--------|--------|
| Hero + shelves | Metadata + streams | Media3 ExoPlayer |
| Library | Downloads | Addons |
| Watchlist & favorites | Offline queue | Manifest installer |

<p align="center">
  <em>Screenshots coming soon. Run the app to see them live.</em>
</p>

## Features

- **Stremio Addon Ecosystem** — install and manage manifests from the official community, catalogs, subtitles, debrid, and torrent addons. Mix and match providers to build your perfect media stack.
- **Performance-First Playback** — AndroidX Media3 / ExoPlayer with HLS, DASH, progressive MP4, custom HTTP headers, and adaptive bitrate out of the box.
- **Watch Progress Tracking** — automatic resume across sessions, "Continue Watching" carousel, per-episode tracking for series.
- **Library & Collections** — favorites, watchlist, and custom collections with cross-addon metadata.
- **Offline Downloads** — Media3 DownloadManager-powered offline queue with pause, resume, and progress tracking.
- **Unified Cross-Platform UI** — one Material 3 design system, one set of components, one navigation graph, fully native feel on both Android and iOS.

## Tech Stack

| Layer | Choice |
|---|---|
| Language | [Kotlin 2.1.0](https://kotlinlang.org) (Common, Android, iOS) |
| UI | [Jetpack Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/) 1.7+ with Material 3 |
| Build | Gradle 8.10 with Kotlin DSL + [Version Catalog](https://docs.gradle.org/current/userguide/platforms.html) |
| Navigation | Compose Navigation 2.8 |
| State | Kotlin Coroutines + Flow + ViewModel + StateFlow |
| Networking | [Ktor Client 3.0](https://ktor.io) (OkHttp on Android, Darwin on iOS) |
| Persistence | [Room 2.6.1](https://developer.android.com/jetpack/androidx/releases/room) (Android) + NSUserDefaults (iOS) |
| Playback | [AndroidX Media3 1.5.1](https://developer.android.com/jetpack/androidx/releases/media3) — ExoPlayer, DownloadManager, MediaSession |
| Images | [Coil 3.0](https://coil-kt.github.io/coil/) + Ktor network fetcher |
| Serialization | kotlinx.serialization |
| DI | Lightweight `AppContainer` + `expect/actual` factories |
| Logging | [Kermit](https://kermit.touchlab.co) |

## Quick Start

### Android

Download the latest APK from the [Releases](../../releases) page, or:

```bash
# Get the latest debug APK from CI
gh release download --pattern 'nova-*-debug.apk'

# Or build it yourself
./gradlew :composeApp:assembleDebug
adb install composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

### iOS

See [`iosApp/README.md`](./iosApp/README.md) for the Xcode setup. The KMP wizard in Android Studio can generate the iOS app target for you.

### Recommended Starter Addons

Once the app is running, install these from the **Addons** tab to populate your library:

```text
https://v3-cinemeta.strem.io/manifest.json          # Movie & series metadata
https://opensubtitles-v3.strem.io/manifest.json     # Subtitles
https://torrentio.strem.io/manifest.json            # Torrent streams
```

## Building from Source

### Prerequisites

- **JDK 17** or newer
- **Android Studio Koala (2024.1.1+)** or IntelliJ IDEA with the Kotlin Multiplatform plugin
- **Xcode 15+** (for iOS targets)
- **Android SDK 35**, Build Tools 35.0.0
- **NDK 27.0.12077973** (only if you need to rebuild native dependencies)

### Setup

```bash
# 1. Clone
git clone https://github.com/<your-org>/nova-mobile.git
cd nova-mobile

# 2. Generate the Gradle wrapper jar if missing
gradle wrapper --gradle-version 8.10.2
# — or simply open the project in Android Studio and let it bootstrap the wrapper.

# 3. Point at your Android SDK
cp local.properties.example local.properties
# edit local.properties and set sdk.dir

# 4. Build
./gradlew :composeApp:assembleDebug      # Android debug
./gradlew :composeApp:assembleRelease    # Android release
./gradlew :composeApp:assembleDebug -PenableKlint=true   # with lint
```

### Running tests

```bash
./gradlew :composeApp:test
./gradlew :composeApp:lintDebug
```

## Project Structure

```
nova-mobile/
├── build.gradle.kts                    # Root project (Kotlin DSL)
├── settings.gradle.kts
├── gradle/
│   ├── libs.versions.toml              # All versions in one place
│   └── wrapper/
├── composeApp/
│   ├── build.gradle.kts                # KMP + CMP + Media3 module config
│   ├── proguard-rules.pro
│   └── src/
│       ├── commonMain/                 # Shared Kotlin (UI + business logic)
│       │   └── kotlin/com/nova/mobile/
│       │       ├── core/               #   ├── DI, network, utils
│       │       ├── data/               #   ├── API, DTOs, mappers, repos
│       │       ├── domain/             #   ├── Models, contracts, use cases
│       │       ├── player/             #   ├── PlayerController abstraction
│       │       └── presentation/       #   └── Theme, nav, screens, VMs
│       ├── androidMain/                # Android-specific: Room, Media3, Activity
│       └── iosMain/                    # iOS-specific: in-memory store, stubs
├── iosApp/                             # Xcode shell for the iOS app target
├── .github/workflows/
│   ├── build-apk.yml                   # Full APK pipeline + Release on tag
│   └── pr-check.yml                    # Fast debug build on PRs
├── keystore.properties.example
└── README.md
```

### Architecture

Nova follows **Clean Architecture** with three concentric layers:

```
┌───────────────────────────────────────────────┐
│  Presentation  · Compose UI · ViewModels      │
├───────────────────────────────────────────────┤
│  Domain        · Models · Repositories · UC   │
├───────────────────────────────────────────────┤
│  Data          · Ktor · Room · Addon API      │
└───────────────────────────────────────────────┘
```

Cross-platform boundaries are managed with `expect`/`actual` for `PlatformContext`, `DownloadManager`, and `PlayerController`. The `AppContainer` is the single composition root that wires everything together at startup.

## Roadmap

- [x] Stremio manifest install + catalog discovery
- [x] Detail screen with stream resolution
- [x] ExoPlayer playback on Android with progress tracking
- [x] Continue Watching + Favorites + Watchlist
- [x] Media3 DownloadManager integration
- [x] Material 3 dark/light theme
- [x] GitHub Actions build pipeline
- [ ] Series detail with episode picker and binge-group continuation
- [ ] Trakt / Simkl sync
- [ ] Real-Debrid and Premiumize integration
- [ ] iOS player (AVPlayer) + downloads (AVAssetDownloadTask)
- [ ] iPad and macOS (Catalyst) layouts
- [ ] Subtitle preferences and styling
- [ ] Casting (Chromecast / AirPlay)
- [ ] Localization (RTL languages, Arabic)

## Contributing

Contributions are very welcome. Please open an issue first to discuss large changes.

```bash
# Fork & clone
git clone https://github.com/<your-fork>/nova-mobile.git
cd nova-mobile

# Create a feature branch
git checkout -b feature/my-improvement

# Make your changes, then
./gradlew :composeApp:assembleDebug

# Commit, push, and open a PR
git commit -m "feat: add binge-group continuation"
git push origin feature/my-improvement
```

Conventions:

- Kotlin official code style (`ktlint` profile)
- Public APIs documented with KDoc
- Add unit tests for new domain logic
- One logical change per PR

## Security

Nova is a **client application** — it does not host, scrape, or distribute content. All streams come from third-party Stremio addons that you choose to install. You are responsible for ensuring that your use complies with the laws in your jurisdiction and the terms of any addons you enable.

If you discover a security issue, please email `security@nova.example` (do not open a public issue).

## License

[MIT](./LICENSE) — Copyright © Nova contributors.

## Acknowledgments

- [Stremio](https://stremio.com) — for the addon protocol and the ecosystem
- [JetBrains](https://www.jetbrains.com) — for Kotlin Multiplatform and Compose Multiplatform
- [Cinemeta](https://github.com/iamngoni/Cinemeta), [Torrentio](https://torrentio.strem.io), [OpenSubtitles](https://opensubtitles.org) — default addon providers

---

<p align="center">
  Built with ♥ for the open media community.
</p>
