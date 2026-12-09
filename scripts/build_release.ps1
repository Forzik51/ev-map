param(
    [Parameter(Mandatory = $true)][string]$ApiUrl,
    [string]$SigningConfigPath = (Join-Path $PSScriptRoot '..\.env.release')
)
$ErrorActionPreference = 'Stop'
$evmapAllowed = @('EVMAP_KEYSTORE_PATH','EVMAP_STORE_PASSWORD','EVMAP_KEY_ALIAS','EVMAP_KEY_PASSWORD')
if (Test-Path -LiteralPath $SigningConfigPath) {
    foreach ($evmapLine in Get-Content -LiteralPath $SigningConfigPath) {
        if ($evmapLine -match '^([A-Z_]+)=(.*)$' -and $Matches[1] -in $evmapAllowed) {
            [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
        }
    }
}
foreach ($evmapName in $evmapAllowed) {
    if (-not [Environment]::GetEnvironmentVariable($evmapName, 'Process')) { throw "Missing $evmapName" }
}
Push-Location (Join-Path $PSScriptRoot '..\mobileApp')
try {
    $env:EVMAP_RELEASE_API_URL = $ApiUrl
    & .\gradlew.bat :app:testReleaseUnitTest :app:assembleRelease -PevmapRequireReleaseSigning=true --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Release build failed.' }
    $evmapApk = Join-Path (Get-Location) 'app\build\outputs\apk\release\app-release.apk'
    $evmapHash = (Get-FileHash -LiteralPath $evmapApk -Algorithm SHA256).Hash.ToLowerInvariant()
    [IO.File]::WriteAllText("$evmapApk.sha256", "$evmapHash  app-release.apk`n")
    Write-Output "Signed APK: $evmapApk"
} finally { Pop-Location }
