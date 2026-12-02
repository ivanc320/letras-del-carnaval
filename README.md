# Letras del Carnaval

**Letras del Carnaval** is a native Android app for browsing lyrics from the Cádiz Carnival. It organizes content by performance: a group’s entry in a specific year, with songs grouped by their carnival modality.

The project brings together a locally searchable catalogue, an on-device database, and a focused reading screen for lyrics and associated YouTube performances.

## Features

- Search performances by group name or author.
- Browse a performance’s songs, grouped by type, such as Presentación, Pasodoble, Popurrí, and Cuplé.
- Read lyrics in a dedicated screen with a YouTube player above the independently scrollable text when a video URL is available.
- Browse recent catalogue suggestions from the home screen.
- Load the catalogue locally, without requiring an external search service.

## Technology

- **Language:** Java, with Java 11 source and target compatibility.
- **Platform:** Android, minimum SDK 24; compile and target SDK 37.
- **Build:** Gradle Kotlin DSL and Android Gradle Plugin 9.4.1.
- **Persistence:** Room 2.8.5 over SQLite, with a one-to-many relationship between performances and songs.
- **UI:** Native Android views, Material Components, and AndroidX Core/AppCompat.
- **Video:** YouTube’s embedded player displayed in an Android `WebView`.
- **Catalogue:** Bundled JSON imported into Room when the database is first created. A PowerShell utility converts XLSX workbooks into the catalogue format.

## Data model

A **performance** represents one group in one Carnival year and stores its group name, year, and author. A **song** belongs to a performance and stores its modality, title, optional YouTube URL, and lyrics. Keeping the year on the performance allows the same group to have separate entries in different years.

The editable catalogue is `app/src/main/assets/catalogue.json`. To import lyrics from an XLSX workbook, use the converter:

```powershell
.\tools\convert-xlsx-catalogue.ps1 tools/catalogue-inputs/letras_carnaval.xlsx
```

The converter merges workbook rows into the existing catalogue and avoids duplicate songs with the same type and title within a performance. It expects the workbook’s first worksheet to contain the documented columns; see [`catalogue-format.md`](app/src/main/assets/catalogue-format.md) for details.

Room seeds the database only when it is first created. After changing the bundled catalogue, clear the app’s storage or reinstall it to load the updated data.

## Build

Open the project in Android Studio, or build the debug APK from the repository root:

```shell
./gradlew :app:assembleDebug
```

On Windows, use:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.
