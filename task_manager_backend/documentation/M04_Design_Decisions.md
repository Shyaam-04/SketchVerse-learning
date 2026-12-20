# M04 Design Decisions

Each decision lists **what** we chose, **why**, and the **trade-off** (what we gave up).

## Security

### 1. Stateless JWT instead of server sessions
- **What:** Login returns a signed JWT. The client sends it on every request as `Authorization: Bearer <token>`. Sessions are disabled.
- **Why:** The server doesn't store login state, which suits a REST API and makes it easy to run more than one instance.
- **Trade-off:** A token can't be "logged out" early. It stays valid until it expires.

### 2. 30-minute token expiry, no refresh token
- **Why:** It keeps the setup simple and limits the damage if a token leaks.
- **Trade-off:** Users must log in again every 30 minutes.

### 3. Signing key generated when the app starts
- **Why:** It was the simplest choice for a learning project, and no secret is stored in the code.
- **Trade-off:** Restarting the app invalidates all tokens, and multiple instances couldn't share tokens. **Future:** load a fixed key from an environment variable.

### 4. Google OAuth2 issues our own JWT
- **What:** After Google login, `OAuth2LoginSuccessHandler` finds or creates the user and returns the **same JWT** as password login.
- **Why:** The rest of the app only has to understand one kind of token.
- **Trade-off:** Google-created users get a random password, so they can only log in with Google.

### 5. BCrypt (strength 12) for passwords
- **Why:** It's slow on purpose, so stolen hashes are hard to crack.
- **Trade-off:** Login is slightly slower, which is acceptable.

## Authorization

### 6. RBAC with two roles (`USER`, `ADMIN`) in `SecurityConfig`
- **Why:** The rules sit in one place, and "list all users or tasks" is admin-only.
- **Trade-off:** There's no API to make someone an admin. That's done in the database.

### 7. Ownership: the user id comes from the token, never from the request
- **What:** Controllers use `@AuthenticationPrincipal` and ignore any `userId` sent in the body.
- **Why:** A user can't act on someone else's behalf by changing a request field.

### 8. Return `404`, not `403`, for someone else's task
- **Why:** It doesn't reveal whether that task id exists.

## Caching

### 9. Redis instead of in-memory caching
- **Why:** The cache is shared by every app instance and survives app restarts. We started with an in-memory `ConcurrentMapCacheManager` to learn the basics, then moved to Redis.
- **Trade-off:** Redis must be running. Right now, if it's down, cached endpoints fail.

### 10. Cache DTOs as JSON (with type info), not entities or Java serialization
- **Why:** DTOs avoid JPA lazy-loading problems. JSON is readable in `redis-cli`, and DTOs don't need `Serializable`. A type validator only allows our own classes.

### 11. Cache key `userId:taskId` for a single task
- **Why:** A cache hit **skips the method, including its ownership check**. With just `taskId` as the key, user B could receive user A's cached task. Including the user id in the key keeps every user's entries separate.

### 12. Cache-aside with targeted eviction, plus TTL as a safety net
- **What:** Reads fill the cache. Writes evict or update only the affected keys (for example only *this* user's list). TTL is 10 minutes, or 2 minutes for `users`.
- **Why:** The data stays correct without wiping everyone's cache, and the TTL stops stale or unused entries piling up.
- **Rejected:** a scheduled "clear all caches" job. It's crude, and the TTL already covers it.

### 13. Google login only clears the `users` cache when it actually creates a user
- **Why:** `@CacheEvict` would have cleared the cache on *every* Google login. Clearing it manually through `CacheManager` inside the "new user" branch avoids needless database reloads.

## Asynchronous processing

### 14. Events plus `@TransactionalEventListener` instead of a direct call
- **What:** `addTask` publishes `TaskCreatedEvent`, and the listener runs **after commit**.
- **Why:** If saving fails and rolls back, no notification is sent. `TaskService` also doesn't need to know who listens.
- **Rejected:** `@EventListener`. It runs immediately, before the commit, so it could notify about a task that was never saved.

### 15. `@Async` on the listener, not on `addTask`
- **Why:** Only the slow part (the notification) should run in the background. Putting `@Async` on `addTask` would make the controller receive `null` and hide errors from the user.

### 16. Our own thread pool (`notificationExecutor`)
- **Why:** It sets clear limits (5 to 10 threads, a queue of 25) and readable thread names (`AsyncThread-*`). Naming it in `@Async("notificationExecutor")` makes the choice explicit.

### 17. `void` plus a global `AsyncUncaughtExceptionHandler`, not `CompletableFuture`
- **Why:** The notification is fire-and-forget, and Spring calls the listener, so nobody would read a returned future and its errors would be lost. The listener has no `try/catch` on purpose, so every failure reaches the handler.
- **When we'd use `CompletableFuture`:** when the caller needs a result or wants to run tasks in parallel.

## Testing and tooling

### 18. `@EnableCaching` lives in `CachingConfig`, not on the main class
- **Why:** Controller and repository test slices don't load the cache configuration. With the annotation on the main class, they failed at startup because they required a `CacheManager`.

### 19. A Postman collection with an automatic token
- **Why:** The Login script saves the JWT into `{{token}}`, and every request inherits Bearer auth, so tokens are never copy-pasted.
