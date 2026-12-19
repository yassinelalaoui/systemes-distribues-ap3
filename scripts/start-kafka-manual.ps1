$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$kafka = Join-Path $root 'kafka_2.13-3.7.1'
$java = (Get-Command java -ErrorAction Stop).Source
if (-not (Test-Path $kafka)) {
    $archive = Join-Path $root 'kafka_2.13-3.7.1.tgz'
    if (-not (Test-Path $archive)) {
        Invoke-WebRequest -Uri 'https://archive.apache.org/dist/kafka/3.7.1/kafka_2.13-3.7.1.tgz' -OutFile $archive
    }
    tar -xzf $archive -C $root
}
$libs = Join-Path $kafka 'libs/*'
$zkConfig = Join-Path $root 'config/zookeeper.properties'
$kafkaConfig = Join-Path $root 'config/server.properties'
$data = Join-Path $root 'data'
New-Item -ItemType Directory -Force -Path (Join-Path $data 'zookeeper'),(Join-Path $data 'manual-kafka-logs') | Out-Null

# Appel Java direct : les scripts .bat Kafka échouent sur les Windows récents sans WMIC.
$zkArgs = "-cp `"$libs`" org.apache.zookeeper.server.quorum.QuorumPeerMain `"$zkConfig`""
$zk = Start-Process -FilePath $java -ArgumentList $zkArgs -WorkingDirectory $root -RedirectStandardOutput (Join-Path $data 'zookeeper.log') -RedirectStandardError (Join-Path $data 'zookeeper-error.log') -WindowStyle Hidden -PassThru
Set-Content -Path (Join-Path $data 'zookeeper.pid') -Value $zk.Id
Start-Sleep -Seconds 5

$brokerArgs = "-cp `"$libs`" kafka.Kafka `"$kafkaConfig`""
$broker = Start-Process -FilePath $java -ArgumentList $brokerArgs -WorkingDirectory $root -RedirectStandardOutput (Join-Path $data 'kafka.log') -RedirectStandardError (Join-Path $data 'kafka-error.log') -WindowStyle Hidden -PassThru
Set-Content -Path (Join-Path $data 'kafka.pid') -Value $broker.Id
Write-Host "ZooKeeper PID $($zk.Id), broker Kafka PID $($broker.Id). Attendez que le port 9092 soit disponible."
