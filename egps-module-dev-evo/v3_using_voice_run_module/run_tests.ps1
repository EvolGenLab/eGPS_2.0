. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$collectionsRoot = Split-Path -Parent $repoRoot
$egpsShell = Join-Path $collectionsRoot 'egps-shell'
$hostClasses = Join-Path $egpsShell 'out/production/egps-shell'
$dependencyDir = Join-Path $egpsShell 'dependency-egps'
$outDir = Join-Path $stageRoot 'out'
$classPath = @($outDir, $hostClasses, (Join-Path $dependencyDir '*')) -join [System.IO.Path]::PathSeparator

& (Join-Path $stageRoot 'compile.ps1')

Push-Location $repoRoot
try {
    & java -cp $classPath voice.AlgorithmUnitTestMain
    & java -cp $classPath voice.VoiceModuleExecutionTestMain
} finally {
    Pop-Location
}
