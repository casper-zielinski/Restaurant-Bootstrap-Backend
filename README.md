# Backend Service for Restaurant Webapp

[![CI/CD](https://github.com/casper-zielinski/Restaurant-Bootstrap-Backend/actions/workflows/ci.yml/badge.svg)](https://github.com/casper-zielinski/Restaurant-Bootstrap-Backend/actions/workflows/ci.yml)

![Startseite von Taverna Luna](docs/images/home_page.png)

Backend für die Restaurant-Webseite **Taverna Luna**. Der Service nimmt Tischreservierungen entgegen, speichert sie in PostgreSQL und liefert sie an das Frontend aus.

- Frontend (live): https://restaurant-bootstrap-gamma.vercel.app/
- Frontend-Repository: https://github.com/casper-zielinski/Restaurant-Bootstrap
- Backend-Repository: https://github.com/casper-zielinski/Restaurant-Bootstrap-Backend

## Inhalt

- [Überblick](#überblick)
- [Tischplan](#tischplan)
- [Konzepte](#konzepte)
- [Tech-Stack](#tech-stack)
- [CI/CD-Pipeline](#cicd-pipeline)
- [Schnellstart](#schnellstart)
- [Konfiguration](#konfiguration)
- [API](#api)
- [Projektstruktur](#projektstruktur)
- [Tests](#tests)
- [Roadmap](#roadmap)
- [Bekannte Einschränkungen](#bekannte-einschränkungen)

## Überblick

Gäste reservieren auf der Webseite einen oder mehrere Tische, ohne ein Konto anzulegen. Der Ablauf im Frontend:

1. Datum und Uhrzeit wählen.
2. Im Tischplan die gewünschten Tische anklicken. Freie und belegte Tische hängen von Datum und Uhrzeit ab.
3. In einem Modal Name, E-Mail und Telefonnummer eingeben und absenden.

Eine Endzeit wählt der Gast im Frontend bisher nicht. Geplant ist eine Standarddauer von einer Stunde, die das Frontend als `endTime` mitschickt.

Das Backend validiert die Eingaben, legt die Reservierung mit dem Status `PENDING` an und ordnet sie dem Gerät des Gastes über ein Cookie zu.

## Tischplan

Das Restaurant hat 24 Tische. Die Anordnung im Frontend sieht so aus:

![Tischplan mit Terrasse und Innenraum](docs/images/tables.png)

| Bereich | Form | Anzahl | Tischnummern (Backend) | Preis im Frontend |
|---|---|---|---|---|
| Terrasse | rund | 8 (2 Reihen mit je 2 links und 2 rechts) | 1 bis 8 | 10 |
| Innen | quadratisch | 12 (3 Reihen mit je 2 links und 2 rechts) | 9 bis 20 | 15 |
| Innen, bei der Kasse | breit | 4 (2 links und 2 rechts) | 21 bis 24 | 30 |

Das Frontend nummeriert die Tische intern als Index 0 bis 23. Das Backend verwendet die Tischnummern **1 bis 24** (Index plus 1), das Frontend rechnet beim Senden um. Der Preis wird aktuell im Frontend berechnet und im Feld `price` mitgeschickt.

## Konzepte

### Gäste ohne Konto: das `userId`-Cookie

Beim ersten Reservieren erzeugt das Backend eine zufällige `userId` und sendet sie als Cookie `userId` an den Browser. Mit diesem Cookie liefert `GET /reservations` alle Reservierungen, die auf diesem Gerät gemacht wurden. Weitere Reservierungen vom selben Gerät werden derselben `userId` zugeordnet.

### Zugriff über Geräte hinweg: der `reservationToken`

Jede Reservierung bekommt einen `reservationToken` (UUID). Er ist als Zugang zu genau einer Reservierung auf jedem Gerät gedacht:

- Ein E-Mail-Service verschickt nach der Reservierung einen Link mit dem Token.
- Das Backend soll eine einzelne Reservierung über den Token abfragen, **nicht** über die interne Datenbank-ID.
- Heute gibt es dafür noch keinen Endpoint. `GET /reservations/{id}` arbeitet noch mit der Long-ID und dem Cookie und wird dadurch ersetzt.

Langfristig ist auch denkbar, Reservierungen als Datei zu speichern oder zu exportieren.

### Status

Eine Reservierung hat einen der Status `PENDING` (Standard bei neuen Reservierungen), `CONFIRMED` oder `CANCELLED`. Stornierte Reservierungen zählen bei der Suche nach belegten Zeiträumen nicht mit.

## Tech-Stack

| Bereich | Technologie |
|---|---|
| Sprache | Java 21 |
| Framework | Spring Boot 3.5.6 (Web, Data JPA, Validation) |
| Datenbank | PostgreSQL 16 |
| Build | Maven (mit Maven Wrapper) |
| Hilfsbibliotheken | Lombok, spring-dotenv |
| Tests | JUnit 5, Mockito, MockMvc, AssertJ |
| Betrieb | Docker und Docker Compose |
| Frontend | React, TypeScript, Vite, Bootstrap (separates Repository) |

## CI/CD-Pipeline

Die Pipeline läuft als GitHub Actions Workflow (`.github/workflows/ci.yml`) und bildet drei Stages ab, die auf GitHub-Ereignisse statt auf eigene Server gemappt sind:

```mermaid
flowchart LR
    subgraph Dev["Dev – jeder Feature-Branch"]
        A[Push] --> B[Build + Unit-Tests]
        B --> C[Checkstyle- und JaCoCo-Report]
    end
    subgraph Test["Test – main-Branch nach PR-Merge"]
        D[Package: JAR] --> E[Docker-Image bauen]
        E --> F[Integrationstest<br/>docker-compose.test.yml]
        E --> G[Security-Scan: Trivy]
        F --> H[Push nach ghcr.io<br/>Tag: Git-SHA]
        G --> H
    end
    subgraph Prod["Prod – GitHub Release vX.Y.Z"]
        I[Manuelle Freigabe<br/>Environment-Approval] --> J[Image re-taggen:<br/>vX.Y.Z + latest]
    end
    B --> D
    H --> I
```

### Branching-Strategie

**GitHub Flow**: `main` ist jederzeit deploybar, neue Arbeit passiert in kurzlebigen Feature-Branches, die per Pull Request nach `main` gemergt werden. Entscheidung dokumentiert: Für ein Solo-Projekt ohne parallele Release-Zweige ist GitFlow (mit `develop`/`release`/`hotfix`) unnötiger Overhead – GitHub Flow deckt den Bedarf ab und hält die Historie linear.

### Environments (Dev/Test/Prod)

| Stage | Auslöser | Was passiert | GitHub Environment |
|---|---|---|---|
| Dev | Push auf einen Feature-Branch | Build, Unit-Tests, Checkstyle/JaCoCo-Reports | – |
| Test | Merge nach `main` | zusätzlich: JAR+Image bauen, Integrationstest gegen `docker-compose.test.yml`, Trivy-Scan, Push nach `ghcr.io` (Tag = Git-SHA) | `test` (kein Approval nötig) |
| Prod | GitHub Release mit Tag `vX.Y.Z` | bereits getestetes Image wird als `vX.Y.Z` und `latest` re-getaggt und erneut gepusht | `prod` (Required-Reviewer-Approval, manuell in den Repo-Einstellungen unter *Settings → Environments* konfiguriert) |

### Deployment-Scope: bewusst kein Live-Server

Die Pipeline endet beim **Bereitstellen des Artefakts** in der GitHub Container Registry (`ghcr.io/casper-zielinski/restaurant-bootstrap-backend`), nicht bei einem laufenden Server. Begründung: Kostenlose Hosting-Optionen (Render, Railway, Fly.io) haben entweder keinen dauerhaften Free-Tier mehr oder Cold-Starts, die eine Live-Demo stören würden; ein dauerhaft kostenloser Server (z. B. Oracle Cloud Always-Free) wäre machbar, bringt für den Bewertungsumfang dieser Übung aber keinen zusätzlichen Erkenntnisgewinn gegenüber einem sauber versionierten, gescannten und registrierten Image. Das Image ist jederzeit lokal mit `docker run ghcr.io/casper-zielinski/restaurant-bootstrap-backend:latest` startbar.

### Rollback

Es gibt keinen laufenden Server, der "zurückgerollt" werden müsste – Rollback bedeutet hier: ein älteres, bereits getestetes Image erneut als `latest` taggen und pushen (z. B. `docker buildx imagetools create --tag ghcr.io/.../backend:latest ghcr.io/.../backend:v1.2.0`, oder einfach einen älteren GitHub Release erneut veröffentlichen). Da jedes `test`-Image über den Git-SHA-Tag eindeutig einem genau getesteten Commit zugeordnet ist, ist jederzeit nachvollziehbar, welcher Stand zuletzt bekanntermaßen funktioniert hat.

### Security-Tooling: Dependabot + Trivy

- **Dependabot** (`.github/dependabot.yml`) hält Maven-, Docker- und Action-Abhängigkeiten aktuell (wöchentliche PRs).
- **Trivy** scannt das gebaute Image in der Pipeline auf bekannte CVEs; `CRITICAL`/`HIGH`-Findings sind ein **Security-Gate** (Build bricht ab, `exit-code: 1`).
- Bewusst **nicht** eingebunden: OWASP ZAP (dynamischer Scan gegen die laufende API). Begründung: Die API ist eine kleine, unauthentifizierte CRUD-Schnittstelle ohne Login/Session-Handling jenseits des `userId`-Cookies – der Mehrwert eines vollen DAST-Scans steht für dieses Beispiel in keinem Verhältnis zum zusätzlichen Pipeline-Aufwand (eigener Scan-Lauf gegen die hochgefahrene `docker-compose.test.yml`-Stack). Dependency- und Image-Scanning decken die relevanten Risiken (verwundbare Bibliotheken, unsichere Base-Images) bereits ab.

### Statische Codeanalyse und Test-Coverage

Checkstyle (`sun_checks.xml`) und JaCoCo laufen bei jedem Build mit (`./mvnw test`) und werden als Pipeline-Artefakt hochgeladen. Checkstyle ist bewusst **nicht build-brechend** (`failOnViolation=false`) – es ist ein Qualitäts-Report, kein Gate; das einzige harte Gate ist der Security-Scan.

## Schnellstart

### Voraussetzungen

- Docker mit Docker Compose, **oder** JDK 21 und eine lokale PostgreSQL-Datenbank
- Git

### Mit Docker Compose (empfohlen)

1. Repository klonen:

   ```bash
   git clone https://github.com/casper-zielinski/Restaurant-Bootstrap-Backend.git
   cd Restaurant-Bootstrap-Backend
   ```

2. Datei `.env` im Projektordner anlegen (wird nicht eingecheckt):

   ```properties
   PGPASSWORD=<dein_datenbank_passwort>
   FRONTEND_URL=http://localhost:5173
   ```

3. Datenbank und Backend bauen und starten:

   ```bash
   docker compose up --build -d
   ```

4. Prüfen, ob alles läuft:

   ```bash
   curl http://localhost:8080/api/v1/health
   ```

   Die Antwort ist `OK`. Das Backend erreichst du unter `http://localhost:8080/api/v1`, PostgreSQL auf Port 5432.

5. Beenden: `docker compose down`

### Lokal ohne Docker

Eine PostgreSQL-Datenbank muss laufen. Die Zugangsdaten kommen aus der `.env` oder aus Umgebungsvariablen (siehe [Konfiguration](#konfiguration)).

```bash
./mvnw spring-boot:run
```

Unter Windows PowerShell: `.\mvnw.cmd spring-boot:run`

## Konfiguration

`src/main/resources/application.properties` liest alles aus Umgebungsvariablen. Lokal werden sie über die `.env` geladen (spring-dotenv).

| Variable | Bedeutung | Standard |
|---|---|---|
| `FRONTEND_URL` | Erlaubte Origin für CORS (**Pflicht**, sonst startet die App nicht) | keiner |
| `PGPASSWORD` oder `SPRING_DATASOURCE_PASSWORD` | Datenbank-Passwort | `password` (nur für lokale Entwicklung, in Produktion immer setzen) |
| `PGUSER` oder `SPRING_DATASOURCE_USERNAME` | Datenbank-Benutzer | `postgres` |
| `PGHOST`, `PGPORT`, `PGDATABASE` | Verbindungsdaten | `localhost`, `5432`, `postgres` |
| `SPRING_DATASOURCE_URL` | Komplette JDBC-URL, überschreibt die drei Werte oben | aus Host, Port und Datenbank gebaut |
| `PORT` | Port des Backends | `8080` |

Weitere Einstellungen:

- Context-Path ist `/api/v1`.
- CORS erlaubt `FRONTEND_URL` und `https://restaurant-bootstrap-gamma.vercel.app`, jeweils mit Cookies (`allowCredentials`).
- `spring.jpa.hibernate.ddl-auto=create-drop`: Das Schema wird bei jedem Start neu angelegt und beim Beenden gelöscht. **Alle Daten sind nach einem Neustart weg.**

## API

Basis-URL: `http://localhost:8080/api/v1`

| Methode | Pfad | Beschreibung | Cookie `userId` |
|---|---|---|---|
| GET | `/health` | Healthcheck, liefert `OK` | nein |
| GET | `/reservations` | Alle Reservierungen dieses Geräts | erforderlich |
| GET | `/reservations/{id}` | Eine Reservierung per ID (wird durch den Token-Zugriff ersetzt) | erforderlich |
| POST | `/reservations` | Neue Reservierung anlegen | optional, wird sonst neu gesetzt |

Eine OpenAPI-Spezifikation ist der nächste Schritt (siehe [Roadmap](#roadmap)).

### Beispiel: Reservierung anlegen

```http
POST /api/v1/reservations
Content-Type: application/json

{
  "guestName": "Casper Zielinski",
  "guestEmail": "casper@example.com",
  "guestPhone": "+43 660 1234567",
  "date": "2026-11-20",
  "startTime": "2026-11-20T18:00:00",
  "endTime": "2026-11-20T19:00:00",
  "price": 25.5,
  "tableNumbers": [1, 2]
}
```

Antwort `201 Created` mit gesetztem `userId`-Cookie:

```json
{
  "success": true,
  "message": "Successfully created new reservation",
  "data": {
    "id": 1,
    "reservationToken": "bbd006de-9100-42c2-bb8b-4bd3f5bc08bf",
    "startTime": "2026-11-20T18:00:00",
    "endTime": "2026-11-20T19:00:00",
    "date": "2026-11-20",
    "guestName": "Casper Zielinski",
    "guestEmail": "casper@example.com",
    "guestPhoneNumber": "+43 660 1234567",
    "price": 25.5,
    "userId": "aa56af6c-65fa-4bb3-b446-dfd63e5a0b02",
    "status": "PENDING"
  }
}
```

### Eingabefelder und Regeln

| Feld | Pflicht | Regel |
|---|---|---|
| `guestName` | ja | nicht leer |
| `guestEmail` | nein | gültige E-Mail-Adresse |
| `guestPhone` | ja | nicht leer |
| `date` | ja | muss dem Datum von `startTime` entsprechen |
| `startTime` | ja | in der Zukunft |
| `endTime` | ja | in der Zukunft und nach `startTime` |
| `price` | ja | mindestens 0 |
| `tableNumbers` | ja | mindestens ein Eintrag (wird aktuell noch nicht gespeichert) |

### Antwortformat und Fehler

Alle Antworten haben dieselbe Hülle:

```json
{ "success": false, "message": "Invalid reservation", "errorMessage": "Die Endzeit muss nach der Startzeit liegen" }
```

`data` und `errorMessage` fehlen, wenn sie leer sind.

| Status | Bedeutung |
|---|---|
| 200 / 201 | Erfolgreich abgerufen bzw. angelegt |
| 400 | Validierung fehlgeschlagen oder ungültiger Zeitraum |
| 401 | Kein `userId`-Cookie vorhanden |
| 404 | Reservierung nicht gefunden oder gehört zu einem anderen Gerät |
| 500 | Unerwarteter Serverfehler |

## Projektstruktur

```
src/main/java/com/tavernaluna/backend
├── BackendApplication.java        Einstiegspunkt
├── ReservationController.java     REST-Endpoints unter /reservations
├── ReservationService.java        Geschäftslogik und Validierung des Zeitraums
├── ReservationRepository.java     Datenzugriff, Suche nach belegten Zeiträumen
├── ReservationEntity.java         JPA-Entity der Reservierung
├── ReservationStatus.java         Enum PENDING, CONFIRMED, CANCELLED
├── HealthController.java          GET /health
├── WebConfig.java                 CORS
├── Constants/CookieConstants.java Cookie-Name
└── DTO
    ├── ReservationCreateDto.java  Eingabe beim Anlegen
    └── ApiResponse.java           Einheitliche Antwort-Hülle

src/test/java/com/tavernaluna/backend/reservation
├── ControllerTest.java            Endpoints per MockMvc
├── ServiceTest.java               Geschäftslogik mit gemocktem Repository
├── JsonSerializeTest.java         JSON (De-)Serialisierung der Entity
├── ReservationTestFactory.java    Testdaten (Entity, DTO, JSON)
└── ReservationTestUtil.java       Gemeinsame Zeit-Helfer

docs/images                        Bilder für die README
docker-compose.yml, Dockerfile     Betrieb mit Docker
```

Der Aufbau folgt dem üblichen Schichtmodell: Controller nimmt Anfragen an, Service enthält die Regeln, Repository spricht mit der Datenbank. Das DTO trennt die Eingabe von der gespeicherten Entity.

## Tests

```bash
./mvnw test
```

Die Tests brauchen keine Datenbank. Der Service wird mit gemocktem Repository getestet, der Controller mit `@WebMvcTest` und die JSON-Ausgabe mit `@JsonTest` gegen Dateien in `src/test/resources/com/tavernaluna/backend/reservation`. Getestet werden unter anderem das Anlegen mit und ohne Cookie, die Validierung des Zeitraums, der Standardstatus `PENDING` und der Zugriff nur mit passender `userId`.

Hinweis: `./mvnw package` kompiliert die Tests auch bei `-DskipTests`. Kompilierfehler in den Tests brechen deshalb auch den Docker-Build ab.

## Roadmap

Erledigt:

- [x] Reservierung anlegen mit Validierung und Status
- [x] `userId`-Cookie und Abruf der eigenen Reservierungen
- [x] Einheitliche Antwort-Hülle `ApiResponse`
- [x] Unit- und Controller-Tests, Docker-Setup
- [x] CI/CD-Pipeline (Build, Test, Coverage, Lint-Report, Security-Scan, Container Registry)
- [x] Automatisierte Integrationstests gegen den Docker-Container (`docker-compose.test.yml`)
- [x] Dependency- und Image-Scanning (Dependabot, Trivy)

Nächste Schritte:

- [ ] **OpenAPI-Spezifikation** (nächster Schritt)
- [ ] Reservierung über `reservationToken` abfragen statt über die ID
- [ ] Tische speichern und Konflikte prüfen (Suche nach überlappenden Reservierungen existiert bereits im Repository)
- [ ] Standard-Endzeit von einer Stunde im Frontend setzen
- [ ] E-Mail-Service, der den Link mit dem Token verschickt
- [ ] Frontend an das neue Format anpassen (siehe unten)
- [ ] Datenbank-Migrationen statt `create-drop`
- [ ] Reservierungen als Datei speichern oder exportieren (ferne Zukunft)

## Bekannte Einschränkungen

- `tableNumbers` wird angenommen, aber noch nicht gespeichert. Zwei Gäste können denselben Tisch zur selben Zeit buchen.
- Wegen `create-drop` gehen alle Daten beim Neustart verloren.
- `@Future` prüft gegen die Serverzeit. Im Docker-Container ist das UTC, das Frontend sendet vermutlich lokale Zeit.
- Das Frontend sendet noch das alte Format (`id`, `time`, `tables` als boolean-Array, `name`, `phoneNumber`) und leitet nach dem Anlegen auf `/reservieren/{id}` weiter. Es muss auf das neue Format (`guestName`, `guestPhone`, `startTime`, `endTime`, `tableNumbers`) umgestellt werden.
- `Request.http` im Projektordner nutzt noch das alte Format.
