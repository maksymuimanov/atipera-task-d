# GitHub Repository Proxy API

Ta aplikacja służy jako proxy do API GitHub, umożliwiając pobieranie publicznych repozytoriów użytkownika (wykluczając forki) wraz z informacjami o gałęziach (branches) i ich ostatnich commitach.

## Technologie
- **Java 26** (wykorzystuje funkcje Preview, w tym Structured Concurrency)
- **Spring Boot 4.1.0**
- **Spring RestClient**
- **Wiremock** (do testów integracyjnych)
- **Gradle (Kotlin DSL)**

## Architektura
Aplikacja została zaprojektowana w modelu Controller-Service-Client (zgodnie z wymaganiami zadania).
Wszystkie klasy znajdują się w pakiecie `io.atipera.task`.

### Kluczowe cechy:
- Wykorzystanie `StructuredTaskScope` (Java Structured Concurrency) do równoległego pobierania danych o gałęziach dla wielu repozytoriów, co znacząco poprawia wydajność.
- Obsługa błędów zgodna ze specyfikacją (404 dla nieistniejącego użytkownika).
- Filtrowanie repozytoriów będących forkami.

## Endpointy

### Pobieranie repozytoriów użytkownika
`GET /api/v1/repos/{username}`

**Nagłówek:** `Accept: application/json`

**Przykładowa odpowiedź (200 OK):**
```json
[
  {
    "repositoryName": "repo-name",
    "ownerLogin": "user-login",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "7d9c..."
      }
    ]
  }
]
```

**Odpowiedź dla nieistniejącego użytkownika (404 Not Found):**
```json
{
  "status": 404,
  "message": "User not found"
}
```

## Uruchamianie
Aplikacja wymaga Java 26 z włączonymi funkcjami preview.

### Budowanie i testy
```bash
./gradlew build
```

### Uruchomienie aplikacji
Za pomocą skryptu:
```bash
./start.sh
```

Za pomocą Gradle:
```bash
./gradlew bootRun
```
