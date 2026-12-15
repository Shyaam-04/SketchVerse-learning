# Sketchverse Interns 2027

## Track

**T03 – Backend Engineering**

## Learning Goal

My primary goal is to develop strong backend engineering skills, particularly in Java and Spring Boot. I want to understand how production-grade backend systems are designed, developed, secured and maintained.

I aim to gain practical experience with REST APIs, PostgreSQL, JPA, authentication, authorization, transaction management, testing and backend system design.

## Technology Stack

- Java
- Spring Boot
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- React
- Python / FastAPI
- Git / GitHub
- Postman

---

# Daily Learning Progress

## Day 1 – Environment Setup

**What I Learned**

- Java development environment, Git fundamentals and Maven basics.

**What I Implemented**

- Set up Java, Maven and Git/GitHub.
- Created the project repository and initial README.

## Day 2 – Core Backend Fundamentals

**What I Learned**

- Java OOP and DSA fundamentals.
- SQL, relational databases, PostgreSQL and HTTP/REST fundamentals.

**What I Implemented**

- Practised PostgreSQL database creation, table creation and SQL queries.

## Day 3 – Introduction to Spring Boot

**What I Learned**

- Spring Boot, IoC and Dependency Injection.
- Controller-Service-Repository architecture.
- Spring Data JPA and Hibernate.

**What I Implemented**

- Created the initial Spring Boot application.
- Configured Maven dependencies and PostgreSQL connectivity.

## Day 4 – Task Manager REST API

**What I Learned**

- JPA entities, repositories, services and controllers.
- CRUD operations and REST request/response flow.

**What I Implemented**

- Built the Task entity and CRUD endpoints.
- Connected the application to PostgreSQL and tested APIs using Postman.

## Day 5 – Validation, Exception Handling and DTO Mapping

**What I Learned**

- Jakarta Bean Validation and custom exceptions.
- Global exception handling.
- DTO-based API design and MapStruct.

**What I Implemented**

- Added request and response DTOs.
- Integrated MapStruct, validation and centralized exception handling.

## Day 6 – JPA Relationships, Transactions and Fetch Optimization

**What I Learned**

- Bidirectional entity relationships and transaction management.
- LAZY/EAGER fetching and Hibernate proxies.
- N+1 query problem and fetch optimization concepts.

**What I Implemented**

- Added the User entity and User–Task relationship.
- Introduced service-level transactions and configured lazy loading.

## Day 7 – Automated Testing

**What I Learned**

- Unit, repository, controller and integration testing.
- JUnit 5, Mockito, MockMvc, `@DataJpaTest` and `@SpringBootTest`.

**What I Implemented**

- Added tests for TaskService and UserService.
- Added repository, entity, controller and application integration tests.
- Tested the complete User–Task workflow.

## Day 8 – Spring Security, Database Authentication and BCrypt

### What I Learned

- Introduction to Spring Security and its role in securing REST APIs.
- Difference between authentication and authorization.
- SecurityFilterChain and custom security configuration.
- HTTP Basic authentication and form-based login.
- CSRF protection and stateless session management.
- Database-backed authentication using UserDetailsService.
- DaoAuthenticationProvider and AuthenticationProvider.
- Password hashing using BCrypt, including salting, encoding and password matching.

### What I Implemented

- Created SecurityConfig.java with a custom SecurityFilterChain.
- Configured HTTP Basic authentication and stateless session management.
- Implemented database-backed authentication using UserDetailsService and DaoAuthenticationProvider.
- Integrated BCryptPasswordEncoder with strength 12 for password hashing.
- Updated user registration to store hashed passwords instead of plaintext passwords.
- Centralized password encoding by defining a PasswordEncoder bean in SecurityConfig.
- Injected the PasswordEncoder into UserService and configured the authentication provider to use the same bean.

### Day 8 Outcome

The Task Manager backend now supports basic Spring Security configuration with HTTP Basic authentication and database-backed user authentication.

Password hashing has been centralized using a Spring-managed PasswordEncoder bean, ensuring consistent password encoding during registration and verification during authentication.

---

## Day 9 – JWT Authentication and Token Validation

### What I Learned

**1. Introduction to JWT Authentication**

- Understanding JSON Web Tokens (JWT) and their purpose in stateless authentication.
- Understanding how JWT-based authentication differs from HTTP Basic authentication.
- Learning how JWT allows the server to authenticate requests without relying on an HTTP session.

**2. JWT Structure and Token Handling**

- Understanding the components of a JWT.
- Learning how the server extracts the token supplied by the client.
- Understanding how the username can be extracted from the token.
- Understanding the importance of validating a token before trusting its claims.

**3. JWT Validation**

