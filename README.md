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

- Spring Boot, IoC, Dependency Injection and Spring Beans.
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
- Connected the application to PostgreSQL and tested the APIs using Postman.

## Day 5 – Validation, Exception Handling and DTO Mapping

**What I Learned**

- Jakarta Bean Validation, custom exceptions and global exception handling.
- DTO-based API design and MapStruct.

**What I Implemented**

- Added request and response DTOs.
- Integrated MapStruct, validation and centralized exception handling.

## Day 6 – JPA Relationships, Transactions and Fetch Optimization

**What I Learned**

- Bidirectional entity relationships and transaction management.
- LAZY/EAGER fetching, Hibernate proxies and the N+1 problem.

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

---

## Day 8 – Spring Security, Database Authentication and BCrypt

### What I Learned

**1. Introduction to Spring Security**

- Understanding the purpose of Spring Security in backend applications.
- Understanding how Spring Security protects REST endpoints.
- Difference between authentication and authorization.
- Understanding the role of the `SecurityFilterChain` in processing incoming requests.

**2. Spring Security Configuration**

- Understanding `@Configuration` and `@EnableWebSecurity`.
- Configuring a custom `SecurityFilterChain` using `HttpSecurity`.
- Understanding `authorizeHttpRequests()` and endpoint access restrictions.
- Configuring HTTP Basic authentication using `httpBasic()`.
- Understanding the difference between form-based login and HTTP Basic authentication.

**3. CSRF Protection**

- Understanding Cross-Site Request Forgery (CSRF).
- Understanding why Spring Security enables CSRF protection by default.
- Learning how CSRF configuration affects web applications and REST APIs.
- Configuring CSRF protection for the current stateless API setup.

**4. Stateless Authentication**

- Understanding stateful and stateless authentication.
- Learning about `SessionCreationPolicy.STATELESS`.
- Understanding why HTTP Basic clients send credentials with each request.
- Understanding that stateless authentication does not rely on an HTTP session to persist the authenticated user.

**5. Database-Backed Authentication**

- Understanding the role of `UserDetailsService`.
- Learning how Spring Security retrieves user details from a database.
- Understanding `DaoAuthenticationProvider` and its role in authenticating database-backed users.
- Understanding how an `AuthenticationProvider` uses user details and a password encoder to verify credentials.

**6. Password Hashing with BCrypt**

- Understanding why storing plaintext passwords is insecure.
- Learning how BCrypt hashes passwords using a salt.
- Understanding BCrypt strength and its effect on hashing cost.
- Learning the difference between `encode()` and `matches()`.
- Understanding why BCrypt hashes of the same password can differ because of salting.
- Learning how Spring Security verifies a submitted password against the stored BCrypt hash.

### What I Implemented

**1. Custom Spring Security Configuration**

- Created `SecurityConfig.java` to define the application's security configuration.
- Configured a custom `SecurityFilterChain`.
- Restricted all incoming requests to authenticated users using `anyRequest().authenticated()`.
- Configured HTTP Basic authentication.
- Set the session creation policy to `STATELESS`.
- Disabled CSRF protection for the current stateless API configuration.

**2. Database Authentication**

- Injected `UserDetailsService` into the security configuration.
- Created a `DaoAuthenticationProvider` to support database-backed authentication.
- Configured the authentication provider to use BCrypt for password verification.

**3. BCrypt Password Hashing**

- Integrated `BCryptPasswordEncoder` into `UserService`.
- Configured BCrypt with a strength of 12.
- Updated the user registration flow to encode the submitted password before saving the user.
- Ensured the password stored in the database is hashed rather than plaintext.

**4. Registration and Authentication Flow**

The current registration and authentication flow is:

1. A user submits registration details.
2. `UserService` checks whether the email already exists.
3. The submitted password is hashed using BCrypt.
4. The user details are mapped to the User entity.
5. The user is saved in the database.
6. During HTTP Basic authentication, Spring Security retrieves the user through `UserDetailsService`.
7. `DaoAuthenticationProvider` uses the configured password encoder to verify the submitted password against the stored hash.

### Day 8 Outcome

The Task Manager backend now has a basic Spring Security configuration with HTTP Basic authentication, stateless session management and database-backed user authentication.

Password hashing using BCrypt has also been integrated into the user registration process. This establishes the foundation for implementing JWT-based authentication and more advanced authorization mechanisms.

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
- [x] Database-backed authentication using `UserDetailsService`
- [x] BCrypt password hashing
- [ ] JWT authentication and token validation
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

- [ ] Merchant onboarding
- [ ] Settlement ledger
- [ ] Order dispute operations
- [ ] Final demonstration

---

# Current Project

## Task Manager REST API

**Status:** CRUD endpoints implemented with DTO-based request and response handling using MapStruct, User–Task relationships, service-level transaction management, validation, centralized exception handling and automated tests. Basic Spring Security configuration, database-backed HTTP Basic authentication and BCrypt password hashing have also been implemented.

**Repository:** [Add your GitHub repository link here]

### Current Architecture

- **Entity:** Represents the Task and User database models.
- **Repository:** Handles database operations through Spring Data JPA.
- **Service:** Contains application logic and coordinates repository and mapper operations.
- **Controller:** Exposes REST endpoints and handles HTTP requests and responses.
- **DTOs:** Define the API request and response structures.
- **Mapper:** Uses MapStruct to convert between DTOs and entities.
- **Exception Handler:** Centralizes application exception handling.
- **Security Configuration:** Configures Spring Security, HTTP Basic authentication and stateless request handling.
- **Authentication Provider:** Uses `DaoAuthenticationProvider` and `UserDetailsService` for database-backed authentication.
- **Password Encoder:** Uses BCrypt to hash passwords before storing them.
- **Tests:** Verify service logic, repository behaviour, controller endpoints and complete application workflows.

---

# Next Steps

## Immediate Next Steps – T03-M04

### 1. Complete BCrypt Integration

- Create a centralized `PasswordEncoder` bean.
- Inject the encoder into `UserService` and the authentication provider.
- Verify password matching using `matches()`.
- Test user registration and authentication with valid and invalid passwords.

### 2. JWT Authentication

- Understand JWT structure: Header, Payload and Signature.
- Learn token generation, validation and expiration.
- Implement a login endpoint.
- Generate JWT access tokens after successful authentication.
- Create a JWT authentication filter.
- Configure stateless JWT-based authentication.

### 3. Role-Based Access Control

- Understand roles and authorities.
- Introduce `ROLE_USER` and `ROLE_ADMIN`.
- Restrict endpoints based on roles.
- Implement user-level task ownership authorization.
- Test authorized and unauthorized requests.

### 4. OAuth 2.0 Fundamentals

- Understand OAuth 2.0 architecture and authorization flows.
- Learn the Authorization Code flow.
- Understand the differences between OAuth 2.0 and JWT.

### 5. Caching and Asynchronous Processing

- Learn Spring Cache and caching annotations.
- Understand cache invalidation and consistency.
- Learn asynchronous processing using `@Async`.
- Understand background tasks and thread-pool execution.
