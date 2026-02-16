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
```

## Zdroj dat

Aplikace načítá data zemí ze souboru `assignment/countries.json`, který obsahuje:
- Kódy zemí (pole cca3)
- Informace o hranicích (pole borders)

Příklad struktury dat:
```json
{
  "cca3": "CZE",
  "borders": ["AUT", "DEU", "POL", "SVK"]
}
```

## Budoucí vylepšení

- Cache pro často požadované trasy
- Výpočet vzdálenosti/délky trasy
- Podpora pro alternativní trasy
- RESTful pagination pro složité trasy
- Dockerizace
- API dokumentace pomocí Swagger/OpenAPI

