# M04 Architecture

**Project:** Task Manager REST API · **Milestone:** T03-M04 (OAuth, JWT, RBAC, caching, async)

## 1. Big picture

```
            ┌────────────────────── Spring Boot app ──────────────────────┐
Client ───► │ Security filters ─► Controller ─► Service ─► Repository ─► │ ─► PostgreSQL
(Postman /  │ (JwtFilter, OAuth2,              │   ▲                       │
 browser)   │  role rules)                     ▼   │ cache hit             │
            │                                 Redis cache ◄──────────────┼── Redis
            │                                                             │
            │ Service ─► TaskCreatedEvent ─► (after commit) @Async listener│
            │                                 on "AsyncThread-N" pool     │
            └─────────────────────────────────────────────────────────────┘
```

| Component | Main classes | Job |
| --- | --- | --- |
| Security | `SecurityConfig`, `JwtFilter`, `JWTService`, `MyUserDetailsService`, `OAuth2LoginSuccessHandler` | Work out who the caller is and what they're allowed to do |
| Web | `TaskController`, `UserController`, `GlobalExceptionHandler` | REST endpoints and error responses |
| Business | `TaskService`, `UserService` | Rules, ownership checks, caching, publishing events |
| Data | `TaskRepo`, `UserRepo`, `Task`, `User` | Database access (JPA) |
| Caching | `CachingConfig` | Redis cache manager (JSON values, TTLs) |
| Async | `AsyncConfig`, `TaskCreatedEvent`, `AsyncNotificationService` | Background notification after commit, plus error handling |

## 2. Security flow

**Password login:**
```
POST /api/login {username, password}
  → AuthenticationManager → DaoAuthenticationProvider
  → MyUserDetailsService loads the user → BCrypt checks the password
  → JWTService.generateToken(username)   (HS256, expires in 30 min)
  ← JWT returned as plain text
```

**Google login (OAuth2):**
```
Browser → /oauth2/authorization/google → Google login
  → OAuth2LoginSuccessHandler: find the user by email, or create one (role USER)
  ← the same JWT as password login
```

**Every protected request:**
```
Authorization: Bearer <JWT>
  → JwtFilter: read the token → check signature + expiry → load the user
  → put the user in SecurityContext
  → authorization rules: /api/users and /api/tasks (GET) need ADMIN, everything else needs login
  → controller gets the user via @AuthenticationPrincipal
  → service checks ownership (task.user.id == logged-in id), otherwise 404
```

| Failure | Response |
| --- | --- |
| No token | `401` |
| Bad or expired token | should be `401`; currently `500` (known bug, see M04_Test_Report §4) |
| Logged in, but wrong role | `403` |
| Someone else's task | `404` |

## 3. Caching flow (Redis)

```
GET  → cache proxy: key in Redis? ── yes → return the cached value (method skipped, no SQL)
                                   └─ no  → run method → store result in Redis (with TTL)
WRITE → method runs → @CacheEvict / @CachePut keeps Redis in sync
```

| Cache | Key | TTL | Kept fresh by |
| --- | --- | --- | --- |
| `users` (admin list) | `SimpleKey []` | 2 min | evicted on register / new Google user |
| `tasks` (one task) | `userId:taskId` | 10 min | `@CachePut` on update, evicted on delete |
| `userTasks` (my task list) | `userId` | 10 min | evicted on add / update / delete |

Values are stored as JSON with their class name, so Redis can rebuild the right DTO type.

## 4. Async flow

```
POST /api/tasks
  → TaskService.addTask (in a transaction)
      save task → publishEvent(TaskCreatedEvent(title, userId))
  → transaction commits ✅
  ← 201 returned immediately
  → @TransactionalEventListener (after commit) + @Async("notificationExecutor")
      → AsyncNotificationService runs on AsyncThread-N (sends the mock notification)
      → any uncaught error → AsyncUncaughtExceptionHandler (AsyncConfig) logs it
```

- **Thread pool:** 5 core threads, 10 max, queue of 25, thread names `AsyncThread-*`.
- **If the transaction rolls back,** the listener never runs, so no false notifications are sent.

## 5. Data model

```
User (app_users)                     Task (task)
- userId, username, email            - id, title, description
- password (BCrypt hash)    1 ── *   - status: PENDING | IN_PROGRESS | COMPLETED
- role: USER | ADMIN                 - createdAt, updatedAt
                                     - user (ManyToOne, LAZY, required)
```

## 6. Runtime dependencies

| Dependency | Needed for | Default location |
| --- | --- | --- |
| PostgreSQL | Data | `localhost:54868/task_manager_db` |
| Redis | Caching | `localhost:6379` |
| Google OAuth2 client | Login with Google only | Client secret from an environment variable |
