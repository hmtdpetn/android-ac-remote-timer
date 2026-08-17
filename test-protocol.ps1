$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$workspaceRoot = Split-Path -Parent $projectRoot
$sdkRoot = Join-Path $workspaceRoot '.android-sdk'
$sdkAndroidJar = Join-Path $sdkRoot 'platforms\android-35\android.jar'
$javaHome = 'C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot'
$javac = Join-Path $javaHome 'bin\javac.exe'
$java = Join-Path $javaHome 'bin\java.exe'
$sourceDir = Join-Path $projectRoot 'app\src\main\java\app\smartremote\timer\ir'
$testSource = Join-Path $projectRoot 'tools\ProtocolSelfTest.java'
$outDir = Join-Path $projectRoot 'build\protocol-test'
$androidJar = Join-Path $projectRoot 'build\protocol-test-android.jar'

if (-not (Test-Path -LiteralPath $sdkAndroidJar -PathType Leaf)) {
    throw "Missing Android API jar: $sdkAndroidJar"
}
Copy-Item -LiteralPath $sdkAndroidJar -Destination $androidJar -Force

New-Item -ItemType Directory -Force -Path $outDir | Out-Null
Get-ChildItem -LiteralPath $outDir -Force -ErrorAction SilentlyContinue | Remove-Item -Recurse -Force
$sources = @(Get-ChildItem -LiteralPath $sourceDir -Filter '*.java' -File | ForEach-Object { $_.FullName })
$sources += $testSource

& $javac -encoding UTF-8 -source 7 -target 7 -classpath $androidJar -d $outDir @sources
if ($LASTEXITCODE -ne 0) { throw "Protocol javac failed with exit code $LASTEXITCODE" }
& $java -cp $outDir app.smartremote.timer.ir.ProtocolSelfTest
if ($LASTEXITCODE -ne 0) { throw "Protocol self-test failed with exit code $LASTEXITCODE" }
