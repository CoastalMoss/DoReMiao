# Builds DoReMiao on a local NTFS staging folder to avoid Google DriveFS race conditions,
# runs all unit tests, and copies the resulting APK into .\apk\DoReMiao-debug.apk.
$ErrorActionPreference = 'Stop'

$projDir = $PSScriptRoot
$base = "$env:LOCALAPPDATA\Android"
$stageDir = "$env:LOCALAPPDATA\DoReMiaoStage"

$env:JAVA_HOME = "$base\jdk-17"
$env:ANDROID_HOME = "$base\Sdk"
$env:ANDROID_SDK_ROOT = "$base\Sdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:PATH"

New-Item -ItemType Directory -Force -Path $stageDir | Out-Null

Write-Output "Syncing project files to local NTFS staging folder ($stageDir)..."
# Robocopy exit codes 0-7 indicate success
& robocopy $projDir $stageDir /MIR /XD ".gradle" "build" "app\build" "apk" ".idea" /NFL /NDL /NJH /NJS /NP | Out-Null
if ($LASTEXITCODE -gt 7) {
    throw "Robocopy failed with exit code $LASTEXITCODE"
}

Push-Location $stageDir
try {
    Write-Output "Running unit tests and assembling debug APK..."
    $ErrorActionPreference = 'Continue'
    & .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
    $gradleCode = $LASTEXITCODE
    $ErrorActionPreference = 'Stop'
    if ($gradleCode -ne 0) {
        exit $gradleCode
    }

    $apkSrc = Join-Path $stageDir "app\build\outputs\apk\debug\app-debug.apk"
    if (-not (Test-Path $apkSrc)) {
        throw "Expected APK not found at $apkSrc"
    }

    $apkOutDir = Join-Path $projDir "apk"
    New-Item -ItemType Directory -Force -Path $apkOutDir | Out-Null
    $apkDest = Join-Path $apkOutDir "DoReMiao-debug.apk"
    Copy-Item $apkSrc $apkDest -Force
    $sizeMB = [math]::Round((Get-Item $apkDest).Length / 1MB, 2)
    Write-Output "BUILD_AND_TESTS_OK"
    Write-Output "APK ready at: $apkDest ($sizeMB MB)"
} finally {
    Pop-Location
}
