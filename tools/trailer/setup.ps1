# setup.ps1 [-Jar <mod jar>]: makes the recording instance, or puts the newest build of the mod into it.
# Without -Jar it takes the newest jar in versions\1.20.1-forge\build\libs.
param([string]$Jar)
. "$PSScriptRoot\common.ps1"

function Get-Download([string]$Url, [string]$File, [string]$Sha256) {
    $path = "$work\downloads\$File"
    if (-not (Test-Path $path)) {
        "downloading $File" | Out-Host
        New-Item -ItemType Directory -Force "$work\downloads" | Out-Null
        [Net.ServicePointManager]::SecurityProtocol = 'Tls12'
        $ProgressPreference = 'SilentlyContinue'
        Invoke-WebRequest $Url -OutFile "$path.part" -UseBasicParsing
        Move-Item "$path.part" $path
    }
    if ((Get-FileHash $path -Algorithm SHA256).Hash -ne $Sha256) { throw "$path is not the expected file: delete it and try again" }
    $path
}

if (Get-Game) { throw 'The recording instance is running. End it first: fi.py trailer stop' }
if (-not $Jar) {
    $Jar = Get-ChildItem "$repoRoot\versions\1.20.1-forge\build\libs\foodindustrial-forge-*.jar" -ErrorAction SilentlyContinue |
        Where-Object Name -NotMatch '-sources|-dev' | Sort-Object LastWriteTime | Select-Object -Last 1 | ForEach-Object FullName
    if (-not $Jar) { throw 'No jar of the mod. Build it first: gradlew :1.20.1-forge:build' }
}

New-Item -ItemType Directory -Force "$game\mods", "$game\config", "$driver\queue" | Out-Null
# only what is missing: settings changed in the instance stay
$template = @{ 'instance.cfg' = $instance; 'mmc-pack.json' = $instance; 'options.txt' = $game; 'replaymod.json' = "$game\config" }
foreach ($file in $template.Keys) {
    if (-not (Test-Path "$($template[$file])\$file")) { Copy-Item "$PSScriptRoot\instance\$file" $template[$file] }
}

# https://www.curseforge.com/minecraft/mc-mods/reforgedplay-mod/files/5637596
$replay = Get-Download 'https://www.curseforge.com/api/v1/mods/1018692/files/5637596/download' 'reforgedplaymod-1.20.1-0.3.1.jar' '00A1F31B05DB4ABEE5E8523CCC00AFF4EC8B96B02C982386D90014276FD4604B'
Get-ChildItem "$game\mods" -Filter 'foodindustrial-*.jar' | Remove-Item
Copy-Item $Jar, $replay "$game\mods"
"mod: $(Split-Path -Leaf $Jar)"

if (-not (Get-ChildItem "$game\ffmpeg" -Recurse -Filter ffmpeg.exe -ErrorAction SilentlyContinue)) {
    $zip = Get-Download 'https://github.com/GyanD/codexffmpeg/releases/download/9.1/ffmpeg-9.1-essentials_build.zip' 'ffmpeg-9.1-essentials_build.zip' 'B9BBBB3ACECE000CBEEC994F856649354E52C773807841E78908374B24D658FD'
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $archive = [IO.Compression.ZipFile]::OpenRead($zip)
    $entry = $archive.Entries | Where-Object Name -eq 'ffmpeg.exe'
    New-Item -ItemType Directory -Force "$game\ffmpeg\bin" | Out-Null
    [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, "$game\ffmpeg\bin\ffmpeg.exe")
    $archive.Dispose()
}

& "$PSScriptRoot\build.ps1"
"ready: $instance"
