# Sketchverse Interns 2027

## Track

**T03 — Backend Engineering**

## Day 12 — Caching and Redis Integration

### What I Learned

**1. Caching Fundamentals**

- Understanding what caching is and why it is important in backend applications.
- Learning how caching reduces repeated database queries and improves application response times.
- Understanding cache hits and cache misses.
- Learning how cache keys and cached values work.
- Understanding cache invalidation and eviction.
- Learning about Time To Live (TTL) and cache expiration.
- Understanding the relationship between caching, database load and application performance.

**2. Spring Boot Simple Caching**

- Understanding Spring Boot's caching abstraction.
- Learning how `@EnableCaching` enables caching support in a Spring Boot application.
- Understanding how `@Cacheable` stores method results and reuses cached values for subsequent requests.
- Learning how `@CachePut` updates cached values.
- Understanding how `@CacheEvict` removes entries from the cache.
- Learning the role of `CacheManager` in managing cache instances.
- Understanding how to configure a CacheManager under the application's configuration package.
- Learning why caching should generally be implemented at the service layer.

**3. Redis Caching**

- Understanding what Redis is and why it is commonly used as a caching solution.
- Learning how Redis works as an external in-memory data store.
- Understanding how Redis can be integrated with Spring Boot.
- Learning how Spring Boot can use Redis as a cache provider.
- Understanding the difference between application-level in-memory caching and centralized Redis caching.
- Learning how Redis allows multiple application instances to share cached data.
- Understanding Redis use cases in distributed backend applications.

**4. Simple In-Memory Caching vs Redis**

- Understanding the storage differences between simple in-memory caching and Redis.
- Learning why local in-memory caching is limited to an individual application instance.
- Understanding how Redis provides a centralized cache accessible across multiple application instances.
- Comparing the setup complexity and practical use cases of both approaches.
- Understanding when simple caching is sufficient and when Redis becomes a better choice.

**5. Spring Boot Scheduling Fundamentals**

- Understanding the purpose of scheduling in backend applications.
- Learning how scheduled tasks can execute automatically at specified intervals or times.
- Understanding the difference between scheduling and TTL.
- Learning the role of `@EnableScheduling` and `@Scheduled`.
- Understanding fixed-rate, fixed-delay and cron-based scheduling concepts.
- Understanding how scheduled jobs can be used for periodic background operations.

### What I Implemented

**1. Spring Boot Simple Caching**

- Implemented simple in-memory caching in the Task Management application.
- Configured caching support in the Spring Boot application.
- Created a CacheManager configuration under the application's `/config` package.
- Applied caching using Spring's caching abstraction.
- Explored and implemented the caching methods provided by Spring Cache, including `@Cacheable`, `@CachePut` and `@CacheEvict`.
- Understood how cached method results can prevent unnecessary repeated database operations.

**2. Redis Caching Integration**

- Integrated Redis caching with the Spring Boot application.
- Configured the application to use Redis as its caching solution.
- Implemented Redis-backed caching.
- Explored how cached data is stored and retrieved through Redis.
- Understood how Redis differs from the application's local in-memory cache.

**3. Caching Comparison and Practical Understanding**

- Implemented and explored both simple in-memory caching and Redis caching.
- Compared the behaviour and use cases of both caching approaches.
- Understood the importance of selecting an appropriate caching strategy based on application requirements.
- Understood the importance of cache invalidation and maintaining consistency between cached data and the database.

### Day 12 Outcome

The Task Management application now includes practical implementations of both simple in-memory caching and Redis-based caching.

The implementation provided an understanding of how Spring Boot's caching abstraction works, how cached method results can reduce repeated database access, and how CacheManager manages cache configurations.

The exploration of Redis also established an understanding of centralized caching and why it is useful when applications run across multiple instances.

Additionally, the learning established the distinction between TTL-based expiration and scheduled execution, along with the fundamentals of Spring Boot scheduling.

Day 12 completes the initial caching and Redis learning and implementation work for the current specialization exercise.

---

# Internship Progress

## T03-M01: Common Foundation

- [x] Environment setup
- [x] Git/GitHub workflow
- [x] Setup checklist and learning note

## T03-M02: Core Fundamentals

- [x] Object-Oriented Programming
- [x] Data Structures and Algorithms
- [x] SQL fundamentals
- [x] HTTP fundamentals

## T03-M03: Applied Development

- [x] Spring Boot fundamentals
- [x] REST API development
- [x] Spring Data JPA and Hibernate
- [x] Bean Validation
- [x] Custom and global exception handling
- [x] DTO-based API design
- [x] MapStruct integration
- [x] JPA entity relationships
- [x] Transaction management
- [x] JPA fetch strategies and Hibernate fundamentals
- [x] N+1 query problem and optimization concepts
- [x] Service-layer unit testing using JUnit and Mockito
- [x] Repository and entity testing
- [x] Controller testing using MockMvc
- [x] Application integration testing
- [x] Task Manager applied exercise
- [x] Final M03 review and evidence organization

## T03-M04: Advanced Specialization

