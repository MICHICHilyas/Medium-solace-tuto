# News App - Solace PubSub+ avec Spring Boot

Application Producer/Consumer utilisant **Solace PubSub+** et **Spring Boot** pour comprendre le pattern Publish/Subscribe.

## Architecture

```
┌──────────────────┐       ┌─────────────────┐       ┌──────────────────┐
│   News Producer  │──────>│  Solace PubSub+  │──────>│  News Consumer   │
│   (port 9080)    │ topic │  (Docker)        │ topic │  (port 9081)     │
└──────────────────┘       └─────────────────┘       └──────────────────┘
```

### Structure des Topics

Le Producer publie sur des topics structurés : `news/{NewsType}/{CountryCode}`

- **NewsType** : `SPORTS`, `ECONOMY`, `HEALTH`, `POLITICS`
- **CountryCode** : `BR` (Brésil), `DE` (Allemagne), `PT` (Portugal), `US` (USA)

### Wildcards pour les Consumers

Les Consumers peuvent s'abonner avec des wildcards :
- `news/>` — toutes les news
- `news/*/BR` — toutes les news du Brésil (peu importe le type)
- `news/HEALTH/>` — toutes les news HEALTH (peu importe le pays)
- `news/SPORTS/DE` — uniquement les news SPORTS d'Allemagne

## Prérequis

- **Java 17+**
- **Docker** (pour Solace PubSub+)

## Démarrage

### 1. Lancer Solace PubSub+ (Docker)

```bash
cd news-app
docker compose up -d
```

> Attendez environ 30 secondes que Solace soit complètement démarré.
> Interface d'administration Solace : http://localhost:8080 (admin/admin)

### 2. Démarrer le News Producer

```bash
cd news-app/news-producer
./mvnw clean spring-boot:run
```
> Sur Windows : `mvnw.cmd clean spring-boot:run`

Le Producer démarre sur le port **9080**.

### 3. Démarrer le News Consumer 1 (News du Brésil)

Dans un autre terminal :

```bash
cd news-app/news-consumer

# Linux/Mac
export NEWS_SUBSCRIPTION="news/*/BR"
./mvnw clean spring-boot:run

# Windows PowerShell
$env:NEWS_SUBSCRIPTION="news/*/BR"
mvnw.cmd clean spring-boot:run
```

### 4. (Optionnel) Démarrer le News Consumer 2 (News HEALTH)

Dans un autre terminal :

```bash
cd news-app/news-consumer

# Linux/Mac
export SERVER_PORT=9082
export NEWS_SUBSCRIPTION="news/HEALTH/>"
./mvnw clean spring-boot:run

# Windows PowerShell
$env:SERVER_PORT="9082"
$env:NEWS_SUBSCRIPTION="news/HEALTH/>"
mvnw.cmd clean spring-boot:run
```

## Tester l'application

### Publier une news spécifique

```bash
# News SPORTS du Brésil (reçue par Consumer 1 uniquement)
curl -X POST http://localhost:9080/api/news \
  -H "Content-Type: application/json" \
  -d '{"type":"SPORTS","countryCode":"BR","title":"Brésil remporte la coupe!"}'

# News HEALTH du Portugal (reçue par Consumer 2 uniquement)
curl -X POST http://localhost:9080/api/news \
  -H "Content-Type: application/json" \
  -d '{"type":"HEALTH","countryCode":"PT","title":"Nouveau vaccin disponible"}'

# News HEALTH du Brésil (reçue par Consumer 1 ET Consumer 2)
curl -X POST http://localhost:9080/api/news \
  -H "Content-Type: application/json" \
  -d '{"type":"HEALTH","countryCode":"BR","title":"Progrès en médecine"}'

# News ECONOMY d'Allemagne (NON reçue par aucun des deux consumers ci-dessus)
curl -X POST http://localhost:9080/api/news \
  -H "Content-Type: application/json" \
  -d '{"type":"ECONOMY","countryCode":"DE","title":"Croissance économique"}'
```

### Publier des news aléatoires

```bash
curl -X POST http://localhost:9080/api/news/random \
  -H "Content-Type: application/json" \
  -d '{"number":5,"delayInMillis":1000}'
```

### Avec PowerShell (Windows)

```powershell
# Publier une news
Invoke-RestMethod -Uri "http://localhost:9080/api/news" -Method Post -ContentType "application/json" -Body '{"type":"SPORTS","countryCode":"BR","title":"Brésil gagne!"}'

# Publier des news aléatoires
Invoke-RestMethod -Uri "http://localhost:9080/api/news/random" -Method Post -ContentType "application/json" -Body '{"number":5,"delayInMillis":1000}'
```

## Arrêt

1. Arrêtez les applications Producer et Consumer avec `Ctrl+C`
2. Arrêtez Solace :

```bash
cd news-app
docker compose down -v
```

## Structure du projet

```
news-app/
├── docker-compose.yml              # Solace PubSub+ container
├── README.md
├── news-producer/                   # Spring Boot Producer App (port 9080)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/java/com/example/newsproducer/
│       ├── NewsProducerApplication.java
│       ├── controller/
│       │   ├── NewsController.java
│       │   ├── CreateNewsRequest.java
│       │   └── CreateRandomNewsRequest.java
│       ├── domain/
│       │   ├── CountryCode.java
│       │   ├── News.java
│       │   └── NewsType.java
│       ├── publisher/
│       │   └── NewsPublisher.java
│       └── service/
│           └── RandomNewsGenerator.java
└── news-consumer/                   # Spring Boot Consumer App (port 9081)
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    └── src/main/java/com/example/newsconsumer/
        ├── NewsConsumerApplication.java
        └── listener/
            ├── News.java
            └── NewsListener.java
```
