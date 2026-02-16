# Country Routing Service

Spring Boot REST API služba pro výpočet pozemních tras mezi zeměmi na základě hraničních spojení.

## 🚀 Quick Start

### Docker
```bash
# Spustit aplikaci
docker-compose up -d
```

### Maven
```bash
# Spustit aplikaci
./.mvn/wrapper-scripts/mvnw spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Přehled

Tato služba poskytuje **dva různé přístupy** pro nalezení nejkratší pozemní trasy mezi zeměmi. Můžete si vybrat přístup, který nejlépe vyhovuje vašim potřebám.

### Přístup 1: On-Demand BFS (Výchozí)
- **Endpoint**: `/routing/{origin}/{destination}`
- Vypočítává trasy za běhu pomocí BFS algoritmu
- ✅ Nižší požadavky na úložiště
- ✅ Vždy aktuální data
- ✅ Využívá in-memory cache
- ⚠️ Variabilní rychlost odpovědi

### Přístup 2: Předpočítané trasy (Rychlejší)
- **Endpoint**: `/routing/v2/{origin}/{destination}`  
- Používá předpočítané trasy z databáze
- ✅ Konzistentní rychlá odpověď (1-5ms)
- ✅ Nízké zatížení CPU
- ⚠️ Vyžaduje předgenerování dat

## API Specifikace

### Verze 1: On-Demand BFS (Výchozí)

#### Endpoint

```
GET /routing/{origin}/{destination}
```

#### Parametry

- `origin`: Kód země (formát cca3, např. "CZE")
- `destination`: Kód země (formát cca3, např. "ITA")

#### Úspěšná odpověď (HTTP 200)

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

#### Chybová odpověď (HTTP 400)

Vrací HTTP 400 když:
- Neexistuje pozemní trasa mezi zeměmi
- Kód země je neplatný

```json
{
  "error": "No land route found from USA to AUS"
}
```

### Verze 2: Předpočítané trasy

#### Endpoint

```
GET /routing/v2/{origin}/{destination}
```

Stejná struktura odpovědi jako V1, ale s konzistentně rychlejší odpovědí.

**Poznámka:** Vyžaduje předgenerování SQL skriptu (viz Admin API níže).

Vrací informace o počtu zemí a odhadovanou velikost dat.

## Příklady použití

### Verze 1 (BFS - výchozí)

#### Příklad 1: Česká republika do Itálie

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Odpověď:
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

#### Příklad 2: Bez pozemního spojení (USA do Austrálie)

```bash
curl http://localhost:8080/routing/USA/AUS
```

Odpověď (HTTP 400):
```json
{
  "error": "No land route found from USA to AUS"
}
```

#### Příklad 3: Stejná země

```bash
curl http://localhost:8080/routing/DEU/DEU
```

Odpověď:
```json
{
  "route": ["DEU"]
}
```

### Verze 2 (Předpočítané - rychlejší)

#### Použití V2 API

```bash
# Stejný formát jako V1, ale s /v2 prefix
curl http://localhost:8080/routing/v2/CZE/ITA
```

## Spuštění aplikace

### Prerekvizity

- Java 21
- Maven 3.x

### Build a spuštění

```bash
# Build projektu
mvn clean package

# Spuštění aplikace
mvn spring-boot:run
```

Aplikace se spustí na `http://localhost:8080`

### Spuštění testů

```bash
# Spustit všechny testy
mvn test

# Spustit konkrétní testovací třídu
mvn test -Dtest=RoutingServiceTest

# Spustit cache testy
mvn test -Dtest=RoutingServiceCacheTest
```

## Výkon a Cache

Aplikace implementuje **in-memory caching** pomocí Caffeine pro optimalizaci výkonu:

- **Cache TTL**: 1 hodina
- **Max kapacita**: 1000 tras
- **Cache klíč**: `{origin}-{destination}` (např. "CZE-ITA")

## Zdroj dat

Aplikace načítá data zemí ze souboru `resources/data/countries.json`, který obsahuje:
- Kódy zemí (pole cca3)
- Názvy zemí (pole name.common)
- Informace o hranicích (pole borders)

Data jsou při startu aplikace načtena do H2 databáze pro efektivní zpracování.

Příklad struktury dat:
```json
{
  "cca3": "CZE",
  "name": {
    "common": "Czechia"
  },
  "borders": ["AUT", "DEU", "POL", "SVK"]
}
```

## Algoritmus

Aplikace používá **BFS (Breadth-First Search)** pro nalezení nejkratší trasy:

Podrobnosti implementace v `RoutingService.java`.

