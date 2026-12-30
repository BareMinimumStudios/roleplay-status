param(
    [ValidateSet('both','all','fabric','forge','neoforge')][string]$Loader = 'both',
    [ValidateSet('1.20.1','1.21.1','26.3','26.4','26.4.1')][string]$Minecraft = '1.21.1'
)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    if ($Loader -eq 'both') { $Loader = 'all' }
    python scripts/stage.py --minecraft $Minecraft --loader $Loader
    if ($LASTEXITCODE) { throw 'Invalid target or changelog' }
    $task = if ($Loader -ne 'all' -and $Minecraft -eq '1.21.1') { ":${Loader}:build" } else { 'build' }
    & .\gradlew.bat "-PminecraftTarget=$Minecraft" $task --console=plain
    if ($LASTEXITCODE) { throw 'Build failed' }
    python scripts/stage.py --minecraft $Minecraft --loader $Loader --stage
    if ($LASTEXITCODE) { throw 'Release verification failed' }
} finally {
    Pop-Location
}
