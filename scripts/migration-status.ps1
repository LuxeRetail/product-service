[CmdletBinding()]
param()

$ErrorActionPreference = 'Stop'
$repo = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $repo
try {
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
        throw 'Java 17 must be available on PATH.'
    }
    Write-Host 'Building Product Service. The first run may download Maven dependencies.'
    if (Test-Path -LiteralPath './mvnw.cmd') {
        & ./mvnw.cmd -B -ntp clean package
    } else {
        if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
            throw 'Maven must be available on PATH.'
        }
        & mvn -B -ntp clean package
    }
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    & java -jar target/app.jar --migrate status
    $result = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $result
