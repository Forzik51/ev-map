param(
    [Parameter(Mandatory = $true)][string]$StatePath,
    [Parameter(Mandatory = $true)][ValidatePattern('^emulator-[0-9]+$')][string]$Serial,
    [Parameter(Mandatory = $true)][string]$ApiUrl,
    [string]$AndroidSdk = (Join-Path $env:LOCALAPPDATA 'Android\Sdk')
)
$ErrorActionPreference = 'Stop'
$evmapRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$evmapFixture = Get-Content -LiteralPath $StatePath -Raw | ConvertFrom-Json
if ($evmapFixture.database -ne 'evmap_e2e_test' -or $evmapFixture.baseUrl -notmatch '^http://127\.0\.0\.1:[0-9]+$') {
    throw 'Expected a disposable local E2E API fixture.'
}
$evmapAdb = Join-Path $AndroidSdk 'platform-tools\adb.exe'
$evmapSigner = Get-ChildItem (Join-Path $AndroidSdk 'build-tools\*\apksigner.bat') | Sort-Object FullName -Descending | Select-Object -First 1
if (-not $evmapSigner) { throw 'Android apksigner was not found.' }
if ((& $evmapAdb -s $Serial shell getprop ro.kernel.qemu).Trim() -ne '1') { throw 'Only an emulator is allowed.' }
$evmapAllowed = @('EVMAP_KEYSTORE_PATH','EVMAP_STORE_PASSWORD','EVMAP_KEY_ALIAS','EVMAP_KEY_PASSWORD')
foreach ($evmapLine in Get-Content -LiteralPath (Join-Path $evmapRoot '.env.release')) {
    if ($evmapLine -match '^([A-Z_]+)=(.*)$' -and $Matches[1] -in $evmapAllowed) {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[2], 'Process')
    }
}
$evmapOutput = Join-Path $evmapRoot 'tmp\signed-update'
New-Item -ItemType Directory -Force -Path $evmapOutput | Out-Null
$env:ANDROID_SERIAL = $Serial
$env:EVMAP_DEBUG_API_URL = "http://10.0.2.2:$(([uri]$evmapFixture.baseUrl).Port)/"
Push-Location (Join-Path $evmapRoot 'mobileApp')
try {
    & .\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest -PevmapVersionCode=2 --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'Upgrade baseline build failed.' }
    $evmapBaseline = Join-Path $evmapOutput 'baseline.apk'
    $evmapTests = Join-Path $evmapOutput 'tests.apk'
    foreach ($evmapPair in @(
        @{Source='app\build\outputs\apk\debug\app-debug.apk'; Output=$evmapBaseline},
        @{Source='app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk'; Output=$evmapTests}
    )) {
        & $evmapSigner.FullName sign --ks $env:EVMAP_KEYSTORE_PATH --ks-key-alias $env:EVMAP_KEY_ALIAS `
            --ks-pass env:EVMAP_STORE_PASSWORD --key-pass env:EVMAP_KEY_PASSWORD --out $evmapPair.Output $evmapPair.Source
        if ($LASTEXITCODE -ne 0) { throw 'Signing upgrade test artifacts failed.' }
    }
    & $evmapAdb -s $Serial uninstall com.evmap.mobileapp.test | Out-Null
    & $evmapAdb -s $Serial uninstall com.evmap.mobileapp | Out-Null
    & $evmapAdb -s $Serial install $evmapBaseline
    if ($LASTEXITCODE -ne 0) { throw 'Installing baseline failed.' }
    & $evmapAdb -s $Serial install -t $evmapTests
    if ($LASTEXITCODE -ne 0) { throw 'Installing upgrade test runner failed.' }
    $evmapPrepare = & $evmapAdb -s $Serial shell am instrument -w -e class com.evmap.mobileapp.e2e.UpgradeStateTest `
        -e upgradeStep prepare -e expectedUserId $evmapFixture.userId -e expectedVersion 2 `
        -e fixtureUsername $evmapFixture.username -e fixturePassword $evmapFixture.password `
        com.evmap.mobileapp.test/androidx.test.runner.AndroidJUnitRunner
    $evmapPrepare | Set-Content (Join-Path $evmapOutput 'prepare.txt')
    if (($evmapPrepare -join "`n") -notmatch 'OK \(1 test\)') { throw 'Preparing the persistent upgrade state failed; inspect tmp/signed-update/prepare.txt.' }
    & (Join-Path $PSScriptRoot 'build_release.ps1') -ApiUrl $ApiUrl
    $evmapRelease = Join-Path $evmapRoot 'mobileApp\app\build\outputs\apk\release\app-release.apk'
    & $evmapSigner.FullName verify --verbose $evmapRelease
    if ($LASTEXITCODE -ne 0) { throw 'Release signature verification failed.' }
    & $evmapAdb -s $Serial install -r $evmapRelease
    if ($LASTEXITCODE -ne 0) { throw 'Updating the signed package failed.' }
    $evmapVerify = & $evmapAdb -s $Serial shell am instrument -w -e class com.evmap.mobileapp.e2e.UpgradeStateTest `
        -e upgradeStep verify -e expectedUserId $evmapFixture.userId -e expectedVersion 3 `
        com.evmap.mobileapp.test/androidx.test.runner.AndroidJUnitRunner
    $evmapVerify | Set-Content (Join-Path $evmapOutput 'verify.txt')
    if (($evmapVerify -join "`n") -notmatch 'OK \(1 test\)') { throw 'Signed update lost state; inspect tmp/signed-update/verify.txt.' }
    Write-Output 'Verified version 2 to 3 update: signature, encrypted session and event draft retained.'
} finally { Pop-Location }
