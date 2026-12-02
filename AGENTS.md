# Carnaval project context

This file is the persistent context for work in this repository. Keep it current when the user makes durable decisions about the project. Record useful decisions, constraints, and current status here; do not copy full conversation transcripts or secrets.

## Project

- Android application project named **Carnaval**.
- Launcher display name: **Letras del Carnaval**.
- The app is about the **Cádiz Carnival**.
- Gradle project includes a single `:app` module.
- App namespace and application ID: `com.example.carnaval`.
- Android configuration currently uses compile SDK 37, target SDK 37, minimum SDK 24, Java 11 compatibility, and version `1.0` (version code 1).
- Android Gradle Plugin version is 9.4.1. Dependencies are managed through `gradle/libs.versions.toml`.
- The launcher activity is `MainActivity`, implemented in Java.
- The app implements the initial local catalogue flow: performance search, grouped song lists, and a lyrics reader with an embedded YouTube player when a video URL is available.

## Product requirements

- The home screen has a search bar. In the first version, search performances by group name or author. Searching individual songs can be added later.
- A search result opens that performance's songs, organized by song type. Selecting a song opens a screen with its YouTube video fixed above independently scrollable lyrics.
- A **performance** is a group's entry for a particular Carnival year. Treat each year as a separate performance, with one group name, one year, one author, and its own songs. Example entries: 2026 — DSAS3 — Jesús Bienvenido; 2025 — Las Ratas — Jesús Bienvenido.
- Each song belongs to one performance and has a title/type, its own YouTube URL, and lyrics. Song types include Presentación, Pasodobles (with multiple songs possible), and Popurrí.
- Start with a small sample catalogue stored locally in an internal database. No external search service is required.
- Suggested implementation sequence: search screen for group/author; performance detail screen listing songs by type; song screen with fixed video and scrollable lyrics.

## Working guidance

- Treat this document as the main project context and update it when enduring requirements, product decisions, or implementation status change.
- Check the repository before assuming a framework, architecture, or feature requirement. Keep implementation aligned with existing Gradle and Android conventions.
- Do not invent product behavior where requirements have not been provided; ask for clarification when a decision materially affects the result.
- Summarize meaningful project decisions and outstanding questions in the sections below so future work can resume without relying on chat history.

## Conversation notes

- Initial request: create a persistent `agents.md` file to save project conversations and serve as the main context. Interpreted the filename as the conventional `AGENTS.md`.
- The user’s original product brief is preserved in `docs/product-context.md`; its requirements have been summarized above as the durable source of context.

## Decisions and requirements

_Add further durable user decisions and requirements here._

## Current status and next steps

- Added Room 2.8.5 and a Java Room data layer: `Performance` and `Song` entities, a DAO for searching by group/author and retrieving songs, and a singleton database accessor.
- The editable catalogue lives in `app/src/main/assets/catalogue.json`; `catalogue-format.md` documents its format. Room imports it when the database is first created. It currently has 20 2026 performances and 159 songs imported from the XLSX catalogue.
- Added the first UI: search performances by group or author, open a performance, and view songs grouped by type with lyrics and a link to the YouTube URL.
- Selecting a song opens a reader screen with an embedded YouTube player fixed above independently scrollable lyrics. YouTube links in `watch`, `youtu.be`, and `/embed/` formats are supported.
- With an empty search, the home screen labels the catalogue list “Sugerencias” and shows up to five recent performances; entering a search shows matching results instead.
- Lyrics in the song reader are centered horizontally.
- The visual palette uses Stage Ivory, Curtain Burgundy, and Theater Gold for navigation and song lists, with a Stage Shadow background and muted ivory lyrics in the player screen. The embedded YouTube player has a gold frame and retains YouTube's built-in playback controls.
- The launcher icon uses `app/src/main/res/drawable/launcher.jpg`; adaptive icons place it inset on a burgundy background so its title stays visible within the launcher mask, and legacy icons use the image directly.
- The launch splash background is black and displays the original `img.png` bitmap directly so the splash artwork is not masked as an adaptive icon. Version-qualified themes cover Android 12+ splash APIs and earlier window backgrounds.
- Song reader back navigation restores the search/list view before reloading the selected performance; an AndroidX `OnBackPressedDispatcher` callback handles this while the reader is open.
- Catalogue lyrics currently have no timing metadata, so automatic active-line highlighting is not available yet.
- `catalogue.json` is still imported only when Room creates the database. After editing it, clear the installed app's storage or reinstall to seed the updated catalogue.
- The current spreadsheet includes the same acts as the earlier DSAS3 and SSSHHHHH samples under the names `Comparsa DSAS3` and `Chirigota Sshhhhhh!!`. Their earlier manually entered song details and video URLs are not in the current catalogue; an original catalogue backup would be needed to restore those exact records.
- `app/src/main/assets/catalogue.json` is generated from workbooks under `tools/catalogue-inputs/` using `tools/convert-xlsx-catalogue.ps1`. The converter merges workbook rows into the existing catalogue and skips duplicate type/title pairs. The current sheet has no author or YouTube video field, so those are empty; its URL is a lyrics source URL and is not used as a video.
- The converter expects the first worksheet to have `Año`, `Agrupación`, `Modalidad`, `Apartado`, and `Letra` in columns A, C, D, E, and F. Known presentation/pasodoble/popurrí modalities use normalized types; other modality labels are preserved for display. Recreate/clear the installed Room database to load regenerated catalogue data.
- The project has no automated test sources yet. `:app:assembleDebug` completed successfully during the pre-commit code review.
- The project currently uses Java source and Java annotation processing; keep that setup unless a deliberate migration is chosen.
