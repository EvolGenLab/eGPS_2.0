. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$dependencyDir = Join-Path $repoRoot 'dependency-egps'
$outDir = Join-Path $stageRoot 'out'
$sourcesFile = Join-Path $stageRoot 'sources.txt'

if (-not (Test-Path $dependencyDir)) {
    throw "Missing dependency-egps directory: $dependencyDir"
}

Get-ChildItem -Path (Join-Path $stageRoot 'src') -Recurse -Filter *.java |
    Sort-Object FullName |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } |
    Set-Content -Encoding utf8NoBOM $sourcesFile

Move-BuildBackup $outDir
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$classPath = @('.', (Join-Path $dependencyDir '*')) -join [System.IO.Path]::PathSeparator

Push-Location $repoRoot
try {
    & javac -encoding UTF-8 -cp $classPath -d $outDir "@$sourcesFile"
} finally {
    Pop-Location
}

Write-Host "Compiled v2_adjusted_adapted_to_eGPS into $outDir"
