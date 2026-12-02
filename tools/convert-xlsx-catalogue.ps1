param(
    [Parameter(Mandatory = $true, Position = 0)]
    [string[]] $Workbook,
    [string] $Output = "app/src/main/assets/catalogue.json"
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$performances = @{}

# Keep catalogue entries already present in the output, then add workbook rows.
# This lets future yearly imports extend the catalogue instead of replacing it.
if (Test-Path -LiteralPath $Output) {
    $existingCatalogue = Get-Content -LiteralPath $Output -Raw | ConvertFrom-Json
    foreach ($performance in $existingCatalogue.performances) {
        $key = "$($performance.year)|$($performance.groupName)"
        if (-not $performances.ContainsKey($key)) {
            $performances[$key] = [ordered]@{
                groupName = $performance.groupName
                year = [int]$performance.year
                author = [string]$performance.author
                songs = [Collections.Generic.List[object]]::new()
            }
        }
        foreach ($song in $performance.songs) {
            $performances[$key].songs.Add([ordered]@{
                type = $song.type
                title = $song.title
                youtubeUrl = $song.youtubeUrl
                lyrics = $song.lyrics
            })
        }
    }
}

function Get-CellColumn([string] $reference) {
    $letters = [regex]::Match($reference, '^[A-Z]+').Value
    $column = 0
    foreach ($letter in $letters.ToCharArray()) {
        $column = ($column * 26) + ([int]$letter - [int][char]'A' + 1)
    }
    return $column
}

foreach ($file in $Workbook) {
    $path = (Resolve-Path $file).Path
    $archive = [IO.Compression.ZipFile]::OpenRead($path)
    try {
        $shared = @()
        $sharedEntry = $archive.GetEntry('xl/sharedStrings.xml')
        if ($sharedEntry) {
            $reader = [IO.StreamReader]::new($sharedEntry.Open())
            try { [xml]$sharedXml = $reader.ReadToEnd() } finally { $reader.Dispose() }
            foreach ($item in $sharedXml.SelectNodes('//*[local-name()="si"]')) {
                $shared += (($item.SelectNodes('.//*[local-name()="t"]') | ForEach-Object { $_.InnerText }) -join '')
            }
        }

        $sheetEntry = $archive.GetEntry('xl/worksheets/sheet1.xml')
        if (-not $sheetEntry) { throw "No first worksheet found in $path" }
        $reader = [IO.StreamReader]::new($sheetEntry.Open())
        try { [xml]$sheet = $reader.ReadToEnd() } finally { $reader.Dispose() }

        foreach ($row in $sheet.SelectNodes('//*[local-name()="sheetData"]/*[local-name()="row"]')) {
            $cells = @{}
            foreach ($cell in $row.SelectNodes('./*[local-name()="c"]')) {
                $index = Get-CellColumn $cell.GetAttribute('r')
                $value = $cell.SelectSingleNode('./*[local-name()="v"]')
                $text = if ($value) { $value.InnerText } else { '' }
                if ($cell.GetAttribute('t') -eq 's' -and $text -ne '') { $text = $shared[[int]$text] }
                elseif ($cell.GetAttribute('t') -eq 'inlineStr') {
                    $text = (($cell.SelectNodes('.//*[local-name()="t"]') | ForEach-Object { $_.InnerText }) -join '')
                }
                $cells[$index] = $text
            }
            if (-not $cells.ContainsKey(1) -or -not $cells.ContainsKey(3)) { continue }
            $year = 0
            if (-not [int]::TryParse([string]$cells[1], [ref]$year)) { continue }
            $groupName = ([string]$cells[3]).Trim()
            $modality = ([string]$cells[4]).Trim()
            $title = ([string]$cells[5]).Trim()
            $lyrics = [string]$cells[6]
            if (-not $groupName -or -not $title -or -not $lyrics) { continue }

            $key = "$year|$groupName"
            if (-not $performances.ContainsKey($key)) {
                $performances[$key] = [ordered]@{
                    groupName = $groupName
                    year = $year
                    author = ''
                    songs = [Collections.Generic.List[object]]::new()
                }
            }
            $normalizedModality = $modality.ToUpperInvariant().Normalize([Text.NormalizationForm]::FormD) -replace '\p{Mn}', ''
            $type = switch ($normalizedModality) {
                'PRESENTACION' { 'PRESENTACION'; break }
                'PASODOBLE' { 'PASODOBLE'; break }
                'PASODOBLES' { 'PASODOBLE'; break }
                'POPURRI' { 'POPURRI'; break }
                default { $modality }
            }
            $alreadyImported = $false
            foreach ($existingSong in $performances[$key].songs) {
                if ($existingSong.type -eq $type -and $existingSong.title -eq $title) {
                    $alreadyImported = $true
                    break
                }
            }
            if (-not $alreadyImported) {
                $performances[$key].songs.Add([ordered]@{
                    type = $type
                    title = $title
                    youtubeUrl = ''
                    lyrics = $lyrics
                })
            }
        }
    } finally { $archive.Dispose() }
}

$catalogue = [ordered]@{ performances = @($performances.Values | Sort-Object @{ Expression = 'year'; Descending = $true }, groupName) }
$json = ConvertTo-Json -InputObject $catalogue -Depth 8
[System.IO.File]::WriteAllText($Output, $json, [System.Text.UTF8Encoding]::new($false))
Write-Output "Wrote $($catalogue.performances.Count) performances to $Output"
