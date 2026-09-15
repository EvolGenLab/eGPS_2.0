. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$dependencyDir = Join-Path $repoRoot 'dependency-egps'
$outDir = Join-Path $stageRoot 'out'
$classPath = @($outDir, (Join-Path $dependencyDir '*')) -join [System.IO.Path]::PathSeparator

& (Join-Path $stageRoot 'compile.ps1')

Push-Location $repoRoot
try {
    & java -cp $classPath test.AlgorithmUnitTestMain
    & java -cp $classPath test.ModuleIntegrationTestMain
} finally {
    Pop-Location
}
