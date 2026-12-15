# DevConnect API — Spring Boot Lab 01

**Group C** · Starter: [`ayushsharmasst/DevConnectGroupC`](https://github.com/ayushsharmasst/DevConnectGroupC)

A REST API for developer profiles and the projects they own. Both modules are complete end to end:
HTTP request → DTO → service → JPA repository → MySQL, and back out as a response DTO.

---

## Contents

- [Tech stack](#tech-stack)
- [Project layout](#project-layout)
- [Database setup](#database-setup)
- [Running the application](#running-the-application)
- [Running the tests](#running-the-tests)
- [Endpoints](#endpoints)
- [DTO contracts](#dto-contracts)
- [Update semantics: PUT vs PATCH](#update-semantics-put-vs-patch)
- [Status codes](#status-codes)
- [Repository queries](#repository-queries)
- [Design decisions](#design-decisions)
- [Verification performed](#verification-performed)
- [Known gaps and out-of-scope work](#known-gaps-and-out-of-scope-work)

---

## Tech stack

| Component | Version |
|---|---|
| Java | 17 (toolchain targets 17; builds on newer JDKs) |
| Spring Boot | 4.1.2 |
| Spring Data JPA / Hibernate | via `spring-boot-starter-data-jpa` |
| MySQL | 8.x, driver `com.mysql:mysql-connector-j` |
| H2 | test scope only, for the automated test suite |
| Build | Maven (wrapper included — no local Maven needed) |

---

## Project layout

```
src/main/java/com/devconnect/DevConnect/
├── DevConnectApplication.java
├── controller/          HTTP only: bind, delegate, choose a status
│   ├── DeveloperController.java
│   ├── ProjectController.java
│   └── HealthController.java
├── dto/                 the API boundary — entities never cross it
│   ├── developer/       Create / Update / Patch requests, Response + Summary
│   └── project/         Create / Update / Patch requests, Response + Summary
├── mapper/              entity ↔ DTO conversion, called by services only
│   ├── DeveloperMapper.java
│   └── ProjectMapper.java
├── model/               JPA entities
│   ├── Developer.java
│   ├── Project.java
│   └── ProjectStatus.java
├── repository/          JpaRepository + derived queries + JPQL
│   ├── DeveloperRepository.java
│   └── ProjectRepository.java
├── service/             interfaces stated in DTOs
│   ├── DeveloperService.java
│   ├── ProjectService.java
│   └── impl/            transactional implementations
└── exception/           ResourceNotFoundException (404), DuplicateResourceException (409)
```

The layering rule the code holds to: **controllers never touch persistence, repositories never see
DTOs, and mappers never run queries.** Relationship resolution (turning a `developerId` into a
`Developer`) happens in the service, which is the only layer that holds both a repository and a
mapper.

---

## Database setup

The app talks to MySQL. The schema is generated from the entities on first start
(`spring.jpa.hibernate.ddl-auto=update`), so you only need to supply a database and credentials.

**1. Create the database** (optional — the JDBC URL sets `createDatabaseIfNotExist=true`, so MySQL
will create it on first connection if the user has permission):

```sql
CREATE DATABASE IF NOT EXISTS devconnect;
```

**2. Supply credentials via environment variables.** No password is committed to this repository;
`application.properties` reads these, with the defaults shown in brackets:

| Variable | Default | Meaning |
|---|---|---|
| `DB_HOST` | `localhost` | MySQL host |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `devconnect` | Database name |
| `DB_USERNAME` | `root` | MySQL user |
| `DB_PASSWORD` | *(empty)* | MySQL password |

```bash
export DB_USERNAME=root
export DB_PASSWORD='your-mysql-password'
```

`.env.example` lists the same variables. Copy it to `.env` if you prefer keeping them in a file —
`.env` is git-ignored and is **not** read automatically by Spring, so source it first:

```bash
cp .env.example .env     # then edit it
set -a && source .env && set +a
```

Tables created on first run: `developers`, `developer_skills`, `projects`, `project_tech_stack`.

---

## Running the application

```bash
./mvnw spring-boot:run
```

It starts on **http://localhost:8080**. Confirm it is up:

```bash
curl http://localhost:8080/health
# DevConnect backend is LIVE and HEALTHY!
```

To build a jar instead:

```bash
./mvnw clean package
java -jar target/DevConnect-0.0.1-SNAPSHOT.jar
```

---

## Running the tests

```bash
./mvnw test
```

**16 tests, no MySQL required** — the suite runs against in-memory H2 (`src/test/resources/application.properties`),
so it works on a clean checkout and in CI. `DevConnectApiIntegrationTests` drives real HTTP through
MockMvc into the service layer and JPA, asserting the same behaviours listed under
[Verification performed](#verification-performed).

---

## Endpoints

Base path: `/api/v1`

### Developers

| Method | Path | Purpose | Success |
|---|---|---|---|
| `POST` | `/developers` | Create a developer profile | `201 Created` |
| `GET` | `/developers` | List all developers (summaries) | `200 OK` |
| `GET` | `/developers/{id}` | Retrieve one developer, with projects | `200 OK` |
| `PUT` | `/developers/{id}` | Full update | `200 OK` |
| `PATCH` | `/developers/{id}` | Partial update | `200 OK` |
| `GET` | `/developers/search?skill=java` | Search by skill (case-insensitive) | `200 OK` |
| `GET` | `/developers/{id}/projects` | Projects owned by this developer | `200 OK` |

### Projects

| Method | Path | Purpose | Success |
|---|---|---|---|
| `POST` | `/projects` | Create a project for an existing developer | `201 Created` |
| `GET` | `/projects` | List all projects (summaries) | `200 OK` |
| `GET` | `/projects/{id}` | Retrieve one project, with its owner | `200 OK` |
| `PUT` | `/projects/{id}` | Full update | `200 OK` |
| `PATCH` | `/projects/{id}` | Partial update | `200 OK` |
| `GET` | `/projects/search?skill=spring%20boot` | Search by tech stack (case-insensitive) | `200 OK` |

### Health

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/health` | Plain-text liveness check |
| `GET` | `/api/v1/status` | JSON service status |

---

## DTO contracts

Entities are never accepted or returned at the controller boundary. Each operation has a DTO
carrying only the fields relevant to it; `id` and `createdAt` are server-controlled and appear in
responses only.

### Developer request fields

`DeveloperCreateRequest`, `DeveloperUpdateRequest` (PUT) and `DeveloperPatchRequest` (PATCH) share
this field set; they differ in whether a field is required and in how an omitted field is treated.

| Field | Type | Notes |
|---|---|---|
| `name` | string | Display name. Required on create. |
| `email` | string | **Unique** across developers. Required on create. |
| `phoneNumber` | string | **Unique** across developers. Required on create. |
| `bio` | string | Free text, up to 1000 characters. |
| `city` | string | |
| `skills` | string[] | Stored in `developer_skills`; drives skill search. |
| `linkedInURL` | string | |
| `githubURL` | string | |
| `yearsOfExperience` | number | Decimal, e.g. `5.5`. |

### Developer response fields

`DeveloperResponse` — returned by create, get-by-id, PUT and PATCH:

| Field | Type | Notes |
|---|---|---|
| `id` | number | Server-generated. |
| `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubURL`, `yearsOfExperience` | | As submitted. |
| `skills` | string[] | |
| `createdAt` | ISO date-time | Server-set on insert, never updated. |
| `projects` | ProjectSummary[] | Bounded summaries, **not** nested entities. |

`DeveloperSummaryResponse` — returned in list and search responses, and as the `developer` field on
a project. Carries `id`, `name`, `email`, `city`, `skills`, `yearsOfExperience`. It deliberately
omits `projects`, which is what stops a response from cycling back on itself.

### Project request fields

| Field | Type | Notes |
|---|---|---|
| `title` | string | Required on create. **Unique per developer** (case-insensitive). |
| `description` | string | Free text, up to 2000 characters. |
| `techStack` | string[] | Stored in `project_tech_stack`; drives tech search. |
| `repositoryURL` | string | |
| `status` | enum | `PLANNING` \| `IN_PROGRESS` \| `COMPLETED` \| `ON_HOLD`. Defaults to `PLANNING`. |
| `startDate` | ISO date | e.g. `2026-01-15`. |
| `endDate` | ISO date | |
| `developerId` | number | Owning developer. **Required on create**; must already exist. |

### Project response fields

`ProjectResponse` — `id`, `title`, `description`, `techStack`, `repositoryURL`, `status`,
`startDate`, `endDate`, `createdAt`, and `developer` as a `DeveloperSummaryResponse`.

`ProjectSummaryResponse` — used in lists and inside a developer response. Carries `id`, `title`,
`status`, `techStack`, `developerId`. The owner is an **id only**, which is the other half of what
keeps responses acyclic.

### Example

`POST /api/v1/developers`

```json
{
  "name": "Asha Rao",
  "email": "asha.rao@example.com",
  "phoneNumber": "+91-9000000001",
  "bio": "Backend developer focused on Spring Boot.",
  "city": "Mumbai",
  "skills": ["Java", "Spring Boot", "MySQL"],
  "yearsOfExperience": 5.0
}
```

`201 Created`

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha.rao@example.com",
  "phoneNumber": "+91-9000000001",
  "bio": "Backend developer focused on Spring Boot.",
  "city": "Mumbai",
  "skills": ["Java", "Spring Boot", "MySQL"],
  "linkedInURL": null,
  "githubURL": null,
  "yearsOfExperience": 5.0,
  "createdAt": "2026-12-15T22:30:11.482",
  "projects": []
}
```

---

## Update semantics: PUT vs PATCH

**`PUT` is a full replacement.** Every client-settable field is overwritten with what the body
contains — so a field left out of the body is **set to null**, and an omitted `skills` clears the
list. Send the complete object. `id` and `createdAt` are preserved; on a project, omitting
`developerId` keeps the current owner rather than orphaning the project.

**`PATCH` is a partial update.** Only the fields present in the body are applied; everything else
keeps its current value.

**Explicit nulls on PATCH** are treated exactly like omitted fields: `{"city": null}` leaves `city`
unchanged. Telling "absent" apart from "explicitly null" in JSON needs a wrapper type such as
`JsonNullable` on every field, which is outside this lab's scope. To clear a value instead:

| To clear | Send |
|---|---|
| a text field | `""` (empty string) |
| `skills` / `techStack` | `[]` (empty array) |
| any field, wholesale | use `PUT` and omit it |

---

## Status codes

| Code | When |
|---|---|
| `200 OK` | Successful read, PUT or PATCH. |
| `201 Created` | Successful create. |
| `400 Bad Request` | Malformed JSON, or a missing required query parameter such as `skill`. |
| `404 Not Found` | Unknown developer or project id; a project created against a nonexistent `developerId`; projects requested for an unknown developer. |
| `409 Conflict` | Duplicate developer email or phone number; a project title already used by the same developer. |

A **known developer with no projects** returns `200` with `[]`. An **unknown developer** returns
`404`. Keeping those distinct is why `getProjectsByDeveloperId` checks the developer exists before
querying.

Statuses are produced by `@ResponseStatus` on the two custom exceptions, so controllers never look a
record up merely to branch on its absence. This is declarative status mapping, not the
`@ControllerAdvice` global exception handling that the brief places out of scope.

---

## Repository queries

Standard persistence and id lookups come from `JpaRepository`. Beyond that:

**Derived query methods** — used where the method name expresses the query unambiguously:

```java
boolean existsByEmailIgnoreCase(String email);
boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);   // update must not collide with itself
boolean existsByPhoneNumber(String phoneNumber);
List<Project> findByDeveloperId(Long developerId);                 // traverses the ManyToOne
boolean existsByDeveloperIdAndTitleIgnoreCase(Long developerId, String title);
```

**Custom JPQL with bound parameters** — used where a derived method cannot express the query,
namely joining into an `@ElementCollection`:

```java
@Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s) = LOWER(:skill)")
List<Developer> searchBySkill(@Param("skill") String skill);

@Query("SELECT DISTINCT p FROM Project p JOIN p.techStack t WHERE LOWER(t) = LOWER(:skill)")
List<Project> searchByTechSkill(@Param("skill") String skill);
```

`DISTINCT` is what stops a record appearing more than once when the join matches several collection
rows. Two further `LEFT JOIN FETCH` queries back the list endpoints so that rendering N summaries
does not fire N extra queries for their skills or tech stacks.

---

## Design decisions

- **Skills and tech stacks are `@ElementCollection` tables, not delimited strings.** That is what
  makes skill search a real join rather than a `LIKE '%java%'` that would also match "JavaScript".

- **Search is case-insensitive.** The starter's interface comment described a case-sensitive search;
  matching `LOWER(s) = LOWER(:skill)` is more useful and makes `?skill=java` and `?skill=Java`
  behave the same. Noted here because it is a deliberate departure from that comment.

- **`spring.jpa.open-in-view=false`.** The persistence context must not stay open while the response
  is being written. Entity-to-DTO mapping therefore happens inside the service transaction, which is
  where every lazy association gets touched.

- **`orphanRemoval` is off on `Developer.projects`.** With it on, moving a project to another
  developer — which removes it from one list before it joins another — would be read as orphaning
  and would delete the row. Cascading `REMOVE` still cleans up a developer's projects if the
  developer is deleted.

- **Both sides of the relationship are kept in step** by `Developer.addProject` / `removeProject`.
  Setting only the owning side updates the database but leaves the inverse collection stale for the
  rest of the transaction, so a developer read back in the same request would appear to have no
  projects. This was a real bug caught by the test suite, not a precaution.

- **Three request DTOs per module rather than one reused one.** Create, full update and partial
  update share a field list but not a contract: they differ in what is required and in what an
  omitted field means. Keeping them apart lets each carry its own documentation.

- **Uniqueness is checked in the service before saving**, so the API answers `409 Conflict` instead
  of surfacing a database constraint violation. The database constraints remain as the backstop.

---

## Verification performed

Every item below is covered by an automated test in `DevConnectApiIntegrationTests`
(`./mvnw test` — 16 passing) and by a request in the Postman collection.

**Developer module**
- Create a developer and retrieve it by id; `id` and `createdAt` are server-set.
- List developers and confirm the list uses the summary contract (no nested projects).
- Full update via `PUT`: fields replaced, `id` preserved, an omitted field cleared.
- Partial update via `PATCH`: the named field changes, **every untouched field survives**.
- Skill search with a matching skill, with different casing, and with a nonmatching skill
  (`200` + `[]`, not `404`).
- Unknown id → `404`. Duplicate email → `409`. Duplicate phone number → `409`.

**Project module**
- Create a project against an existing developer; the response carries the owner as a summary.
- Create against an unknown `developerId` → `404`.
- Duplicate title for the same developer → `409` (case-insensitive).
- Full update and partial update, with untouched fields confirmed unchanged.
- Tech-stack search, matching and nonmatching.
- Reassigning a project to another developer updates both sides of the relationship.

**Relationship and response shape**
- `GET /developers/{id}/projects` returns that developer's projects, each listed once despite the
  join into the tech-stack collection; unknown developer → `404`.
- A developer response carries its projects as summaries with `developerId` only — no response
  contains a recursive entity graph or an unintended field.

**Persistence across restart**
- `spring.jpa.hibernate.ddl-auto=update` writes to MySQL; records created through the API are
  present after stopping and restarting the application. Verify with:

  ```bash
  curl -X POST http://localhost:8080/api/v1/developers \
    -H 'Content-Type: application/json' \
    -d '{"name":"Asha Rao","email":"asha.rao@example.com","phoneNumber":"+91-9000000001","skills":["Java"]}'
  # stop the app, start it again, then:
  curl http://localhost:8080/api/v1/developers
  ```

> **Note:** the automated suite runs against H2 rather than MySQL, so it proves the API and JPA
> behaviour but not MySQL-specific schema generation. Run the Postman collection against a running
> MySQL-backed instance to confirm that last step.

---

## Postman collection

`postman/DevConnect.postman_collection.json` — 27 requests across four folders, importable into
Postman.

Run the folders **in order** with the Collection Runner: requests capture generated ids into
collection variables that later requests use. Set the `baseUrl` variable if the app is not on
`http://localhost:8080`.

Each request carries test scripts asserting its status code and the DTO contract, so the Runner
gives a pass/fail summary rather than output to read by eye.

---

## Known gaps and out-of-scope work

Placed out of scope by the lab brief, and therefore not implemented:

- **Bean Validation** (`@NotNull`, `@Email`, `@Size`). A create request missing a required field is
  caught by the entity's `NOT NULL` mapping — Hibernate raises a `DataIntegrityViolationException`,
  which surfaces as a `500`, rather than a `400` with a field-level message. Malformed JSON and a
  missing `skill` query parameter *are* handled, as `400`, by Spring's own binding.
- **Global exception handling** (`@ControllerAdvice`). Error responses are Spring's default error
  body carrying the right status, not a custom error DTO.
- **Authentication and authorisation.** Every endpoint is open.
- **Pagination and sorting** on the list and search endpoints. They return the full result set.

Also not implemented, as the brief does not list them among the required operations:

- **`DELETE` endpoints** for either module. The entity cascade is configured for it, but no route is
  exposed.

Everything the brief does require is complete: both modules support create, list, retrieve by id,
full update, partial update and skill-based search, plus projects-by-developer over the entity
relationship, with DTOs at every controller boundary and JPA persistence throughout. There are no
placeholder returns, unfinished conversions, hardcoded results or in-memory stores left in the code.
