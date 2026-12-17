**Language:** **English** | [Español](README.es.md)

# AeroReserve — Flight Management & Booking Backend API

[![CI](https://github.com/agusgonz/aero-reserve-api/actions/workflows/ci.yml/badge.svg)](https://github.com/agusgonz/aero-reserve-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0-6BA539?logo=openapiinitiative&logoColor=white)

Backend REST API for airline fleet operations, flight route scheduling, multi-tier fare management, and reservation processing. Built with **Java 17**, **Spring Boot 4**, **Spring Data JPA**, **Flyway**, **MySQL 8.4**, and **OpenAPI 3**.

---

## Executive Summary

Flight booking backends face three recurring engineering challenges: **preventing lazy-loading failures and cyclic serialization leaks** across deeply nested entities (airports, stopovers, fares, aircraft, pilots), **protecting sensitive passenger credentials and payment references** at rest and over the wire, and **guaranteeing deterministic schema evolution** across local and containerized environments.

**AeroReserve API** addresses these with:

- **Strict DTO boundaries & transactional discipline:** Immutable Java `record` request/response contracts mapped inside `@Transactional(readOnly = true)` service boundaries with `spring.jpa.open-in-view=false`, eliminating `LazyInitializationException` and infinite JSON recursion (`Ciudad` ↔ `Aeropuerto`, `Vuelo` ↔ `Tarifa`).
- **Security & payment hygiene by design:** Salted `PBKDF2WithHmacSHA256` password hashing (`UsuarioServiceImpl`), non-serializable password fields (`UsuarioDTO`), masked 4-digit card references (`ultimosDigitos`) with `BigDecimal(12,2)` monetary precision, centralized environment-driven CORS (`CorsConfig`), and RFC 7807 `ProblemDetail` error responses (`GlobalExceptionHandler`) that never leak stack traces.
- **Reproducible, production-ready operations:** Versioned SQL schema migrations via **Flyway** (`V1__init_schema.sql`) enforced by Hibernate `ddl-auto=validate`, profile-gated demo seeding (`@Profile({"dev", "demo"})`), separate Actuator liveness/readiness probes, graceful shutdown (`20s` drain), and a multi-stage non-root Docker build.

---

## Architecture Overview

```mermaid
graph LR
    Client["Web & Mobile Clients"] -->|HTTP/JSON| Web["CorsConfig · Bean Validation · GlobalExceptionHandler (RFC 7807)"]
    Web --> Controllers["REST Controllers (/api/v1/*)"]
    Controllers --> Services["Transactional Services + Mappers"]
    Services --> Persistence["Spring Data JPA + Flyway Migrations"]
    Persistence --> MySQL[("MySQL 8.4")]
```

### Domain Entity-Relationship Diagram

```mermaid
erDiagram
    CIUDAD ||--o{ AEROPUERTO : contains
    AVION ||--o{ ASIENTO : configures
    AVION ||--o{ VUELO : operates
    PILOTO ||--o{ VUELO : commands
    FECHA ||--o{ VUELO : schedules
    VUELO }o--o{ AEROPUERTO : stopovers
    VUELO ||--o{ TARIFA : prices
    VUELO ||--o{ RESERVA : books
    TARJETA ||--|| RESERVA : pays
    USUARIO ||--o{ CONSULTA : queries
    VUELO ||--o{ CONSULTA : referenced_by
```

For production troubleshooting, health probes, incident playbooks, and backup/restore procedures, see **[docs/RUNBOOK.md](./docs/RUNBOOK.md)**.

### Tech Stack & Justification

| Technology | Role | Why it was chosen |
| :--- | :--- | :--- |
| **Java 17 (LTS)** | Language & Runtime | Modern Java `record` DTOs, strong type safety, and long-term enterprise JVM support |
| **Spring Boot 4.0.6** | Application Framework | Modular starters (`webmvc`, `validation`, `actuator`), RFC 7807 `ProblemDetail`, and graceful shutdown |
| **Spring Data JPA + Hibernate** | Persistence & ORM | Clean repository abstractions, transactional boundaries, and strict `ddl-auto=validate` schema verification |
| **Flyway + `flyway-mysql`** | Schema Migrations | Versioned, repeatable SQL migrations (`V1__init_schema.sql`) eliminating destructive `create-drop` restarts |
| **MySQL 8.4** | Relational Database | ACID guarantees for relational flight, fare, and reservation integrity |
| **Springdoc OpenAPI 3** | API Contract & UI | Interactive Swagger UI (`/swagger-ui.html`) and OpenAPI 3 specification (`/v3/api-docs`) |
| **JUnit 5 + Mockito + H2 + JaCoCo** | Testing & Coverage | Fast isolated unit and `@WebMvcTest` controller slices with automated coverage reporting |
| **Spotless + Docker Compose** | Code Quality & Packaging | Automated code formatting checks (`spotlessCheck`) and single-command local stack orchestration |

---

## Quick Start

### Option A: Full Docker Stack (Recommended)

Requires only **Docker** and **Docker Compose**:

```bash
# Start MySQL 8.4 (with healthcheck) + AeroReserve API container (runs Flyway + demo seed)
docker compose up -d --build
```

_(Equivalent shortcut with `make`: `make up`)_

Once running:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI Spec:** http://localhost:8080/v3/api-docs
- **Liveness Probe:** http://localhost:8080/actuator/health/liveness
- **Readiness Probe:** http://localhost:8080/actuator/health/readiness

### Option B: Local JVM + Dockerized MySQL

Requires **Java 17+** and **Docker**:

```bash
cp .env.example .env
docker compose up -d db
./gradlew bootRun --args='--spring.profiles.active=demo'
```

_(Run without `--spring.profiles.active=demo` to apply Flyway migrations on a clean empty schema without demo rows.)_

---

## Environment Variables

| Variable | Default (`.env.example`) | Required in Prod | Description |
| :--- | :--- | :---: | :--- |
| `SERVER_PORT` | `8080` | Recommended | HTTP server listening port |
| `SPRING_PROFILES_ACTIVE` | `demo` | Yes (`prod`) | Active Spring profile (`demo`/`dev` enables `DataInitializer` seeding) |
| `DB_HOST` | `localhost` | Yes | MySQL hostname (`db` inside Docker Compose network) |
| `DB_PORT` | `3306` | Recommended | MySQL TCP port |
| `DB_NAME` | `aero_reserve` | Yes | Target MySQL schema name |
| `DB_USER` | `aero_user` | Yes | Database username |
| `DB_PASSWORD` | `change_me_local_dev` | **Yes** | Database password (must be injected securely in prod) |
| `MYSQL_ROOT_PASSWORD` | `change_me_root_dev` | Local Docker | MySQL root password for Docker initialization |
| `JPA_DDL_AUTO` | `validate` | Yes (`validate`) | Hibernate DDL mode (`validate` enforced against Flyway schema) |
| `JPA_SHOW_SQL` | `false` | Recommended (`false`) | Toggle Hibernate SQL logging |
| `FLYWAY_ENABLED` | `true` | Yes (`true`) | Enable automatic Flyway migrations on startup |
| `CORS_ORIGIN` | `http://localhost:3000,http://localhost:5173` | Yes | Comma-separated allowed origins or origin patterns |

---

## API Modules & Endpoints Summary

Base URL: `/api/v1` (interactive schema available at `/swagger-ui.html`):

- **Health:** `GET /actuator/health`, `GET /actuator/health/liveness`, `GET /actuator/health/readiness`
- **Flights:** `GET /api/v1/vuelos`, `GET /api/v1/vuelos/{id}`, `POST /api/v1/vuelos`, `PUT /api/v1/vuelos/{id}`, `DELETE /api/v1/vuelos/{id}`
- **Reservations:** `GET /api/v1/reservas`, `GET /api/v1/reservas/{id}`, `POST /api/v1/reservas`, `DELETE /api/v1/reservas/{id}`
- **Users:** `GET /api/v1/usuarios`, `GET /api/v1/usuarios/{id}`, `POST /api/v1/usuarios`, `PUT /api/v1/usuarios/{id}`, `DELETE /api/v1/usuarios/{id}`
- **Airports:** `GET /api/v1/aeropuertos`, `GET /api/v1/aeropuertos/{id}`, `POST /api/v1/aeropuertos`, `PUT /api/v1/aeropuertos/{id}`, `DELETE /api/v1/aeropuertos/{id}`
- **Airlines:** `GET /api/v1/aerolineas`, `GET /api/v1/aerolineas/{id}`, `POST /api/v1/aerolineas`, `PUT /api/v1/aerolineas/{id}`, `DELETE /api/v1/aerolineas/{id}`
- **Cities:** `GET /api/v1/ciudades`, `GET /api/v1/ciudades/{id}`, `POST /api/v1/ciudades`, `PUT /api/v1/ciudades/{id}`, `DELETE /api/v1/ciudades/{id}`
- **Pilots:** `GET /api/v1/pilotos`, `GET /api/v1/pilotos/{id}`, `POST /api/v1/pilotos`, `PUT /api/v1/pilotos/{id}`, `DELETE /api/v1/pilotos/{id}`

---

## Testing & CI/CD

Tests run against an isolated H2 in-memory database (`MODE=MySQL`) configured in [`src/test/resources/application-test.properties`](./src/test/resources/application-test.properties).

```bash
# Check formatting rules
./gradlew spotlessCheck

# Apply formatting automatically
./gradlew spotlessApply

# Run full unit & WebMvc test suite + JaCoCo coverage report
./gradlew test jacocoTestReport
```

_(Equivalent shortcuts with `make`: `make lint`, `make format`, `make test`)_

CI runs automatically on every push and pull request to `main` via [`.github/workflows/ci.yml`](./.github/workflows/ci.yml), executing `spotlessCheck`, `test jacocoTestReport`, uploading HTML/XML test and coverage reports, and verifying the production `Dockerfile` build.

---

## Trade-offs & Lessons Learned

1. **Explicit DTO Controllers vs. Generic CRUD / Spring Data REST:**
   Removing `spring-boot-starter-data-rest` and generic entity controllers prevented accidental public exposure of raw repositories (`Usuario`, `Tarjeta`) and stopped infinite JSON recursion across bidirectional JPA graphs. The trade-off is more explicit controller classes, which also unlocks clear OpenAPI documentation and strict Bean Validation per endpoint.
2. **`open-in-view=false` & Transactional Service Boundaries:**
   Disabling Open Session in View forced all lazy-loaded associations (`escalas`, `tarifas`, `ciudad`) to be resolved and mapped inside `@Transactional(readOnly = true)` service methods. This prevents hidden N+1 queries during HTTP response rendering and keeps database connections short-lived.
3. **Flyway + `ddl-auto=validate` vs. `create-drop`:**
   Replacing Hibernate auto-schema generation with versioned Flyway migrations (`V1__init_schema.sql`) guarantees repeatable schema initialization and prevents accidental data wipes on restart. _Lesson learned:_ every `@Column` and `@JoinColumn` mapping must match the SQL migration types strictly when `validate` is active.
4. **Java `record` Contracts & `BigDecimal` Financial Precision:**
   Using immutable Java `record` DTOs for API boundaries together with `BigDecimal(12,2)` for fares/payments and masked 4-digit card references eliminated floating-point rounding risks and prevented integer overflow on card inputs.

---

## Documentation Index

| Document | Description |
| :--- | :--- |
| [`README.md`](README.md) | Main project overview, architecture diagrams, quick start, and API summary (English). |
| [`README.es.md`](README.es.md) | Documentación completa del proyecto en español. |
| [`docs/RUNBOOK.md`](docs/RUNBOOK.md) | Dependency map, liveness/readiness probes, incident playbooks, and MySQL backup/restore SOPs. |

---

## License & Usage

© 2026 agusgonz — All rights reserved. Published for portfolio review only; no permission is granted to copy, modify, or redistribute without explicit authorization.
