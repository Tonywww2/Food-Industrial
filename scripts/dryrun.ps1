#Requires -Version 5.1
<#
.SYNOPSIS
    Check the Food Industrial release without uploading. Use -Offline with a populated Gradle cache.
#>
[CmdletBinding()]
param(
    [string]$JavaHome,
    [string]$Node,
    [switch]$Offline
)

& (Join-Path $PSScriptRoot 'publish.ps1') -DryRun @PSBoundParameters
