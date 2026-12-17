**Idioma:** [English](README.md) | **Español**

# AeroReserve — API Backend de Gestión y Reserva de Vuelos

[![CI](https://github.com/agusgonz/aero-reserve-api/actions/workflows/ci.yml/badge.svg)](https://github.com/agusgonz/aero-reserve-api/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.6-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white)
![OpenAPI](https://img.shields.io/badge/OpenAPI-3.0-6BA539?logo=openapiinitiative&logoColor=white)

API REST backend para operaciones de flota aérea, programación de rutas y escalas, gestión de tarifas por clase y procesamiento de reservas. Construida con **Java 17**, **Spring Boot 4**, **Spring Data JPA**, **Flyway**, **MySQL 8.4** y **OpenAPI 3**.

---

## Resumen Ejecutivo

Los backends de reserva de vuelos enfrentan tres desafíos recurrentes de ingeniería: **evitar fallos de carga perezosa (*lazy loading*) y ciclos infinitos de serialización** entre entidades relacionadas (aeropuertos, escalas, tarifas, aeronaves, pilotos), **proteger credenciales de usuarios y referencias de pago**, y **garantizar una evolución determinística del esquema** entre entornos locales y contenedores.

**AeroReserve API** resuelve estos puntos mediante:

- **Fronteras estrictas con DTOs y disciplina transaccional:** Contratos inmutables con `record` de Java mapeados dentro de métodos de servicio `@Transactional(readOnly = true)` con `spring.jpa.open-in-view=false`, eliminando `LazyInitializationException` y bucles JSON (`Ciudad` ↔ `Aeropuerto`, `Vuelo` ↔ `Tarifa`).
- **Seguridad e higiene de pagos por diseño:** Hashing de contraseñas con `PBKDF2WithHmacSHA256` y salt aleatorio (`UsuarioServiceImpl`), DTOs de salida sin contraseñas (`UsuarioDTO`), almacenamiento enmascarado de los últimos 4 dígitos de tarjeta (`ultimosDigitos`) con precisión monetaria `BigDecimal(12,2)`, CORS centralizado por variables de entorno (`CorsConfig`) y manejo de errores RFC 7807 `ProblemDetail` (`GlobalExceptionHandler`) sin exponer *stack traces*.
- **Operabilidad y reproducibilidad lista para producción:** Migraciones SQL versionadas con **Flyway** (`V1__init_schema.sql`) validadas con Hibernate `ddl-auto=validate`, carga inicial de datos condicionada a perfiles (`@Profile({"dev", "demo"})`), probes separados de liveness/readiness con Actuator, apagado ordenado (`20s` de drenaje) e imagen Docker multi-stage con usuario no-root.

---

## Arquitectura General

```mermaid
graph LR
    Client["Clientes Web y Móviles"] -->|HTTP/JSON| Web["CorsConfig · Bean Validation · GlobalExceptionHandler (RFC 7807)"]
    Web --> Controllers["Controladores REST (/api/v1/*)"]
    Controllers --> Services["Servicios Transaccionales + Mappers"]
    Services --> Persistence["Spring Data JPA + Migraciones Flyway"]
    Persistence --> MySQL[("MySQL 8.4")]
```

### Diagrama Entidad-Relación del Dominio

```mermaid
erDiagram
    CIUDAD ||--o{ AEROPUERTO : contiene
    AVION ||--o{ ASIENTO : configura
    AVION ||--o{ VUELO : opera
    PILOTO ||--o{ VUELO : comanda
    FECHA ||--o{ VUELO : programa
    VUELO }o--o{ AEROPUERTO : escalas
    VUELO ||--o{ TARIFA : tarifa
    VUELO ||--o{ RESERVA : reserva
    TARJETA ||--|| RESERVA : paga
    USUARIO ||--o{ CONSULTA : consulta
    VUELO ||--o{ CONSULTA : referenciado_en
```

Para diagnóstico en producción, probes, playbooks de incidentes y procedimientos de backup/restore, consultá **[docs/RUNBOOK.md](./docs/RUNBOOK.md)**.

### Stack Tecnológico y Justificación

| Tecnología | Rol | Por qué se eligió |
| :--- | :--- | :--- |
| **Java 17 (LTS)** | Lenguaje y Runtime | `record` DTOs nativos, tipado fuerte y soporte JVM empresarial a largo plazo |
| **Spring Boot 4.0.6** | Framework de Aplicación | Starters modulares (`webmvc`, `validation`, `actuator`), `ProblemDetail` RFC 7807 y *graceful shutdown* |
| **Spring Data JPA + Hibernate** | Persistencia y ORM | Abstracción limpia de repositorios, límites transaccionales claros y validación estricta `ddl-auto=validate` |
| **Flyway + `flyway-mysql`** | Migraciones de Esquema | Migraciones SQL versionadas y repetibles (`V1__init_schema.sql`) evitando reinicios destructivos con `create-drop` |
| **MySQL 8.4** | Base de Datos Relacional | Garantías ACID para la integridad referencial entre vuelos, tarifas, escalas y reservas |
| **Springdoc OpenAPI 3** | Contrato API y UI | Explorador interactivo Swagger UI (`/swagger-ui.html`) y especificación OpenAPI 3 (`/v3/api-docs`) |
| **JUnit 5 + Mockito + H2 + JaCoCo** | Testing y Cobertura | Suites unitarias y `@WebMvcTest` rápidas y aisladas con reporte automatizado de cobertura |
| **Spotless + Docker Compose** | Calidad y Contenedores | Verificación automática de formato (`spotlessCheck`) y levantamiento completo del stack en un comando |

---

## Inicio Rápido (Quick Start)

### Opción A: Stack Completo con Docker (Recomendado)

Requiere únicamente **Docker** y **Docker Compose**:

```bash
# Levantar MySQL 8.4 (con healthcheck) + contenedor de AeroReserve API (ejecuta Flyway + datos demo)
docker compose up -d --build
```

_(Atajo equivalente con `make`: `make up`)_

Una vez iniciado:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Especificación OpenAPI:** http://localhost:8080/v3/api-docs
- **Liveness Probe:** http://localhost:8080/actuator/health/liveness
- **Readiness Probe:** http://localhost:8080/actuator/health/readiness

### Opción B: JVM Local + MySQL en Docker

Requiere **Java 17+** y **Docker**:

```bash
cp .env.example .env
docker compose up -d db
./gradlew bootRun --args='--spring.profiles.active=demo'
```

_(Ejecutá sin `--spring.profiles.active=demo` para aplicar solo las migraciones Flyway sobre un esquema vacío sin datos de ejemplo.)_

---

## Variables de Entorno

| Variable | Valor por defecto (`.env.example`) | Requerida en Prod | Descripción |
| :--- | :--- | :---: | :--- |
| `SERVER_PORT` | `8080` | Recomendada | Puerto HTTP de escucha del servidor |
| `SPRING_PROFILES_ACTIVE` | `demo` | Sí (`prod`) | Perfil activo de Spring (`demo`/`dev` habilita `DataInitializer`) |
| `DB_HOST` | `localhost` | Sí | Host de MySQL (`db` dentro de la red de Docker Compose) |
| `DB_PORT` | `3306` | Recomendada | Puerto TCP de MySQL |
| `DB_NAME` | `aero_reserve` | Sí | Nombre de la base de datos |
| `DB_USER` | `aero_user` | Sí | Usuario de base de datos |
| `DB_PASSWORD` | `change_me_local_dev` | **Sí** | Contraseña de base de datos (inyectar de forma segura en prod) |
| `MYSQL_ROOT_PASSWORD` | `change_me_root_dev` | Docker local | Contraseña root de MySQL para inicialización del contenedor |
| `JPA_DDL_AUTO` | `validate` | Sí (`validate`) | Modo DDL de Hibernate (`validate` contra el esquema de Flyway) |
| `JPA_SHOW_SQL` | `false` | Recomendada (`false`) | Habilita o deshabilita el log de sentencias SQL |
| `FLYWAY_ENABLED` | `true` | Sí (`true`) | Ejecuta migraciones Flyway automáticamente al iniciar |
| `CORS_ORIGIN` | `http://localhost:3000,http://localhost:5173` | Sí | Orígenes o patrones permitidos separados por coma |

---

## Resumen de Módulos y Endpoints

URL base: `/api/v1` (contrato interactivo disponible en `/swagger-ui.html`):

- **Health:** `GET /actuator/health`, `GET /actuator/health/liveness`, `GET /actuator/health/readiness`
- **Vuelos:** `GET /api/v1/vuelos`, `GET /api/v1/vuelos/{id}`, `POST /api/v1/vuelos`, `PUT /api/v1/vuelos/{id}`, `DELETE /api/v1/vuelos/{id}`
- **Reservas:** `GET /api/v1/reservas`, `GET /api/v1/reservas/{id}`, `POST /api/v1/reservas`, `DELETE /api/v1/reservas/{id}`
- **Usuarios:** `GET /api/v1/usuarios`, `GET /api/v1/usuarios/{id}`, `POST /api/v1/usuarios`, `PUT /api/v1/usuarios/{id}`, `DELETE /api/v1/usuarios/{id}`
- **Aeropuertos:** `GET /api/v1/aeropuertos`, `GET /api/v1/aeropuertos/{id}`, `POST /api/v1/aeropuertos`, `PUT /api/v1/aeropuertos/{id}`, `DELETE /api/v1/aeropuertos/{id}`
- **Aerolíneas:** `GET /api/v1/aerolineas`, `GET /api/v1/aerolineas/{id}`, `POST /api/v1/aerolineas`, `PUT /api/v1/aerolineas/{id}`, `DELETE /api/v1/aerolineas/{id}`
- **Ciudades:** `GET /api/v1/ciudades`, `GET /api/v1/ciudades/{id}`, `POST /api/v1/ciudades`, `PUT /api/v1/ciudades/{id}`, `DELETE /api/v1/ciudades/{id}`
- **Pilotos:** `GET /api/v1/pilotos`, `GET /api/v1/pilotos/{id}`, `POST /api/v1/pilotos`, `PUT /api/v1/pilotos/{id}`, `DELETE /api/v1/pilotos/{id}`

---

## Testing y CI/CD

Los tests se ejecutan contra una base H2 en memoria aislada (`MODE=MySQL`) configurada en [`src/test/resources/application-test.properties`](./src/test/resources/application-test.properties).

```bash
# Verificar formato de código
./gradlew spotlessCheck

# Formatear código automáticamente
./gradlew spotlessApply

# Ejecutar tests unitarios, @WebMvcTest y reporte de cobertura JaCoCo
./gradlew test jacocoTestReport
```

_(Atajos equivalentes con `make`: `make lint`, `make format`, `make test`)_

El pipeline de CI se ejecuta automáticamente en cada `push` y `pull_request` hacia `main` mediante [`.github/workflows/ci.yml`](./.github/workflows/ci.yml), corriendo `spotlessCheck`, `test jacocoTestReport`, subiendo reportes HTML/XML y verificando la construcción del `Dockerfile`.

---

## Trade-offs y Lecciones Aprendidas

1. **Controladores explícitos con DTOs vs. CRUD genérico / Spring Data REST:**
   Remover `spring-boot-starter-data-rest` y los controladores genéricos de entidades evitó exponer repositorios crudos (`Usuario`, `Tarjeta`) y eliminó la recursión infinita al serializar grafos bidireccionales de JPA. El trade-off es mayor código explícito por controlador, a cambio de contratos OpenAPI claros y validaciones Bean Validation por endpoint.
2. **`open-in-view=false` y límites transaccionales en Servicios:**
   Desactivar *Open Session in View* obligó a resolver y mapear todas las relaciones `LAZY` (`escalas`, `tarifas`, `ciudad`) dentro de servicios `@Transactional(readOnly = true)`, evitando consultas N+1 ocultas durante la serialización HTTP y reduciendo el tiempo de retención de conexiones.
3. **Flyway + `ddl-auto=validate` vs. `create-drop`:**
   Reemplazar la autogeneración de Hibernate por migraciones versionadas con Flyway (`V1__init_schema.sql`) asegura reproducibilidad y evita pérdida de datos entre reinicios. _Lección aprendida:_ con `validate` activo, cada anotación `@Column` y `@JoinColumn` debe coincidir exactamente con el DDL SQL.
4. **Contratos con `record` de Java y precisión financiera con `BigDecimal`:**
   Adoptar `record` inmutables junto con `BigDecimal(12,2)` para importes y referencias enmascaradas de 4 dígitos para tarjetas eliminó errores de redondeo y desbordamientos numéricos.

---

## Índice de Documentación

| Documento | Descripción |
| :--- | :--- |
| [`README.md`](README.md) | Documentación principal del proyecto en inglés. |
| [`README.es.md`](README.es.md) | Documentación principal del proyecto en español. |
| [`docs/RUNBOOK.md`](docs/RUNBOOK.md) | Mapa de dependencias, probes de salud, playbooks de incidentes y procedimientos de backup/restore. |

---

## Licencia y Uso

© 2026 agusgonz — Todos los derechos reservados. Publicado únicamente para revisión de portafolio; no se otorga permiso para copiar, modificar o redistribuir sin autorización explícita.
