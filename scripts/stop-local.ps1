$ErrorActionPreference = "Stop"
$PidFile = "E:\PhoneBridge\data\agent.pid"
if (-not (Test-Path $PidFile)) { Write-Host "No PhoneBridge PID file found."; exit 0 }
$AgentId = [int](Get-Content $PidFile -Raw)
$Process = Get-Process -Id $AgentId -ErrorAction SilentlyContinue
if ($Process) { Stop-Process -Id $AgentId -Force; Write-Host "PhoneBridge stopped." -ForegroundColor Green }
else { Write-Host "PhoneBridge process was not running." }
Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
