# Security Flow: Spring Security → JWT → RBAC → Ownership → OAuth2

How login, authentication and authorization work in the Task Manager backend, step by step, with references to the files that do each part.

All Java paths below are relative to [`src/main/java/com/sketchverse/task_manager_backend/`](src/main/java/com/sketchverse/task_manager_backend/).

## Contents
0. [The big picture](#0-the-big-picture)
1. [The building blocks (Spring Security)](#1-the-building-blocks-spring-security)
2. [Registration](#2-registration-post-apiregister)
3. [Login with password → JWT](#3-login-with-password--jwt-post-apilogin)
4. [Every request with a JWT (JwtFilter)](#4-every-request-with-a-jwt-jwtfilter)
5. [RBAC: authorization by role](#5-rbac-authorization-by-role)
6. [Ownership: authorization by data](#6-ownership-authorization-by-data)
7. [OAuth2: Login with Google](#7-oauth2-login-with-google)
8. [One request, end to end](#8-one-request-end-to-end)
9. [Recipe for any new Spring Boot app](#9-recipe-for-any-new-spring-boot-app)
10. [Common pitfalls](#10-common-pitfalls)

---

## 0. The big picture

Every security system answers two questions:

| Question | Name | Failure | In this app |
|---|---|---|---|
| **Who are you?** | Authentication | **401** Unauthorized | password login, JWT, Google OAuth2 |
| **What can you do?** | Authorization | **403** Forbidden (or 404 for ownership) | RBAC roles, ownership checks |

Every request passes through a **chain of filters** before it reaches a controller:

```
HTTP request
   │
   ▼
┌───────────────────────── Spring Security filter chain ─────────────────────────┐
│ ...                                                                            │
│ OAuth2AuthorizationRequestRedirectFilter → handles /oauth2/authorization/google │
│ OAuth2LoginAuthenticationFilter          → handles /login/oauth2/code/google    │
│ JwtFilter (ours)                         → reads "Authorization: Bearer <token>"│
│ UsernamePasswordAuthenticationFilter / BasicAuthenticationFilter               │
│ ExceptionTranslationFilter               → turns security errors into 401 / 403 │
│ AuthorizationFilter                      → checks the rules (hasRole etc.)      │
└────────────────────────────────────────────────────────────────────────────────┘
   │
   ▼
Controller → Service (ownership check) → Repository → Database
```

**Key idea:** the filters before `AuthorizationFilter` work out **who** you are and store the answer in the **`SecurityContextHolder`**. `AuthorizationFilter` and our own code then read it from there to decide **what** you can do.

---

## 1. The building blocks (Spring Security)

**Main file:** [`config/SecurityConfig.java`](src/main/java/com/sketchverse/task_manager_backend/config/SecurityConfig.java)

| Piece | Where | What it is |
|---|---|---|
| `SecurityFilterChain` | `SecurityConfig.securityFilterChain(...)` | Our configuration of the filter chain: rules and login methods |
| `UserDetails` | [`model/UserPrincipal.java`](src/main/java/com/sketchverse/task_manager_backend/model/UserPrincipal.java) | Spring's view of a user (username, password, authorities). It wraps our `User` entity. |
| `UserDetailsService` | [`service/MyUserDetailsService.java`](src/main/java/com/sketchverse/task_manager_backend/service/MyUserDetailsService.java) | "Given a username, load that user." Spring calls `loadUserByUsername()`. |
| `PasswordEncoder` | `SecurityConfig.passwordEncoder()` → `BCryptPasswordEncoder(12)` | Hashes passwords, and checks a typed password against a hash |
| `AuthenticationProvider` | `SecurityConfig.authenticationProvider()` → `DaoAuthenticationProvider` | "Check a username and password using the database." Uses the two pieces above. |
| `AuthenticationManager` | `SecurityConfig.authenticationManager()` | The entry point, "authenticate this", which hands the work to the provider |
| `SecurityContextHolder` | set in `JwtFilter` | Where the logged-in user lives **for the current request** |

**What each part of `securityFilterChain` does:**

| Code | Meaning |
|---|---|
| `csrf(c -> c.disable())` | CSRF attacks need cookies. We use tokens in headers, so it's safe to turn off. |
| `authorizeHttpRequests(...)` | The **authorization rules**, read top to bottom, first match wins |
| `httpBasic(...)` | Lets clients send `username:password` on every request (fallback) |
| `oauth2Login(...)` | Adds the Google login filters |
| `sessionCreationPolicy(STATELESS)` | No sessions. The server remembers nobody between requests. |
| `addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)` | Puts **our** `JwtFilter` into the chain |

---

## 2. Registration (`POST /api/register`)

**Files:** [`controller/UserController.java`](src/main/java/com/sketchverse/task_manager_backend/controller/UserController.java), [`service/UserService.java`](src/main/java/com/sketchverse/task_manager_backend/service/UserService.java)

```
Client ── {username, email, password} ──► JwtFilter (no token → does nothing)
      ──► AuthorizationFilter: rule permitAll → allowed
      ──► UserController.addUser ──► UserService.createUser
             1. email already exists?             → 409 Conflict
             2. passwordEncoder.encode(password)  → "$2a$12$..."
             3. map DTO → User (role defaults to USER in User.java)
             4. save → 201 {userId, username, email}   (never the password)
```

**Rules:**
- **Never store plain passwords.** BCrypt is one-way: you can check a password against the hash, but you can't get the password back.
- **Never let the client choose its role.** `UserRequestDTO` has no `role` field. Admins are promoted directly in the database.

---

## 3. Login with password → JWT (`POST /api/login`)

**Files:** `UserController.login`, `UserService.verify`, [`service/JWTService.java`](src/main/java/com/sketchverse/task_manager_backend/service/JWTService.java)

```
Client ── {username, password} ──► (permitAll) ──► UserController.login
   ──► UserService.verify
         authenticationManager.authenticate(
             new UsernamePasswordAuthenticationToken(username, password))
            └─► DaoAuthenticationProvider
                  ├─ MyUserDetailsService.loadUserByUsername(username) → UserPrincipal (from DB)
                  └─ passwordEncoder.matches(typedPassword, storedHash)
                        ├─ wrong → BadCredentialsException → 401
                        └─ right → authenticated ✅
   ──► JWTService.generateToken(username) → "xxxxx.yyyyy.zzzzz"
   ◄── token
```

### What's inside a JWT
```
header.payload.signature
  │      │        └─ HMAC-SHA256(header + payload, OUR secret key)   ← makes it tamper-proof
  │      └─ {"sub": "karodiya", "iat": ..., "exp": now + 30 min}     ← readable by anyone!
  └─ {"alg": "HS256"}
```
- **The payload is encoded, not encrypted.** Anyone can read it (try jwt.io), so never put secrets in it.
- **The signature is the security.** Change one letter of the payload and the signature no longer matches. Only the server knows the key.
- **The key is currently generated on every startup** (`JWTService` constructor), so restarting the app invalidates all tokens.

---

## 4. Every request with a JWT (JwtFilter)

**File:** [`filter/JwtFilter.java`](src/main/java/com/sketchverse/task_manager_backend/filter/JwtFilter.java). This runs on **every** request.

```
GET /api/tasks/1      Authorization: Bearer eyJ...

JwtFilter.doFilterInternal
 1. read the "Authorization" header
 2. starts with "Bearer "? → token = the rest
 3. username = jwtService.extractUsername(token)     ← verifies signature + expiry
 4. userDetails = loadUserByUsername(username)        ← fresh from the DB every time
 5. jwtService.validateToken(token, userDetails)      ← same user? not expired?
 6. new UsernamePasswordAuthenticationToken(userDetails, null, authorities)
    SecurityContextHolder.getContext().setAuthentication(...)
                                                      ← "this request is karodiya, ROLE_USER"
 7. filterChain.doFilter(request, response)           ← ALWAYS continue the chain
```

**Why it's built this way:**
- **No token?** The filter does nothing and passes the request on. The **rules** later decide whether that's fine (login/register) or not (everything else → 401).
- **Loading the user from the database on every request** means role changes and deleted users take effect immediately.
- **The 3-argument `UsernamePasswordAuthenticationToken`** marks the user as *authenticated*. The 2-argument one, used at login, means "please check these credentials".
- **STATELESS:** the `SecurityContextHolder` is cleared after every request, so the token must be sent every time.

---

## 5. RBAC: authorization by role

**Files:** [`model/Role.java`](src/main/java/com/sketchverse/task_manager_backend/model/Role.java), [`model/User.java`](src/main/java/com/sketchverse/task_manager_backend/model/User.java), `UserPrincipal.getAuthorities()`, the rules in `SecurityConfig`

```
User.role = ADMIN                       (stored as text: @Enumerated(EnumType.STRING))
   └─► UserPrincipal.getAuthorities() → "ROLE_ADMIN"
          └─► JwtFilter puts it into the SecurityContextHolder
                 └─► AuthorizationFilter checks the rules, top to bottom:
                        POST /api/login, /api/register → permitAll
                        GET  /api/users, /api/tasks    → hasRole("ADMIN")  (looks for "ROLE_ADMIN")
                        /error                         → permitAll
                        anything else                  → authenticated
```

| Who | Result | Why |
|---|---|---|
| No token | **401** | Anonymous. `ExceptionTranslationFilter` says "log in first". |
| USER on an admin URL | **403** | Logged in, but not allowed |
| ADMIN | **200** | Rule satisfied |

**Gotchas:**
- **The `ROLE_` prefix:** `hasRole("ADMIN")` looks for the authority `"ROLE_ADMIN"`.
- **Order matters:** `anyRequest()` must be the **last** rule.
- **`/error` must be `permitAll`:** otherwise the internal forward to the error page turns a 403 into a 401.

---

## 6. Ownership: authorization by data

RBAC answers "can a **USER** do this?" Ownership answers "is **this** task **yours**?"

> **Golden rule:** identity comes from the **token**, never from the URL or the request body.

**Files:** [`controller/TaskController.java`](src/main/java/com/sketchverse/task_manager_backend/controller/TaskController.java), [`service/TaskService.java`](src/main/java/com/sketchverse/task_manager_backend/service/TaskService.java), `UserPrincipal.getUserId()`

```
PUT /api/tasks/5      Bearer <shyaam's token>
   ──► TaskController.updateTask(..., @AuthenticationPrincipal UserPrincipal userPrincipal)
          userPrincipal = the object JwtFilter stored  ← trusted, came from a signed token
   ──► TaskService.updateTask(request, 5, userPrincipal.getUserId())
          getOwnedTask(5, userId)
            ├─ task not found               → 404 "Task not found with id: 5"
            ├─ task.user.userId != userId   → 404 (same message: don't reveal it exists)
            └─ owner ✅ → update → 200
```

**Where it's applied:**
- **`getTaskById`, `updateTask`, `deleteTask`:** all go through `getOwnedTask`. Ids are compared with `.equals()`, not `==`.
- **`addTask`:** the owner comes from the token. `userId` was removed from `TaskRequestDTO`.
- **`GET /api/users/me/tasks`:** the user id comes from the token, not the URL.

---

## 7. OAuth2: Login with Google

**Files:** [`application.properties`](src/main/resources/application.properties), `.env` (secrets, **git-ignored**), `SecurityConfig` (`oauth2Login`), [`config/OAuth2LoginSuccessHandler.java`](src/main/java/com/sketchverse/task_manager_backend/config/OAuth2LoginSuccessHandler.java)

### The four players
| Player | Here |
|---|---|
| User | the person clicking "Login with Google" |
| Client | this Spring Boot app |
| Authorization server | Google's login page |
| Resource server | Google's API that returns the user's name and email |

### The flow (authorization code flow)
```
1. Browser → /oauth2/authorization/google
      OAuth2AuthorizationRequestRedirectFilter (Spring) → redirect to Google with our client-id
2. User logs in at Google and clicks "Allow"
3. Google → /login/oauth2/code/google?code=XYZ
      OAuth2LoginAuthenticationFilter (Spring):
        code + client-secret → Google → access token        (server to server)
        access token → Google userinfo → {email, name, sub} → OAuth2User
4. Success → OUR OAuth2LoginSuccessHandler.onAuthenticationSuccess
        email = googleUser.getAttribute("email")
        user  = userRepo.findByEmail(email), or create a new one:
                  username = email, email = email,
                  password = random hashed UUID, role = USER (default)
        token = jwtService.generateToken(user.getUsername())
        write the token to the response
5. From here on: Bearer token → section 4 → section 5 → section 6, just like a password user.
```

### Key points
- **Spring does steps 1–3.** We only write step 4: connecting Google's user to **our** users and **our** JWT.
- **Google users can't use `/api/login`.** Nobody knows their random password, so Google is their only way in.
- **Account linking:** an existing email logs into the existing account. That's safe because Google has verified the email. The token uses `user.getUsername()` so this works for both new and existing users.
- **Secrets stay out of git:** `spring.config.import=optional:file:.env[.properties]` loads `.env`, and `${GOOGLE_CLIENT_ID:missing-client-id}` provides a fallback so tests still start without it.
- **Google redirect URI** (must match exactly in Google Cloud Console): `http://localhost:8080/login/oauth2/code/google`
- **Logout:** a JWT can't be "logged out" on the server by default. The client deletes the token, and it expires after 30 minutes. A blocklist or refresh tokens are needed for an instant logout. Logging out of the app doesn't log you out of Google.

---

## 8. One request, end to end

`DELETE /api/tasks/5` with `Authorization: Bearer <shyaam's token>`:

```
JwtFilter           → valid token → SecurityContext = shyaam (ROLE_ADMIN, id 2)        [WHO]
AuthorizationFilter → DELETE /api/tasks/5 matches anyRequest().authenticated() ✅       [RBAC]
TaskController      → @AuthenticationPrincipal → userId = 2
TaskService         → getOwnedTask(5, 2) → task 5 belongs to user 1 → 404               [OWNERSHIP]
```

---

## 9. Recipe for any new Spring Boot app

1. **Dependency:** `spring-boot-starter-security`. Everything is locked behind a login by default.
2. **`User` entity:** unique username/email, hashed password, and a `role` (`@Enumerated(EnumType.STRING)`, default `USER`).
3. **`UserPrincipal implements UserDetails`:** wrap `User`, and return `"ROLE_" + role` from `getAuthorities()`.
4. **`UserDetailsService`:** `loadUserByUsername` → repository → `UserPrincipal`, or throw `UsernameNotFoundException`.
5. **`SecurityConfig`:**
   - beans: `PasswordEncoder` (BCrypt), `DaoAuthenticationProvider`, `AuthenticationManager`
   - `SecurityFilterChain`: CSRF off, `STATELESS`, the rules (`permitAll` for login/register/`/error`, `hasRole` for admin, `authenticated` last), `addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)`
6. **Register:** hash the password, and never accept a role from the client.
7. **Login:** `authenticationManager.authenticate(...)` → `jwtService.generateToken(username)`.
8. **`JWTService`:** generate (subject, issued-at, expiry, sign), extract the username, validate.
9. **`JwtFilter extends OncePerRequestFilter`** (`@Component`): header → token → username → load the user → validate → `SecurityContextHolder` → **always** call `filterChain.doFilter(...)`.
10. **Ownership:** use `@AuthenticationPrincipal` in controllers, and check the owner in services (404 if it isn't theirs).
11. **OAuth2 (optional):**
    - `spring-boot-starter-security-oauth2-client`
    - client id and secret from environment variables / `.env` (git-ignored)
    - `.oauth2Login(o -> o.successHandler(handler))`
    - a handler that finds or creates the user and returns **our** JWT
12. **Tests:** `spring-boot-starter-security-test`.
    - `.with(user(principal))` in MockMvc simulates a logged-in user.
    - `@Import(SecurityConfig.class)` in `@WebMvcTest` applies the real rules.

---

## 10. Common pitfalls

| Symptom | Cause / fix |
|---|---|
| Duplicate usernames despite `@Column(unique = true)` | `ddl-auto=update` quietly skipped adding the rule to the database. Add it with SQL. |
| "No qualifying bean of type X" | Missing `@Component`/`@Service`, or a test slice that doesn't include the bean (add `@MockitoBean`) |
| Methods "don't exist" on the right-looking class | Wrong auto-import (e.g. `java.nio...UserPrincipal`, Tomcat `ApplicationContext`) |
| A valid token suddenly gives 401 | The app restarted (devtools), so a new key was generated. Log in again. |
| 401 where 403 was expected | `/error` isn't `permitAll` |
| Circular dependency on startup | Inject beans that need `SecurityConfig`'s beans as **`securityFilterChain` method parameters**, not into the `SecurityConfig` constructor |
| Google says "Access blocked" | The client id wasn't loaded: wrong working folder, or `export` written inside `.env` |
| A fake/malformed token gives 500 | `JwtFilter` doesn't catch `JwtException` yet (open cleanup) |
| "No qualifying bean of type TaskMapper" | VS Code's compiler overwrote the MapStruct classes. Run `./mvnw clean compile`. |
