$ErrorActionPreference = "Stop"
$Root = "E:\PhoneBridge"
if (-not (Test-Path "E:\")) { throw "E: drive is not available. PhoneBridge must remain on E:." }
New-Item -ItemType Directory -Force -Path $Root | Out-Null
$Folders = @("temp","logs","data","tools\pip-cache","tools\android-platform-tools","tools\android-sdk","tools\android-user","tools\gradle-cache","tools\jdk","builds\windows","builds\android")
foreach ($Folder in $Folders) { New-Item -ItemType Directory -Force -Path (Join-Path $Root $Folder) | Out-Null }
$env:TEMP = Join-Path $Root "temp"
$env:TMP = Join-Path $Root "temp"
$env:PIP_CACHE_DIR = Join-Path $Root "tools\pip-cache"
$Python = Get-Command py -ErrorAction SilentlyContinue
if (-not $Python) { throw "Python launcher not found. Install Python 3.11+ with its launcher, targeting E:." }
Set-Location $Root
py -3.11 --version
if ($LASTEXITCODE -ne 0) { throw "Python 3.11 was not found." }
$Venv = Join-Path $Root "desktop-agent\.venv"
if (-not (Test-Path $Venv)) { py -3.11 -m venv $Venv }
$Pip = Join-Path $Venv "Scripts\python.exe"
& $Pip -m pip install --upgrade pip
& $Pip -m pip install -r (Join-Path $Root "desktop-agent\requirements.txt")
if ($LASTEXITCODE -ne 0) { throw "Python dependencies failed to install." }
Write-Host "PhoneBridge Python environment is ready under E:\PhoneBridge." -ForegroundColor Green
