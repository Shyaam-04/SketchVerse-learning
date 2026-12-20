# Task Manager REST API

A Java and Spring Boot backend for managing tasks that belong to users. It provides a layered REST API with DTOs, JPA persistence, validation and centralized error handling. On top of that it adds **JWT authentication, Google OAuth2 login, role-based access control (RBAC), per-user ownership checks, Redis caching and asynchronous processing**.

**Program:** Sketchverse Interns 2027
**Track:** T03 – Backend Engineering
**Milestone:** T03-M04 (Weeks 7–8): Advanced specialization: OAuth, JWT, RBAC, caching and asynchronous processing

## Contents

- [Features](#features)
- [Technology](#technology)
- [Architecture](#architecture)
- [Security: JWT, OAuth2, RBAC and ownership](#security-jwt-oauth2-rbac-and-ownership)
- [Caching with Redis](#caching-with-redis)
- [Asynchronous processing](#asynchronous-processing)
- [REST API](#rest-api)
- [Validation and error handling](#validation-and-error-handling)
- [Running locally](#running-locally)
- [Testing with Postman](#testing-with-postman)
- [Automated tests](#automated-tests)
- [Known limitations and future work](#known-limitations-and-future-work)

## Features

**Core (M01–M03)**
- Create, list, retrieve, update and delete tasks.
- Each task belongs to exactly one user.
- Request and response DTOs, mapped with MapStruct.
- Request validation with Jakarta Bean Validation.
- Centralized error responses for validation, not-found and duplicate-user cases.
- Persistence with Spring Data JPA and Hibernate on PostgreSQL.

**Added in M04**
- **Registration and login** with BCrypt-hashed passwords.
- **Stateless JWT authentication.** Login returns a signed token, and every protected request sends it as a Bearer token.
- **Login with Google (OAuth2).** It creates the account on first login and returns the same kind of JWT.
- **RBAC.** `USER` and `ADMIN` roles. Admin-only endpoints list all users and all tasks.
- **Ownership checks.** A user can only read, update or delete their own tasks.
- **Redis caching** for users, single tasks and a user's task list, with targeted cache eviction and TTLs.
- **Asynchronous processing.** A mock "task created" notification is sent in the background, only after the database transaction commits, with global error handling.
- **A Postman collection** that saves the JWT after login and attaches it to every request automatically.

## Technology

- Java 25
- Spring Boot 4.2.0, Maven
- Spring Web MVC, Spring Data JPA, Hibernate
- PostgreSQL (application runs), H2 (tests)
- Spring Security, JJWT 0.13.0, Spring Security OAuth2 Client (Google)
- Spring Cache with Redis (`spring-boot-starter-data-redis`, Lettuce client) and Jackson JSON serialization
- Spring `@Async` with a custom `ThreadPoolTaskExecutor`, and Spring application events
- MapStruct 1.6.3, Lombok, Jakarta Bean Validation
- JUnit, Mockito, Spring Boot Test, MockMvc

## Architecture

Requests flow **Security filters → Controller → Service → Repository → Database**. Responses are mapped to DTOs before they are returned.

```
Client ──► Spring Security filter chain (JwtFilter, OAuth2, authorization rules)
              │
              ▼
          Controller ──► Service ──► Repository ──► PostgreSQL
                            │  ▲
                 cache proxy│  │(cache hit skips the method)
                            ▼  │
                          Redis
                            │
          after commit ──► TaskCreatedEvent ──► @Async listener (notification thread pool)
```

| Layer | Responsibility |
| --- | --- |
| Security (`config/SecurityConfig`, `filter/JwtFilter`) | Authenticates requests (JWT, password login, Google OAuth2) and applies role rules. |
| Controller | Exposes REST endpoints. Reads the logged-in user from `@AuthenticationPrincipal`. |
| Service | Business rules, ownership checks, caching annotations and publishing events. |
| Repository | Database access through Spring Data JPA. |
| Entity | `User` (with `Role`) and `Task` (with `TaskStatus`). |
| DTO / Mapper | API request and response shapes, mapped with MapStruct. |
| Event / Listener | `TaskCreatedEvent` and `AsyncNotificationService` for after-commit background work. |
| Config | `SecurityConfig`, `CachingConfig` (Redis), `AsyncConfig` (thread pool and async error handler), `OAuth2LoginSuccessHandler`. |
| Exception handler | Translates exceptions into HTTP error responses. |

### User–Task relationship

A `User` has many tasks (`@OneToMany`), and each `Task` has one required user (`@ManyToOne(fetch = LAZY)`). Tasks have a status of `PENDING`, `IN_PROGRESS` or `COMPLETED`, and creation and update timestamps. Multi-step writes use `@Transactional`.

## Security: JWT, OAuth2, RBAC and ownership

A detailed, step-by-step walkthrough is in [`security_flow_readme.md`](security_flow_readme.md). In summary:

| Question | Concept | Failure response | Implemented with |
| --- | --- | --- | --- |
| Who are you? | Authentication | `401 Unauthorized` | Password login, JWT, Google OAuth2 |
| What may you do? | Authorization | `403 Forbidden` (roles) or `404 Not Found` (ownership) | RBAC, ownership checks |

### Registration and password login
- `POST /api/register` creates a user. The password is hashed with **BCrypt (strength 12)**, and the role defaults to `USER`.
- `POST /api/login` checks the username and password through Spring Security's `AuthenticationManager` (`DaoAuthenticationProvider` and `MyUserDetailsService`). On success it returns the JWT as **plain text**.
- Usernames are case-sensitive.

### JWT (stateless authentication)
- `JWTService` signs tokens with HMAC-SHA256. The token's subject is the username, and it **expires after 30 minutes**.
- Every request passes through `JwtFilter`. It reads `Authorization: Bearer <token>`, validates the signature, expiry and user, and puts the user into the `SecurityContext`.
- **Known bug:** a tampered, malformed or expired token currently returns **`500` instead of `401`**, because `JwtFilter` doesn't catch the JWT library's exceptions. The request is still rejected. See [Known limitations](#known-limitations-and-future-work).
- Sessions are disabled (`SessionCreationPolicy.STATELESS`), so no server-side session is stored.
- The signing key is generated in memory when the app starts, so **restarting the app invalidates all existing tokens** and users must log in again. See [Known limitations](#known-limitations-and-future-work).

### OAuth2: Login with Google
- Opening `/oauth2/authorization/google` in a browser starts the Google login.
- On success, `OAuth2LoginSuccessHandler` finds the user by email, or creates one. The username and email are set to the Google email, and the password is a random BCrypt-hashed UUID, so this account can't use password login.
- It then returns a normal JWT, so after this point OAuth2 users follow exactly the same JWT flow as password users.
- The Google client secret is read from an environment variable rather than being stored in the repository.

### RBAC (role-based access control)
- `Role` is `USER` or `ADMIN`. `UserPrincipal` exposes it to Spring Security as `ROLE_USER` or `ROLE_ADMIN`.
- `GET /api/users` and `GET /api/tasks` require `ADMIN`. A normal user gets `403`.
- Registration always creates `USER` accounts. An admin is created by updating the user's `role` in the database.

### Ownership
- A user can only access their own tasks. The controller takes the user id from the JWT (`@AuthenticationPrincipal UserPrincipal`), **never from the request body**.
- `TaskService.getOwnedTask` loads the task and checks that its owner matches the logged-in user. If not, it returns **`404 Not Found`** rather than `403`, so other users can't even confirm that the task exists.

## Caching with Redis

Spring's cache abstraction (`@EnableCaching`) stores results in **Redis** (`localhost:6379`), configured in `config/CachingConfig.java`.

### Configuration
- **Values are stored as JSON** (`GenericJacksonJsonRedisSerializer`), together with their class name, so lists and DTOs are rebuilt with the correct type. A type validator only allows the app's own classes and `java.util` collections to be rebuilt.
- **Null values are not cached.**
- **TTL (expiry):** 10 minutes by default and **2 minutes for `users`**. A TTL is a safety net and doesn't replace eviction.
- Redis keys follow the pattern `<cache>::<key>`, for example `tasks::3:5`.

### Caches

| Cache | Filled by | Key | Example Redis key |
| --- | --- | --- | --- |
| `users` | `UserService.getAllUsers()` (admin) | empty (`SimpleKey []`) | `users::SimpleKey []` |
| `tasks` | `TaskService.getTaskById(id, userId)` | `userId:taskId` | `tasks::3:5` |
| `userTasks` | `TaskService.getTasksByUserId(userId)` | `userId` | `userTasks::3` |

### Keeping the cache correct (eviction and updates)

| Operation | `users` | `tasks` | `userTasks` |
| --- | --- | --- | --- |
| Register (`createUser`) | evict all | — | — |
| Google login creating a new user | cleared via `CacheManager` (only when a user is created) | — | — |
| `addTask` | — | — (new key, nothing goes stale) | evict this user's list |
| `updateTask` | — | `@CachePut` (fresh value) | evict this user's list |
| `deleteTask` | — | evict that task | evict this user's list |

### Design notes
- **The ownership-safe key:** `getTaskById` uses `userId:taskId`. A cache hit skips the method, including its ownership check. With only `taskId` as the key, another user could receive a cached task they don't own.
- **The cache-aside (lazy) pattern:** after an eviction, the next read loads from the database and refills the cache.
- Only DTOs are cached, never JPA entities, which avoids lazy-loading problems.

## Asynchronous processing

When a task is created, a **mock notification** (`System.out.println` plus a 3-second sleep) is sent **in the background, only after the database commit succeeds**.

### How it works
```
addTask: save task ──► publishEvent(TaskCreatedEvent) ──► commit ✅ ──► listener runs on AsyncThread-N
                                                         rollback ❌ ──► listener never runs
```

1. **`TaskService.addTask`** saves the task and publishes a `TaskCreatedEvent(taskTitle, userId)` through `ApplicationEventPublisher`. `TaskService` doesn't know who listens.
2. **`AsyncNotificationService.sendTaskCreatedNotification`** is annotated with:
   - `@TransactionalEventListener`, so it runs **after commit** (the default phase). If the transaction rolls back, no notification is sent.
   - `@Async("notificationExecutor")`, so it runs on a **separate thread pool** and the HTTP response doesn't wait.
3. **`AsyncConfig`** (`@EnableAsync`) defines the `notificationExecutor` thread pool: 5 core threads, 10 max, a queue of 25, and the thread name prefix `AsyncThread-`.
4. **Error handling:** `AsyncConfig` implements `AsyncConfigurer` and overrides `getAsyncUncaughtExceptionHandler()`. Any uncaught exception from a `void` `@Async` method is logged with the method name, the message and the parameters. The listener deliberately has no `try/catch`, so failures reach this handler.

### Observed behaviour (manual demo)

| | With `@Async` | Without `@Async` |
| --- | --- | --- |
| `POST /api/tasks` response time | ~0.26 s | ~3.28 s |
| Thread running the notification | `AsyncThread-1` | `http-nio-8080-exec-N` (request thread) |

With a forced exception in the listener, the request still returned `201`, and the handler printed:
```
Async error in method: sendTaskCreatedNotification
Error message: mock failure
Parameters: [TaskCreatedEvent[taskTitle=error demo, userId=7]]
```

### Why `void` and not `CompletableFuture`
The notification is fire-and-forget, and Spring (not application code) calls the listener, so nobody would read a returned `CompletableFuture` and its errors would be lost. A `void` method plus the global `AsyncUncaughtExceptionHandler` is the right fit. `CompletableFuture` suits cases where the caller needs a result or wants to run work in parallel.

## REST API

The base path is `/api`. Except for register and login, every endpoint needs `Authorization: Bearer <JWT>`.

| Method | Path | Access | Purpose | Success | Cached |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/register` | Public | Create a user (role `USER`) | `201 Created` | evicts `users` |
| `POST` | `/login` | Public | Returns a JWT (plain text) | `200 OK` | — |
| `GET` | `/users/me/tasks` | Authenticated | List **my** tasks | `200 OK` | `userTasks` |
| `GET` | `/tasks/{taskId}` | Owner | Get one of my tasks | `200 OK` | `tasks` |
| `POST` | `/tasks` | Authenticated | Create a task for me (+ async notification) | `201 Created` | evicts `userTasks` |
| `PUT` | `/tasks/{taskId}` | Owner | Update my task | `200 OK` | put `tasks`, evict `userTasks` |
| `DELETE` | `/tasks/{taskId}` | Owner | Delete my task | `204 No Content` | evicts both |
| `GET` | `/users` | **ADMIN** | List all users | `200 OK` | `users` |
| `GET` | `/tasks` | **ADMIN** | List all tasks | `200 OK` | — |
| `GET` | `/oauth2/authorization/google` | Browser | Start Google login (redirects to Google, then returns a JWT) | `302 Found` | — |

**Error responses:** `400` for validation or unreadable body, `401` for a missing token or a wrong password (an invalid or expired token currently gives `500`, a known bug), `403` for the wrong role, `404` for a task not found or not owned and for an unknown user, `409` for a duplicate email.

### Example requests

Register:
```http
POST /api/register
Content-Type: application/json

{
  "username": "ada",
  "email": "ada@gmail.com",
  "password": "supersecret1"
}
```

Login (the response body is the JWT as plain text):
```http
POST /api/login
Content-Type: application/json

{
  "username": "ada",
  "password": "supersecret1"
}
```

Create a task. The owner comes from the token, so no `userId` goes in the body:
```http
POST /api/tasks
Authorization: Bearer <JWT>
Content-Type: application/json

{
  "title": "Plan launch",
  "description": "Prepare the release",
  "status": "IN_PROGRESS"
}
```

If `status` is omitted, it defaults to `PENDING`. Titles must be non-blank and at most 150 characters, descriptions at most 1000 characters, and passwords at least 8 characters. Emails must currently be Gmail addresses.

## Validation and error handling

Controllers validate request DTOs with `@Valid`. `GlobalExceptionHandler` maps bean-validation errors and unreadable bodies to `400`, missing tasks or users to `404`, and duplicate users to `409`. Spring Security produces the `401` and `403` responses. Errors in background (`@Async`) work never reach the client: they are handled by the `AsyncUncaughtExceptionHandler` in `AsyncConfig`.

## Running locally

### Prerequisites
- JDK 25
- PostgreSQL
- **Redis** on `localhost:6379`, for example `brew install redis && brew services start redis`, or `docker run -p 6379:6379 redis`
- Google OAuth2 client credentials, only needed for "Login with Google"

### Configuration
`src/main/resources/application.properties` holds the datasource, Redis (`spring.cache.type=redis`, host and port) and the Google OAuth2 client settings. The Google client secret is read from an environment variable. Keep real credentials out of version control.

### Start
From the `task_manager_backend` directory:
```bash
./mvnw spring-boot:run
```
The API runs on `http://localhost:8080`.

### Watching the cache and async work
- `redis-cli MONITOR` shows every cache read, write and eviction live.
- `redis-cli KEYS '*'` and `redis-cli TTL "tasks::3:5"` show the cached keys and the time left on them.
- The application console shows the async notification lines prefixed with the thread name (`AsyncThread-N`).

## Testing with Postman

[`postman/Task_Manager_API.postman_collection.json`](postman/Task_Manager_API.postman_collection.json) automates JWT handling:
1. Import the collection and set the `username` and `password` collection variables (**Current value**).
2. Run **Auth → Login**. Its post-response script reads the plain-text JWT and saves it into the `{{token}}` collection variable, but only if the login succeeded.
3. The collection uses **Bearer Token `{{token}}`** auth, and every request inherits it, so you never paste tokens. Register and Login are set to *No Auth*.
4. **Create task** stores the new id in `{{taskId}}` for the get, update and delete requests.
5. When requests start failing after 30 minutes or an app restart (currently with `500` because of the known invalid-token bug, rather than `401`), run **Login** again. Login itself must stay on *No Auth*, otherwise an old token in the header makes login fail too.

## Automated tests

Run the suite from this directory:
```bash
./mvnw clean test
```

The tests use H2 and don't require PostgreSQL.

| Test group | Classes | What is covered |
| --- | --- | --- |
| Service unit tests | `TaskServiceTest`, `UserServiceTest` | Mapping, missing records, duplicate email, ownership checks, status defaulting, repository interactions (Mockito). |
| Repository tests | `TaskRepoTest`, `UserRepoTest` | Persistence, lookup by user, generated fields, email lookup and uniqueness (H2). |
| Entity tests | `TaskTest`, `UserTest` | Default task status, user task list initialization. |
| Controller tests | `TaskControllerTest`, `UserControllerTest` | MockMvc status and JSON, validation, not-found and duplicate cases (mocked services). |
| Integration tests | `TaskManagerIntegrationTest` | The create, read, update and delete workflow through MockMvc. |
| Application context | `TaskManagerBackendApplicationTests` | Application startup. |

M04 results, including the security, caching and async verification, are recorded in `documentation/M04_Test_Report.md`.

## Known limitations and future work

- **Invalid, expired or tampered tokens give `500` instead of `401`.** `JwtFilter` should catch `JwtException` and treat the request as not logged in.
- **The JWT signing key is regenerated on every start**, so tokens don't survive a restart and can't be shared across several app instances. Next step: load a fixed secret from an environment variable.
- **No refresh tokens.** Users log in again after 30 minutes.
- **No API for assigning admins.** Roles are changed directly in the database.
- **Redis is required at runtime.** If Redis is down, cached endpoints fail. A `CacheErrorHandler` could fall back to the database.
- **Notifications are mocks** (console output), and in-memory async work is lost if the app stops. A message broker (RabbitMQ or Kafka) would make it durable.
- Usernames are case-sensitive, and email validation accepts Gmail addresses only.
- Possible next steps: pagination and sorting, OpenAPI/Swagger docs, environment-based configuration, structured logging, PostgreSQL-backed CI tests.
