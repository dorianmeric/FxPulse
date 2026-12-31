<#
.SYNOPSIS
    Builds the FxPulse release APK and makes sure it is signed with
    APK Signature Scheme v1 (JAR), v2, v3 and v4 (.idsig).

.DESCRIPTION
    Steps performed:
      1. Loads the signing credentials from keystore.properties (repo root) or,
         if that file is absent, from the FX_KEYSTORE_FILE / FX_KEYSTORE_PASSWORD /
         FX_KEY_ALIAS / FX_KEY_PASSWORD environment variables.
      2. Runs `gradlew assembleRelease`, which minifies, shrinks resources and signs
         the APK through the `release` signingConfig declared in app/build.gradle.kts
         (v1 + v2 + v3 + v4 enabled).
      3. If the v4 signature sidecar (.idsig) was not emitted, re-signs the APK
         in place with apksigner enabling all four schemes.
      4. Moves the signed APK (and its .idsig) to the repo root, renamed to
         fxpulse-android-<versionName>.apk.
      5. Verifies that v1, v2, v3 and v4 signatures are all present on that final
         artifact before reporting success.

.EXAMPLE
    .\run-me-to-build.ps1
#>
[CmdletBinding()]
param(
    [string]$KeystoreProperties = (Join-Path $PSScriptRoot 'keystore.properties')
)

$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

# ---------------------------------------------------------------------------
# Helpers
# ---------------------------------------------------------------------------
function Read-PropertiesFile {
    param([Parameter(Mandatory)][string]$Path)

    $map = @{}
    if (-not (Test-Path -LiteralPath $Path)) { return $map }

    foreach ($line in Get-Content -LiteralPath $Path) {
        $trimmed = $line.Trim().TrimStart([char]0xFEFF)
        if (-not $trimmed -or $trimmed.StartsWith('#') -or $trimmed.StartsWith('!')) { continue }
        $separator = $trimmed.IndexOf('=')
        if ($separator -lt 1) { continue }
        $key = $trimmed.Substring(0, $separator).Trim()
        $value = $trimmed.Substring($separator + 1).Trim()
        $map[$key] = $value
    }
    return $map
}

function Get-SigningValue {
    param(
        [Parameter(Mandatory)][string]$PropertyName,
        [Parameter(Mandatory)][string]$EnvironmentName
    )

    if ($script:SigningProps.ContainsKey($PropertyName)) {
        $value = $script:SigningProps[$PropertyName]
        if ($value) { return $value }
    }
    return [Environment]::GetEnvironmentVariable($EnvironmentName)
}

function Resolve-ApkSigner {
    $sdkCandidates = @()

    $localProperties = Read-PropertiesFile -Path (Join-Path $PSScriptRoot 'local.properties')
    if ($localProperties.ContainsKey('sdk.dir')) { $sdkCandidates += $localProperties['sdk.dir'] }
    if ($env:ANDROID_HOME) { $sdkCandidates += $env:ANDROID_HOME }
    if ($env:ANDROID_SDK_ROOT) { $sdkCandidates += $env:ANDROID_SDK_ROOT }

    foreach ($candidate in $sdkCandidates) {
        if (-not $candidate) { continue }
        # .properties files use backslashes as escapes, so accept both raw and unescaped forms.
        $paths = @($candidate, ($candidate -replace '\\(.)', '$1'))
        foreach ($sdkDir in $paths) {
            if (-not (Test-Path -LiteralPath $sdkDir)) { continue }
            $buildTools = Join-Path $sdkDir 'build-tools'
            if (-not (Test-Path -LiteralPath $buildTools)) { continue }

            $signer = Get-ChildItem -LiteralPath $buildTools -Directory |
                Sort-Object { try { [version]($_.Name -replace '[^0-9.].*$', '') } catch { [version]'0.0' } } -Descending |
                ForEach-Object { Join-Path $_.FullName 'apksigner.bat' } |
                Where-Object { Test-Path -LiteralPath $_ } |
                Select-Object -First 1

            if ($signer) { return $signer }
        }
    }

    throw 'apksigner.bat not found. Install Android build-tools and set sdk.dir in local.properties (or ANDROID_HOME).'
}

function Invoke-ApkSigner {
    param([Parameter(Mandatory)][string[]]$SignerArguments)

    $output = & $script:ApkSigner @SignerArguments 2>&1 | Out-String
    if ($LASTEXITCODE -ne 0) {
        throw "apksigner $($SignerArguments -join ' ') failed:`n$output"
    }
    return $output
}

# ---------------------------------------------------------------------------
# 1. Resolve signing credentials
# ---------------------------------------------------------------------------
$script:SigningProps = Read-PropertiesFile -Path $KeystoreProperties

$storeFileValue = Get-SigningValue -PropertyName 'storeFile' -EnvironmentName 'FX_KEYSTORE_FILE'
$storePassword = Get-SigningValue -PropertyName 'storePassword' -EnvironmentName 'FX_KEYSTORE_PASSWORD'
$keyAlias = Get-SigningValue -PropertyName 'keyAlias' -EnvironmentName 'FX_KEY_ALIAS'
$keyPassword = Get-SigningValue -PropertyName 'keyPassword' -EnvironmentName 'FX_KEY_PASSWORD'

if (-not $storeFileValue -or -not $storePassword -or -not $keyAlias -or -not $keyPassword) {
    throw @'
Release signing credentials are missing.
Provide them either in keystore.properties at the repo root:
    storeFile=release.jks
    storePassword=<password>
    keyAlias=fxpulse
    keyPassword=<password>
or via the FX_KEYSTORE_FILE, FX_KEYSTORE_PASSWORD, FX_KEY_ALIAS and FX_KEY_PASSWORD environment variables.
'@
}

