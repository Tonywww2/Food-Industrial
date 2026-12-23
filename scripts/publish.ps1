#Requires -Version 5.1
<#
.SYNOPSIS
    Build and publish Food Industrial to CurseForge after confirmation.
.DESCRIPTION
    Uses CURSEFORGE_TOKEN or curseforge.token in the user's Gradle home.
    Run .\scripts\dryrun.ps1 to check the same artifacts without uploading.
.PARAMETER Node
    Limit uploads to one Stonecutter node, e.g. 1.21.1-neoforge, after a partial release.
.PARAMETER Yes
    Skip interactive confirmation for a live upload.
.PARAMETER JavaHome
    Override the Gradle launcher's JDK for this invocation only.
.EXAMPLE
    .\scripts\publish.ps1
.EXAMPLE
    .\scripts\publish.ps1 -Node 26.1.2-neoforge -Yes
#>
[CmdletBinding()]
param(
    [switch]$Yes,
    [string]$JavaHome,
    [string]$Node,
    [switch]$DryRun,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$originalJavaHome = $env:JAVA_HOME
if ($Offline -and -not $DryRun) { throw 'Use -Offline only with -DryRun.' }

function Get-ReleaseProperty([string]$Name) {
    $pattern = '^\s*' + [regex]::Escape($Name) + '\s*=\s*(.+?)\s*$'
    foreach ($line in $properties) {
        if ($line -match $pattern) { return $Matches[1].Trim() }
    }
    throw "Missing $Name in gradle.properties."
}

Push-Location -LiteralPath $repoRoot
try {
    if ($JavaHome) {
        if (-not (Test-Path -LiteralPath (Join-Path $JavaHome 'bin\java.exe') -PathType Leaf)) {
            throw "Invalid JDK directory '$JavaHome'."
        }
        $env:JAVA_HOME = (Resolve-Path -LiteralPath $JavaHome).Path
    }

    $properties = Get-Content -LiteralPath 'gradle.properties' -Encoding UTF8
    $modId = Get-ReleaseProperty 'mod.id'
    $modName = Get-ReleaseProperty 'mod.name'
    $version = Get-ReleaseProperty 'mod.version'
    $projectId = Get-ReleaseProperty 'curseforge.projectId'
    $channel = Get-ReleaseProperty 'curseforge.releaseType'
    $notes = "docs/curseforge/changelog-$version.md"
    if (-not (Test-Path -LiteralPath $notes -PathType Leaf)) { throw "Missing $notes" }

    $nodes = @(Get-ChildItem -LiteralPath 'versions' -Directory |
        Where-Object { (Test-Path -LiteralPath (Join-Path $_.FullName 'gradle.properties')) -and
            (-not $Node -or $_.Name -ceq $Node) } | Sort-Object Name)
    if (!$nodes.Count) { throw "No matching release node '$Node'." }

    $mode = if ($DryRun) { 'DRY RUN' } else { 'PUBLISH' }
    Write-Host "[$mode] $modName $version ($channel) -> CurseForge project $projectId" -ForegroundColor Yellow
    Write-Host "  $notes"
    foreach ($target in $nodes) {
        if ($target.Name -cnotmatch '^([\d.]+)-(forge|neoforge)$') { throw "Unexpected node $target" }
        Write-Host "  $modId-$($Matches[2])-$version+$($Matches[1]).jar  [client + server]"
    }

    $gradleArgs = @('publishAllVersions', '--daemon', '--build-cache', '--max-workers=6', '--console=plain')
    if ($Node) { $gradleArgs += "-Ppublish.node=$Node" }
    if ($DryRun) {
        $gradleArgs += '-Ppublish.dryRun=true'
        if ($Offline) { $gradleArgs += '--offline' }
    } else {
        if (-not $Yes) {
            $answer = Read-Host "Upload the listed $channel files to CurseForge now? [y/N]"
            if ($answer -notmatch '^(y|yes)$') {
                Write-Host 'Cancelled. Nothing uploaded.'
                return
            }
        }
        $gradleArgs += @('-Ppublish.dryRun=false', "-Ppublish.confirm=$projectId/$version/$channel")
    }

    & .\gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle failed (exit $LASTEXITCODE). Check the file list before retrying a live upload."
    }
    if ($DryRun) { Write-Host 'Dry run passed. Nothing uploaded.' -ForegroundColor Green }
    else { Write-Host "Submitted $version. Check the CurseForge dashboard for approval." -ForegroundColor Green }
} finally {
    $env:JAVA_HOME = $originalJavaHome
    Pop-Location
}
