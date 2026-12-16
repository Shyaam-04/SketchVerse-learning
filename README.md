# Sketchverse Interns 2027

## Track

**T03 -- Backend Engineering**

## Day 10 -- RBAC, Resource-Level Authorization and Security Verification

### What I Learned

**1. Role-Based Access Control (RBAC)**

-   Understanding the difference between authentication and
    authorization.
-   Understanding how authentication establishes the identity of a user
    and authorization determines which actions the user is permitted to
    perform.
-   Understanding the difference between HTTP 401 Unauthorized and HTTP
    403 Forbidden responses.
-   Learning how roles are represented in Spring Security using
    `GrantedAuthority`.
-   Understanding the `ROLE_` prefix convention used by `hasRole()`.
-   Learning how endpoint authorization rules are evaluated in
    declaration order, with the first matching rule taking effect.
-   Understanding why registration requests must not allow users to
    assign privileged roles to themselves.

**2. Role Management and Database Representation**

-   Understanding how to represent roles using a Java enum.
-   Learning why `@Enumerated(EnumType.STRING)` is preferable to ordinal
    storage for roles.
-   Understanding how a default role can be assigned to newly registered
    users.
-   Learning how role information is loaded from the database and
    exposed through the authenticated user's principal.
-   Understanding why administrative role changes should be performed
    through a trusted administrative process rather than public
    registration.

**3. Resource-Level Authorization and Task Ownership**

-   Understanding why role-based authorization alone is insufficient to
    protect individual resources.
-   Learning how to identify the authenticated user through
    `@AuthenticationPrincipal`.
-   Understanding why resource ownership must be derived from the
    authenticated identity rather than a user ID supplied by the client.
-   Learning how service-layer ownership checks prevent insecure direct
    object reference (IDOR) vulnerabilities.
-   Understanding how returning the same not-found response for
    nonexistent and non-owned resources avoids revealing whether another
    user's resource exists.
-   Understanding why object identifiers should be compared using
    `.equals()` rather than `==`.

**4. Spring Security Authorization Configuration**

-   Understanding how to configure URL-level access restrictions in
    `SecurityFilterChain`.
-   Learning how to permit public authentication and registration
    endpoints.
-   Understanding how to restrict selected endpoints to administrators.
-   Learning how to require authentication for all remaining protected
    endpoints.
-   Understanding the role of the `/error` endpoint in Spring Boot error
    dispatching and why its authorization configuration can affect the
    response observed by clients.

**5. Security Verification and Automated Testing**

-   Understanding how to verify authentication, role-based authorization
    and resource ownership using separate test scenarios.
-   Learning how to test requests with missing or valid Bearer tokens.
-   Understanding the difference between a request rejected because the
    user is unauthenticated (401) and one rejected because the
    authenticated user lacks permission (403).
-   Learning how Spring Security test support can simulate authenticated
    users and authorities in controller tests.
-   Understanding how integration tests can verify the complete
    registration, login and JWT-protected request lifecycle.

### What I Implemented

**1. Role Model and Safe Registration**

-   Created a `Role` enum containing `USER` and `ADMIN`.
-   Added a `role` field to the `User` entity.
-   Configured the role field with `@Enumerated(EnumType.STRING)` so the
    database stores readable role names instead of numeric ordinals.
-   Set `USER` as the default role for newly registered users.
-   Kept the role field out of `UserRequestDTO`, preventing users from
    assigning themselves an administrative role during public
    registration.
-   Used a trusted SQL update to promote selected users to the `ADMIN`
    role.

**2. Loading Roles into Spring Security**

-   Updated `UserPrincipal.getAuthorities()` to expose the user's role
    as a Spring Security authority using the `ROLE_` prefix.
-   Configured authorization rules in `SecurityConfig`.
-   Allowed unauthenticated access to `/api/login` and `/api/register`.
-   Restricted `GET /api/users` and `GET /api/tasks` to users with the
    `ADMIN` role.
-   Allowed authenticated users to access the remaining protected
    endpoints.
-   Permitted `/error` so that Spring Boot error dispatching would not
    incorrectly replace an original authorization response with an
    authentication response.

**3. User-Level Resource Authorization**

-   Added `getUserId()` to `UserPrincipal` to expose the authenticated
    user's database ID.
-   Used `@AuthenticationPrincipal UserPrincipal` in controllers to
    obtain the identity established by the JWT authentication flow.
-   Removed `userId` from `TaskRequestDTO`.
-   Updated task creation so that the task owner is derived from the
    authenticated principal rather than supplied by the request body.
-   Added a `getOwnedTask(taskId, userId)` helper in `TaskService`.
-   Configured the helper to throw `TaskNotFoundException` when a task
    does not exist or does not belong to the requesting user.
