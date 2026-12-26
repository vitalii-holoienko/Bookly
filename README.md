# Booklytics

Personal library and reading tracker for Android: scan a book's ISBN, keep your shelves offline, sync them across devices and see your reading stats.

> Work in progress. Built in public as a portfolio project.

## Features

- Discover books: trending today, top in your favourite genres, most wanted, new this year
- Search by title or author, or scan a book's ISBN barcode
- Book details with series, similar books and ratings
- Offline library with shelves: want to read, reading, paused, read, dropped
- Reading progress, ratings, yearly reading goal and stats

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, type-safe Navigation Compose, Coil, Haze (frosted glass) |
| Architecture | MVI / unidirectional data flow, Clean Architecture, offline-first |
| DI | Koin |
| Network | Ktor client + kotlinx.serialization |
| Local data | Room, DataStore |
| Testing | JUnit, kotlinx-coroutines-test, Turbine |
| CI | GitHub Actions (unit tests + debug build on every PR) |


## Running locally

1. Open the project in Android Studio (Rabbit or newer — the project uses Kotlin 2.4).
2. Run the `app` configuration. No API keys are needed.
3. Tests: `./gradlew testDebugUnitTest`.

Data: [Open Library](https://openlibrary.org/developers/api). Fonts: Fraunces and Inter (SIL Open Font License).
