$ErrorActionPreference = "Stop"
$Root = "E:\PhoneBridge"
$Python = Join-Path $Root "desktop-agent\.venv\Scripts\python.exe"
if (-not (Test-Path $Python)) { throw "Python environment missing. Run scripts\setup-python.ps1 first." }
New-Item -ItemType Directory -Force -Path (Join-Path $Root "temp"),(Join-Path $Root "logs"),(Join-Path $Root "data") | Out-Null
$env:TEMP = Join-Path $Root "temp"
$env:TMP = Join-Path $Root "temp"
$env:PHONEBRIDGE_ADB = Join-Path $Root "tools\android-platform-tools\adb.exe"
$env:PYTHONDONTWRITEBYTECODE = "1"
$Port = Get-NetTCPConnection -LocalPort 8000 -State Listen -ErrorAction SilentlyContinue
if ($Port) { Write-Host "PhoneBridge is already listening on http://127.0.0.1:8000" -ForegroundColor Yellow; exit 0 }
$Process = Start-Process -FilePath $Python -ArgumentList "-m app.main" -WorkingDirectory (Join-Path $Root "desktop-agent") -WindowStyle Hidden -PassThru
$Process.Id | Set-Content -Path (Join-Path $Root "data\agent.pid")
Start-Sleep -Seconds 2
try {
    Invoke-RestMethod "http://127.0.0.1:8000/api/health" | Format-List
    Write-Host "PhoneBridge started. Open http://127.0.0.1:8000" -ForegroundColor Green
} catch {
    Write-Warning "Agent process started but health check did not respond. Check E:\PhoneBridge\logs and process state."
}
