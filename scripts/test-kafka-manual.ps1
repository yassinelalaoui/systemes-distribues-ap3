$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$java = (Get-Command java -ErrorAction Stop).Source
$libs = Join-Path $root 'kafka_2.13-3.7.1\libs\*'
& $java -cp $libs org.apache.kafka.tools.TopicCommand --bootstrap-server localhost:9092 --create --if-not-exists --topic manual-test --partitions 1 --replication-factor 1
if ($LASTEXITCODE -ne 0) { throw 'La création du topic manual-test a échoué.' }
Write-Host 'Consumer (console 1) :' -ForegroundColor Cyan
Write-Host "java -cp `"$libs`" kafka.tools.ConsoleConsumer --bootstrap-server localhost:9092 --topic manual-test --from-beginning --max-messages 1"
Write-Host 'Producer (console 2) :' -ForegroundColor Cyan
Write-Host "java -cp `"$libs`" kafka.tools.ConsoleProducer --bootstrap-server localhost:9092 --topic manual-test"
