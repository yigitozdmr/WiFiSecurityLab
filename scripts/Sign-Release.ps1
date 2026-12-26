#Requires -Version 7.0
param(
    [Parameter(Mandatory)][string]$SigningDirectory,
    [string]$BuildToolsVersion = '36.0.0'
)

$ErrorActionPreference = 'Stop'
if (!$IsWindows) { throw 'Windows DPAPI is required.' }
$root = Split-Path $PSScriptRoot
$tools = Join-Path $env:ANDROID_HOME "build-tools/$BuildToolsVersion"
$release = Join-Path $root 'app/build/outputs/apk/release'
$metadata = Get-Content (Join-Path $release 'output-metadata.json') -Raw | ConvertFrom-Json
if ($metadata.applicationId -ne 'dev.wifisecuritylab.app' -or $metadata.variantName -ne 'release' -or
    $metadata.elements.Count -ne 1) { throw 'Expected a single release APK.' }

$entry = $metadata.elements[0]
$version = $entry.versionName
if ($version -notmatch '^\d+\.\d+\.\d+$' -or $entry.outputFile -ne 'app-release-unsigned.apk') {
    throw 'Unexpected version or input APK.'
}
$inputApk = Join-Path $release $entry.outputFile
$badging = & "$tools/aapt2.exe" dump badging $inputApk
if ($LASTEXITCODE -or $badging -match '^application-debuggable' -or
    $badging[0] -notlike "package: name='dev.wifisecuritylab.app' versionCode='$($entry.versionCode)' versionName='$version'*") {
    throw 'Unexpected application identity or debuggable release.'
}
& "$tools/zipalign.exe" -c -P 16 4 $inputApk
if ($LASTEXITCODE) { throw 'APK alignment failed.' }

$outDir = New-Item -ItemType Directory -Force (Join-Path $root 'artifacts')
$name = "WiFiSecurityLab-v$version-release.apk"
$output = Join-Path $outDir.FullName $name
if ((Test-Path $output) -or (Test-Path "$output.sha256")) { throw 'Archive the existing release before signing again.' }

$store = Join-Path $SigningDirectory 'release.p12'
$protected = Join-Path $SigningDirectory 'password.dpapi'
$signer = Join-Path $tools 'apksigner.bat'
$certificate = 'd148a00ad557b12ef4f88ca7190c86d6d0ab8694560ea0660dec4f7890684239'
$temp = Join-Path $outDir.FullName "$([guid]::NewGuid()).apk"
try {
    $secret = Get-Content -LiteralPath $protected | ConvertTo-SecureString
    try {
        $env:WIFI_LAB_APK_SECRET = [Net.NetworkCredential]::new('', $secret).Password
        & $signer sign --ks $store --ks-type PKCS12 --ks-key-alias release --ks-pass env:WIFI_LAB_APK_SECRET --key-pass env:WIFI_LAB_APK_SECRET --v4-signing-enabled false --out $temp $inputApk
        if ($LASTEXITCODE) { throw 'APK signing failed.' }
    } finally {
        Remove-Item Env:WIFI_LAB_APK_SECRET -ErrorAction SilentlyContinue
        $secret.Dispose()
    }

    $result = & $signer verify --verbose --print-certs $temp
    if ($LASTEXITCODE -or !($result -match "^Signer #1 certificate SHA-256 digest: $certificate$")) {
        throw 'Release signature verification failed.'
    }
    $result | Where-Object { $_ -match '^Verified using|certificate SHA-256' }
    $hash = (Get-FileHash -LiteralPath $temp -Algorithm SHA256).Hash.ToLowerInvariant()
    Move-Item -LiteralPath $temp -Destination $output
    "$hash  $name" | Set-Content -LiteralPath "$output.sha256" -Encoding ascii
    Write-Output $output
} finally {
    if (Test-Path -LiteralPath $temp) { Remove-Item -LiteralPath $temp }
}
