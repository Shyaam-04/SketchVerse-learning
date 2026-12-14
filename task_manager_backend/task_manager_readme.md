# Task Manager REST API

A Java and Spring Boot backend for managing tasks assigned to users. The project demonstrates a layered REST API, DTO-based request and response models, JPA persistence, validation, centralized exception handling, transaction boundaries, and automated tests.

**Program:** Sketchverse Interns 2027
**Track:** T03 – Backend Engineering

## Features

- Create, list, retrieve, update, and delete tasks.
- Create users and retrieve tasks belonging to a user.
- Associate each task with one user.
- Use request and response DTOs, with MapStruct for entity mapping.
- Validate request fields with Jakarta Bean Validation.
- Return centralized error responses for handled validation, not-found, and duplicate-user cases.
- Persist data with Spring Data JPA and Hibernate.

> User management is currently limited to user creation and retrieving a user's tasks; user list, retrieve, update, and delete endpoints are not implemented.

## Technology

- Java 25
- Spring Boot 4.2.0
- Maven
- PostgreSQL for local application runs
- Spring Data JPA and Hibernate
- MapStruct 1.6.3
- Jakarta Bean Validation
- JUnit, Mockito, Spring Boot Test, and MockMvc
- H2 for JPA and integration tests

## Architecture

The application follows a Controller → Service → Repository → Database flow. Responses are mapped to DTOs before being returned to clients.

| Layer | Responsibility |
| --- | --- |
| Controller | Exposes REST endpoints and returns HTTP responses. |
| Service | Applies task and user business rules and coordinates persistence and mapping. |
| Repository | Provides database operations through Spring Data JPA. |
| Entity | Models `Task` and `User` records. |
| DTO | Defines API request and response shapes. |
| Mapper | Maps DTOs and entities using MapStruct. |
| Exception handler | Translates selected exceptions into HTTP error responses. |

### User–Task relationship

A `User` has a collection of tasks (`@OneToMany`), and each `Task` has one required user (`@ManyToOne`). The task-to-user association is lazy-loaded. Tasks have a `PENDING`, `IN_PROGRESS`, or `COMPLETED` status and creation/update timestamps.

Service methods that perform multi-step writes use `@Transactional`. This project introduces lazy loading and transaction boundaries; it does not yet include tests that measure query counts or prove the absence of N+1 queries.

## REST API

The base path is `/api`.

| Method | Path | Purpose | Success response |
| --- | --- | --- | --- |
| `GET` | `/tasks` | List tasks | `200 OK` |
| `GET` | `/tasks/{taskId}` | Retrieve a task | `200 OK` |
| `POST` | `/tasks` | Create a task | `201 Created` |
| `PUT` | `/tasks/{taskId}` | Update a task | `200 OK` |
| `DELETE` | `/tasks/{taskId}` | Delete a task | `204 No Content` |
| `POST` | `/users` | Create a user | `201 Created` |
| `GET` | `/users/{userId}/tasks` | List a user's tasks | `200 OK` |

Task retrieval/update and task deletion return `404 Not Found` when the task does not exist. Looking up tasks for an unknown user also returns `404`. Creating a user with a duplicate email returns `409 Conflict`. Request validation errors return `400 Bad Request`.

### Example requests

Create a user:

```http
POST /api/users
Content-Type: application/json

{
  "username": "Ada",
  "email": "ada@gmail.com"
}
```

Create a task using the returned user's ID:

```http
POST /api/tasks
Content-Type: application/json

{
  "title": "Plan launch",
  "description": "Prepare the release",
  "status": "IN_PROGRESS",
  "userId": 1
}
```

Task titles must be non-blank and at most 150 characters. Descriptions may be up to 1000 characters. Usernames must be non-blank, and the current email validation accepts Gmail addresses only. The supported task status values are `PENDING`, `IN_PROGRESS`, and `COMPLETED`.

## Validation and error handling

