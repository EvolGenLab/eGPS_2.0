. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$dependencyDir = Join-Path $repoRoot 'dependency-egps'
$packageOutDir = Join-Path $stageRoot 'package-out'
$runtimeSourcesFile = Join-Path $stageRoot 'runtime-sources.txt'
$jarName = 'my_tutorial_v2.jar'
$jarPath = Join-Path $repoRoot "dependency-egps/$jarName"

if (-not (Test-Path $dependencyDir)) {
    throw "Missing dependency-egps directory: $dependencyDir"
}

Get-ChildItem -Path (Join-Path $stageRoot 'src/core'), (Join-Path $stageRoot 'src/module') -Recurse -Filter *.java |
    Sort-Object FullName |
    ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' } |
    Set-Content -Encoding utf8NoBOM $runtimeSourcesFile

Move-BuildBackup $packageOutDir
New-Item -ItemType Directory -Force -Path $packageOutDir | Out-Null

$classPath = @('.', (Join-Path $dependencyDir '*')) -join [System.IO.Path]::PathSeparator

Push-Location $repoRoot
try {
    & javac -encoding UTF-8 -cp $classPath -d $packageOutDir "@$runtimeSourcesFile"
    Move-BuildBackup $jarPath
    & jar --create --file $jarPath -C $packageOutDir .
} finally {
    Pop-Location
}

Write-Host "Packaged $jarPath"
