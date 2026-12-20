# M04 Test Report

**Date:** 2026-12-20 · **Build:** `./mvnw clean test` · **Environment:** macOS, JDK 25, Spring Boot 4.2.0, H2 (tests), local Redis

## 1. Summary

| Type | Result |
| --- | --- |
| Automated tests | **65 run, 65 passed, 0 failures, 0 errors** (BUILD SUCCESS) |
| Manual checks (running app with PostgreSQL and Redis) | **All passed** (see section 3) |

## 2. Automated tests

| Test class | Tests | What it proves | Result |
| --- | --- | --- | --- |
| `TaskServiceTest` | 18 | Task rules, ownership checks, status default, **`TaskCreatedEvent` published on create and not published when the user is missing** | ✅ |
| `UserServiceTest` | 3 | Registration, duplicate email | ✅ |
| `TaskControllerTest` | 15 | Endpoints, validation, **user id taken from the token (body `userId` ignored)**, **401 without login**, **403 for non-admin**, 404 when not owned | ✅ |
| `UserControllerTest` | 12 | Register and login without auth, validation, 409 duplicate, **admin-only `/users` (403 user / 401 no login)**, `/users/me/tasks` | ✅ |
| `TaskRepoTest` | 5 | Task persistence and lookup by user (H2) | ✅ |
| `UserRepoTest` | 4 | User persistence, email lookup, unique email (H2) | ✅ |
| `TaskManagerIntegrationTest` | 5 | Full app with real security and JWT: **owner CRUD**, **another user can't read, update or delete someone else's task**, **admin vs user access**, **no token gives 401**, **new users get role USER and a hashed password** | ✅ |
| `TaskTest`, `UserTest` | 2 | Entity defaults | ✅ |
| `TaskManagerBackendApplicationTests` | 1 | App starts | ✅ |

### Problems found and fixed during M04 testing
| Problem | Cause | Fix |
| --- | --- | --- |
| 36 controller and repository tests failed to start | `@EnableCaching` on the main class required a `CacheManager` in test slices that don't load the cache config | Moved `@EnableCaching` to `CachingConfig` |
| 1 `TaskServiceTest` failed (`NullPointerException`) | `addTask` now publishes an event, but the test didn't provide an `ApplicationEventPublisher` | Added a mock publisher, plus checks that the event is (or isn't) published |

## 3. Manual verification (running app)

Done with `curl`, Postman and `redis-cli MONITOR` against the running app.

### JWT, RBAC and ownership
| Check | Expected | Actual |
| --- | --- | --- |
| Login with a correct password | `200` + JWT | ✅ `200` |
| Login with a wrong or empty password | `401` | ✅ `401` |
| Login with a username in the wrong case (`Cachedemo`) | `401` | ✅ `401` (usernames are case-sensitive) |
| Protected endpoint without a token | `401` | ✅ `401` |
| `USER` calling admin `/api/users` | `403` | ✅ `403` |
| Postman: Login saves `{{token}}`, other requests inherit Bearer auth | works without pasting | ✅ |

### Redis caching (observed with `redis-cli MONITOR`)
| Action | Expected Redis activity | Actual |
| --- | --- | --- |
| GET my tasks (1st) | `GET userTasks::7` miss, then `SET` with `PX 600000` | ✅ |
| GET my tasks (2nd) | `GET` only (cache hit, no SQL) | ✅ |
| Create task | `UNLINK userTasks::7` | ✅ |
| GET task (1st, then 2nd) | `SET tasks::7:9`, then `GET` hit only | ✅ |
| Update task | `SET tasks::7:9` (new data) + `UNLINK userTasks::7` | ✅ |
| Delete task | `UNLINK tasks::7:9` + `UNLINK userTasks::7` | ✅ |
| Register user | `users::*` keys removed | ✅ |
| TTL | `tasks`/`userTasks` ≈ 600 s, `users` ≈ 120 s | ✅ `userTasks::7` TTL = 600 |
| Stored value | JSON with `@class` type info | ✅ |

### Async processing
| Check | Expected | Actual |
| --- | --- | --- |
| Create task with `@Async` | fast response, notification on `AsyncThread-N` | ✅ ~0.26 s, `AsyncThread-1` |
| Same request without `@Async` (comparison) | waits for the 3 s notification on the request thread | ✅ ~3.28 s, `http-nio-…-exec-2` |
| With `@TransactionalEventListener` | notification after commit, still async | ✅ ~0.26 s, `AsyncThread-1` |
| Listener throws an exception | request still `201`, handler logs the error | ✅ handler printed method `sendTaskCreatedNotification`, message `mock failure`, params `TaskCreatedEvent[taskTitle=error demo, userId=7]` |

Re-check after the test fixes (moving `@EnableCaching`): login `200`, cache filled (TTL 600) and evicted on create, notification on `AsyncThread-1`, no token `401`, non-admin `403`. All passed.

## 4. Bug found during evidence capture
| Check | Expected | Actual |
| --- | --- | --- |
| Request with a tampered or garbage JWT | `401` | ❌ **`500`** (observed: `SignatureException`, `MalformedJwtException`) |
| Request with an expired JWT, or an old JWT after an app restart | `401` | ❌ **`500`** (same cause, found by reading the code; not separately observed) |

- **Cause:** `JwtFilter` calls `jwtService.extractUsername(token)` without catching the library's `JwtException` (for example `SignatureException`, `MalformedJwtException` or `ExpiredJwtException`).
- **Impact:** the request is still **rejected** and no data is returned, but the status code is wrong. Because `JwtFilter` runs on every request, a stale token sent to **`/api/login`** also makes login fail with `500`. Login must be sent with no `Authorization` header (Postman: *No Auth*).
- **Fix (not applied yet):** catch `JwtException` in `JwtFilter` and continue without authentication, so Spring Security returns `401`.
- **Evidence:** `evidence/jwt-authentication/jwt-evidence.txt`

## 5. Not covered yet (known gaps)
- **No automated tests for caching or async behaviour.** These were verified manually only.
- **Redis down** hasn't been tested. It's expected to fail, because there's no `CacheErrorHandler` fallback yet.
- **The transaction-rollback case** (no notification when the commit fails) hasn't been forced in a test.
- **The Google OAuth2 flow** has no automated test and wasn't re-checked in this test round. It needs a browser and a Google account.
- Tests run on H2. The integration tests need a local Redis, because the full app uses the real cache.

## 6. How to reproduce
```bash
# from task_manager_backend/, with Redis running (redis-cli ping → PONG)
./mvnw clean test
```
Detailed per-test results are written to `target/surefire-reports/`. Turn off IDE auto-build while running tests, because the IDE can overwrite Maven's compiled MapStruct classes and cause false failures.
