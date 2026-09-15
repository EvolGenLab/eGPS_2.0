param(
    [string]$JarName = 'my_tutorial_v3.jar'
)

. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot

& (Join-Path $stageRoot 'package.ps1') -JarName $JarName

$repoRoot = Split-Path -Parent $stageRoot
$dependencyDir = Join-Path $repoRoot 'dependency-egps'
$jarPath = Join-Path $dependencyDir $JarName

if (-not (Test-Path $jarPath)) {
    throw "Expected packaged jar was not created: $jarPath"
}

$entries = & jar --list --file $jarPath

foreach ($requiredEntry in @(
    'voice/PeptidePropertyVoiceModule.class',
    'voice/PeptidePropertyVoiceExecution.class',
    'core/PeptidePropertyService.class'
)) {
    if (-not ($entries -contains $requiredEntry)) {
        throw "Missing required entry in packaged jar: $requiredEntry"
    }
}

foreach ($forbiddenEntry in @(
    'voice/VoiceModuleExecutionTestMain.class',
    'voice/AlgorithmUnitTestMain.class',
    'voice/TestSupport.class'
)) {
    if ($entries -contains $forbiddenEntry) {
        throw "Packaged jar should not include test class: $forbiddenEntry"
    }
}

Write-Host "Verified packaged jar: $jarPath"
