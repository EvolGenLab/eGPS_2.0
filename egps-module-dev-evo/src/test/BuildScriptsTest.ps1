#Requires -Version 7.3

$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
. (Join-Path $repoRoot 'build-support.ps1')

$fixtureRoot = Join-Path ([System.IO.Path]::GetTempPath()) ('egps build test ' + [guid]::NewGuid().ToString('N'))
$fixtureRepo = Join-Path $fixtureRoot 'tutorial'
$fixtureStage = Join-Path $fixtureRepo 'v2'
$missingHostStage = Join-Path $fixtureRepo 'v3'
New-Item -ItemType Directory -Force -Path $fixtureStage, $missingHostStage, (Join-Path $fixtureRepo 'dependency-egps') | Out-Null
Add-Content -LiteralPath (Join-Path $repoRoot 'AGENTS.md') -Encoding utf8 -NoNewline -Value "`n- $(Get-Date -Format o) script verification fixture created: $fixtureRoot; source copies, generated classes and PNG retained here; fixture backup moves are logged in $fixtureRepo/AGENTS.md.`n"
Copy-Item -LiteralPath (Join-Path $repoRoot 'build-support.ps1') -Destination $fixtureRepo
Copy-Item -LiteralPath (Join-Path $repoRoot 'v2_adjusted_adapted_to_eGPS/compile.ps1') -Destination $fixtureStage
Copy-Item -LiteralPath (Join-Path $repoRoot 'v3_using_voice_run_module/compile.ps1') -Destination $missingHostStage
Copy-Item -LiteralPath (Join-Path $repoRoot 'v1_independent_bio_module/src') -Destination $fixtureStage -Recurse

$compileScript = Join-Path $fixtureStage 'compile.ps1'
& $compileScript
$classes = Join-Path $fixtureStage 'out'
if (-not (Test-Path -LiteralPath (Join-Path $classes 'cli/PeptidePropertyCli.class'))) {
    throw 'Compilation in a path containing spaces did not produce the CLI class.'
}
Write-Host '[PASS] Compile script handles paths containing spaces'

Push-Location $fixtureStage
try {
    & java -cp $classes test.AlgorithmUnitTestMain
    & java -cp $classes test.HeadlessPngRenderTestMain
    & java -cp $classes cli.PeptidePropertyCli --algorithm mw --sequence ACDE
    & java -cp $classes cli.PeptidePropertyCli --algorithm gravy --sequence VVVV
} finally {
    Pop-Location
}

$missingHostRejected = $false
try {
    & (Join-Path $missingHostStage 'compile.ps1')
} catch {
    if ($_.Exception.Message -notlike 'Missing eGPS host classes:*') {
        throw
    }
    $missingHostRejected = $true
}
if (-not $missingHostRejected) {
    throw 'A missing host directory should stop compilation.'
}
Write-Host '[PASS] Missing host directory is reported'

# Retain only the CLI source: its unresolved core imports must fail javac.
foreach ($sourceGroup in @('core', 'test', 'app')) {
    Move-BuildBackup (Join-Path $fixtureStage "src/$sourceGroup")
}
$compileFailureRejected = $false
try {
    & $compileScript
} catch [System.Management.Automation.NativeCommandExitException] {
    $compileFailureRejected = $true
}
if (-not $compileFailureRejected) {
    throw 'A failed javac process should terminate the compile script.'
}
Write-Host '[PASS] Native compilation failure propagates to the caller'
Write-Host "Build script checks passed; retained fixtures: $fixtureRoot"
