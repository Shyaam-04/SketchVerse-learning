# Sketchverse Interns 2027

## Track

**T03 — Backend Engineering**

## Day 11 — OAuth 2.0 and Google Login Integration

### What I Learned

**1. OAuth 2.0 Fundamentals**

- Understanding the purpose of OAuth 2.0 and how it enables delegated authorization.
- Learning the roles of the Resource Owner, Client, Authorization Server and Resource Server.
- Understanding the OAuth 2.0 authorization process and how the different participants interact.
- Learning the Authorization Code flow and how authorization codes are exchanged for tokens.
- Understanding the distinction between OAuth 2.0 and JWT.
- Understanding how OAuth 2.0 integrates with Spring Security.

**2. Google OAuth2 Login**

- Understanding how Google acts as an external identity provider.
- Learning how Spring Security handles OAuth2 login and redirects users to Google's authentication page.
- Understanding how the application receives the authenticated user's information after successful Google login.
- Learning how to retrieve user details such as Gmail address and username.
- Understanding how external authentication can be integrated with an application's existing user management system.

**3. OAuth2 and JWT Integration**

- Understanding why an application may issue its own JWT after successful authentication through an external identity provider.
- Learning how Google authentication can be connected to the application's existing JWT authentication mechanism.
- Understanding the difference between Google's tokens and the application's own access token.
- Learning how the application's JWT can be used for subsequent authenticated API requests.
- Understanding how external authentication and internal authorization can remain separate.

**4. User Provisioning and Password Handling**

- Understanding how to create application users when they authenticate through Google for the first time.
- Learning how to populate user details using information received from the Google account.
- Understanding how a randomly generated UUID can be used when creating an account that does not use local password authentication.
- Learning why generated passwords must be hashed before database storage.
- Understanding the distinction between local authentication credentials and externally managed authentication.

**5. Security Workflow Revision**

Revised the complete security workflow implemented throughout the previous days:

- Spring Security configuration and `SecurityFilterChain`.
- Database-backed authentication using `UserDetailsService`.
- Password hashing using BCrypt.
- JWT generation, extraction and validation.
- JWT filter integration into the Spring Security filter chain.
- Role-Based Access Control (RBAC).
- Resource-level authorization and task ownership.
- OAuth2 login using Google.
- Integration of Google authentication with the application's JWT-based authentication workflow.

### What I Implemented

**1. Google OAuth2 Login Integration**

- Integrated Google OAuth2 login into the existing Task Management application.
- Configured the application to authenticate users through their Google accounts.
- Implemented the OAuth2 login flow using Spring Security.
- Retrieved the authenticated user's Gmail address and username from the Google account.

**2. OAuth2 to JWT Integration**

- Connected the successful Google OAuth2 login flow to the application's existing JWT authentication mechanism.
- Implemented the generation of the application's own Bearer JWT after successful Google authentication.
- Used the generated JWT for subsequent requests to protected application endpoints.
- Reused the existing JWT authentication workflow instead of relying directly on Google's access token for internal API authentication.

**3. Automatic User Creation**

- Implemented user creation for users authenticating through Google.
- Populated the application user's username and email using the authenticated Google account details.
- Generated a random UUID for the password field of externally authenticated users.
- Hashed the generated UUID using the application's password-hashing mechanism before storing it in the database.

**4. Security Workflow Revision**

- Revised the complete Spring Security authentication lifecycle.
- Reviewed JWT generation, extraction, validation and filter execution.
- Revised role-based endpoint authorization and authority handling.
- Reviewed resource ownership checks and authenticated-user identification.
- Understood how OAuth2 authentication connects with the existing JWT-based authorization workflow.

### Day 11 Outcome

The Task Management application now supports Google OAuth2 login alongside its existing authentication system.

Users can authenticate through their Google accounts. Following successful Google authentication, the application retrieves their account information, creates an application user when required and generates its own Bearer JWT.

The generated JWT integrates with the existing JWT authentication filter, allowing the application to continue using its established Spring Security authorization rules, RBAC and resource ownership checks.

The implementation also establishes a practical understanding of integrating an external identity provider with an application's internal authentication and authorization architecture.

Day 11 completes the OAuth2 learning and Google login integration work for the current specialization exercise.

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
- [ ] Caching and cache invalidation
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

### Current Architecture

- **Entity:** Represents the User and Task database models, including user roles.
- **Repository:** Handles database operations through Spring Data JPA.
- **Service:** Contains application logic, coordinates repository and mapper operations, and enforces task ownership.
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

---

# Next Steps

## Immediate Next Steps — T03-M04

### 1. Caching and Cache Invalidation

- Understand why caching is used in backend applications.
- Learn the Spring Cache abstraction and caching annotations.
- Understand cache keys, TTL and eviction.
- Study cache invalidation and consistency between the cache and database.
- Implement and verify a suitable caching use case in the Task Manager backend.

### 2. Asynchronous Processing

- Understand synchronous and asynchronous execution.
- Learn asynchronous processing using `@Async` and `CompletableFuture`.
- Understand `ThreadPoolTaskExecutor`, thread-pool sizing and execution behaviour.
- Study exception handling and common pitfalls in asynchronous methods.
- Implement a suitable background-processing use case.

### 3. Specialization Evidence

- Demonstrate local JWT authentication and Google OAuth2 login.
- Demonstrate RBAC and resource ownership restrictions.
- Explain how external authentication integrates with the application's internal JWT workflow.
- Demonstrate caching and asynchronous-processing features as they are completed.
- Prepare short explanations of the design choices made for each specialization topic.
- Maintain clean Git commits and update the Daily Learning Log with verifiable milestone evidence.
