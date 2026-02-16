# Country Routing Service

Spring Boot REST API služba pro výpočet pozemních tras mezi zeměmi na základě hraničních spojení.

## Přehled

Tato služba poskytuje REST endpoint pro nalezení nejkratší pozemní trasy z jedné země do druhé na základě jejich hraničních spojení. Používá algoritmus BFS (Breadth-First Search) pro efektivní hledání cesty.

## API Specifikace

### Endpoint

```
GET /routing/{origin}/{destination}
```

### Parametry

- `origin`: Kód země (formát cca3, např. "CZE")
- `destination`: Kód země (formát cca3, např. "ITA")

### Úspěšná odpověď (HTTP 200)

```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

### Chybová odpověď (HTTP 400)

Vrací HTTP 400 když:
- Neexistuje pozemní trasa mezi zeměmi
- Kód země je neplatný

```json
{
  "error": "No land route found from USA to AUS"
}
```

## Příklady použití

### Příklad 1: Česká republika do Itálie

```bash
curl http://localhost:8080/routing/CZE/ITA
```

Odpověď:
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

### Příklad 2: Bez pozemního spojení (USA do Austrálie)

```bash
curl http://localhost:8080/routing/USA/AUS
```

Odpověď (HTTP 400):
```json
{
  "error": "No land route found from USA to AUS"
}
```

### Příklad 3: Stejná země

```bash
curl http://localhost:8080/routing/DEU/DEU
```

Odpověď:
```json
{
  "route": ["DEU"]
}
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
- **Algoritmus**: LRU (Least Recently Used)
- **Benefit**: ~100x rychlejší odpověď pro cachované trasy
- **Cache klíč**: `{origin}-{destination}` (např. "CZE-ITA")

Pro více informací viz [CACHE_IMPLEMENTATION.md](CACHE_IMPLEMENTATION.md)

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

## Architektura

### Použité technologie
- **Spring Boot 3.2.2** - Framework
- **Spring Data JPA** - ORM a databázový přístup
- **H2 Database** - In-memory databáze
- **Caffeine Cache** - High-performance caching
- **Lombok** - Redukce boilerplate kódu
- **JUnit 5** - Testování

### Struktura projektu
```
src/main/java/cz/pwc/slama/job/pwc/
├── config/          # Konfigurace (Jackson, Cache)
├── controller/      # REST controllery
├── dto/             # Data Transfer Objects
├── exception/       # Custom výjimky a error handling
├── model/           # JPA entity
├── repository/      # Spring Data JPA repozitáře
└── service/         # Business logika (BFS algoritmus, data loading)
```

## Algoritmus

Aplikace používá **BFS (Breadth-First Search)** pro nalezení nejkratší trasy:

1. ✅ **Optimální** - garantuje nejkratší cestu
2. ✅ **Efektivní** - O(V + E) časová složitost
3. ✅ **Vhodný** - ideální pro nevážený graf (všechny hranice mají stejnou váhu)
4. ✅ **Cachovaný** - výsledky jsou cachovány pro opakované dotazy

Podrobnosti implementace v `RoutingService.java`.

## Budoucí vylepšení

- ~~Cache pro často požadované trasy~~ ✅ **IMPLEMENTOVÁNO**
- Distribuovaný cache (Redis) pro multi-instance deployment
- Výpočet vzdálenosti/délky trasy
- Podpora pro alternativní trasy
- RESTful pagination pro složité trasy
- Dockerizace
- API dokumentace pomocí Swagger/OpenAPI
- Metrics endpoint pro monitoring cache statistik