-   Applied the ownership check to `getTaskById`, `updateTask` and
    `deleteTask`.
-   Returned the same not-found response for nonexistent and non-owned
    tasks, avoiding disclosure of another user's task existence.
-   Used `.equals()` for ID comparisons.
-   Replaced `/api/users/{userId}/tasks` with `/api/users/me/tasks`,
    removing the opportunity to tamper with another user's ID in that
    endpoint.

**4. Manual Security Verification**

-   Tested the application using two temporary users with different
    identities and multiple tasks.
-   Verified registration, login and JWT-protected requests.
-   Verified that administrator-only endpoints reject ordinary users and
    allow administrators.
-   Verified that users can access their own tasks but cannot retrieve,
    update or delete another user's tasks.
-   Verified the `/api/users/me/tasks` endpoint.
-   Investigated and fixed JWT tokens becoming invalid after application
    restarts because the development signing key was being regenerated
    on startup.
-   Investigated and fixed the `/error` dispatch behaviour that caused
    an original 403 response to appear as a 401.
-   Ran endpoint checks using `curl` against the running application.

**5. Automated Security and Integration Tests**

-   Added the `spring-boot-starter-security-test` dependency.
-   Updated controller tests to run with the application's security
    rules and simulated authenticated `USER` and `ADMIN` identities.
-   Updated service and repository tests to match the revised
    application behaviour.
-   Added an integration test covering registration, login and
    authenticated requests using a Bearer JWT.
-   Verified resource ownership by checking that another user's task
    request returns 404.
-   Verified role-based authorization through 403 and 200 responses for
    restricted endpoints.
-   Verified that requests without a token receive 401.
-   Verified that registered passwords are stored as hashes and newly
    registered users receive the `USER` role.
-   Executed the complete test suite successfully: **65 tests, 0
    failures**.

**6. Implementation Issues and Lessons**

-   Observed that Hibernate `ddl-auto=update` does not reliably apply
    every desired schema constraint, including all unique and NOT NULL
    changes. Database constraints must be inspected and managed
    deliberately rather than assuming automatic schema updates applied
    them.
-   Resolved a dependency-injection issue by ensuring `JwtFilter` was
    registered as a Spring-managed component.
-   Corrected incorrect IDE auto-imports, including an unrelated
    `UserPrincipal` class and the wrong `ApplicationContext` type.

### Day 10 Outcome

The Task Manager backend now supports role-based authorization and
user-level resource ownership checks on top of JWT authentication.

Roles are stored in the database and loaded into Spring Security as
authorities. Public registration assigns the default `USER` role and
does not expose a way for clients to register themselves as
administrators. Selected endpoints are restricted to administrators,
while protected endpoints require authentication.

Task ownership is derived from the authenticated principal rather than
client-supplied user IDs. Users can access and modify their own tasks
but cannot access another user's tasks, even when they know the task ID.
The application returns a consistent 404 response for nonexistent and
non-owned tasks.

The security behaviour was verified manually with `curl` and through the
automated test suite. The complete suite now passes with **65 tests and
0 failures**, including registration, login, JWT authentication, RBAC,
ownership checks and password hashing.

This completes the JWT and RBAC work for the current specialization
exercise and establishes a practical security foundation for the next
T03-M04 topics: OAuth 2.0, caching and asynchronous processing.

------------------------------------------------------------------------

# Internship Progress

## T03-M01: Common Foundation

-   [x] Environment setup
-   [x] Git/GitHub workflow
-   [x] Setup checklist and learning note

## T03-M02: Core Fundamentals

-   [x] Object-Oriented Programming
-   [x] Data Structures and Algorithms
-   [x] SQL fundamentals
-   [x] HTTP fundamentals

## T03-M03: Applied Development

-   [x] Spring Boot fundamentals
-   [x] REST API development
-   [x] Spring Data JPA and Hibernate
-   [x] Bean Validation
-   [x] Custom and global exception handling
-   [x] DTO-based API design
-   [x] MapStruct integration
-   [x] JPA entity relationships
-   [x] Transaction management
-   [x] JPA fetch strategies and Hibernate fundamentals
-   [x] N+1 query problem and optimization concepts
-   [x] Service-layer unit testing using JUnit and Mockito
-   [x] Repository and entity testing
-   [x] Controller testing using MockMvc
-   [x] Application integration testing
-   [x] Task Manager applied exercise
-   [x] Final M03 review and evidence organization

## T03-M04: Advanced Specialization

