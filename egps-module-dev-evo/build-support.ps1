#Requires -Version 7.3

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$buildRepoRoot = $PSScriptRoot

function Move-BuildBackup {
    param([Parameter(Mandatory)][string]$Path)

    if (-not (Test-Path -LiteralPath $Path)) {
        return
    }

    $backupDir = Join-Path $buildRepoRoot ('output/build-backups/' + [guid]::NewGuid().ToString('N'))
    $backupPath = Join-Path $backupDir (Split-Path -Leaf $Path)
    New-Item -ItemType Directory -Path $backupDir -Force | Out-Null
    $logPath = Join-Path $buildRepoRoot 'AGENTS.md'
    Add-Content -LiteralPath $logPath -Encoding utf8 -NoNewline -Value "`n- $(Get-Date -Format o) planned build backup: $Path -> $backupPath`n"
    Move-Item -LiteralPath $Path -Destination $backupPath
    Add-Content -LiteralPath $logPath -Encoding utf8 -NoNewline -Value "- $(Get-Date -Format o) completed build backup: $Path -> $backupPath`n"
}
