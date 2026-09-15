param(
    [string]$JarName = 'my_tutorial_v4_plugin.jar',
    [string]$PluginInstallDir = (Join-Path $HOME '.egps2/config/plugin')
)

. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$distJarPath = Join-Path (Join-Path $stageRoot 'dist') $JarName
$PluginInstallDir = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($PluginInstallDir)
$installedJarPath = Join-Path $PluginInstallDir $JarName
$tempExtractDir = Join-Path $stageRoot 'verify-extract'

& (Join-Path $stageRoot 'package.ps1') -JarName $JarName -PluginInstallDir $PluginInstallDir

foreach ($jarPath in @($distJarPath, $installedJarPath)) {
    if (-not (Test-Path $jarPath)) {
        throw "Expected plugin jar was not created: $jarPath"
    }
}

$entries = & jar --list --file $distJarPath

if ((Get-FileHash $distJarPath).Hash -ne (Get-FileHash $installedJarPath).Hash) {
    throw 'Installed plugin differs from the packaged jar.'
}

foreach ($requiredEntry in @(
    'eGPS2.plugin.properties',
    'plugin/PeptidePropertyVoicePlugin.class',
    'plugin/PeptidePropertyPluginExecution.class',
    'core/PeptidePropertyService.class'
)) {
    if (-not ($entries -contains $requiredEntry)) {
        throw "Missing required entry in packaged jar: $requiredEntry"
    }
}

foreach ($forbiddenEntry in @(
    'test/PluginModuleExecutionTestMain.class',
    'test/AlgorithmUnitTestMain.class',
    'test/TestSupport.class'
)) {
    if ($entries -contains $forbiddenEntry) {
        throw "Packaged jar should not include test class: $forbiddenEntry"
    }
}

Move-BuildBackup $tempExtractDir
New-Item -ItemType Directory -Force -Path $tempExtractDir | Out-Null

Push-Location $tempExtractDir
try {
    & jar --extract --file $distJarPath eGPS2.plugin.properties
} finally {
    Pop-Location
}

$propertiesPath = Join-Path $tempExtractDir 'eGPS2.plugin.properties'
if (-not (Test-Path $propertiesPath)) {
    throw 'Failed to extract eGPS2.plugin.properties from the packaged jar.'
}

$propertiesText = Get-Content $propertiesPath -Raw
if (-not $propertiesText.Contains('launchClass=plugin.PeptidePropertyVoicePlugin')) {
    throw 'Plugin properties must point to plugin.PeptidePropertyVoicePlugin.'
}

Move-BuildBackup $tempExtractDir

Write-Host "Verified plugin jar: $distJarPath"
Write-Host "Verified installed plugin jar: $installedJarPath"
