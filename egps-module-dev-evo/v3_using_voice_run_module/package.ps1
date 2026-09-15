param(
    [string]$JarName = 'my_tutorial_v3.jar'
)

. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$collectionsRoot = Split-Path -Parent $repoRoot
$egpsShell = Join-Path $collectionsRoot 'egps-shell'
$hostClasses = Join-Path $egpsShell 'out/production/egps-shell'
$compileDependencyDir = Join-Path $egpsShell 'dependency-egps'
$deployDependencyDir = Join-Path $repoRoot 'dependency-egps'
$packageOutDir = Join-Path $stageRoot 'package-out'
$runtimeSourcesFile = Join-Path $stageRoot 'runtime-sources.txt'
$jarPath = Join-Path $deployDependencyDir $JarName

if (-not (Test-Path $hostClasses)) {
    throw "Missing eGPS host classes: $hostClasses"
}

if (-not (Test-Path $compileDependencyDir)) {
    throw "Missing eGPS compile dependency directory: $compileDependencyDir"
}

if (-not (Test-Path $deployDependencyDir)) {
    throw "Missing local deployment dependency directory: $deployDependencyDir"
}

Get-ChildItem -Path (Join-Path $stageRoot 'src/core'), (Join-Path $stageRoot 'src/voice') -Recurse -Filter *.java |
    Where-Object {
        $_.Name -notlike '*TestMain.java' -and
        $_.Name -ne 'TestSupport.java'
    } |
    Sort-Object FullName |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } |
    Set-Content -Encoding utf8NoBOM $runtimeSourcesFile

Move-BuildBackup $packageOutDir
New-Item -ItemType Directory -Force -Path $packageOutDir | Out-Null

$classPath = @('.', $hostClasses, (Join-Path $compileDependencyDir '*')) -join [System.IO.Path]::PathSeparator

Push-Location $repoRoot
try {
    & javac -encoding UTF-8 -cp $classPath -d $packageOutDir "@$runtimeSourcesFile"
    Move-BuildBackup $jarPath
    & jar --create --file $jarPath -C $packageOutDir .
} finally {
    Pop-Location
}

Write-Host "Packaged $jarPath"
