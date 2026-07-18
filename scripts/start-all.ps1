param(
  [switch]$SkipInfra,
  [switch]$SkipFrontend
)

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..")
$LogDir = Join-Path $Root "logs"
$PidFile = Join-Path $LogDir "pids.txt"
$EnvFile = Join-Path $Root ".env"

New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
Set-Content -Path $PidFile -Value "" -Encoding UTF8

function Require-Command($Name) {
  if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
    throw "Missing command: $Name"
  }
}

function Load-DotEnv($Path) {
  if (-not (Test-Path $Path)) { return }
  Get-Content $Path | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#") -or -not $line.Contains("=")) { return }
    $key, $value = $line.Split("=", 2)
    [Environment]::SetEnvironmentVariable($key.Trim(), $value.Trim(), "Process")
  }
}

function Set-DefaultEnv($Name, $Value) {
  if ([string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($Name, "Process"))) {
    [Environment]::SetEnvironmentVariable($Name, $Value, "Process")
  }
}

function Start-ServiceProcess($Name, $WorkingDirectory, $CommandLine) {
  $log = Join-Path $LogDir "$Name.log"
  $err = Join-Path $LogDir "$Name.err.log"
  $process = Start-Process -FilePath "powershell" `
    -ArgumentList "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", $CommandLine `
    -WorkingDirectory $WorkingDirectory `
    -RedirectStandardOutput $log `
    -RedirectStandardError $err `
    -WindowStyle Hidden `
    -PassThru
  Add-Content -Path $PidFile -Value "$($process.Id) $Name" -Encoding UTF8
  Write-Host "started $Name pid=$($process.Id) log=$log"
}

Require-Command java
Require-Command mvn
Require-Command node
Require-Command pnpm
if (-not $SkipInfra) {
  Require-Command docker
}
if (Get-Command mysql -ErrorAction SilentlyContinue) {
  Write-Host "mysql client found"
} else {
  Write-Host "mysql client not found; docker compose MySQL will still be started when available"
}

Load-DotEnv $EnvFile
Set-DefaultEnv MYSQL_HOST "127.0.0.1"
Set-DefaultEnv MYSQL_PORT "3306"
Set-DefaultEnv MYSQL_DATABASE "campus_secondhand"
Set-DefaultEnv MYSQL_USER "root"
if ([string]::IsNullOrWhiteSpace($env:MYSQL_USERNAME)) { $env:MYSQL_USERNAME = $env:MYSQL_USER }
Set-DefaultEnv JWT_SECRET "campus-demo-jwt-secret-change-before-real-use-2026"
Set-DefaultEnv INTERNAL_TOKEN "campus-demo-internal-token-change-before-real-use-2026"
Set-DefaultEnv UPLOAD_ROOT (Join-Path $Root "uploads")
Set-DefaultEnv AI_FAKE_MODE "true"

if (-not $SkipInfra) {
  Push-Location $Root
  docker compose up -d mysql redis
  Pop-Location
}

$backend = Join-Path $Root "backend"
$services = @(
  "auth-service",
  "user-service",
  "product-service",
  "file-service",
  "ai-service",
  "message-service",
  "favorite-service",
  "report-service",
  "admin-service",
  "api-gateway"
)

foreach ($service in $services) {
  Start-ServiceProcess $service $backend "mvn -pl $service spring-boot:run -Dspring-boot.run.profiles=dev"
  Start-Sleep -Seconds 3
}

if (-not $SkipFrontend) {
  $frontend = Join-Path $Root "frontend"
  Start-ServiceProcess "frontend" $frontend "pnpm dev"
}

Write-Host "All requested services started. PID file: $PidFile"