- Understanding how the server validates an incoming JWT.
- Learning how token validation helps ensure that the request is associated with a valid authenticated user.
- Understanding the importance of rejecting invalid tokens instead of trusting the username directly.

**4. JWT Authentication Filter**

- Understanding the purpose of a custom JWT filter.
- Learning how the filter intercepts incoming HTTP requests.
- Understanding how the filter extracts the JWT and retrieves the username.
- Understanding how the filter validates the token before proceeding with authentication.

**5. Security Filter Chain Integration**

- Understanding how custom filters are integrated into Spring Security's SecurityFilterChain.
- Learning how the JWT filter participates in the request authentication lifecycle.
- Understanding why JWT validation must happen before protected endpoints are accessed.

### What I Implemented

**1. JWT Filter Implementation**

- Implemented a custom JWT authentication filter in the Task Manager backend.
- Configured the filter to extract the JWT supplied by the client.
- Implemented username extraction from the received token.
- Added token validation to verify the JWT before proceeding with authentication.

**2. Security Filter Chain Integration**

- Integrated the custom JWT filter into the Spring Security filter chain.
- Configured the filter to process incoming requests as part of the security lifecycle.
- Established the JWT validation flow before requests reach protected endpoints.

**3. JWT Request Authentication Flow**

The current JWT validation flow is:

1. The client sends an HTTP request containing a JWT.
2. The JWT filter intercepts the incoming request.
3. The filter extracts the token supplied by the client.
4. The username is extracted from the token.
5. The token is validated.
6. The validated token is used as the basis for the authentication process within Spring Security.
7. The request continues through the security filter chain.

### Day 9 Outcome

The Task Manager backend now has a custom JWT filter integrated into the Spring Security filter chain.

The filter extracts the JWT from incoming requests, retrieves the username and validates the token before allowing the request to proceed through the authentication process.

This establishes the foundation for stateless JWT-based authentication and further authorization mechanisms such as Role-Based Access Control (RBAC).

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
- [ ] Complete JWT authentication flow and verification testing
- [ ] Role-Based Access Control (RBAC)
- [ ] User-level resource authorization
- [ ] OAuth 2.0 fundamentals
- [ ] Caching and cache invalidation
- [ ] Asynchronous processing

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

**Status:** CRUD endpoints implemented with DTO-based request and response handling using MapStruct, User–Task relationships, service-level transaction management, validation, centralized exception handling and automated tests. Basic Spring Security configuration, database-backed HTTP Basic authentication and centralized BCrypt password hashing have also been implemented. A custom JWT filter has been integrated into the SecurityFilterChain to extract usernames and validate incoming tokens.

**Repository:** [Add your GitHub repository link here]

### Current Architecture

- **Entity:** Represents the Task and User database models.
- **Repository:** Handles database operations through Spring Data JPA.
- **Service:** Contains application logic and coordinates repository and mapper operations.
- **Controller:** Exposes REST endpoints and handles HTTP requests and responses.
- **DTOs:** Define the API request and response structures.
- **Mapper:** Uses MapStruct to convert between DTOs and entities.
- **Exception Handler:** Centralizes application exception handling.
- **Security Configuration:** Configures Spring Security, HTTP Basic authentication, stateless request handling and the security filter chain.
- **Authentication Provider:** Uses DaoAuthenticationProvider and UserDetailsService for database-backed authentication.
- **Password Encoder:** Uses a centralized BCrypt-backed PasswordEncoder bean to hash passwords before storing them.
- **JWT Filter:** Extracts the incoming JWT, retrieves the username and validates the token before proceeding through the security chain.
- **Tests:** Verify service logic, repository behaviour, controller endpoints and complete application workflows.

---

# Next Steps

## Immediate Next Steps – T03-M04

### 1. Complete JWT Authentication

- Complete and verify the end-to-end JWT authentication flow.
- Test valid, invalid, expired and missing tokens.
- Verify that unauthenticated requests cannot access protected endpoints.
- Understand how the SecurityContext stores the authenticated user.

### 2. Role-Based Access Control (RBAC)

- Understand the difference between roles and authorities.
- Introduce ROLE_USER and ROLE_ADMIN.
- Restrict endpoints based on roles.
- Implement user-level task ownership authorization.
- Test authorized and unauthorized requests.

### 3. OAuth 2.0 Fundamentals

- Understand OAuth 2.0 architecture and authorization flows.
- Learn the Authorization Code flow.
- Understand the differences between OAuth 2.0 and JWT.

### 4. Caching and Asynchronous Processing

- Learn Spring Cache and caching annotations.
- Understand cache invalidation and consistency.
- Learn asynchronous processing using @Async.
- Understand background tasks and thread-pool execution.
