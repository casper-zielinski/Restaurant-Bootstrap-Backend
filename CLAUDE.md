# CLAUDE.md

Backend Service für die Restaurant-Webseite Taverna Luna (Tischreservierungen). Details, API und Roadmap stehen in `README.md`.

## Stack

Java 21, Spring Boot 3.5.6 (Web, Data JPA, Validation), PostgreSQL 16, Lombok, Maven Wrapper, JUnit 5 + Mockito + MockMvc. Frontend: separates Repo (React, TypeScript, Vite).

## Befehle

```bash
./mvnw test                      # alle Tests, keine DB nötig
docker compose up --build -d     # Postgres + Backend, braucht .env mit PGPASSWORD und FRONTEND_URL
./mvnw spring-boot:run           # lokal, braucht laufende Postgres
curl http://localhost:8080/api/v1/health
```

## Struktur

Alles unter `src/main/java/com/tavernaluna/backend`, flach nach Schichten:
`ReservationController` -> `ReservationService` -> `ReservationRepository` -> `ReservationEntity`.
Dazu `ReservationStatus`, `WebConfig` (CORS), `HealthController`, `DTO/` (`ReservationCreateDto`, `ApiResponse`), `Constants/`.
Tests unter `src/test/java/.../reservation`, JSON-Fixtures unter `src/test/resources/.../reservation`.

## Konventionen

- Context-Path `/api/v1`. Antworten immer als `ApiResponse<T>`. Fehlermeldungen für Nutzer auf Deutsch.
- Die Entity heißt `ReservationEntity`, Eingaben kommen über `ReservationCreateDto`.
- Tische sind 1 bis 24 nummeriert (Terrasse 1 bis 8, innen 9 bis 20, breite Tische 21 bis 24).
- Gäste haben kein Konto: Zuordnung über Cookie `userId`. Einzelabruf soll künftig über `reservationToken` laufen, nicht über die ID.
- Commits: englisch, Stil `feat: ...` / `test: ...`.
- Neue Logik bekommt Tests. Zeit-Helfer und Testdaten liegen in `ReservationTestUtil` und `ReservationTestFactory`.

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`): build-and-test -> package -> integration-test (docker-compose.test.yml) + security-scan (Trivy) -> publish (ghcr.io, main-Branch) -> release (GitHub Release, Environment prod mit Approval). Details und Begründungen im README-Abschnitt "CI/CD-Pipeline".

## Stand

`ddl-auto=create-drop`: Daten sind nach jedem Neustart weg. `tableNumbers` wird noch nicht gespeichert. Das Frontend sendet noch das alte Format.
Nächster Schritt: OpenAPI-Spec. Weitere Punkte siehe Roadmap in `README.md`.
