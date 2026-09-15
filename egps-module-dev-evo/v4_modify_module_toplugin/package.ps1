param(
    [string]$JarName = 'my_tutorial_v4_plugin.jar',
    [string]$PluginInstallDir = (Join-Path $HOME '.egps2/config/plugin')
)

. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$collectionsRoot = Split-Path -Parent $repoRoot
$egpsShell = Join-Path $collectionsRoot 'egps-shell'
$hostClasses = Join-Path $egpsShell 'out/production/egps-shell'
$compileDependencyDir = Join-Path $egpsShell 'dependency-egps'
$packageOutDir = Join-Path $stageRoot 'package-out'
$distDir = Join-Path $stageRoot 'dist'
$runtimeSourcesFile = Join-Path $stageRoot 'runtime-sources.txt'
$pluginConfigTemplate = Join-Path $stageRoot 'eGPS2.plugin.properties'
$PluginInstallDir = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($PluginInstallDir)
$distJarPath = Join-Path $distDir $JarName
$installedJarPath = Join-Path $pluginInstallDir $JarName

if (-not (Test-Path $hostClasses)) {
    throw "Missing eGPS host classes: $hostClasses"
}

if (-not (Test-Path $compileDependencyDir)) {
    throw "Missing eGPS compile dependency directory: $compileDependencyDir"
}

if (-not (Test-Path $pluginConfigTemplate)) {
    throw "Missing plugin properties template: $pluginConfigTemplate"
}

Get-ChildItem -Path (Join-Path $stageRoot 'src/core'), (Join-Path $stageRoot 'src/plugin') -Recurse -Filter *.java |
    Sort-Object FullName |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } |
    Set-Content -Encoding utf8NoBOM $runtimeSourcesFile

Move-BuildBackup $packageOutDir
foreach ($dir in @($packageOutDir, $distDir, $pluginInstallDir)) {
    New-Item -ItemType Directory -Force -Path $dir | Out-Null
}

$classPath = @('.', $hostClasses, (Join-Path $compileDependencyDir '*')) -join [System.IO.Path]::PathSeparator

Push-Location $repoRoot
try {
    & javac -encoding UTF-8 -cp $classPath -d $packageOutDir "@$runtimeSourcesFile"
    Copy-Item $pluginConfigTemplate (Join-Path $packageOutDir 'eGPS2.plugin.properties') -Force

    Move-BuildBackup $distJarPath
    & jar --create --file $distJarPath -C $packageOutDir .

    Move-BuildBackup $installedJarPath
    Copy-Item $distJarPath $installedJarPath
} finally {
    Pop-Location
}

Write-Host "Packaged plugin jar: $distJarPath"
Write-Host "Installed plugin jar: $installedJarPath"
