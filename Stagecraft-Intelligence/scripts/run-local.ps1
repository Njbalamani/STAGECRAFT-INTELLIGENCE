param(
  [int]$BackendPort = 8080,
  [int]$AiPort = 8000,
  [int]$FrontendPort = 5173,
  [switch]$SkipFrontend
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$logDir = Join-Path $env:TEMP "stagecraft-logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

$env:DB_URL = "jdbc:h2:file:$root/storage/stagecraft;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE"
$env:DB_USER = "sa"
$env:DB_PASSWORD = ""
$env:DDL_AUTO = "update"
$env:AI_SERVICE_URL = "http://localhost:$AiPort"
$env:STORAGE_ROOT = (Join-Path $root "storage")
$env:SEED_ENABLED = "true"
$env:SERVER_PORT = "$BackendPort"
$env:CORS_ORIGINS = "http://localhost:$FrontendPort,http://localhost:4173"

Write-Host "Stagecraft local launcher" -ForegroundColor Cyan
Write-Host "  backend  -> http://localhost:$BackendPort" -ForegroundColor Gray
Write-Host "  ai       -> http://localhost:$AiPort" -ForegroundColor Gray
Write-Host "  frontend -> http://localhost:$FrontendPort" -ForegroundColor Gray
Write-Host "  logs     -> $logDir" -ForegroundColor Gray

$ai = Start-Process -FilePath "python" -ArgumentList "-m", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "$AiPort" -WorkingDirectory (Join-Path $root "ai-service") -RedirectStandardOutput (Join-Path $logDir "ai.out.log") -RedirectStandardError (Join-Path $logDir "ai.err.log") -PassThru
Write-Host "AI service PID $($ai.Id)" -ForegroundColor DarkGray

$backend = Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "`"D:\tools\apache-maven-3.9.9\bin\mvn.cmd`" spring-boot:run -Dspring-boot.run.jvmArguments=-Duser.timezone=UTC" -WorkingDirectory (Join-Path $root "backend") -RedirectStandardOutput (Join-Path $logDir "backend.out.log") -RedirectStandardError (Join-Path $logDir "backend.err.log") -PassThru
Write-Host "Backend PID $($backend.Id) (Maven spring-boot:run)" -ForegroundColor DarkGray

if (-not $SkipFrontend) {
  $frontend = Start-Process -FilePath "cmd.exe" -ArgumentList "/c", "npm run dev -- --port $FrontendPort --host" -WorkingDirectory (Join-Path $root "frontend") -RedirectStandardOutput (Join-Path $logDir "frontend.out.log") -RedirectStandardError (Join-Path $logDir "frontend.err.log") -PassThru
  Write-Host "Frontend PID $($frontend.Id)" -ForegroundColor DarkGray
}

Write-Host "`nDemo credentials: admin@stagecraft.io / Admin#2026" -ForegroundColor Green
Write-Host "Stop with: Get-Process -Id $($ai.Id),$($backend.Id) | Stop-Process -Force" -ForegroundColor DarkGray
