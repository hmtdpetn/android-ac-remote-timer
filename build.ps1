$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$workspaceRoot = Split-Path -Parent $projectRoot
$sdkRoot = Join-Path $workspaceRoot '.android-sdk'
$javaHome = 'C:\Program Files\Microsoft\jdk-17.0.19.10-hotspot'
$platform = Join-Path $sdkRoot 'platforms\android-35'
$buildTools = Join-Path $sdkRoot 'build-tools\35.0.0'
$sdkAndroidJar = Join-Path $platform 'android.jar'
$aapt2 = Join-Path $buildTools 'aapt2.exe'
$d8 = Join-Path $buildTools 'd8.bat'
$zipalign = Join-Path $buildTools 'zipalign.exe'
$apksigner = Join-Path $buildTools 'apksigner.bat'
$javac = Join-Path $javaHome 'bin\javac.exe'
$jar = Join-Path $javaHome 'bin\jar.exe'
$keytool = Join-Path $javaHome 'bin\keytool.exe'
$ndkRoot = Join-Path $sdkRoot 'ndk\27.2.12479018'
$cmakeRoot = Join-Path $sdkRoot 'cmake\3.22.1'
$cmake = Join-Path $cmakeRoot 'bin\cmake.exe'
$ninja = Join-Path $cmakeRoot 'bin\ninja.exe'
$toolchain = Join-Path $ndkRoot 'build\cmake\android.toolchain.cmake'

foreach ($required in @($sdkAndroidJar, $aapt2, $d8, $zipalign, $apksigner, $javac, $jar, $keytool, $cmake, $ninja, $toolchain)) {
    if (-not (Test-Path -LiteralPath $required -PathType Leaf)) {
        throw "Missing build dependency: $required"
    }
}

$buildRoot = Join-Path $projectRoot 'build'
$classesDir = Join-Path $buildRoot 'classes'
$dexDir = Join-Path $buildRoot 'dex'
$outputsDir = Join-Path $buildRoot 'outputs\apk'
$androidJar = Join-Path $projectRoot 'build\android.jar'
$keyStore = Join-Path $buildRoot 'debug.keystore'
$classesJar = Join-Path $buildRoot 'classes.jar'
$unsignedApk = Join-Path $buildRoot 'unsigned.apk'
$alignedApk = Join-Path $buildRoot 'aligned.apk'
$outputApk = Join-Path $outputsDir 'smart-remote-timer.apk'
$nativePackageRoot = Join-Path $buildRoot 'native-package'
$compiledResources = Join-Path $buildRoot 'compiled-resources.zip'

New-Item -ItemType Directory -Force -Path $buildRoot, $classesDir, $dexDir, $outputsDir | Out-Null
Copy-Item -LiteralPath $sdkAndroidJar -Destination $androidJar -Force
Get-ChildItem -LiteralPath $classesDir -Force -ErrorAction SilentlyContinue | Remove-Item -Recurse -Force
Get-ChildItem -LiteralPath $dexDir -Force -ErrorAction SilentlyContinue | Remove-Item -Recurse -Force
if (Test-Path -LiteralPath $nativePackageRoot) { Remove-Item -LiteralPath $nativePackageRoot -Recurse -Force }
foreach ($generated in @($classesJar, $unsignedApk, $alignedApk, $outputApk, $compiledResources)) {
    if (Test-Path -LiteralPath $generated) { Remove-Item -LiteralPath $generated -Force }
}

$manifest = Join-Path $projectRoot 'app\src\main\AndroidManifest.xml'
$resourceDir = Join-Path $projectRoot 'app\src\main\res'
$sourceDir = Join-Path $projectRoot 'app\src\main\java'
$sources = @(Get-ChildItem -LiteralPath $sourceDir -Filter '*.java' -File -Recurse |
        ForEach-Object { $_.FullName })
if ($sources.Count -eq 0) {
    throw "No Java sources found under $sourceDir"
}

Write-Host 'Compiling Android resources...'
& $aapt2 compile --dir $resourceDir -o $compiledResources
if ($LASTEXITCODE -ne 0) { throw "aapt2 resource compile failed with exit code $LASTEXITCODE" }

Write-Host 'Linking Android manifest and resources...'
$aaptArgs = @(
    'link',
    '--manifest', $manifest,
    '-I', $androidJar,
    '--min-sdk-version', '26',
    '--target-sdk-version', '35',
    '--version-code', '25',
    '--version-name', '2.1.0-alpha.5',
    '-R', $compiledResources,
    '--auto-add-overlay',
    '-o', $unsignedApk
)
& $aapt2 @aaptArgs
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed with exit code $LASTEXITCODE" }