- [x] Basic Spring Security configuration
- [x] HTTP Basic authentication
- [x] Database-backed authentication using UserDetailsService
- [x] BCrypt password hashing
- [x] Centralized PasswordEncoder configuration
- [x] JWT authentication filter implementation
- [x] JWT extraction and validation
- [x] JWT filter integration into SecurityFilterChain
- [x] End-to-end JWT authentication and verification
- [x] Role-Based Access Control (RBAC)
- [x] User-level resource authorization and task ownership
- [x] OAuth 2.0 fundamentals
- [x] Google OAuth2 login integration
- [x] OAuth2 authentication integrated with application JWT
- [x] Caching fundamentals and Spring Cache abstraction
- [x] Simple in-memory caching and CacheManager configuration
- [x] Redis integration and Redis-based caching
- [ ] Practical verification of cache invalidation and expiration behaviour
- [ ] Asynchronous processing
- [ ] Specialization demo and design-choice explanation

## T03-M05: Production Readiness

- [ ] System design
- [ ] Automated testing and quality review
- [ ] API documentation
- [ ] Deployment

## T03-M06: Capstone

- [ ] LedgerX payment-processing backend
- [ ] Payment lifecycle and state management
- [ ] Idempotency and transaction safety
- [ ] Double-entry ledger
- [ ] Webhooks and retry handling
- [ ] Reconciliation and audit logging
- [ ] Final demonstration

---

# Current Project

## Task Manager REST API

**Status:** The Task Manager backend now supports local authentication using Spring Security, database-backed users, BCrypt password hashing, JWT authentication, database-backed roles, role-based endpoint restrictions and resource ownership checks.

Google OAuth2 login has also been integrated into the application. Following successful Google authentication, the application retrieves the user's Google account information, creates an application user when necessary and generates its own Bearer JWT.

The existing JWT authentication mechanism continues to handle subsequent protected API requests.

Caching has now been introduced into the application through both Spring Boot's simple in-memory caching and Redis-based caching. This provides practical experience with reducing repeated database access and understanding different caching strategies.

### Current Architecture

- **Entity:** Represents the User and Task database models, including user roles.
- **Repository:** Handles database operations through Spring Data JPA.
- **Service:** Contains application logic, coordinates repository and mapper operations, enforces task ownership and incorporates caching where appropriate.
- **Controller:** Exposes REST endpoints and obtains authenticated users through `@AuthenticationPrincipal`.
- **DTOs:** Define API request and response structures without exposing trusted ownership or role information.
- **Mapper:** Uses MapStruct to convert between DTOs and entities.
- **Exception Handler:** Centralizes application exception handling.
- **Security Configuration:** Configures Spring Security, stateless JWT authentication, public routes, administrator-only routes and authenticated routes.
- **Authentication Provider:** Uses database-backed authentication through `DaoAuthenticationProvider` and `UserDetailsService`.
- **Password Encoder:** Uses a centralized BCrypt-backed `PasswordEncoder` bean.
- **JWT Filter:** Extracts and validates incoming Bearer tokens and establishes the authenticated principal.
- **User Principal:** Exposes the authenticated user's identity and granted authorities.
- **Role Model:** Uses `USER` and `ADMIN` roles, stored as strings in the database and exposed to Spring Security using the `ROLE_` prefix.
- **Ownership Authorization:** Ensures task retrieval, updates and deletion are restricted to the authenticated owner.
- **OAuth2 Login:** Uses Google as an external identity provider through Spring Security OAuth2 Login.
- **JWT Integration:** Generates the application's own JWT following successful Google authentication, allowing the existing JWT security workflow to handle protected API requests.
- **Cache Configuration:** Configures caching through a CacheManager under the application's configuration package.
- **Simple Caching:** Uses Spring's caching abstraction to cache frequently accessed service method results.
- **Redis Caching:** Uses Redis as an external cache provider for centralized cache storage.

---

# Next Steps

## Immediate Next Steps — T03-M04

### 1. Asynchronous Processing

- Understand synchronous and asynchronous execution.
- Learn asynchronous processing using `@Async` and `CompletableFuture`.
- Understand `ThreadPoolTaskExecutor`, thread-pool sizing and execution behaviour.
- Study exception handling and common pitfalls in asynchronous methods.
- Understand how asynchronous execution interacts with transactions.
- Implement a suitable background-processing use case in the Task Manager backend.

### 2. Scheduling and Background Execution

- Study Spring Boot scheduling using `@EnableScheduling` and `@Scheduled`.
- Understand fixed rate, fixed delay and cron expressions.
- Learn how scheduled tasks execute independently of incoming API requests.
- Understand the difference between scheduling, asynchronous execution and TTL.
- Explore practical use cases for periodic background jobs.
- Understand the limitations of in-memory scheduled tasks and when persistent background processing is required.

### 3. Cache Consistency and Verification

- Verify cache hits and misses through practical testing.
- Test cache invalidation after database updates and deletions.
- Understand how TTL-based expiration works with the selected cache provider.
- Explore how stale cached data can affect API responses.
- Understand Redis failure scenarios and cache consistency considerations.
- Avoid caching financial balances or other critical data without a clear consistency strategy.

### 4. Specialization Evidence

- Demonstrate local JWT authentication and Google OAuth2 login.
- Demonstrate RBAC and resource ownership restrictions.
- Explain how external authentication integrates with the application's internal JWT workflow.
- Demonstrate simple in-memory caching and Redis caching.
- Demonstrate asynchronous processing and scheduling features as they are completed.
- Explain the design choices made for authentication, authorization, caching and background execution.
- Maintain clean Git commits and update the Daily Learning Log with verifiable milestone evidence.