# Booklytics

Personal library and reading tracker for Android: scan a book's ISBN, keep your shelves offline, sync them across devices and see your reading stats.

> Work in progress. Built in public as a portfolio project.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, type-safe Navigation Compose, Coil, Haze (frosted glass) |
| Architecture | MVI / unidirectional data flow, Clean Architecture, offline-first |
| DI | Koin |
| Network | Ktor client + kotlinx.serialization |
| Local data | Room, DataStore |
| Testing | JUnit, MockK, Turbine, Compose UI tests |


## Running locally

1. Open the project in Android Studio (Rabbit or newer — the project uses Kotlin 2.4).

Data: [Open Library](https://openlibrary.org/developers/api). Fonts: Fraunces and Inter (SIL Open Font License).
