# stop.ps1: ends the game of the recording instance and nothing else. "quit" in a script is the gentle way.
. "$PSScriptRoot\common.ps1"
foreach ($process in Get-Game) {
    "stopping $($process.ProcessId)"
    Stop-Process -Id $process.ProcessId
}