Write-Host 'Compiling Java source...'
$javacArgs = @(
    '-encoding', 'UTF-8',
    '-source', '7',
    '-target', '7',
    '-bootclasspath', $androidJar,
    '-classpath', $androidJar,
    '-d', $classesDir
)
$javacArgs += $sources
& $javac @javacArgs
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }

Write-Host 'Packaging classes...'
$jarCreateArgs = @('cf', $classesJar, '-C', $classesDir, '.')
& $jar @jarCreateArgs
if ($LASTEXITCODE -ne 0) { throw "jar failed with exit code $LASTEXITCODE" }

Write-Host 'Converting classes to DEX...'
$d8Args = @('--lib', $androidJar, '--min-api', '26', '--output', $dexDir, $classesJar)
& $d8 @d8Args
if ($LASTEXITCODE -ne 0) { throw "d8 failed with exit code $LASTEXITCODE" }

Write-Host 'Compiling complete upstream native protocol engine...'
$nativeSource = Join-Path $projectRoot 'app\src\main\cpp'
foreach ($abi in @('arm64-v8a', 'armeabi-v7a')) {
    $nativeBuild = Join-Path $buildRoot ("native-" + $abi)
    $nativeLibDir = Join-Path $nativePackageRoot ("lib\" + $abi)
    if (Test-Path -LiteralPath $nativeBuild) { Remove-Item -LiteralPath $nativeBuild -Recurse -Force }
    New-Item -ItemType Directory -Force -Path $nativeBuild, $nativeLibDir | Out-Null
    $configureArgs = @(
        '-S', $nativeSource, '-B', $nativeBuild, '-G', 'Ninja',
        "-DCMAKE_TOOLCHAIN_FILE=$toolchain", "-DCMAKE_MAKE_PROGRAM=$ninja",
        "-DANDROID_ABI=$abi", '-DANDROID_PLATFORM=android-26',
        '-DCMAKE_BUILD_TYPE=Release'
    )
    & $cmake @configureArgs
    if ($LASTEXITCODE -ne 0) { throw "CMake configure failed for $abi" }
    & $cmake --build $nativeBuild --config Release
    if ($LASTEXITCODE -ne 0) { throw "Native build failed for $abi" }
    Copy-Item -LiteralPath (Join-Path $nativeBuild 'libsmart_remote_ir.so') -Destination $nativeLibDir -Force
}

Write-Host 'Adding DEX to APK...'
$jarUpdateArgs = @('uf', $unsignedApk, '-C', $dexDir, 'classes.dex')
& $jar @jarUpdateArgs
if ($LASTEXITCODE -ne 0) { throw "jar APK update failed with exit code $LASTEXITCODE" }

Write-Host 'Adding native libraries to APK...'
$jarNativeArgs = @('uf', $unsignedApk, '-C', $nativePackageRoot, 'lib')
& $jar @jarNativeArgs
if ($LASTEXITCODE -ne 0) { throw "native APK update failed with exit code $LASTEXITCODE" }

Write-Host 'Generating local debug keystore...'
if (-not (Test-Path -LiteralPath $keyStore -PathType Leaf)) {
    $keytoolArgs = @('-genkeypair', '-v', '-keystore', $keyStore, '-storepass', 'android', '-alias', 'androiddebugkey', '-keypass', 'android', '-dname', 'CN=Android Debug,O=Android,C=US', '-keyalg', 'RSA', '-keysize', '2048', '-validity', '10000')
    & $keytool @keytoolArgs
    if ($LASTEXITCODE -ne 0) { throw "keytool failed with exit code $LASTEXITCODE" }
}

Write-Host 'Aligning and signing APK...'
$zipalignArgs = @('-f', '-p', '4', $unsignedApk, $alignedApk)
& $zipalign @zipalignArgs
if ($LASTEXITCODE -ne 0) { throw "zipalign failed with exit code $LASTEXITCODE" }
$signArgs = @('sign', '--ks', $keyStore, '--ks-pass', 'pass:android', '--key-pass', 'pass:android', '--out', $outputApk, $alignedApk)
& $apksigner @signArgs
if ($LASTEXITCODE -ne 0) { throw "apksigner sign failed with exit code $LASTEXITCODE" }
$verifyArgs = @('verify', '--verbose', $outputApk)
& $apksigner @verifyArgs
if ($LASTEXITCODE -ne 0) { throw "apksigner verify failed with exit code $LASTEXITCODE" }

Write-Host "Built: $outputApk"
