# Contributing to Nova Mobile

Thanks for your interest in contributing! Nova is a community project, and we welcome
issues, ideas, and pull requests of all sizes.

## Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Features](#suggesting-features)
- [Pull Requests](#pull-requests)
- [Style Guide](#style-guide)
- [Project Layout](#project-layout)
- [Testing](#testing)
- [Release Process](#release-process)

## Code of Conduct

This project and everyone participating in it is governed by our [Code of Conduct](./CODE_OF_CONDUCT.md).
By participating, you are expected to uphold it. Please report unacceptable behavior
to `conduct@nova.example`.

## Getting Started

1. **Fork** the repository and **clone** your fork.
2. **Open** the project in Android Studio Koala or later. The IDE will offer to generate
   the Gradle wrapper if it's missing.
3. **Configure** `local.properties` with the path to your Android SDK.
4. **Build** to confirm everything works:
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```
5. **Pick an issue** from the [issue tracker](../../issues) — look for `good first issue`
   or `help wanted` labels if you're new.

## Reporting Bugs

Open a [bug report](../../issues/new?template=bug_report.md) with:

- A clear title
- Steps to reproduce
- Expected vs actual behavior
- Device, OS version, and app version
- Logs (filter by `Nova` in `adb logcat`)
- Screenshots or screen recordings when relevant

## Suggesting Features

Open a [feature request](../../issues/new?template=feature_request.md) describing:

- The problem you're trying to solve
- Your proposed solution
- Alternatives you've considered
- Any mockups or examples

For large features, please open a discussion first to gather community feedback.

## Pull Requests

1. **Create a branch** from `develop` (not `main`):
   ```bash
   git checkout develop
   git pull
   git checkout -b feature/my-improvement
   ```
2. **Commit** in small, logical chunks. Use [Conventional Commits](https://www.conventionalcommits.org/):
   ```
   feat(player): add subtitle style preferences
   fix(downloads): pause when Wi-Fi is lost
   docs: clarify iOS scaffold status
   refactor(domain): split MediaItem from metadata
   test: add unit tests for StremioApi
   ```
3. **Test** your changes:
   ```bash
   ./gradlew :composeApp:test
   ./gradlew :composeApp:lintDebug
   ```
4. **Push** and open a PR against `develop`. Fill in the PR template and
   link any related issues.
5. Wait for review. The PR check workflow must pass before merge.

## Style Guide

- **Kotlin** — official code style. We use `ktlint` with the default profile.
- **Compose** — follow the [Compose API guidelines](https://developer.android.com/develop/ui/compose/architecture).
- **Naming**:
  - Composables: `PascalCase` (`HomeScreen`, `PosterCard`)
  - ViewModels: `<Screen>ViewModel` (`HomeViewModel`)
  - Repositories: `<Domain>Repository` interface, `<Domain>RepositoryImpl` class
  - Models in `domain/model/`: keep them `data class`es, prefer immutability
- **Coroutines** — never use `runBlocking` in production code. Use `viewModelScope`,
  `coroutineScope { }`, or pass a `CoroutineScope` from above.
- **Logging** — use `Kermit` (`Logger.i`, `Logger.e`). Never `println` in shared code.

## Project Layout

```
composeApp/src/
├── commonMain/kotlin/com/nova/mobile/
│   ├── core/        →  infrastructure (DI, network, utils)
│   ├── data/        →  API, DTOs, mappers, repository impls
│   ├── domain/      →  models, repository interfaces, use cases
│   ├── player/      →  PlayerController abstraction
│   └── presentation/→  theme, navigation, screens, viewmodels
├── androidMain/     →  Android-specific (Room, Media3, Activity)
└── iosMain/         →  iOS-specific (in-memory store, stubs)
```

When adding a feature, work from the inside out:

1. **Domain** — define the model and the use case.
2. **Data** — implement the repository method using a new API or DAO query.
3. **Presentation** — wire up a `ViewModel` and update the relevant `Screen`.
4. **Navigation** — if you need a new screen, add a `Route` in `presentation/navigation/Route.kt`.

## Testing

- **Unit tests** — `composeApp/src/commonTest/kotlin/...` for domain and data layer.
  Use the `kotlinx-coroutines-test` library to drive `Flow` and `suspend` functions.
- **Instrumented tests** — `composeApp/src/androidTest/kotlin/...` for Room and
  AndroidX-specific code.
- **Compose UI tests** — use `androidx.compose.ui.test` and `createComposeRule()`.

```bash
./gradlew :composeApp:testDebugUnitTest          # JVM unit tests
./gradlew :composeApp:lintDebug                  # Lint
./gradlew :composeApp:assembleDebug              # Full debug build
```

## Release Process

1. Commits accumulate on `develop`.
2. When ready to release, create a PR from `develop` to `main`.
3. After merge, push a tag: `git tag v0.2.0 && git push --tags`.
4. The `build-apk.yml` workflow builds the release APK and creates a GitHub
   Release with the APKs attached.
5. Edit the release notes on GitHub if needed.

## Questions?

- Open a [discussion](../../discussions)
- Browse the [documentation](../../wiki)
- Reach out to maintainers

Welcome aboard! 🚀
