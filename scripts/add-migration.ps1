[CmdletBinding()]
param([Parameter(Position = 0)][string]$Name)

if (-not $PSBoundParameters.ContainsKey('Name')) {
    $Name = Read-Host 'Migration name (for example AddCategoryIndex)'
}
if ($Name -cnotmatch '^[A-Z][A-Za-z0-9]*$') {
    throw 'Use a PascalCase migration name containing letters and digits.'
}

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
    & java -jar target/app.jar --migrate new $Name
    $result = $LASTEXITCODE
} finally {
    Pop-Location
}
exit $result
