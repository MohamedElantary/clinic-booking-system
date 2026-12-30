$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

if (Test-Path .env) {
    Write-Error ".env already exists, not overwriting it."
}

function New-Secret([int]$bytes) {
    $b = New-Object byte[] $bytes
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
    ([BitConverter]::ToString($b) -replace '-', '').ToLower()
}

$tz = if ($env:APP_TIMEZONE) { $env:APP_TIMEZONE } else { "UTC" }

@"
MYSQL_ROOT_PASSWORD=$(New-Secret 18)
DB_PASSWORD=$(New-Secret 18)
JWT_SECRET=$(New-Secret 32)
APP_TIMEZONE=$tz
"@ | Set-Content -Path .env -Encoding ascii

Write-Host "Created .env with random secrets."