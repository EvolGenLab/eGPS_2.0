. (Join-Path (Split-Path -Parent $PSScriptRoot) 'build-support.ps1')

$stageRoot = $PSScriptRoot
$repoRoot = Split-Path -Parent $stageRoot
$jarPath = Join-Path $repoRoot 'dependency-egps/my_tutorial_v2.jar'
$tempList = Join-Path $stageRoot 'jar-contents.txt'

if (-not (Test-Path $jarPath)) {
    throw "Missing packaged jar: $jarPath"
}

& jar tf $jarPath | Set-Content -Encoding ascii $tempList
$contents = Get-Content $tempList

if (-not ($contents -contains 'module/PeptidePropertyModuleLoader.class')) {
    throw 'Packaged jar is missing module/PeptidePropertyModuleLoader.class'
}

if (-not ($contents -contains 'module/PeptidePropertyModuleFace.class')) {
    throw 'Packaged jar is missing module/PeptidePropertyModuleFace.class'
}

if (-not ($contents -contains 'core/PeptidePropertyService.class')) {
    throw 'Packaged jar is missing core/PeptidePropertyService.class'
}

if ($contents | Where-Object { $_ -like 'test/*' }) {
    throw 'Packaged jar must not contain test classes'
}

Write-Host "Verified package contents for $jarPath"
