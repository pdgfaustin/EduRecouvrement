param(
    [switch]$Tests
)

$ErrorActionPreference = "Stop"

$dir = "$env:LOCALAPPDATA\EduRecouvrement"

$env:EDU_DB_PASSWORD = [System.Net.NetworkCredential]::new(
    "", (Import-Clixml "$dir\db-password.xml")
).Password

$env:EDU_JWT_SECRET = [System.Net.NetworkCredential]::new(
    "", (Import-Clixml "$dir\jwt-secret.xml")
).Password

Set-Location $PSScriptRoot

if ($Tests) {
    mvn clean test
} else {
    mvn spring-boot:run
}