$keystorePath = @(
    $storeFileValue,
    (Join-Path $PSScriptRoot $storeFileValue),
    (Join-Path (Join-Path $PSScriptRoot 'app') $storeFileValue)
) | Where-Object { $_ -and (Test-Path -LiteralPath $_) } | Select-Object -First 1

if (-not $keystorePath) {
    throw "Keystore not found: $storeFileValue"
}
$keystorePath = (Resolve-Path -LiteralPath $keystorePath).Path

# ---------------------------------------------------------------------------
# 2. Build the release APK (Gradle signs it with v1 + v2 + v3 + v4)
# ---------------------------------------------------------------------------
Write-Host 'Building signed release APK...' -ForegroundColor Cyan
& .\gradlew.bat assembleRelease --console=plain
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }

$apkPath = Join-Path $PSScriptRoot 'app\build\outputs\apk\release\app-release.apk'
$idsigPath = "$apkPath.idsig"

if (-not (Test-Path -LiteralPath $apkPath)) {
    throw "Expected APK not found: $apkPath"
}

$script:ApkSigner = Resolve-ApkSigner

# ---------------------------------------------------------------------------
# 3. Ensure the v4 (.idsig) signature exists; re-sign if necessary
# ---------------------------------------------------------------------------
if (-not (Test-Path -LiteralPath $idsigPath)) {
    Write-Host 'APK Signature Scheme v4 sidecar missing - re-signing with v1/v2/v3/v4...' -ForegroundColor Yellow
    Invoke-ApkSigner -SignerArguments @(
        'sign',
        '--ks', $keystorePath,
        '--ks-key-alias', $keyAlias,
        '--ks-pass', "pass:$storePassword",
        '--key-pass', "pass:$keyPassword",
        '--v1-signing-enabled', 'true',
        '--v2-signing-enabled', 'true',
        '--v3-signing-enabled', 'true',
        '--v4-signing-enabled', 'true',
        '--in', $apkPath
    ) | Out-Null
}

# ---------------------------------------------------------------------------
# 4. Move the signed APK to the repo root as fxpulse-android-<version>.apk
# ---------------------------------------------------------------------------
$buildGradlePath = Join-Path $PSScriptRoot 'app\build.gradle.kts'
$versionMatch = Select-String -Path $buildGradlePath -Pattern 'versionName\s*=\s*"([^"]+)"' | Select-Object -First 1
if (-not $versionMatch) { throw "Could not read versionName from $buildGradlePath" }
$versionName = $versionMatch.Matches[0].Groups[1].Value.Trim()
if (-not $versionName) { throw "versionName in $buildGradlePath is empty" }

$finalApkPath = Join-Path $PSScriptRoot "fxpulse-android-$versionName.apk"
$finalIdsigPath = "$finalApkPath.idsig"

Move-Item -LiteralPath $apkPath -Destination $finalApkPath -Force
Move-Item -LiteralPath $idsigPath -Destination $finalIdsigPath -Force

$apkPath = $finalApkPath
$idsigPath = $finalIdsigPath

# ---------------------------------------------------------------------------
# 5. Verify every signature scheme on the final artifact
# ---------------------------------------------------------------------------
# v1 is only exercised for API 23 and below, so verify it against an explicit SDK range.
$v1Report = Invoke-ApkSigner -SignerArguments @('verify', '--verbose', '--min-sdk-version', '21', '--max-sdk-version', '23', $apkPath)
$defaultReport = Invoke-ApkSigner -SignerArguments @('verify', '--verbose', $apkPath)
$v4Report = Invoke-ApkSigner -SignerArguments @('verify', '--verbose', '--v4-signature-file', $idsigPath, $apkPath)

$hasV1 = $v1Report -match 'Verified using v1 scheme \(JAR signing\): true'
$hasV2 = $defaultReport -match 'Verified using v2 scheme \(APK Signature Scheme v2\): true'
$hasV3 = $defaultReport -match 'Verified using v3 scheme \(APK Signature Scheme v3\): true'
$hasV4 = $v4Report -match 'Verified using v4 scheme \(APK Signature Scheme v4\): true'

$schemeStatus = [ordered]@{ v1 = $hasV1; v2 = $hasV2; v3 = $hasV3; v4 = $hasV4 }
$missing = @($schemeStatus.GetEnumerator() | Where-Object { -not $_.Value } | ForEach-Object { $_.Key })

if ($missing.Count -gt 0) {
    throw "APK signature verification failed: missing scheme(s) $($missing -join ', ')"
}

$certificateLine = ($defaultReport -split "`r?`n" | Where-Object { $_ -match 'Signer #1 certificate DN' } | Select-Object -First 1)
$apkInfo = Get-Item -LiteralPath $apkPath
$idsigInfo = Get-Item -LiteralPath $idsigPath

Write-Host ''
Write-Host 'BUILD + SIGNING SUCCESSFUL' -ForegroundColor Green
Write-Host "  Version      : $versionName"
Write-Host "  APK          : $($apkInfo.FullName) ($([math]::Round($apkInfo.Length / 1MB, 2)) MB)"
Write-Host "  v4 idsig     : $($idsigInfo.FullName) ($($idsigInfo.Length) bytes)"
Write-Host "  Signature v1 : $hasV1"
Write-Host "  Signature v2 : $hasV2"
Write-Host "  Signature v3 : $hasV3"
Write-Host "  Signature v4 : $hasV4"
if ($certificateLine) { Write-Host "  Signer       : $($certificateLine.Trim())" }