-   [x] Basic Spring Security configuration
-   [x] HTTP Basic authentication
-   [x] Database-backed authentication using UserDetailsService
-   [x] BCrypt password hashing
-   [x] Centralized PasswordEncoder configuration
-   [x] JWT authentication filter implementation
-   [x] JWT extraction and validation
-   [x] JWT filter integration into SecurityFilterChain
-   [x] End-to-end JWT authentication and verification
-   [x] Role-Based Access Control (RBAC)
-   [x] User-level resource authorization and task ownership
-   [ ] OAuth 2.0 fundamentals
-   [ ] Caching and cache invalidation
-   [ ] Asynchronous processing
-   [ ] Specialization demo and design-choice explanation

## T03-M05: Production Readiness

-   [ ] System design
-   [ ] Automated testing and quality review
-   [ ] API documentation
-   [ ] Deployment

## T03-M06: Capstone

-   [ ] LedgerX payment-processing backend
-   [ ] Payment lifecycle and state management
-   [ ] Idempotency and transaction safety
-   [ ] Double-entry ledger
-   [ ] Webhooks and retry handling
-   [ ] Reconciliation and audit logging
-   [ ] Final demonstration

------------------------------------------------------------------------

# Current Project

## Task Manager REST API

**Status:** The Task Manager backend now includes CRUD endpoints,
DTO-based request and response handling with MapStruct, User--Task
relationships, service-layer transaction management, validation,
centralized exception handling and automated tests. Security includes
database-backed authentication, BCrypt password hashing, JWT
authentication, database-backed roles, role-based endpoint restrictions
and service-layer task ownership checks.

### Current Architecture

-   **Entity:** Represents the Task and User database models, including
    the user's role.
-   **Repository:** Handles database operations through Spring Data JPA.
-   **Service:** Contains application logic, coordinates repository and
    mapper operations, and enforces task ownership.
-   **Controller:** Exposes REST endpoints and obtains the authenticated
    user through `@AuthenticationPrincipal`.
-   **DTOs:** Define API request and response structures without
    allowing clients to supply trusted ownership or role information.
-   **Mapper:** Uses MapStruct to convert between DTOs and entities.
-   **Exception Handler:** Centralizes application exception handling.
-   **Security Configuration:** Configures Spring Security, stateless
    request handling, public routes, administrator-only routes and
    authenticated routes.
-   **Authentication Provider:** Uses database-backed authentication
    through `DaoAuthenticationProvider` and `UserDetailsService`.
-   **Password Encoder:** Uses a centralized BCrypt-backed
    `PasswordEncoder` bean.
-   **JWT Filter:** Extracts and validates incoming Bearer tokens and
    establishes the authenticated principal for protected requests.
-   **User Principal:** Exposes the authenticated user's identity and
    granted authorities.
-   **Role Model:** Uses `USER` and `ADMIN` roles, stored as strings in
    the database and exposed to Spring Security using the `ROLE_`
    prefix.
-   **Ownership Authorization:** Ensures task retrieval, updates and
    deletion are restricted to the authenticated owner.
-   **Tests:** Cover service logic, repository behaviour, controller
    security, registration, login, JWT authentication, RBAC and resource
    ownership. The full test suite currently passes with 65 tests and 0
    failures.

------------------------------------------------------------------------

# Next Steps

## Immediate Next Steps -- T03-M04

### 1. OAuth 2.0 Fundamentals

-   Understand the purpose of OAuth 2.0 and the roles of the resource
    owner, client, authorization server and resource server.
-   Study the Authorization Code flow.
-   Understand scopes, access tokens, refresh tokens and PKCE.
-   Understand the difference between OAuth 2.0 and JWT.
-   Explore how OAuth 2.0 concepts integrate with Spring Security.

### 2. Caching and Cache Invalidation

-   Understand why caching is used in backend applications.
-   Learn the Spring Cache abstraction and caching annotations.
-   Understand cache keys, TTL and eviction.
-   Study cache invalidation and consistency between the cache and
    database.
-   Implement and verify a suitable caching use case in the Task Manager
    backend.

### 3. Asynchronous Processing

-   Understand synchronous and asynchronous execution.
-   Learn asynchronous processing using `@Async` and
    `CompletableFuture`.
-   Understand `ThreadPoolTaskExecutor`, thread-pool sizing and
    execution behaviour.
-   Study exception handling and common pitfalls in asynchronous
    methods.
-   Implement a suitable background-processing use case.

### 4. Specialization Evidence

-   Demonstrate the completed JWT authentication and RBAC
    implementation.
-   Demonstrate that users can access only their own tasks.
-   Demonstrate the OAuth, caching and asynchronous-processing features
    as they are completed.
-   Prepare a short explanation of the design choices made for each
    specialization topic.
-   Maintain clean Git commits and update the Daily Learning Log with
    verifiable milestone evidence.
