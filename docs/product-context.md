# Product context

## Purpose

Letras del Carnaval is an Android app for browsing lyrics from the Cádiz Carnival. The initial product scope is a local catalogue that can be searched without an external search service.

## Main user flows

1. Search for a performance by group name or author.
2. Open a performance and browse its songs grouped by modality.
3. Open a song to read its lyrics and play its YouTube video when a video URL is available.

## Data model

A performance represents one group in one Carnival year and has a group name, year, author, and songs. A song belongs to one performance and has a modality, title, lyrics, and optional YouTube URL. The same group in a different year is a separate performance.

Common modalities include Presentación, Pasodoble, Popurrí, and Cuplé. A performance can contain multiple songs of the same modality.

## Catalogue

The catalogue is bundled locally as JSON and imported into Room when the database is first created. XLSX workbooks can be converted and merged into the catalogue with `tools/convert-xlsx-catalogue.ps1`; see `app/src/main/assets/catalogue-format.md` for the expected worksheet columns and import behavior.
