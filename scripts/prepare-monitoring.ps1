# Run from any directory. Do not print secrets or include .env in an archive.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$envPath = Join-Path $root '.env'
if (!(Test-Path -LiteralPath $envPath -PathType Leaf)) { throw 'Missing project .env file.' }
$matchesFound = @(Get-Content -LiteralPath $envPath | Where-Object { $_ -match '^\s*METRICS_PASSWORD\s*=' })
if ($matchesFound.Count -ne 1) { throw 'Define METRICS_PASSWORD exactly once in .env.' }
$password = ($matchesFound[0] -replace '^\s*METRICS_PASSWORD\s*=\s*', '').Trim()
if ($password -notmatch '^[A-Za-z0-9_-]{32,72}$') { throw 'Use an unquoted 32-72 character URL-safe METRICS_PASSWORD in .env.' }
$secretDir = Join-Path $root 'secrets'
New-Item -ItemType Directory -Force -Path $secretDir | Out-Null
$secretPath = Join-Path $secretDir 'metrics_password'
[System.IO.File]::WriteAllText($secretPath, $password, (New-Object System.Text.UTF8Encoding($false)))
Write-Host 'Prometheus metrics password file synchronized (no secret printed).'
Push-Location $root
try {
    docker compose -f compose.yaml config -q
    if ($LASTEXITCODE -ne 0) { throw 'Docker Compose validation failed.' }
    Write-Host 'Compose configuration validated.'
} finally { Pop-Location }
