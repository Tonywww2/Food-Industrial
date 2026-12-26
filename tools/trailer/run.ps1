# run.ps1 <script.txt> [seconds]: hands a script to the recording instance, starting it when it is not running, and follows
# driver.log until the script ends. Never touches the mouse, the keyboard or another window.
# Exit code 0: done; 1: a command failed; 3: still running after the given time (it goes on by itself).
param([Parameter(Mandatory)][string]$Script, [int]$Seconds = 150)
. "$PSScriptRoot\common.ps1"
if (-not (Test-Path $instance)) { throw 'There is no recording instance yet: fi.py trailer setup' }
$log = "$driver\driver.log"
$file = Split-Path -Leaf $Script
$running = Get-Game
if (-not $running) {
    $free = (Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory / 1MB
    if ($free -lt 4) { throw ('Only {0:N1} GB of memory is free and the game takes up to 4. Prism would stop at a question that nobody answers.' -f $free) }
}
New-Item -ItemType Directory -Force "$driver\queue" | Out-Null
$seen = if (Test-Path $log) { @(Get-Content $log -Encoding UTF8).Count } else { 0 }
Copy-Item -Force $Script "$driver\queue\$file"
if (-not $running) {
    # the launcher this script started earlier still waits for the ended game and would not start another
    Get-CimInstance Win32_Process -Filter "Name='prismlauncher.exe'" | Where-Object { $_.CommandLine -match "--launch $instanceName" } | ForEach-Object {
        $own = $_.ProcessId
        $busy = Get-CimInstance Win32_Process -Filter "ParentProcessId=$own" | Where-Object { -not (Get-Process -Id $_.ProcessId -ErrorAction SilentlyContinue).HasExited }
        if ($busy) { "launcher $own has another program running: left alone" } else { "closing own launcher $own"; Stop-Process -Id $own -Force -ErrorAction SilentlyContinue; Start-Sleep 2 }
    }
    Start-Process (Find-Place 'FI_PRISM_EXE' "$env:LOCALAPPDATA\Programs\PrismLauncher\prismlauncher.exe", "$env:USERPROFILE\Documents\EX\PrismLauncher\prismlauncher.exe") -ArgumentList '--launch', $instanceName
    'launched'
}

# other work on this computer goes first, on the processor and on the graphics card
Add-Type -Namespace Fi -Name Gpu -MemberDefinition '[DllImport("gdi32.dll")] public static extern int D3DKMTSetProcessSchedulingPriorityClass(IntPtr process, int priority);'
function Set-LowPriority {
    foreach ($process in Get-Game) {
        $own = Get-Process -Id $process.ProcessId -ErrorAction SilentlyContinue
        if ($own -and $own.PriorityClass -ne 'BelowNormal') {
            $own.PriorityClass = 'BelowNormal'
            "low priority for $($own.Id), graphics: $([Fi.Gpu]::D3DKMTSetProcessSchedulingPriorityClass($own.Handle, 1))"
        }
    }
}

$round = 0
$failed = $false
$end = (Get-Date).AddSeconds($Seconds)
while ((Get-Date) -lt $end) {
    Start-Sleep -Milliseconds 700
    if ($round -lt 20 -and (++$round % 4) -eq 0) { Set-LowPriority }
    if (-not (Test-Path $log)) { continue }
    $all = @(Get-Content $log -Encoding UTF8)
    if ($all.Count -gt $seen) {
        $new = $all[$seen..($all.Count - 1)]
        $seen = $all.Count
        $new
        if ($new -match '^\S+ +FAILED') { $failed = $true }
        if ($new -match "^\S+ END $([regex]::Escape($file))") {
            if ($failed) { 'FAILED, see the lines above'; exit 1 }
            'DONE'
            exit 0
        }
    }
}
"still running after $Seconds s, see $log"
exit 3
