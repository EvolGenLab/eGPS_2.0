. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$collectionsRoot = Split-Path -Parent $repoRoot
$egpsShell = Join-Path $collectionsRoot 'egps-shell'
$hostClasses = Join-Path $egpsShell 'out/production/egps-shell'
$dependencyDir = Join-Path $egpsShell 'dependency-egps'
$outDir = Join-Path $stageRoot 'out'
$sourcesFile = Join-Path $stageRoot 'sources.txt'

if (-not (Test-Path $hostClasses)) {
    throw "Missing eGPS host classes: $hostClasses"
}

if (-not (Test-Path $dependencyDir)) {
    throw "Missing eGPS dependency directory: $dependencyDir"
}

Get-ChildItem -Path (Join-Path $stageRoot 'src') -Recurse -Filter *.java |
    Sort-Object FullName |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } |
    Set-Content -Encoding utf8NoBOM $sourcesFile

Move-BuildBackup $outDir
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$classPath = @('.', $hostClasses, (Join-Path $dependencyDir '*')) -join [System.IO.Path]::PathSeparator

Push-Location $repoRoot
try {
    & javac -encoding UTF-8 -cp $classPath -d $outDir "@$sourcesFile"
} finally {
    Pop-Location
}

Write-Host "Compiled v4_modify_module_toplugin into $outDir"
