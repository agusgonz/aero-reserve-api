# Operational Runbook — AeroReserve Backend API

**Service:** `aero-reserve-api` (Java 17 / Spring Boot 4.0.6 / Flyway / MySQL 8.4)
**Target Topologies:**

- **Containerized / Local:** Docker Compose stack (`api` + `db`) defined in `docker-compose.yml`.
- **Single-Node / Reverse Proxy:** Standalone JVM (`app.jar`) behind Nginx/ALB forwarding HTTP to `:${SERVER_PORT:-8080}`, backed by a MySQL 8.4 instance.

---

## 1. Service Dependency Architecture

```mermaid
graph TD
    Proxy["Reverse Proxy / Ingress"] -->|HTTP :8080| API["aero-reserve-api (AeroReserveApplication)"]
    API -->|HikariCP Pool + Flyway| MySQL[("MySQL 8.4 (:3306)")]
```

| Dependency | Criticality | Failure Impact | Built-in Mitigation |
| :--- | :--- | :--- | :--- |
| **MySQL 8.4 (`db`)** | Critical | All `/api/v1/*` endpoints fail (`500`); `/actuator/health/readiness` turns `DOWN`; startup Flyway check fails if DB is unreachable | Docker Compose `depends_on: condition: service_healthy` with `mysqladmin ping` healthcheck; HikariCP connection pool validation |
| **Flyway (`db/migration`)** | Startup-Critical | Application halts before opening HTTP port if checksum mismatch or failed migration occurs | Immutable versioned scripts (`V1__init_schema.sql`) paired with `spring.jpa.hibernate.ddl-auto=validate` |

---

## 2. Health Checks & Verification Commands

### Liveness Probe (Container `HEALTHCHECK` & Orchestrator Liveness)

```bash
curl -fsS http://127.0.0.1:8080/actuator/health/liveness
```

- **Expected Response (`200 OK`):**
  ```json
  {
    "status": "UP"
  }
  ```
- **Design note:** Configured via `management.health.livenessstate.enabled=true` to report JVM process responsiveness independently of external database stalls.

### Readiness Probe (Traffic Routing & DB Connectivity)

```bash
curl -fsS http://127.0.0.1:8080/actuator/health/readiness
```

- **Expected Response (`200 OK`):** `{"status":"UP"}`. When MySQL is unreachable, readiness transitions to `OUT_OF_SERVICE` / `DOWN` (`503 Service Unavailable`) so load balancers stop routing traffic.

### Functional API Smoke Check

```bash
curl -fsS http://127.0.0.1:8080/api/v1/vuelos | head -c 400
```

### MySQL Container Health Check

```bash
docker compose exec db mysqladmin ping -h 127.0.0.1 -u"${DB_USER:-aero_user}" -p"${DB_PASSWORD:-change_me_local_dev}"
```

---

## 3. Logs, Observability & Data Protection

Application logs are emitted to **`stdout` / `stderr`** (inspectable via `docker compose logs -f api` or `make logs`).

### Key Log Signals

- `Started AeroReserveApplication in ... seconds` — Successful Flyway migration, Hibernate schema validation, and Tomcat readiness.
- `Successfully applied 1 migration to schema ...` — Flyway migration execution at boot.
- `Seeded N flights across M airports.` — `DataInitializer` execution (only active under `dev` or `demo` profiles).
- `Unhandled exception at <METHOD> <URI>` — Unexpected `500` caught by `GlobalExceptionHandler` (client receives sanitized RFC 7807 `ProblemDetail` without stack traces).
- `Commencing graceful shutdown. Waiting for active requests to complete` — Triggered on `SIGINT`/`SIGTERM` (`server.shutdown=graceful`, `20s` timeout).

### Sensitive Data Handling Policy

- **Passwords:** Hashed with salted `PBKDF2WithHmacSHA256` (`65536` iterations) in `UsuarioServiceImpl` and never returned in `UsuarioDTO` responses.
- **Payment Cards:** Only the last 4 digits (`ultimosDigitos`) are accepted and persisted in `tarjeta`; never log request bodies containing raw credentials or payment payloads in controllers or exception handlers.

---

## 4. Incident Playbooks

### Playbook 1: API Fails on Startup (`Communications link failure` / Connection Refused)

- **Symptom:** Container exits during boot with `HikariPool-1 - Exception during pool initialization` or `Unable to obtain connection from database`.
- **Diagnosis:**
  1. Check MySQL container state: `docker compose ps` (ensure `aero-reserve-db` shows `healthy`).
  2. Verify `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD` match between `.env` and `docker-compose.yml` (inside Docker Compose, `DB_HOST` must be `db`, not `localhost`).
  3. Inspect DB logs: `docker compose logs --tail=100 db`.
