<div align="center">

# Selenova

### A native Android music experience with an integrated AI assistant

**Discover · Listen · Organize · Explore · Connect**

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.10-7F52FF?logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-1.10.2-4285F4?logo=jetpackcompose&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-9.3.1-02303A?logo=gradle&logoColor=white)
![License](https://img.shields.io/badge/License-GPL--3.0-blue)

[Explore features](#features) · [View screenshots](#screenshots) · [Run locally](#quick-start-on-windows) · [Architecture](#system-architecture) · [Publish to GitHub](docs/GITHUB_PUBLISHING.md)

</div>

---

## Overview

**Selenova** is an Android music application built on the open-source [Echo Music](https://github.com/EchoMusicApp/Echo-Music) codebase. It combines a native Compose interface, media playback, search and discovery, a personal music library, listening history and statistics, synchronized lyrics, shared listening, and a conversational assistant using Google Gemini. The project is organized as a multi-module Gradle application with Android-native storage, playback and networking components.

The application is designed to demonstrate how an Android client can bring multimedia engineering and AI-assisted interaction into one coherent experience. It is not a self-hosted streaming backend, a licensed music catalog, or a locally trained generative AI model. The app consumes external services, and functionality depends on their availability, permitted access, credentials, and device capabilities.

> [!IMPORTANT]
> This repository is a sanitized adaptation of the supplied Selenova source, not a new implementation of all upstream features. The source includes existing integrations and an AI chat module; this packaging pass did not establish that every workflow builds or runs successfully. See [verification status](#verification-status) and [attribution](docs/ATTRIBUTION.md).

## Table of contents

- [Project at a glance](#project-at-a-glance)
- [Problem statement and objectives](#problem-statement-and-objectives)
- [Features](#features)
- [Screenshots](#screenshots)
- [Technology stack](#technology-stack)
- [System architecture](#system-architecture)
- [Core workflows](#core-workflows)
- [AI assistant architecture](#ai-assistant-architecture)
- [Data model and persistence](#data-model-and-persistence)
- [Module map](#module-map)
- [Repository structure](#repository-structure)
- [Prerequisites](#prerequisites)
- [Quick start on Windows](#quick-start-on-windows)
- [Android Studio setup](#android-studio-setup)
- [Build variants and APKs](#build-variants-and-apks)
- [Configuration and integrations](#configuration-and-integrations)
- [Using the application](#using-the-application)
- [Permissions, privacy and security](#permissions-privacy-and-security)
- [Testing and quality assurance](#testing-and-quality-assurance)
- [Continuous integration](#continuous-integration)
- [Verification status](#verification-status)
- [Troubleshooting](#troubleshooting)
- [Performance and reliability considerations](#performance-and-reliability-considerations)
- [Limitations and roadmap](#limitations-and-roadmap)
- [Screenshot maintenance](#screenshot-maintenance)
- [GitHub publishing](#github-publishing)
- [Contributing](#contributing)
- [Frequently asked questions](#frequently-asked-questions)
- [License and attribution](#license-and-attribution)

## Project at a glance

| Attribute | Details |
|---|---|
| Application | Selenova |
| Type | Native Android music client with cloud AI chat |
| App version | 1.2.4 (`versionCode = 154`, as configured in the source) |
| Application ID | `echo.music.iad1tya` (existing upstream identifier; debug adds `.debug`) |
| Minimum Android | API 26 / Android 8.0 |
| Compile / target SDK | API 36 |
| Build system | Gradle Kotlin DSL, Android Gradle Plugin 9.0.0 |
| Main language | Kotlin; C/C++ source included for audio fingerprinting |
| UI | Jetpack Compose and Material 3 |
| Data | Room / SQLite, DataStore, app-private preferences |
| Audio | AndroidX Media3 / ExoPlayer and media sessions |
| AI | Gemini REST generateContent and Files API |
| Distribution | Source repository; local debug APK build instructions |
| License | GNU GPL v3.0; retain upstream notices |

## Problem statement and objectives

Music applications often separate playback, collection management, discovery, lyrics, listening insights and conversational exploration into different experiences. Selenova brings those interactions into a native Android client and provides an example of integrating third-party content services with an AI-assisted user interface.

The engineering objectives are to keep media controls responsive during asynchronous operations, persist local collection and history data, separate provider-specific network logic from presentation, allow configurable playback preferences, support conversational music questions, and maintain a reproducible source-based build. The software is suitable for studying Android application architecture, integration engineering and responsible credential handling; it is not evidence of an independently trained ML system or production SLA.

## Features

The following capabilities are represented by screens, services or provider modules in the source. Live behavior requires device testing and authorized access to applicable providers.

| Domain | Source-backed capability |
|---|---|
| Dashboard & discovery | Home feed, browsing, charts, moods/genres, releases, recommendations and suggestions |
| Music player | Play/pause, seek, queue management, shuffle/repeat, background playback, notification/media session controls |
| Sound & playback preferences | Equalizer, parametric EQ processing, sleep timer, crossfade/automix-related code, audio quality settings |
| Search | Online search, local search, search history, artist/album/playlist navigation |
| Library | Songs, albums, artists, playlists, liked tracks, local media and download/cache workflows |
| Listening insights | History, statistics, play counts and related collection data |
| AI assistant | Gemini-backed chat, now-playing context, file attachments, retry, new chat and key configuration |
| Lyrics | Multiple provider adapters, synced lyrics, translation and romanization settings |
| Listen Together | Shared-session screens, WebSocket client, session manager and message protocol |
| Recognition | Recognition screen and history, audio fingerprinting / ShazamKit-related code |
| Personalization | Appearance, theme, playback, content, privacy and searchable settings |
| Integrations | Spotify import, scrobbling, Discord presence, canvas artwork, Google services for relevant builds |
| Offline | Local media access and download/cache management for content the user is authorized to store |

## Screenshots

> [!NOTE]
> Replace every file in `docs/screenshots/` with a genuine PNG captured from your Selenova build before public portfolio use. Five files currently use supplied **Echo Music upstream reference captures**; five are explicitly labelled **screenshot pending** cards. They are not fabricated outputs or proof of testing. The paths are already wired into this README and will update automatically when you replace the images.

### Discovery and playback

| Dashboard | Media Player | Chatbot |
|:---:|:---:|:---:|
| <img src="docs/screenshots/dashboard.png" width="230" alt="Dashboard" /> | <img src="docs/screenshots/media-player.png" width="230" alt="Media Player" /> | <img src="docs/screenshots/chatbot.png" width="230" alt="Chatbot" /> |

### Search and personalization

| Search Results | Settings | History |
|:---:|:---:|:---:|
| <img src="docs/screenshots/search-results.png" width="230" alt="Search Results" /> | <img src="docs/screenshots/settings.png" width="230" alt="Settings" /> | <img src="docs/screenshots/history.png" width="230" alt="History" /> |

### Shared listening and collection

| Listen Together | Library | Stats |
|:---:|:---:|:---:|
| <img src="docs/screenshots/listen-together.png" width="230" alt="Listen Together" /> | <img src="docs/screenshots/library.png" width="230" alt="Library" /> | <img src="docs/screenshots/stats.png" width="230" alt="Stats" /> |

### Search Bar

<p align="center"><img src="docs/screenshots/search-bar.png" alt="Search Bar and Explore" width="260" /></p>

See the [screenshot placement instructions](docs/screenshots/README.md) for exact filenames and capture steps.

## Technology stack

Versions below are taken from `gradle/libs.versions.toml`, the Gradle wrapper and application build configuration; some transitive dependencies may resolve differently.

| Layer | Technology | Version / responsibility |
|---|---|---|
| Runtime | Android SDK | min 26, compile/target 36 |
| Language | Kotlin | 2.3.10 |
| Java toolchain | JDK | 21 |
| Build | Gradle / AGP | 9.3.1 / 9.0.0 |
| UI | Compose / Material 3 | 1.10.2 / 1.5.0-alpha18 |
| UI state | Lifecycle, ViewModels, coroutines | Lifecycle 2.10.0 |
| Dependency injection | Hilt | 2.59.1 |
| Playback | Media3 / ExoPlayer | 1.7.1 |
| Persistence | Room / DataStore | 2.8.4 / 1.2.1 |
| Networking | Ktor, OkHttp, Retrofit | Ktor 3.4.0 / Retrofit 2.11.0 |
| Images | Coil | 3.3.0 |
| Serialization | Kotlin serialization, Protobuf | Protobuf catalog 4.33.5; build resolution forces javalite 4.35.0 |
| Background tasks | WorkManager | 2.10.0 |
| Code generation | KSP | 2.3.5 |
| AI | Gemini REST | Configurable personal key; model fallback list in `GeminiApi.kt` |
| Native code | NDK | 27.0.12077973; bundled fingerprinting C/C++ sources |
| Testing | JUnit | 4.13.2; existing module tests |
| CI | GitHub Actions / CodeQL | Workflow definitions included; results not yet verified |

## System architecture

Selenova uses a modular Android application architecture. Presentation and orchestration live primarily in `app`, shared entities and persistence in `core`, reusable audio logic in `playback`, and external provider clients in dedicated modules. The diagram describes logical dependencies, not a separately deployed microservice system.

```mermaid
flowchart TD
    U[Android user] --> UI[Compose screens and navigation]
    UI --> VM[ViewModels and application orchestration]
    VM --> CORE[Core data and preferences]
    CORE --> DB[(Room SQLite)]
    CORE --> DS[(DataStore)]
    VM --> SERVICE[MusicService and PlayerConnection]
    SERVICE --> MEDIA[Media3 ExoPlayer and media session]
    SERVICE --> PLAY[Playback module: queues and audio processing]
    SERVICE --> IT[InnerTube client]
    VM --> IT
    VM --> LYR[Lyrics registry and provider adapters]
    VM --> CHAT[ChatViewModel and GeminiApi]
    VM --> SHARE[Listen Together manager and client]
    VM --> REC[Recognition and canvas integrations]
    IT --> EXT[External content services]
    LYR --> LEXT[External lyrics services]
    CHAT --> AI[Gemini REST and Files API]
    SHARE --> WS[Configured shared-session WebSocket service]
    REC --> PROVIDERS[Recognition and artwork services]
```

### Architectural responsibilities

| Boundary | Responsibility |
|---|---|
| Presentation | Compose navigation, screens, UI state and media controls |
| Application orchestration | ViewModels, dependency injection, player connection, feature managers |
| Persistence | Room DAOs, schema history, application preferences, collection and listening events |
| Media | Playback service, media session, queue implementations, audio processors and caching |
| Provider integration | HTTP clients, JSON parsing, lyrics lookup, recognition, artwork and external account operations |
| AI | Chat state, key configuration, prompt assembly, attachment upload and response rendering |
| External systems | Remote music metadata/media, AI model APIs, lyrics and shared-session servers |

### Architecture decisions

- **Native application rather than a web wrapper:** Compose, Media3, Android lifecycle and permission APIs integrate with device behavior.
- **Multi-module Gradle:** isolates reusable audio, data and provider code, allowing focused maintenance.
- **Local persistence:** Room and DataStore retain supported library information and preferences between sessions.
- **Service-backed playback:** a media service and session separate playback lifetime from individual screens.
- **Cloud AI rather than on-device inference:** keeps model execution outside the app; adds network, provider, quota and privacy dependencies.
- **Optional integrations:** the repository excludes personal API keys and Firebase configuration; not every network feature is usable by default.

## Core workflows

### Search to playback

```mermaid
sequenceDiagram
    actor User
    participant UI as Compose search screen
    participant VM as Search state
    participant API as InnerTube provider
    participant S as MusicService
    participant P as Media3 player
    User->>UI: Enter search text
    UI->>VM: Submit search
    VM->>API: Request results
    API-->>VM: Parsed metadata or error
    VM-->>UI: Render results
    User->>UI: Select a track
    UI->>S: Set queue and play
    S->>API: Resolve available media
    API-->>S: Media information or error
    S->>P: Prepare playback
    P-->>UI: Player state and progress
```

### Shared listening

The Listen Together screen is connected to `ListenTogetherManager`, `ListenTogetherClient`, server configuration and the message codec. Conceptually, participants connect to an external session service, exchange playback state and update local player behavior. A backend deployment is not included in this repository. Test with two authorized devices and a reachable server; drift, reconnection and permissions must be verified independently.

### Library, history and statistics

User actions modify supported collection or playback data; Room DAO queries and reactive state feed library, history and statistics screens. Search history and recognition history have their own entity types. No external analytics warehouse is required to demonstrate local history. The data model is described below.

## AI assistant architecture

The Selenova chat source is under `app/src/main/kotlin/com/music/echo/chat/` even though its Kotlin package uses `echo.music.iad1tya.chat`. The assistant is a **Gemini API integration**, not an independently trained LLM.

```mermaid
sequenceDiagram
    actor User
    participant UI as ChatScreen
    participant VM as ChatViewModel
    participant API as GeminiApi
    participant G as Gemini cloud API
    User->>UI: Configure personal key
    UI->>VM: Save key locally
    User->>UI: Send question or attach file
    UI->>VM: Submit message
    opt File attachment
        VM->>API: Upload selected file
        API->>G: Files API request
        G-->>API: File reference or error
    end
    VM->>API: History and optional now-playing context
    API->>G: generateContent request
    G-->>API: Response or API error
    API-->>VM: Text / error / fallback result
    VM-->>UI: Render Markdown answer
```

| Component | Responsibility |
|---|---|
| `ChatRoute.kt` | Connects chat with current player metadata |
| `ChatScreen.kt` | Conversation interface, input, attachment controls and Connect Gemini dialog |
| `ChatViewModel.kt` | Conversation state, send/retry, key dialog and attachment actions |
| `GeminiApi.kt` | HTTPS REST requests, history formatting, model fallback, response parsing and file uploads |
| `ApiKeyStore.kt` | App-private SharedPreferences key storage; packaging excludes that preference file from Android backups |
| `Markdown.kt`, `Models.kt`, `Theme.kt` | Text rendering, data models and presentation helpers |

**Implementation details:** The client selects from a configured model fallback list, retains up to 30 recent messages for request assembly, includes optional now-playing context and sets a local attachment limit of 200 MB. Provider limits can be lower and model identifiers can become unavailable. The app does not include retrieval-augmented generation, a local vector database, model training, benchmark scores or guaranteed live web search. Chat requests and uploaded attachments are sent to the Gemini service. Never send sensitive files without permission.

## Data model and persistence

The Room database (`core/src/main/kotlin/echo/music/iad1tya/db/MusicDatabase.kt`) declares schema version **45**. Schema JSON files are retained under `core/schemas/` for migration history. The conceptual model below omits fields and is not a literal SQL schema.

```mermaid
erDiagram
    SONG ||--o{ PLAYLIST_SONG_MAP : included_in
    PLAYLIST ||--o{ PLAYLIST_SONG_MAP : contains
    SONG ||--o{ SONG_ARTIST_MAP : credited_to
    ARTIST ||--o{ SONG_ARTIST_MAP : associated_with
    SONG ||--o{ SONG_ALBUM_MAP : mapped_to
    ALBUM ||--o{ SONG_ALBUM_MAP : includes
    SONG ||--o{ EVENT : listening_event
    SONG ||--o{ PLAY_COUNT : counted
    SONG ||--o{ LYRICS : associated_text
```

| Data family | Examples from source | Purpose |
|---|---|---|
| Catalog | SongEntity, ArtistEntity, AlbumEntity | Track and catalog metadata |
| Collections | PlaylistEntity, PlaylistSongMap | Playlist membership |
| Relations | SongArtistMap, SongAlbumMap, AlbumArtistMap | Relationships across catalog entities |
| Activity | Event, PlayCountEntity, SearchHistory | History and local insights |
| Auxiliary | LyricsEntity, FormatEntity, BeatInfoEntity, RecognitionHistory | Lyrics, media metadata and supporting features |
| Preferences | DataStore, SharedPreferences | Settings and application-local state |

There is no requirement to install MySQL, PostgreSQL, Redis, Node.js, Python, or Docker to run the Android application. External integrations use remote systems; SQLite is embedded on the device.

## Module map

| Gradle module | Role |
|---|---|
| `app` | Application entry, Compose UI, service orchestration, chat and feature integrations |
| `core` | Room data layer, shared models/preferences and common utilities |
| `playback` | Reusable media queues, equalizer and audio processing |
| `innertube` | Network client for external music metadata and media requests |
| `lyrics` | Lyrics abstraction, registry, lookup and translation adapters |
| `lrclib`, `kugou`, `paxsenixlyrics`, `betterlyrics`, `simpmusic`, `youlyplus` | Lyrics provider-specific implementations |
| `unison` | Unison lyrics/provider integration (distinct from the Listen Together manager in `app`) |
| `shazamkit` | Audio recognition integration |
| `artistvideo` | Artist video provider logic |
| `canvas`, `echomusiccanvas`, `applecanvas` | Animated artwork/canvas provider integrations |

## Repository structure

```text
Selenova/
├── .github/                    # CI, CodeQL and issue templates
├── app/
│   ├── src/main/kotlin/com/music/echo/
│   │   ├── chat/               # Selenova AI assistant
│   │   ├── ui/                 # Compose UI, navigation, player and themes
│   │   ├── viewmodels/         # UI state / orchestration
│   │   ├── playback/           # MusicService and playback integration
│   │   ├── listentogether/     # Shared listening protocol/client
│   │   ├── recognition/       # Audio recognition
│   │   └── di/                 # Dependency injection
│   ├── src/main/cpp/           # Native fingerprinting source
│   ├── src/main/res/           # Android resources
│   ├── src/foss/ and src/gms/  # Variant-specific sources where present
│   └── build.gradle.kts
├── core/                       # Shared data and schemas
├── playback/                   # Audio processing and queues
├── innertube/                  # Content networking
├── lyrics/                     # Lyrics orchestration
├── (provider modules)/         # See complete module map above
├── gradle/                     # Version catalog and Gradle wrapper
├── docs/
│   ├── screenshots/            # All ten PNG files and capture guide
│   ├── ATTRIBUTION.md
│   ├── GITHUB_PUBLISHING.md
│   └── SANITIZATION_REPORT.md
├── .gitignore
├── .gitattributes
├── gradlew / gradlew.bat
├── gradle.properties           # Safe shared settings only
├── local.properties.template  # Copy locally; never commit actual config
├── settings.gradle.kts
├── README.md                   # This document
├── SETUP.md
└── LICENSE
```

## Prerequisites

| Requirement | Recommendation |
|---|---|
| OS | Windows 10/11, macOS or Linux |
| IDE | Android Studio release that supports the configured AGP 9.0.0 / SDK 36 |
| JDK | JDK 21, selected as Gradle JDK |
| Android SDK | Android API 36 platform and Android SDK Build Tools / Platform-Tools |
| NDK | Side-by-side 27.0.12077973 |
| Device | Android 8.0+ phone or compatible emulator (API 26+) |
| RAM | 16 GB recommended for IDE, Kotlin compiler and emulator together; lower-memory systems may need tuned Gradle heaps |
| Network | Access to Gradle distributions, Google Maven, Maven Central, JitPack and configured provider endpoints |
| Git | Git for Windows (or Git on your OS) to publish / clone |

JDK 21 and the Android SDK/NDK are separate prerequisites. The Gradle wrapper downloads the specified Gradle distribution on first use; no separate system Gradle install is needed.

## Quick start on Windows

### 1. Extract the repository

Extract `Selenova_GitHub_Ready.zip` so that `C:\Selenova\README.md`, `C:\Selenova\gradlew.bat` and `C:\Selenova\app\build.gradle.kts` exist. Do not run commands from inside the ZIP or the `app` subfolder.

### 2. Install the toolchain

Install [Android Studio](https://developer.android.com/studio) and [Git for Windows](https://git-scm.com/download/win). In Android Studio, use **Tools → SDK Manager**: install API 36, SDK Platform-Tools, Build Tools and NDK (Side by side) version `27.0.12077973` (enable Show Package Details). Install a JDK 21 if your IDE's bundled runtime is not JDK 21. Set **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** to JDK 21.

### 3. Open Windows Command Prompt (CMD)

```bat
cd /d C:\Selenova
java -version
git --version
```

If `java` is not recognized or is not version 21, set `JAVA_HOME` to your actual JDK installation path and prepend `%JAVA_HOME%\bin` to PATH. In a CMD session, for example (replace the path):

```bat
set "JAVA_HOME=C:\Program Files\Java\jdk-21"
set "PATH=%JAVA_HOME%\bin;%PATH%"
java -version
```

### 4. Configure the local Android SDK

Android Studio normally generates `local.properties` on opening the project. For CMD-only setup:

```bat
copy local.properties.template local.properties
notepad local.properties
```

Replace `sdk.dir=YOUR_ANDROID_SDK_PATH` with the real SDK directory displayed in SDK Manager. Forward slashes avoid Windows properties escaping issues:

```properties
sdk.dir=C:/Users/YOUR_WINDOWS_USERNAME/AppData/Local/Android/Sdk
```

Do not upload `local.properties`. The included `.gitignore` excludes it. Optional credentials can be configured separately; see [configuration](#configuration-and-integrations).

### 5. Build the debug APK

```bat
gradlew.bat --version
gradlew.bat :app:assembleUniversalFossDebug --stacktrace
```

Wait for the local command to complete and check its actual exit result. The expected artifact directory for this variant is `app\build\outputs\apk\universalFoss\debug\`. Find the exact generated filename using:

```bat
dir /s /b app\build\outputs\apk\*.apk
```

If no APK is produced, troubleshoot the build error rather than assuming it succeeded. The standard debug signing config uses `%USERPROFILE%\.android\debug.keystore`; Android Studio/SDK tooling can generate it. If missing, generate it with JDK `keytool` using the normal Android debug credentials (not a release key).

### 6. Install on an emulator or phone

Enable developer options and USB debugging on your phone, accept its debugging prompt, or start an Android Studio emulator. If `adb` is not on PATH:

```bat
set "PATH=%LOCALAPPDATA%\Android\Sdk\platform-tools;%PATH%"
adb devices
```

Run this with one device connected:

```bat
gradlew.bat :app:installUniversalFossDebug
```

Alternatively install the actual APK path reported above using `adb install -r "FULL_PATH_TO_APK"`. Launch **Selenova** on the device. Use the app's Connect Gemini dialog to enable chat with your own authorized key. Optional network features may remain unavailable without valid configurations.

### macOS / Linux command-line equivalent

```bash
chmod +x gradlew
./gradlew --version
./gradlew :app:assembleUniversalFossDebug --stacktrace
./gradlew :app:installUniversalFossDebug
```

Set your local SDK path in `local.properties` or environment and configure JDK 21 before running.

## Android Studio setup

1. Open Android Studio → **Open** → select the `Selenova` root directory (not `app/`).
2. Allow Gradle sync; install requested SDK components if needed. Select JDK 21 as the Gradle JDK.
3. Open **View → Tool Windows → Build Variants** and choose `universalFossDebug` for `app` (or `arm64FossDebug` for an ARM64 phone).
4. Create a virtual device in **Device Manager**, or connect a physical Android device.
5. Choose the `app` run configuration and press Run. Use Logcat to diagnose errors.
6. For chat, supply your own key using Connect Gemini. For network services, configure only authorized service access.

## Build variants and APKs

The source declares two flavor dimensions: ABI and service variant. `foss` and `gms` both exist, despite older upstream setup text suggesting a single variant. The FOSS flavor disables `CAST_AVAILABLE`; it does not certify that every bundled dependency is free of proprietary components.

| Task | Usage |
|---|---|
| `:app:assembleUniversalFossDebug` | Recommended first local build / CI |
| `:app:assembleArm64FossDebug` | ARM64 Android device |
| `:app:assembleX86_64FossDebug` | x86-64 emulator/device |
| `:app:assembleUniversalGmsDebug` | GMS variant; optional provider configuration and Google services |
| `:app:assembleUniversalGmsRelease` | Release build with your own signing configuration |
| `:app:assembleUniversalFossRelease` | FOSS release with signing configuration |

The other ABI flavor names are `armeabi` and `x86`. List tasks with `gradlew.bat :app:tasks --all`. Debug builds use application ID suffix `.debug`. Release builds use code/resource shrinking and require release credentials if signing. The existing application ID belongs to the upstream project; change the ID and any associated OAuth/deep-link/service registrations before independent distribution, after reviewing compatibility. A release APK and Play Store approval are not supplied or implied.

### Release signing (optional)

Use your own signing key stored outside version control. The source resolves `keystore.jks` at the root or `app/keystore/release.keystore`; both locations are ignored. Set `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` in the local environment. Never commit key material or print credentials in screenshots/logs. Review signing and distribution configuration before executing a release task. Do not share debug/release APKs containing private BuildConfig secrets.

## Configuration and integrations

The sanitized source contains no personal embedded Gemini key, Last.fm key/secret, the supplied Firebase file or the removed embedded Google/Apple token literals. Some integration flows may therefore fail until properly authorized configuration is provided.

| Configuration | Where to supply it | Notes |
|---|---|---|
| Android SDK | `local.properties` | Actual `sdk.dir` |
| Gemini chat | In-app **Connect Gemini** dialog | Obtain your own key from [Google AI Studio](https://aistudio.google.com/); never bake into source |
| Last.fm | `LASTFM_API_KEY`, `LASTFM_SECRET` | Optional local properties, user Gradle properties or environment |
| GitHub OAuth | `GH_CLIENT_ID`, `GH_CLIENT_SECRET` | Optional local configuration; review mobile OAuth architecture |
| InnerTube | `INNERTUBE_API_KEY` | Optional local configuration, only if you have appropriate authorized access; do not reuse removed upstream credentials |
| PoToken provider | `PO_TOKEN_API_KEY` | Optional local configuration; missing access may disable affected playback routes |
| Flow Neuroengine | `FLOW_NEURO_BASE_URL`, `FLOW_NEURO_API_KEY` | User Gradle properties; confirm service authorization and availability |
| Firebase/GMS | `app/google-services.json` | Generate from your own authorized Firebase project if applicable; ignored by Git |
| Listen Together | In-app/server configuration; `app/server.json` supplied as source reference | External service required; verify host and terms before use |
| Release signing | Environment + private keystore | Not included |

For private Gradle properties, use `%USERPROFILE%\.gradle\gradle.properties` (Windows) or `~/.gradle/gradle.properties`, outside the repo. The sanitized `gradle.properties` is intentionally tracked with safe build defaults. `local.properties.template` is a safe template, not the actual file. For AI lyrics translation, the separate AI settings may expose provider-specific options; chat and lyrics translation are distinct integrations.

> [!CAUTION]
> A key injected into Android `BuildConfig` is still extractable from the compiled APK. Local build properties protect the Git repository, not the distributed app. A production deployment needs a properly authenticated backend or other provider-approved credential design. Do not embed private OAuth client secrets or unrestricted API keys in public binaries. Rotate or revoke any credentials from the original ZIP that you control; if they belong to another developer, notify the owner rather than attempting to use them.

## Using the application

| Screen | Suggested walkthrough |
|---|---|
| Dashboard | Open the home view, browse content and select a permitted track |
| Search Bar | Enter an artist, track or album name |
| Search Results | Inspect results, open details, play authorized content |
| Media Player | Play/pause, seek, use queue and playback settings |
| Chatbot | Connect Gemini, ask a music-related question, test retry/error state and a non-sensitive attachment |
| Library | Inspect playlists, local items and liked tracks; add/remove a test item |
| History | Play a permitted track and confirm the expected entry |
| Stats | Inspect local playback insights after recorded activity |
| Listen Together | With an authorized server, create/join a session using two devices |
| Settings | Review appearance, playback, privacy, storage and AI options |

The screenshot gallery reflects these ten walkthrough sections. Actual navigation can differ across variants, locale and configuration.

## Permissions, privacy and security

The Android manifest declares internet/network state, notifications, foreground service and media playback, microphone, audio/media storage, Bluetooth and other device/system-related permissions. Grant only the permissions needed for the feature you are using. Microphone access is relevant to recognition; media access supports local playback. Some permissions require runtime approval depending on OS version.

**Data flow:** library/history/preferences are managed on-device. Network requests expose data to the selected external service; Gemini chat sends prompts, optional now-playing metadata and any selected attachments to Google's service. Shared listening uses a remote session server. External login or integration data is subject to the respective provider's terms. Local app-private preferences are not equivalent to hardware-backed encryption. This package adds backup exclusions for the Gemini preference file; it is not a comprehensive privacy/security audit.

**Repository safety:** never commit signing files, SDK paths, personal account details, real API keys, Firebase configuration, logs, device databases or raw network captures. Keep the original ZIP private. Review screenshot content and test data before sharing. Use GitHub secret scanning where available; see [sanitization report](docs/SANITIZATION_REPORT.md).

## Testing and quality assurance

The project contains JUnit test source under `innertube/src/test/` and `canvas/src/test/` (including search and canvas provider tests). Some may require network access. Run locally from the repository root:

```bat
gradlew.bat :innertube:testDebugUnitTest :canvas:testDebugUnitTest --stacktrace
gradlew.bat :app:lintUniversalFossDebug --stacktrace
gradlew.bat :app:assembleUniversalFossDebug --stacktrace
```

Use `gradlew.bat tasks --all` to confirm variant-specific tasks in your installation. Check HTML/XML reports under the relevant module `build/reports/` or `build/test-results/` folders. Do not commit them.

| Manual acceptance test | Expected behavior to verify |
|---|---|
| Clean build | Gradle returns success and produces an installable APK |
| First launch | Selenova opens; navigation responds; no startup crash |
| Playback | Authorized track starts, seeks, pauses, resumes, updates progress |
| Background playback | Notification controls and media session respond |
| Search | Valid query shows results or an appropriate network/empty error |
| Library | Test collection change persists after restart |
| History and stats | Activity reflects played content and stored local data |
| Gemini | Valid key and available model return a response; invalid key/quotas fail gracefully |
| Offline | Local permitted media works; remote-dependent features show errors appropriately |
| Listen Together | Two clients join a permitted server and synchronize within acceptable drift |
| Settings | Changes persist; permission denial is handled |
| Release | Signing, shrinker behavior, permissions, data handling and install/upgrade tested separately |

## Continuous integration

`.github/workflows/android-build.yml` defines a read-only-permission GitHub Actions job for push/pull requests on `main` and manual dispatch. It sets up JDK 21, requests SDK 36/NDK, builds `universalFossDebug` and uploads the debug artifact. No private API keys or release signing secrets are required by this workflow definition. CodeQL workflow is retained and scoped to the debug build. Results depend on runner availability and dependency resolution. Review the **Actions** tab after publishing; a green badge is not included because no workflow result has been established.

## Verification status

| Check | Status |
|---|---|
| Original archive structure inspected | Completed |
| Build/IDE/cache artifacts excluded | Completed |
| Known embedded keys, fallback tokens and local Firebase/SDK config removed or externalized | Completed by targeted scan; not an exhaustive independent secret audit |
| Required source modules, wrapper, Room schemas and license retained | Checked |
| README local gallery paths / PNG filenames | Checked during packaging |
| Android compilation after sanitization | Not executed: Android SDK unavailable in packaging environment |
| Unit tests, lint and emulator smoke tests | Not executed |
| Gemini live requests and remote provider access | Not verified |
| CI workflow results and signed release | Not verified |
| Production security, reliability and store readiness | Not certified |

See the [sanitization report](docs/SANITIZATION_REPORT.md) for changes and verification details.

## Troubleshooting

| Symptom | Action |
|---|---|
| `java` not recognized | Install JDK 21, set `JAVA_HOME` and PATH; use a new CMD window if settings changed globally |
| Gradle uses wrong JDK | Select JDK 21 in IDE and verify `gradlew.bat --version` |
| SDK location not found | Generate `local.properties`, correct `sdk.dir` and sync |
| API 36 / NDK missing | Install exact SDK and NDK components from SDK Manager |
| Dependency resolution failure | Check network/proxy, Maven/JitPack access, Gradle error details and dependency availability |
| Gradle memory error | Close emulator/other apps; tune heap settings in local user Gradle properties based on available RAM |
| Debug keystore missing | Use Android Studio to create the default debug keystore, or generate it locally with keytool |
| Device not found | Run `adb devices`, authorize USB debugging or start a virtual device |
| INSTALL_FAILED_UPDATE_INCOMPATIBLE | Existing install has another signing key; use a compatible key or uninstall only after backing up important data |
| Gemini key required or 401/403 | Reopen Connect Gemini, use your own authorized valid key; check permissions and provider settings |
| Gemini 429 / model unavailable | Check provider quota, billing, available model identifiers and retry after appropriate delay; fallback may also fail |
| Music search/playback fails | Check network, provider service changes, authorized credentials and content rights; use permitted local media to isolate playback |
| Shared session fails | Check server reachability/configuration and whether both clients support the same protocol |
| Blank gallery on GitHub | Confirm all PNG files committed under exact lowercase `docs/screenshots/` names, not merely stored locally |
| CI error | Inspect Actions logs; do not treat workflow definition as a passed build |

## Performance and reliability considerations

The source uses asynchronous network calls, Compose reactive state, local persistence, playback service lifecycle, image loading, cache/download mechanisms, and audio processing. These design choices can reduce redundant work or improve perceived responsiveness, but measured latency, battery consumption, memory use, playback interruption, synchronization drift and model response time are not reported because no benchmarking was performed. For evaluation, measure cold/warm startup, frame timing, network failure recovery, media buffering, and chat request latency on representative devices.

## Limitations and roadmap

- Remote services can change endpoints, enforce quotas or restrict access; use authorized provider access only.
- The project uses upstream identifiers and assets; review naming, branding, rights and associated service configuration for independent releases.
- Gemini is a cloud AI service; outputs can be inaccurate, models may change, and costs or limits can apply.
- No standalone backend is bundled for Listen Together or other remote services.
- App-private preferences and BuildConfig values are not a production secret-management solution.
- Proposed improvements: verified clean builds on multiple Android versions, UI instrumentation tests, dependency and license inventory, secure credential architecture, accessibility audit, network integration tests, profiling and true Selenova screenshot replacements. These are future work, not implemented claims.

## Screenshot maintenance

All gallery paths are relative to the root `README.md`. Save **actual PNG images** (not renamed JPEG files) in `docs/screenshots/` with exact spelling:

| Screenshot | Relative path |
|---|---|
| Dashboard | `docs/screenshots/dashboard.png` |
| Media Player | `docs/screenshots/media-player.png` |
| Chatbot | `docs/screenshots/chatbot.png` |
| Search Results | `docs/screenshots/search-results.png` |
| Settings | `docs/screenshots/settings.png` |
| History | `docs/screenshots/history.png` |
| Listen Together | `docs/screenshots/listen-together.png` |
| Library | `docs/screenshots/library.png` |
| Stats | `docs/screenshots/stats.png` |
| Search Bar | `docs/screenshots/search-bar.png` |

For example, from the project root with a device connected and Dashboard visible:

```bat
adb shell screencap -p /sdcard/selenova.png
adb pull /sdcard/selenova.png docs/screenshots/dashboard.png
adb shell rm /sdcard/selenova.png
```

Repeat for each screen. You can also use the Android emulator's screenshot control or take screenshots on a phone and transfer the PNGs. Hide credentials, private account information, notification content and personal data; use material you have permission to publish. Replace images in place; do not change the README paths. After all ten are replaced, update the temporary-reference notice in the Screenshots section and the screenshot folder guide to indicate genuine captures, without claiming untested functionality.

## GitHub publishing

See the detailed [Windows GitHub publishing guide](docs/GITHUB_PUBLISHING.md), including repository creation, CMD commands, credential review, staging, push, screenshot updates, GitHub Actions and portfolio presentation. Start with a private repository until you have completed credential and license review. Do not upload the original archive, `build/` directories, or a ZIP as the only repository content.

## Contributing

Create a branch from `main`, keep changes focused, use clear commit messages, preserve upstream copyright and license notices, and add tests for changes. Open a pull request explaining the rationale, verification performed and any limitations. See [upstream contributing guidelines](CONTRIBUTING.md) and [design guidelines](DESIGN.md); adjust any upstream-specific submission rules for your own repository. Report vulnerabilities privately to the applicable maintainer, not in public issues. The existing [security policy](SECURITY.md) is upstream documentation; do not imply that its contact is the maintainer of this adaptation.

## Frequently asked questions

**Is Selenova a web app?** No. It is a multi-module native Android application. It does not require a web development server.

**Can I use it without a Gemini key?** The non-chat portions are separate, but remote media/provider functions may need their own permitted access. Chat requires a valid key and available Gemini models.

**Do I need to run a database server?** No. Room uses embedded SQLite on Android. Never commit a runtime database containing user data.

**Does this repository provide a music server?** No; it contains client software, not a music catalog or shared listening server implementation.

**Are all screenshots current?** Not initially. Replace the supplied upstream images and pending cards with real Selenova captures.

**Is the project production-ready?** Not established. Build, device tests, integration validation, security and distribution checks are required.

## License and attribution

Distributed under the existing [GNU General Public License v3.0](LICENSE). Selenova adapts [Echo Music](https://github.com/EchoMusicApp/Echo-Music), and inherits substantial upstream code and third-party integrations. The original authors retain their copyrights. See [upstream attribution and acknowledgements](docs/ATTRIBUTION.md). Preserve licensing and appropriate source availability when distributing modifications or binaries. Describe your own verified contributions separately; do not claim upstream work as entirely original. The GPL license for software does not grant rights to third-party music, artwork, trademarks or remote service access. Review the applicable terms and copyright permissions before publishing or distributing any media or screenshots.

---

<div align="center">

**Selenova · Android multimedia engineering and AI-assisted interaction**

[Back to top](#selenova)

</div>
