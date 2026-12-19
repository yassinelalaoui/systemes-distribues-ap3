$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
foreach ($name in @('kafka','zookeeper')) {
    $pidFile = Join-Path $root "data/$name.pid"
    if (Test-Path $pidFile) {
        $processId = [int](Get-Content $pidFile -Raw)
        $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
        if ($process -and $process.ProcessName -eq 'java') { Stop-Process -Id $processId }
        Remove-Item -LiteralPath $pidFile -Force
    }
}
Write-Host 'Kafka et ZooKeeper arrêtés.'
