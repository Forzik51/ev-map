#Requires -Version 7.1
param([string]$JavaHome = $env:JAVA_HOME)
$ErrorActionPreference = 'Stop'
if (-not $JavaHome) { throw 'Set JAVA_HOME to JDK 21.' }
$evmapRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$evmapKeyDirectory = Join-Path $evmapRoot 'mobileApp\signing\local'
$evmapKeyStore = Join-Path $evmapKeyDirectory 'evmap-release.jks'
$evmapSigningFile = Join-Path $evmapRoot '.env.release'
if ((Test-Path -LiteralPath $evmapKeyStore) -or (Test-Path -LiteralPath $evmapSigningFile)) {
    throw 'Signing files already exist. Reuse the existing key; this script never overwrites it.'
}
New-Item -ItemType Directory -Force -Path $evmapKeyDirectory | Out-Null
$evmapIdentity = [Security.Principal.WindowsIdentity]::GetCurrent().Name
$evmapAcl = Get-Acl -LiteralPath $evmapKeyDirectory
$evmapAcl.SetAccessRuleProtection($true, $false)
$evmapRule = [Security.AccessControl.FileSystemAccessRule]::new($evmapIdentity, 'FullControl', 'ContainerInherit,ObjectInherit', 'None', 'Allow')
$evmapAcl.AddAccessRule($evmapRule)
Set-Acl -LiteralPath $evmapKeyDirectory -AclObject $evmapAcl
$evmapRandom = [byte[]]::new(32)
[Security.Cryptography.RandomNumberGenerator]::Fill($evmapRandom)
$env:EVMAP_STORE_PASSWORD = [Convert]::ToHexString($evmapRandom)
$env:EVMAP_KEY_PASSWORD = $env:EVMAP_STORE_PASSWORD
$env:EVMAP_KEY_ALIAS = 'evmap-release'
$env:EVMAP_KEYSTORE_PATH = $evmapKeyStore
& (Join-Path $JavaHome 'bin\keytool.exe') -genkeypair -noprompt -keystore $evmapKeyStore -storetype JKS `
    -storepass:env EVMAP_STORE_PASSWORD -keypass:env EVMAP_KEY_PASSWORD -alias $env:EVMAP_KEY_ALIAS `
    -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Evmap Release, O=Evmap, C=PL'
if ($LASTEXITCODE -ne 0) { throw 'Key generation failed.' }
$evmapContents = @(
    "EVMAP_KEYSTORE_PATH=$evmapKeyStore",
    "EVMAP_STORE_PASSWORD=$env:EVMAP_STORE_PASSWORD",
    "EVMAP_KEY_ALIAS=$env:EVMAP_KEY_ALIAS",
    "EVMAP_KEY_PASSWORD=$env:EVMAP_KEY_PASSWORD"
)
[IO.File]::WriteAllLines($evmapSigningFile, $evmapContents)
$evmapFileAcl = Get-Acl -LiteralPath $evmapSigningFile
$evmapFileAcl.SetAccessRuleProtection($true, $false)
$evmapFileAcl.AddAccessRule([Security.AccessControl.FileSystemAccessRule]::new($evmapIdentity, 'FullControl', 'Allow'))
Set-Acl -LiteralPath $evmapSigningFile -AclObject $evmapFileAcl
Write-Output 'Created the local release keystore and .env.release. Keep both in your private backup.'
