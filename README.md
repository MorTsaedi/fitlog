# FitLog 🏋️

**A production-quality workout tracker built with Spring Boot.**

![terminal](https://i.ibb.co/4n3m1yGv/Screenshot-2026-08-16-at-05-03-15.png)

FitLog is a full-stack web application for logging strength training: plan
routines, log workouts set-by-set, track body weight, and visualize progress
with charts and personal records. It is designed and engineered the way a
production system should be — layered, secure, validated, tested, and
version-migrated.

<div align="center">

![Java](https://img.shields.io/badge/Java-26-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-7.4-59666C?style=flat-square&logo=hibernate&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Tests](https://img.shields.io/badge/Tests-15%20passing-10b981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-818cf8?style=flat-square)

</div>

---

## Table of contents

- [Overview](#overview)
- [Features](#features)
- [Tech stack & rationale](#tech-stack--rationale)
- [Architecture](#architecture)
- [Data model](#data-model)
- [Engineering decisions](#engineering-decisions)
- [Security](#security)
- [Performance](#performance)
- [Testing](#testing)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Project structure](#project-structure)
- [Roadmap](#roadmap)
- [License](#license)

---

## Overview

FitLog solves a real, personal problem: most gym apps are over-complicated and
lock your data in. This project demonstrates a complete, maintainable Spring
application that a user can run with **zero external dependencies** (an embedded
H2 database) or point at PostgreSQL for production-like deployments.

Every feature is scoped to the authenticated user — there is no cross-user data
leak by construction, not just by convention.

---

## Features

### Training
- **Routines** — reusable workout templates. Save any workout as a routine, or
  start a new session from one in a single click.
- **Workouts** — title, date, notes, and duration; add, **reorder**, and remove
  exercises; add, **edit**, and remove sets.
- **Set tracking** — weight (kg) × reps, with optional **RPE (1–10)** and a
  **"last time" hint** showing your previous performance.
- **Rest timer** — in-session countdown for between-set rests.

### Analytics
- **Dashboard** — total workouts/volume/sets, **day streak**, weekly summary, a
  16-week **activity heatmap**, top lifts, and a training-volume chart.
- **Exercise profiles** — per-exercise set history, best weight, and an
  **estimated 1RM** (Epley) progress chart.
- **Body weight** — log measurements with a trend chart and change indicators.

### Platform
- Registration/login with BCrypt password hashing.
- Light/dark theme with system-preference detection and persistence.
- Responsive, accessible UI built on a small custom design system.

---

## Tech stack & rationale

| Layer        | Technology                                   | Why                                                        |
|--------------|----------------------------------------------|------------------------------------------------------------|
| Language     | Java 26                                      | Modern JDK, records, pattern matching, text blocks.        |
| Framework    | Spring Boot 4.1                              | Mature, batteries-included, huge ecosystem.                |
| Web          | Spring MVC + Thymeleaf                       | Server-rendered HTML — fast, SEO-friendly, no JS SPA overhead. |
| Persistence  | Spring Data JPA / Hibernate 7.4              | Declarative repositories, rich mapping, schema validation. |
| Migrations   | Flyway                                      | Versioned, reproducible schema — no `ddl-auto` in prod.    |
| Security     | Spring Security 6                           | Standard, battle-tested authentication & authorization.    |
| Database     | H2 (dev) / PostgreSQL (prod profile)         | Zero-setup local dev, real DB for production.              |
| Validation   | Bean Validation (Hibernate Validator)        | Declarative input constraints at the boundary.             |
| Front-end    | Bootstrap 5.3 + Chart.js (CDN)              | Fast to build, visually consistent, interactive charts.    |
| Build        | Maven (wrapper included)                     | Reproducible builds; `./mvnw` needs no global Maven.       |
| Testing      | JUnit 5, AssertJ, MockMvc, Spring Boot Test  | Integration + web-layer coverage without external services. |

---

## Architecture

A classic layered monolith — deliberately chosen for clarity and testability
over premature microservice complexity. Dependencies point inward: the web
layer knows services, services know repositories, and nothing below knows
anything above.

```mermaid
flowchart TB
    subgraph Client
        B[Browser]
    end

    subgraph Web["Web / presentation"]
        T[Thymeleaf templates]
        C[MVC controllers]
    end

    subgraph Domain["Service layer"]
        S[Services / domain logic]
    end

    subgraph Data["Persistence"]
        R[Spring Data repositories]
        DB[(H2 / PostgreSQL)]
    end

    B -->|HTTP| C
    C --> T
    C --> S
    S --> R
    R --> DB
```

### Package boundaries

The codebase is organized by **domain** (`user`, `exercise`, `workout`,
`routine`, `bodyweight`), with cross-cutting concerns (`web`, `security`,
`stats`, `exception`) kept separate. Each domain owns its entity, repository,
service, and forms — making the system easy to navigate and extend.

---

## Data model

```mermaid
erDiagram
    USERS ||--o{ EXERCISES : "owns"
    USERS ||--o{ WORKOUTS : "owns"
    USERS ||--o{ ROUTINES : "owns"
    USERS ||--o{ BODY_WEIGHTS : "logs"

    WORKOUTS ||--o{ WORKOUT_EXERCISES : "contains"
    EXERCISES ||--o{ WORKOUT_EXERCISES : "performed in"
    WORKOUT_EXERCISES ||--o{ EXERCISE_SETS : "has"

    ROUTINES ||--o{ ROUTINE_EXERCISES : "contains"
    EXERCISES ||--o{ ROUTINE_EXERCISES : "listed in"

    USERS {
        bigint id PK
        varchar email UK
        varchar password
        varchar display_name
        timestamp created_at
    }
    WORKOUTS {
        bigint id PK
        bigint user_id FK
        varchar title
        date workout_date
        int duration_minutes
    }
    EXERCISES {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar muscle_group
        varchar category
    }
    WORKOUT_EXERCISES {
        bigint id PK
        bigint workout_id FK
        bigint exercise_id FK
        int sort_order
    }
    EXERCISE_SETS {
        bigint id PK
        bigint workout_exercise_id FK
        int set_number
        double weight_kg
        int reps
        int rpe
    }
```

The schema is defined in versioned Flyway migrations
(`src/main/resources/db/migration`), so it is portable across H2 and PostgreSQL
and safe to evolve in production.

---

## Engineering decisions

These are the kinds of calls that separate a demo from production code:

1. **Ownership is enforced at the data layer.** Every repository query is
   scoped by `user_id` (`findByIdAndUserId`, etc.). A user cannot read or
   mutate another user's data even if they guess an ID — the 404 is a feature,
   not an accident.

2. **`open-in-view` is disabled.** This forces the team to fetch exactly what
   views need and prevents accidental N+1 lazy-loading in templates. Read
   models are loaded with explicit `join fetch` queries, and the workout
   detail/list queries eagerly hydrate the full graph.

3. **`Set` instead of `List` for collections (with `@OrderBy`).** Hibernate
   treats `List` collections as *bags*, and fetching two bags in one query
   throws `MultipleBagFetchException`. Using `Set` + `@OrderBy` preserves
   ordering while allowing single-query eager fetching.

4. **Bidirectional associations for `NOT NULL` foreign keys.** Unidirectional
   `@OneToMany` with a non-nullable join column makes Hibernate insert the
   child with a `NULL` FK and then `UPDATE` it — which fails against a
   `NOT NULL` constraint. The child owns the FK, so it is written on insert.

5. **Interface projections for read models.** The exercise-history query
   returns a lightweight `SetHistoryEntry` projection instead of hydrating
   full entities — no wasted columns, no lazy traps.

6. **Aggregates live in a dedicated service.** Dashboard math (streaks,
   weekly volume, heatmap) is computed in `StatsService` and exposed as an
   immutable `DashboardStats` record — pure, testable, and free of view logic.

7. **Bean Validation at the boundary.** All form objects carry declarative
   constraints, and controllers re-render with field-level errors — no
   hand-rolled validation.

8. **Graceful error handling.** Domain exceptions map to `404`/`403` with
   dedicated error pages, and registration conflicts are caught and reported
   inline rather than leaking as a `500`.

9. **Versioned, framework-agnostic schema.** Flyway owns the schema;
   Hibernate maps against it (`ddl-auto: none`) — the database is never a
   side effect of the ORM.

10. **Design system with CSS variables.** Theming (light/dark) is implemented
    with CSS custom properties and Bootstrap's color modes, so adding a theme
    or re-skinning is a variables-only change.

---

## Security

- **BCrypt** password hashing — no plaintext or weak hashes.
- **CSRF** protection enabled globally (H2 console excepted for local dev).
- **Stateless of secrets** — no keys in code; configuration is externalized.
- **`UserPrincipal`** adapts the domain `User` to Spring Security, keeping
  framework concerns out of the domain entity.
- **Ownership checks** on every mutating and read endpoint (see above).

---

## Performance

- Explicit fetch strategies avoid the N+1 problem for list/detail views.
- Aggregations (volume, totals) are computed from already-loaded graphs.
- Chart data is limited to the most recent N entries to keep responses fast.
- No blocking external calls; the app is fully self-contained in the default profile.

---

## Testing

The test suite (15 tests) runs against an **in-memory H2** database — no Docker
or external services required — and covers:

- **Service-level integration tests** (`@SpringBootTest` + `@Transactional`):
  registration seeding, exercise CRUD, the full workout lifecycle, set
  editing, exercise reordering, routines, body weight, and stats aggregation.
- **Web-layer smoke tests** (`MockMvc`): every page renders end-to-end through
  the real MVC + security filter chain.
- **AssertJ** for readable, fluent assertions.

```bash
./mvnw test
```

---

## Getting started

### Prerequisites

- JDK 26
- (Optional) Docker, for the PostgreSQL profile

### Run locally (zero setup)

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080>, create an account, and start logging. The H2
console is at <http://localhost:8080/h2-console>
(JDBC URL `jdbc:h2:file:./data/fitlog`, user `sa`, empty password).

### Run against PostgreSQL

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Build

```bash
./mvnw clean package
```

---

## Configuration

| Profile    | Database | Purpose                                    |
|------------|----------|--------------------------------------------|
| `default`  | H2 (file) | Zero-setup local development              |
| `postgres` | PostgreSQL | Production-like (see `docker-compose.yml`) |

Configuration lives in `src/main/resources/application.yml`; secrets belong in
environment variables, never in source control (`.env*` is git-ignored).

---

## Project structure

```
src/main/java/com/fitlog/
├── user/        User entity, registration, UserDetailsService
├── security/    Security config and principal
├── exercise/    Exercise catalog (entity, service, forms, enums)
├── workout/     Workouts, workout exercises, and sets
├── routine/     Reusable workout templates
├── bodyweight/  Body-weight tracking
├── stats/       Dashboard aggregation
├── web/         MVC controllers
├── util/        Formatting helpers
└── exception/   Domain exceptions
src/main/resources/
├── db/migration/   Flyway SQL migrations
├── templates/      Thymeleaf views
└── static/         CSS design system + JS
src/test/           Integration + web tests
```

---

## Roadmap

- [ ] Unit preference (kg/lb) with automatic conversion
- [ ] Plate calculator
- [ ] CSV/JSON data export
- [ ] Weekly volume by muscle group
- [ ] OAuth2 sign-in

---

## License

MIT © 2026 [MorTsaedi](https://github.com/MorTsaedi)
