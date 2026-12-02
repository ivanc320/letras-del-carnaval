# Catalogue format

`catalogue.json` is generated from one or more Carnival workbooks with:

```powershell
.\tools\convert-xlsx-catalogue.ps1 tools/catalogue-inputs/letras_carnaval.xlsx
```

For future years, pass all workbook paths in the same command so the generated catalogue keeps earlier years too. The converter also merges into the existing output catalogue: existing performances and songs are retained, and workbook songs with an already present type/title pair are not duplicated. The importer reads the first worksheet and expects the columns `Año`, `Agrupación`, `Modalidad`, `Apartado`, and `Letra` in columns A, C, D, E, and F respectively. `Tipo` is currently informational. Each group/year combination becomes one performance; each spreadsheet row becomes a song. The workbook's `URL` points to the lyrics source, not a YouTube video, so it is not used as `youtubeUrl`. The current sheet has no author or YouTube column, so those values are empty.

The converter stores known modalities with stable values (`PRESENTACION`, `PASODOBLE`, `POPURRI`) and keeps other modality labels, such as `Cuplé`, as written in the sheet.

```json
{
  "performances": [
    {
      "groupName": "Group name",
      "year": 2026,
      "author": "Author name",
      "songs": [
        {
          "type": "PRESENTACION",
          "title": "Song title",
          "youtubeUrl": "https://www.youtube.com/watch?v=...",
          "lyrics": "Lyrics go here"
        }
      ]
    }
  ]
}
```

Use `PRESENTACION`, `PASODOBLE`, or `POPURRI` for song `type`; other Spanish modality labels are also supported. A performance can have several songs of the same type. The database imports this file only when first created; after changing the catalogue on an installed app, clear that app's storage or reinstall it to import the revised file.
