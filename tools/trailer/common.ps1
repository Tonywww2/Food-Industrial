# What the scripts of this folder share: where things are, and which process is the recording instance.
# A place that is not found can be given in the environment variable named beside it.
$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.Encoding]::UTF8

function Find-Place([string]$Variable, [string[]]$Candidates) {
    $given = [Environment]::GetEnvironmentVariable($Variable)
    if ($given) { return $given }
    foreach ($candidate in $Candidates) {
        $found = Get-Item $candidate -ErrorAction SilentlyContinue | Select-Object -Last 1
        if ($found) { return $found.FullName }
    }
    throw "Not found: $($Candidates -join ', '). Set $Variable."
}

$instanceName = 'FI-Trailer'
$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$work = "$repoRoot\build\trailer"
$prism = "$env:APPDATA\PrismLauncher"
$instance = "$(Find-Place 'FI_PRISM_INSTANCES' "$prism\instances")\$instanceName"
$game = "$instance\minecraft"
$driver = "$game\driver"

# The running game. A process that has ended but still hangs in the graphics driver does not count.
function Get-Game {
    Get-CimInstance Win32_Process -Filter "Name='javaw.exe'" | Where-Object {
        $_.CommandLine -match $instanceName -and -not (Get-Process -Id $_.ProcessId -ErrorAction SilentlyContinue).HasExited
    }
}
