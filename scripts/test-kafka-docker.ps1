$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
  docker compose up -d --wait
  docker compose exec -T kafka-broker kafka-topics --bootstrap-server kafka-broker:29092 --create --if-not-exists --topic docker-test --partitions 1 --replication-factor 1
  Write-Host 'Consumer (terminal 1): docker compose exec kafka-broker kafka-console-consumer --bootstrap-server kafka-broker:29092 --topic docker-test --from-beginning'
  Write-Host 'Producer (terminal 2): docker compose exec kafka-broker kafka-console-producer --bootstrap-server kafka-broker:29092 --topic docker-test'
} finally { Pop-Location }
