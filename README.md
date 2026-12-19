# Application PageEvent — Kafka et Spring Cloud Stream

Auteur : Mohammed Yassine Lamhamdi El Alaoui

## Pré-requis
- JDK 21
- Maven 3.9+
- Docker Desktop + Compose pour le parcours conteneurisé, ou Kafka 3.7.1 pour le parcours manuel

## Parcours 1 — Kafka manuel avec ZooKeeper
Depuis PowerShell, dans ce dossier :
```powershell
.\scripts\start-kafka-manual.ps1
.\scripts\test-kafka-manual.ps1
```
Le script crée le topic `manual-test` et affiche les commandes Java du consumer et du producer console à ouvrir dans deux consoles. Arrêt : `.\scripts\stop-kafka-manual.ps1`.
Le script télécharge l'archive Apache Kafka 3.7.1 seulement si elle n'est pas déjà présente. Kafka 3.7.1 conserve le mode ZooKeeper demandé. Les classes Java sont lancées directement car les scripts `.bat` de cette version attendent `wmic`, absent de certaines installations Windows 11.

## Parcours 2 — Docker Compose
```powershell
docker compose up -d --wait
docker compose exec -T kafka-broker kafka-topics --bootstrap-server kafka-broker:29092 --create --if-not-exists --topic docker-test --partitions 1 --replication-factor 1
docker compose exec kafka-broker kafka-console-consumer --bootstrap-server kafka-broker:29092 --topic docker-test --from-beginning
docker compose exec kafka-broker kafka-console-producer --bootstrap-server kafka-broker:29092 --topic docker-test
docker compose down
```
Compose lance ZooKeeper et le broker Kafka. Les ports hôtes `2182` et `9093` sont utilisés pour éviter le conflit avec les ports locaux déjà réservés. Dans le réseau Compose, utiliser `kafka-broker:29092`; depuis l'application sur l'hôte, utiliser `KAFKA_BOOTSTRAP_SERVERS=localhost:9093`.

## Parcours 3 — Application
Démarrer le broker manuellement ou par Compose, puis :
```powershell
$repo = (Resolve-Path '.maven-cache').Path.Replace('\', '/')
mvn "-Dmaven.repo.local=$repo" test package
mvn "-Dmaven.repo.local=$repo" spring-boot:run
```
- `POST http://localhost:8080/pageEvent/publish?name=P1&topic=T2` publie un événement REST sur T2.
- Un Consumer Spring Cloud Stream écoute T2.
- Un Supplier génère un PageEvent par seconde vers T3.
- Kafka Streams groupe par page et calcule le nombre de visites dans des fenêtres de 5 secondes; le résultat sort sur T4.
- Le Consumer T4 maintient un état consultable par `GET /analytics/snapshot`.
- `http://localhost:8080/` affiche les compteurs et leur courbe via Server-Sent Events (`/analytics/events`).

## Notes
Un démarrage Compose exige un moteur Docker actif. Pour le mode manuel, Java 21 doit être dans `PATH`. L'application utilise des topics auto-créés pour une instance locale de développement.

L'application accepte `KAFKA_BOOTSTRAP_SERVERS` (par défaut `localhost:9092`). Avec la configuration Compose ci-dessus, le port hôte `9093` évite les ports locaux déjà réservés; lancer l'application depuis l'hôte avec `$env:KAFKA_BOOTSTRAP_SERVERS='localhost:9093'` avant la commande Maven. Le chemin absolu normalisé du dépôt Maven est nécessaire dans cet environnement pour que Maven retrouve correctement le cache local.