- **Resolution:** Wait for `db` healthcheck or fix mismatched credentials in `.env`, then restart with `docker compose up -d api`.

### Playbook 2: Flyway Migration Failure or Checksum Mismatch

- **Symptom:** Startup aborts with `FlywayValidateException: Validate failed: Migrations have failed validation` or `Migration checksum mismatch`.
- **Diagnosis:**
  1. Inspect `flyway_schema_history`:
     ```bash
     docker compose exec db mysql -u"${DB_USER:-aero_user}" -p"${DB_PASSWORD:-change_me_local_dev}" "${DB_NAME:-aero_reserve}" \
       -e "SELECT installed_rank, version, description, checksum, success FROM flyway_schema_history;"
     ```
  2. Confirm whether an already-applied migration SQL file was edited retroactively instead of adding a new `V2__*.sql` migration.
- **Resolution:**
  - **Preferred (prod):** Never edit applied migrations; revert the unintended edit to `V1__init_schema.sql` and add a new forward migration (`V2__...sql`).
  - **Local dev reset only (destructive):** `make clean && make up` to recreate the volume from scratch.

### Playbook 3: Hibernate `SchemaManagementException` (`ddl-auto=validate`)

- **Symptom:** Startup fails with `Schema-validation: missing column [...]` or `wrong column type encountered`.
- **Diagnosis:** An entity `@Table`, `@Column`, or `@JoinColumn` mapping diverged from `src/main/resources/db/migration/`.
- **Resolution:** Align the entity mapping or ship a matching Flyway migration script (`V2__...sql`) before redeploying.

### Playbook 4: `403` CORS Rejections from Browser Clients

- **Symptom:** Browser preflight (`OPTIONS`) or API calls fail with CORS policy errors.
- **Diagnosis & Resolution:**
  1. Inspect `CORS_ORIGIN` in `.env` / environment injection (`CorsConfig` reads `app.cors.allowed-origins`).
  2. Add the exact frontend origin (e.g., `https://app.aeroreserve.example` or `http://localhost:5173`, comma-separated, no trailing slash) and restart the `api` service.

### Playbook 5: Elevated `400` / `409` Responses on `/api/v1/reservas` or `/api/v1/usuarios`

- **Symptom:** Clients receive RFC 7807 `ProblemDetail` responses with `400 Bad Request` or `409 Conflict`.
- **Diagnosis:**
  - `400 Validation Error`: Check `errors` map in response body (e.g., `ultimosDigitos` must match `\d{4}`, `contrasenaUsuario` >= 8 chars).
  - `400 Invalid Request`: Duplicate email on `POST /api/v1/usuarios` or non-existent airport IDs in `VueloRequest.escalaIds`.
  - `404 Resource Not Found`: Referenced `vueloId`, `avionId`, `pilotoId`, or `ciudadId` does not exist.
  - `409 Data Conflict`: Foreign key constraint triggered (e.g., attempting to delete a `Vuelo` that still has active `Reserva` rows).

---

## 5. Standard Operating Procedures

### Graceful Shutdown & Service Restart

Spring Boot is configured with `server.shutdown=graceful` and `spring.lifecycle.timeout-per-shutdown-phase=20s`. On `SIGTERM`, Tomcat stops accepting new requests and waits up to 20 seconds for in-flight HTTP transactions to finish before closing the HikariCP pool.

```bash
# Zero-downtime-oriented single-service rebuild & restart in Compose
docker compose up -d --no-deps --build api
```

### Rollback Procedure

```bash
# Container deployment: roll back to previous known-good immutable image tag
docker tag aero-reserve-api:<previous-tag> aero-reserve-api:latest
docker compose up -d --no-deps api

# Verify health after rollback
curl -fsS http://127.0.0.1:8080/actuator/health/readiness
```

*(Note: If the failed release included a forward Flyway migration, ensure backward schema compatibility or restore from the pre-deploy MySQL backup below before rolling back the application binary.)*

### MySQL Backup & Restore

```bash
# Create compressed logical backup
mkdir -p backups
docker compose exec -T db mysqldump \
  -u"${DB_USER:-aero_user}" \
  -p"${DB_PASSWORD:-change_me_local_dev}" \
  --single-transaction \
  --routines \
  --triggers \
  "${DB_NAME:-aero_reserve}" | gzip > "backups/aero_reserve_$(date -u +%Y%m%dT%H%M%SZ).sql.gz"

# Restore from compressed backup (verify target database before running!)
gunzip -c backups/<backup-file>.sql.gz | docker compose exec -T db mysql \
  -u"${DB_USER:-aero_user}" \
  -p"${DB_PASSWORD:-change_me_local_dev}" \
  "${DB_NAME:-aero_reserve}"
```
