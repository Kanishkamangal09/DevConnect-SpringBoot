# DevConnect

**A REST API for a developer networking platform.** Developers build profiles, list their skills, create projects and see who is working on them. Built with Spring Boot 4, Spring Data JPA, Bean Validation and PostgreSQL.

![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-7.4-59666C?logo=hibernate)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

> **Status:** in active development · last updated 2026-12-31 · progress up to **DC-65** (DTOs and validation)

---

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Data model](#data-model)
- [Getting started](#getting-started)
- [API reference](#api-reference)
- [Validation](#validation)
- [Business rules](#business-rules)
- [Working with the database](#working-with-the-database)
- [Project structure](#project-structure)
- [Testing](#testing)
- [Roadmap](#roadmap)
- [Development log](#development-log)

---

## Features

- **Developer profiles:** create, read, partially update, delete and search by name or skill, with case-insensitive sorting by name
- **Skill catalog:** shared, de-duplicated skills with a category and description. Developers and projects link to the same rows
- **Flexible skill linking:** attach skills by name (created automatically if new) or by catalog ID
- **Projects:** each has an owner, required skills, a team size, a deadline, a repository URL and a status (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`). You can filter by status or owner
- **Project members:** the owner joins automatically as an `ACTIVE` `OWNER`, and members are listed per project. The endpoint for applying to join a project is in place, with the logic still to come
- **Request/response DTOs:** clients never see JPA entities. Every endpoint has a clear, stable JSON contract
- **Input validation:** Bean Validation (`@Valid`) rejects bad input with a `400` that lists every problem, including a custom `@NoHtmlContent` rule against XSS
- **Persistent storage:** PostgreSQL in Docker. Data survives application restarts
- **Query performance:** `JOIN FETCH` and `@EntityGraph` avoid the N+1 problem (listing 10 developers takes **1 query instead of 21**)
- **Metrics:** a live counter of developer-service calls

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot 4.2.1 (Spring Framework 7.1) |
| Web | Spring Web MVC, Jackson 3 |
| Validation | Jakarta Bean Validation (Hibernate Validator) via `spring-boot-starter-validation` |
| Persistence | Spring Data JPA, Hibernate ORM 7.4 |
| Database | PostgreSQL 17 (Docker), JDBC driver 42.7 |
| Build | Maven (wrapper included) |

## Architecture

The code is split into layers, and each layer only talks to the one below it. JSON enters and leaves as **DTOs**; JPA entities stay inside the service layer.

```mermaid
flowchart LR
    Client["Client<br/>(Postman, browser)"] -->|"JSON request DTO"| V{{"@Valid<br/>Bean Validation"}}
    V -->|"invalid → 400"| Client
    V -->|valid| C["Controllers<br/>HTTP only: status codes"]
    C -->|"request DTO"| S["Services<br/>business rules,<br/>transactions"]
    S -->|"response DTO"| C
    S --> R["Repositories<br/>Spring Data JPA"]
    R -->|SQL via Hibernate| DB[(PostgreSQL)]
```

- **Controllers** (`controller/`) know about HTTP and nothing about the database. `@Valid` on a request body runs its validation annotations before the method is called.
- **DTOs** (`dto/`) are plain classes that define the API contract:
  - `Create…Request` and `Update…Request` carry the validation rules.
  - `…Response` classes have a static `from(entity)` factory, so each mapping lives in exactly one place.
- **Services** (`service/`, `service/impl/`) hold all business rules and turn entities into response DTOs inside the transaction. Controllers depend on the service **interfaces**, and Spring injects the implementations through constructor injection. Services are `@Transactional(readOnly = true)` by default, and write methods override that.
- **Repositories** (`repository/`) are interfaces. Spring Data generates the SQL from method names (for example `findByEmailIgnoreCase`) or from `@Query` JPQL.
- **Validation** (`validation/`) holds custom constraints such as `@NoHtmlContent`.

## Data model

```mermaid
erDiagram
    DEVELOPERS ||--o{ PROJECTS : "owns"
    DEVELOPERS }o--o{ SKILLS : "has (developer_skills)"
    PROJECTS }o--o{ SKILLS : "requires (project_tech_stack)"
    PROJECTS ||--o{ PROJECT_MEMBERS : "has"
    DEVELOPERS ||--o{ PROJECT_MEMBERS : "joins"

    DEVELOPERS {
        bigint id PK
        varchar name "NOT NULL, max 100"
        varchar email "NOT NULL, UNIQUE"
        varchar bio "max 1000"
        int years_of_experience
        varchar github_username "max 39"
        varchar github_url
        varchar linkedin_url
        timestamp created_at
        timestamp updated_at
    }
    SKILLS {
        bigint id PK
        varchar name "NOT NULL, UNIQUE"
        varchar category "e.g. Backend"
        varchar description "max 500"
    }
    PROJECTS {
        bigint id PK
        varchar title "NOT NULL, max 200"
        varchar description "max 2000"
        varchar status "NOT NULL, default OPEN"
        bigint owner_id FK "NOT NULL"
        int max_team_size
        date deadline
        varchar repository_url "max 500"
        timestamp created_at
        timestamp updated_at
    }
    PROJECT_MEMBERS {
        bigint id PK
        bigint project_id FK
        bigint developer_id FK
        varchar role "OWNER or CONTRIBUTOR"
        varchar status "ACTIVE, INVITED, PENDING, LEFT"
        timestamp joined_at
    }
```

`developer_skills` and `project_tech_stack` are join tables. Hibernate creates and updates all tables from the `@Entity` classes (`spring.jpa.hibernate.ddl-auto=update`).

---

## Getting started

### Prerequisites

- **Java 17 or newer:** `java -version`
- **Docker Desktop** (or Docker Engine with Compose): `docker --version`
- Maven is **not** required, because the project includes the Maven wrapper (`./mvnw`)

### 1. Clone the repository

```bash
git clone https://github.com/Kanishkamangal09/DevConnect-SpringBoot.git
cd DevConnect-SpringBoot
```

### 2. Start PostgreSQL

```bash
docker compose up -d
```

This starts a `postgres:17` container named `devconnect-db` on port **5432**. Data is stored in the `postgres_data` Docker volume, so it survives container restarts.

### 3. Run the application

```bash
./mvnw spring-boot:run        # macOS / Linux
mvnw.cmd spring-boot:run      # Windows
```

The API is available at **http://localhost:8080**. On the first start, Hibernate creates the tables automatically.

### Configuration

All settings are in [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Property | Value | Purpose |
|---|---|---|
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/devconnect` | Database connection |
| `spring.datasource.username` / `password` | `devconnect` / `devconnect123` | Must match `compose.yaml` |
| `spring.jpa.hibernate.ddl-auto` | `update` | Create missing tables and columns, never delete data |
| `spring.jpa.show-sql` | `true` | Print every SQL statement (useful for learning) |
| `spring.web.error.include-message` | `always` | Include the error reason in error responses (dev only) |
| `spring.web.error.include-binding-errors` | `always` | List every validation error in `400` responses (dev only) |
| `spring.jackson.default-property-inclusion` | `non_null` | Omit `null` fields from JSON |
| `spring.jackson.serialization.indent-output` | `true` | Pretty-print JSON (dev only) |

> The credentials above are for **local development only**. Never commit real passwords; use environment variables in production.

---

## API reference

Base URL: `http://localhost:8080/api/v1`. All request bodies are JSON (`Content-Type: application/json`). Any request that fails [validation](#validation) returns **400** with a list of errors.

### Developers: `/developers`

| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `GET` | `/developers` | List all developers. Optional `?sort=name&order=asc\|desc` | 200, 400 (bad sort/order) |
| `GET` | `/developers/{id}` | Get one developer | 200, 404 |
| `POST` | `/developers` | Create a developer (`CreateDeveloperRequest`) | 201, 400, 500* |
| `PUT` | `/developers/{id}` | **Partial** update: only the fields you send change (`UpdateDeveloperRequest`) | 200, 400, 500* |
| `DELETE` | `/developers/{id}` | Delete a developer, with their memberships and owned projects | 204, 500* |
| `GET` | `/developers/search` | Search by `?skill=` or `?name=` (case-insensitive) | 200 |
| `GET` | `/developers/{id}/skills` | List the developer's skill names (A→Z) | 200, 404 |
| `PATCH` | `/developers/{id}/skills` | Replace the whole skill list | 200, 400, 404 |
| `POST` | `/developers/{id}/skills` | Add one skill by name | 201, 400, 404, 409 (already has it) |
| `POST` | `/developers/{id}/skills/by-ids` | Add existing catalog skills by ID | 200, 400 (unknown ID), 404 |

<details>
<summary><b>Request and response examples</b></summary>

**Create a developer.** `name`, `email` and `yearsOfExperience` are required. Skills can be given by name, by catalog ID, or both:

```json
POST /api/v1/developers
{
  "name": "Riya Sharma",
  "email": "riya@devconnect.com",
  "yearsOfExperience": 3,
  "bio": "Backend developer",
  "githubUsername": "riya-dev",
  "linkedinUrl": "https://linkedin.com/in/riya",
  "skills": ["Java", "Spring Boot"],
  "skillIds": [3]
}
```

**Response (201): `DeveloperResponse`**

```json
{
  "id": 1,
  "name": "Riya Sharma",
  "email": "riya@devconnect.com",
  "bio": "Backend developer",
  "yearsOfExperience": 3,
  "githubUsername": "riya-dev",
  "linkedinUrl": "https://linkedin.com/in/riya",
  "skills": ["Docker", "Java", "Spring Boot"],
  "activeProjectCount": 0,
  "createdAt": "2026-12-31T17:11:12.335515",
  "updatedAt": "2026-12-31T17:11:12.335527"
}
```

`skills` is a list of names sorted A→Z. `activeProjectCount` is the number of projects where the developer is an `ACTIVE` member. `null` fields are left out.

**Partial update:** `PUT /developers/1` with body `{"bio": "Now a full-stack developer"}` changes only the bio. Sending `"skills": [...]` replaces the skill list.

**Replace skills:** `PATCH /developers/1/skills` with body `{"skills": ["Java", "Python"]}`

**Add one skill:** `POST /developers/1/skills` with body `{"skill": "Kubernetes"}`

**Add by catalog ID:** `POST /developers/1/skills/by-ids` with body `{"skillIds": [4, 5]}`

</details>

### Skills: `/skills`

| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `GET` | `/skills` | List the catalog. Optional `?category=Backend` | 200 |
| `POST` | `/skills` | Add a skill (`CreateSkillRequest`) | 201, 400, 409 (name exists) |
| `DELETE` | `/skills/{id}` | Delete a skill | 204, 409 (in use), 500* |

```json
POST /api/v1/skills
{ "name": "Kubernetes", "category": "DevOps", "description": "Container orchestration" }
```

`name` and `category` are required, and `description` is optional (max 500 characters). The response (`SkillResponse`) has `id`, `name`, `category` and `description`.

### Projects: `/projects`

| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `GET` | `/projects` | List projects. Optional `?status=OPEN` or `?ownerId=1` | 200, 400 (bad status) |
| `GET` | `/projects/{id}` | Get one project | 200, 404 |
| `GET` | `/projects/{id}/members` | List the project's members | 200, 404 |
| `POST` | `/projects` | Create a project (`CreateProjectRequest`) | 201, 400, 500* |
| `POST` | `/projects/{id}/apply` | Apply to join a project (`ProjectApplicationRequest`) | 400; valid requests return 500 for now† |
| `DELETE` | `/projects/{id}` | Delete a project (and its memberships) | 204, 500* |

<details>
<summary><b>Request and response examples</b></summary>

```json
POST /api/v1/projects
{
  "title": "DevConnect App",
  "description": "A social network for developers to collaborate",
  "ownerDeveloperId": 1,
  "requiredSkillIds": [1, 2],
  "techStack": ["PostgreSQL"],
  "maxTeamSize": 5,
  "deadline": "2027-06-30",
  "repositoryUrl": "https://github.com/example/devconnect"
}
```

Field notes:
- **Required:** `title` (3–200 characters), `description` (20–2000 characters, no HTML), `ownerDeveloperId` (the older name `ownerId` is also accepted) and `requiredSkillIds` (use `[]` for none).
- **Optional:** `techStack` (skill names), `maxTeamSize`, `deadline` (must be in the future), `repositoryUrl`, and `status` (defaults to `OPEN`).

**Response (201): `ProjectResponse`**

```json
{
  "id": 1,
  "title": "DevConnect App",
  "description": "A social network for developers to collaborate",
  "ownerSummary": { "id": 1, "name": "Riya Sharma" },
  "status": "OPEN",
  "techStack": ["Docker", "Java", "PostgreSQL"],
  "maxTeamSize": 5,
  "currentMemberCount": 1,
  "deadline": "2027-06-30",
  "repositoryUrl": "https://github.com/example/devconnect",
  "members": [
    { "developer": { "id": 1, "name": "Riya Sharma" }, "role": "OWNER", "status": "ACTIVE" }
  ],
  "createdAt": "2026-12-31T17:11:12.97",
  "updatedAt": "2026-12-31T17:11:12.97"
}
```

Developers are always nested as `{ "id", "name" }` objects (`DeveloperSummaryResponse`).

**Apply to a project:**

```json
POST /api/v1/projects/1/apply
{ "applicantDeveloperId": 2, "applicationMessage": "I'd love to help with the backend!" }
```

**Members:** `GET /projects/1/members`

```json
[
  { "id": 1, "developerId": 1, "developerName": "Riya Sharma", "role": "OWNER", "joinedAt": "2026-12-31T17:11:12.9" }
]
```

</details>

### Metrics: `/metrics`

| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `GET` | `/metrics` | `{"totalApiCalls": n}`: developer-service calls since startup | 200 |

\* **About the 500 responses:** some business-rule violations (duplicate email, more than 10 skills, unknown owner, not-found on update or delete) currently return `500` with a clear `message`. Global exception handling that turns these into proper `4xx` codes is planned. See the [Roadmap](#roadmap).

† **Apply is a stub:** the request is fully validated, but the joining logic arrives in a later lecture. Until then, valid requests fail with *"Applying to a project is not implemented yet"*.

---

## Validation

Request DTOs carry Jakarta Bean Validation annotations, and `@Valid` in the controller triggers them. If anything fails, the controller method doesn't run at all; Spring returns **400** listing **every** error at once:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for object='createDeveloperRequest'. Error count: 2",
  "errors": [
    { "field": "email", "defaultMessage": "Email must be a valid email address" },
    { "field": "bio",   "defaultMessage": "Bio must not contain HTML (the characters < and > are not allowed)" }
  ]
}
```

*(Trimmed: Spring also includes the rejected value, error codes and the request path.)*

| Request | Rules |
|---|---|
| `CreateDeveloperRequest` | `name` required, 2–100 chars · `email` required and valid · `yearsOfExperience` required, 0–60 · `bio` max 1000, **no HTML** · `githubUsername` follows GitHub's username format · `skillIds` elements must be positive |
| `UpdateDeveloperRequest` | All optional, but any value you send must follow the same rules as create |
| `CreateSkillRequest` | `name` and `category` required · `description` max 500 |
| `CreateProjectRequest` | `title` 3–200 · `description` 20–2000, **no HTML** · `ownerDeveloperId` required, positive · `requiredSkillIds` required (may be `[]`), every element non-null and positive · `deadline` in the future · `maxTeamSize` positive |
| `ProjectApplicationRequest` | `applicantDeveloperId` required, positive · `applicationMessage` required, max 1000 |

**Custom constraint: `@NoHtmlContent`.** This annotation, defined in `validation/`, rejects any text containing `<` or `>`. It's applied to developer bios and project descriptions so that a stored `<script>` can never reach other users' browsers (an XSS attack).

**Container element constraints.** In `List<@NotNull @Positive Long> requiredSkillIds`, the annotations inside `<...>` are checked on **each element**, and errors point at the exact position, for example `requiredSkillIds[1]`.

---

## Business rules

| Rule | Where it is enforced |
|---|---|
| Email addresses are unique (case-insensitive), on create and update | `DeveloperServiceImpl` and a DB unique constraint |
| A developer can have at most **10 skills** at creation (names and IDs counted together) | `DeveloperServiceImpl.createDeveloper` |
| `PUT` updates only the fields that are sent (partial update) | `DeveloperServiceImpl.updateDeveloper` |
| Skill names are unique (case-insensitive). `java` and `Java` are the same row | `SkillServiceImpl` and the `uk_skills_name` constraint |
| Unknown skill names are added to the catalog automatically | `SkillService.findOrCreateSkill` |
| Unknown skill **IDs** are rejected, not silently ignored | `SkillService.findSkillsByIds` |
| A skill used by a developer or project cannot be deleted | `SkillServiceImpl.deleteSkill` (returns 409) |
| Every project has an owner, who is added as an `ACTIVE` `OWNER` member | `ProjectServiceImpl.createProject` |
| A developer can join a project only once | The `uk_project_member` constraint |
| Deleting a developer deletes their memberships and the projects they own | `cascade` on `Developer.projectMembers` and `ownedProjects` |

---

## Working with the database

**Open a SQL console** inside the container:

```bash
docker exec -it devconnect-db psql -U devconnect -d devconnect
```

```sql
\dt                              -- list tables
SELECT * FROM developers;
SELECT * FROM developer_skills;  -- which developer has which skill
SELECT * FROM projects;
SELECT * FROM project_members;
\q                               -- quit
```

**Reset the database** (⚠️ deletes **all** data). Use this when an entity change can't be applied by `ddl-auto=update`, for example a changed column type or a new enum value with an existing check constraint:

```bash
docker compose down -v   # remove the container and its data volume
docker compose up -d     # start fresh; Hibernate recreates the tables on the next app start
```

---

## Project structure

```text
src/main/java/com/devconnect/
├── DevconnectApplication.java          # Spring Boot entry point
├── controller/                         # HTTP layer (REST endpoints, @Valid)
│   ├── DeveloperController.java
│   ├── ProjectController.java
│   ├── SkillController.java
│   └── MetricsController.java
├── dto/                                # API contracts (no JPA annotations)
│   ├── developer/                      # CreateDeveloperRequest, UpdateDeveloperRequest,
│   │                                   # DeveloperResponse, DeveloperSummaryResponse
│   ├── project/                        # CreateProjectRequest, ProjectApplicationRequest,
│   │                                   # ProjectResponse
│   ├── skill/                          # CreateSkillRequest, SkillResponse
│   └── ProjectMemberResponse.java
├── service/                            # Business-logic interfaces
│   ├── DeveloperService.java
│   ├── ProjectService.java
│   ├── SkillService.java
│   └── impl/                           # ...and their implementations
├── repository/                         # Spring Data JPA repositories
│   ├── DeveloperRepository.java
│   ├── ProjectRepository.java
│   ├── ProjectMemberRepository.java
│   └── SkillRepository.java
├── model/                              # JPA entities and enums
│   ├── Developer.java  Skill.java  Project.java  ProjectMember.java
│   └── ProjectStatus.java  MemberRole.java  MemberStatus.java
├── validation/                         # Custom Bean Validation constraints
│   ├── NoHtmlContent.java
│   └── NoHtmlContentValidator.java
└── metrics/
    └── DevConnectMetrics.java          # Shared API-call counter
src/main/resources/application.properties
compose.yaml                            # PostgreSQL container
```

---

## Testing

**Automated tests.** These need the database container running:

```bash
./mvnw test
```

**Manual testing with Postman.** Start the app, then for example:

1. `POST /api/v1/skills` → `{"name": "Docker", "category": "DevOps"}`
2. `POST /api/v1/developers` → `{"name": "Riya", "email": "riya@x.com", "yearsOfExperience": 3, "skillIds": [1]}`
3. `POST /api/v1/projects` → `{"title": "DevConnect", "description": "A social network for developers", "ownerId": 1, "requiredSkillIds": [1]}`
4. `GET /api/v1/projects/1`. Riya is the `ownerSummary` and an `ACTIVE` `OWNER` member
5. **Try invalid input**, for example `POST /api/v1/developers` → `{"name": "R", "email": "nope", "bio": "<b>hi</b>"}`. The 400 lists every problem
6. Restart the app and call `GET /api/v1/developers`. Riya is still there

**Checking the N+1 fix.** With `show-sql=true`, count the `Hibernate:` lines in the console:

| Request (10 developers) | SQL queries |
|---|---|
| `GET /developers` (JOIN FETCH skills and memberships) | 1 |
| `GET /developers?sort=name` (JOIN FETCH) | 1 |
| `GET /developers/{id}` (`@EntityGraph`) | 1 |
| `GET /developers/search?skill=…` (no JOIN FETCH yet) | 1 + 2 per developer |

---

## Roadmap

- [ ] **Global exception handling:** custom exceptions and `@ControllerAdvice`, so rule violations return `404` and `409` instead of `500`, with one consistent error format
- [x] **Request validation:** Bean Validation with `@Valid`, plus the custom `@NoHtmlContent` constraint
- [x] **DTOs:** request and response objects for developers, projects and skills
- [ ] **Project applications:** business logic for `POST /projects/{id}/apply` (`PENDING` members, team-size checks)
- [ ] **Pagination:** `Pageable` endpoints (the paginated `findBySkillName` is ready in the repository)
- [ ] **Search performance:** apply `JOIN FETCH` to the `/search` queries
- [ ] **Database migrations:** Flyway, instead of `ddl-auto=update`
- [ ] **Test coverage:** unit tests for services and integration tests for controllers

## Development log

| Ticket | Change |
|---|---|
| TICKET-004 | `PATCH /developers/{id}/skills`: replace a developer's skill list |
| TICKET-005 | `POST /developers/{id}/skills`: add one skill, `409` on duplicates |
| TICKET-006 | `GET /developers?sort=name&order=asc\|desc`: sorting by name |
| — | Controller / service / repository layering with constructor injection |
| TICKET-007 | Skill catalog: `SkillService`, `SkillServiceImpl`, `SkillController` |
| TICKET-008 | Business rule: at most 10 skills per developer |
| TICKET-009 | `DevConnectMetrics` component and `GET /metrics` |
| — | Moved from in-memory maps to PostgreSQL with Spring Data JPA |
| TICKET-010 | `Project` JPA entity with lifecycle callbacks |
| TICKET-011 | `ProjectRepository` with `findByStatus` and `findByOwnerId` |
| TICKET-012 | Projects persisted in PostgreSQL. Data survives restarts |
| TICKET-013 | SQL logging (`show-sql`) studied for create, read, update and delete |
| — | Entity relationships: Developer↔Skill, Project→Owner, Project↔Skill, ProjectMember |
| TICKET-014 | Skill entity and repository, `POST` and `GET /skills` |
| TICKET-015 | Create developers with `skillIds` (links existing skills via `findAllById`) |
| TICKET-016 | `ProjectMember` and `GET /projects/{id}/members` |
| TICKET-017 | `JOIN FETCH` / `@EntityGraph`: 1 query instead of N+1 |
| — | Request/response DTOs and `@Valid` for developers and projects; partial-update `PUT` |
| DC-61 | `CreateSkillRequest` and `SkillResponse`; skills gain a `description` |
| DC-62 | `requiredSkillIds` on `CreateProjectRequest`, validated with container element constraints |
| DC-63 | `ProjectApplicationRequest` and `POST /projects/{id}/apply` (stub) |
| DC-64 | Custom `@NoHtmlContent` constraint on bios and project descriptions |
| DC-65 | `DeveloperSummaryResponse`, nested as `ownerSummary` and in member summaries |