Controllers validate request DTOs with `@Valid`. The global exception handler currently maps bean-validation errors to `400`, missing tasks/users to `404`, duplicate users to `409`, and unreadable request bodies to `400`.

The DTO constraints validate individual request fields; they do not check whether a referenced user exists or enforce business rules such as keeping a task's owner unchanged. Those service-level cases should have their expected HTTP response documented and tested at the API boundary.

## Running locally

### Prerequisites

- JDK 25
- PostgreSQL
- Git

The application datasource is configured in `src/main/resources/application.properties`. Set it to a PostgreSQL database available in your environment before starting the application. Keep real credentials out of version control; moving datasource credentials to environment-variable-backed configuration would make this safer.

From the `task_manager_backend` directory:

```bash
./mvnw spring-boot:run
```

The API will be available from the configured Spring Boot server (by default, `http://localhost:8080`).

## Automated tests

Run the complete test suite from this directory:

```bash
./mvnw clean test
```

The tests use H2 for repository and integration testing; they do not require a running PostgreSQL server. The integration tests use MockMvc and an H2 database, so they exercise the Spring application request flow without testing a live HTTP server or PostgreSQL-specific behavior.

| Test group | Classes | What is covered |
| --- | --- | --- |
| Service unit tests | `TaskServiceTest` (16), `UserServiceTest` (3) | Mapping and service behavior, missing records, duplicate email, task ownership checks, status defaulting, and repository interaction expectations using Mockito. |
| Repository tests | `TaskRepoTest` (5), `UserRepoTest` (4) | Task/user persistence, task lookup by user, generated fields, email lookup, and the unique email constraint using H2. |
| Entity tests | `TaskTest` (1), `UserTest` (1) | Default task status and initialization of a user's task list. |
| Controller tests | `TaskControllerTest` (14), `UserControllerTest` (7) | MockMvc response status/JSON, request validation, successful endpoint handling, and selected not-found/duplicate cases with mocked services. |
| Integration tests | `TaskManagerIntegrationTest` (2) | A persisted user-task create/read/update/delete workflow and the unknown-user response through MockMvc. |
| Application context test | `TaskManagerBackendApplicationTests` (1) | Application context startup with H2. |

### Test evidence notes

- A fresh `./mvnw test` run completed with **54 tests, 0 failures, 0 errors, and 0 skipped** (`BUILD SUCCESS`).
- Service tests show that task creation associates an existing user before saving, missing users/tasks and duplicate emails are rejected in the service layer, and a task's owner cannot be changed through the update service.
- H2 repository tests show that tasks persist with their status, timestamps, and user association; user email uniqueness is enforced by the database constraint.
- Controller tests verify validation and expected response shapes for covered cases. These are MVC-slice tests with mocked services, so they do not prove persistence behavior.
- The integration workflow confirms that a task remains associated with its user across HTTP-style requests, that update changes persist, and that deletion removes the task. This integration coverage is against H2, not PostgreSQL.
- Maven Surefire writes detailed reports under `target/surefire-reports` after a test run.

### Recommended test additions

1. Add persistence coverage for the user-side task collection and any intended deletion/cascade behavior; current relationship persistence checks primarily verify the task-to-user association.
2. If PostgreSQL-specific behavior is important for release confidence, add a separate test profile or CI job against PostgreSQL. H2 tests do not verify PostgreSQL compatibility.
3. If lazy loading/N+1 prevention is a project claim, add a focused query-count or fetch-behavior test rather than relying on entity annotations alone.

## Current scope and future work

The current implementation focuses on task CRUD, user creation, task ownership, DTO mapping, validation, exception handling, and a four-layer testing approach. Potential next steps include:

- Pagination and sorting.
- OpenAPI/Swagger documentation.
- Consistent, documented responses for service-level business-rule failures.
- Environment-variable-backed database configuration.
- Authentication, authorization, and role-based access control.
- Logging, monitoring, and PostgreSQL-backed CI integration tests.
