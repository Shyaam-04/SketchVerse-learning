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

## T0 – Initial Setup and Learning Note

### Development Environment

- Operating System: macOS (Apple Silicon)
- Java: Eclipse Temurin 25.0.3
- Maven: 3.10.2
- Git: 2.50.1
- Code Editor: Visual Studio Code
- Database: PostgreSQL
- API Testing: Postman

### What I Completed

- Reviewed the Sketchverse internship roadmap.
- Selected T03 – Backend Engineering as my primary track.
- Installed and verified Java and Maven.
- Set up my Git repository.
- Created this README to document my learning journey.

### What I Learned

I learned how Git repositories help track changes in a project and how Maven manages Java dependencies, builds and tests. I also understood the structure of the Sketchverse internship milestones and the backend skills I need to develop.

---

# Daily Learning Progress

## Day 1 – Environment Setup

### What I Learned
- Java development environment setup.
- Git fundamentals and repository management.
- Maven dependency management and project structure.

### What I Implemented
- Set up Java and Maven.
- Configured Git/GitHub and created the project repository.

## Day 2 – Core Backend Fundamentals

### What I Learned
- Java OOP concepts and DSA fundamentals.
- SQL, relational databases and PostgreSQL.
- Tables, keys, constraints, joins and timestamps.
- HTTP, REST APIs and GET, POST, PUT, PATCH and DELETE methods.

### What I Implemented
- Practised PostgreSQL database and table creation.
- Practised SQL queries and relational database operations.

## Day 3 – Introduction to Spring Boot

### What I Learned
- Spring Framework and Spring Boot fundamentals.
- Inversion of Control (IoC) and Dependency Injection (DI).
- Spring Beans and component annotations.
- Controller-Service-Repository architecture.
- Spring Data JPA, Hibernate and PostgreSQL integration.

### What I Implemented
- Created the initial Spring Boot application structure.
- Configured Maven dependencies and PostgreSQL connectivity.

## Day 4 – Task Manager REST API

### What I Learned
- JPA entities and object-relational mapping.
- Repository, service and controller responsibilities.
- Dependency injection and REST request/response flow.
- CRUD operations and API testing with Postman.

### What I Implemented
- Built the Task entity and `TaskStatus` enum.
- Created the repository, service and controller layers.
- Implemented task creation, retrieval, updating and deletion.
- Connected the application to PostgreSQL and tested the CRUD endpoints.

## Day 5 – Validation, Exception Handling and DTO Mapping

### What I Learned
- Jakarta Bean Validation: `@NotBlank`, `@Size` and `@Valid`.
- Custom exceptions and `Optional.orElseThrow()`.
- Centralized exception handling with `@RestControllerAdvice` and `@ExceptionHandler`.
- Request DTOs, Response DTOs and API/entity separation.
- MapStruct, generated mappers and `@MappingTarget`.

### What I Implemented
- Added `TaskRequestDTO` and `TaskResponseDTO`.
- Integrated MapStruct for entity-to-DTO and DTO-to-entity mapping.
- Updated CRUD endpoints to use DTOs.
- Added request validation and custom/global exception handling.
- Returned appropriate HTTP status codes and error responses.

## Day 6 – JPA Relationships, Transactions and Fetch Optimization

### What I Learned
- Bidirectional `@OneToMany` and `@ManyToOne` relationships.
- Owning/inverse sides, `mappedBy` and `@JoinColumn`.
- Spring transaction boundaries and `@Transactional`.
- LAZY/EAGER fetching, Hibernate proxies and the Persistence Context.
- N+1 queries, `JOIN FETCH`, `@EntityGraph` and DTO projections.

### What I Implemented
- Added the User entity and User–Task relationship.
- Added user creation and task ownership functionality.
- Introduced service-level transaction boundaries.
- Configured lazy loading for the Task–User relationship.
- Evaluated fetch optimization options and retained the simpler mapping approach where it met the API requirements.

## Day 7 – Automated Testing with JUnit, Mockito and Spring Boot Test

### What I Learned

**1. Testing Layers in a Spring Boot Application**

- Difference between unit, repository, controller and integration testing.
- Understanding what each testing layer verifies and what dependencies it should use.
- Difference between isolated tests using mocks and tests that load real application components.

**2. JUnit and Mockito**

- Writing test cases using JUnit 5 and `@Test`.
- Using Mockito to mock dependencies and control their behaviour.
- Understanding `when()`, `thenReturn()`, `thenThrow()`, `verify()` and `ArgumentCaptor`.
- Testing successful execution, exception paths and invalid inputs.
- Verifying interactions between services, repositories and mappers.

**3. Repository and Entity Testing**

- Testing Spring Data JPA repositories with `@DataJpaTest`.
- Using an H2 in-memory database for isolated persistence tests.
- Verifying repository queries and entity behaviour.
- Testing entity defaults and User–Task persistence relationships.

**4. Controller Testing with MockMvc**

- Testing HTTP endpoints without starting a real server.
- Understanding how MockMvc performs requests and checks responses.
- Verifying HTTP status codes, response JSON and request validation.
- Mocking service dependencies while testing the controller layer.

**5. Integration Testing with `@SpringBootTest`**

- Understanding the purpose of full application integration tests.
- Loading the Spring application context for end-to-end request flow testing.
- Testing the interaction between controllers, services, repositories and the database.
- Verifying that data is persisted and changes remain consistent across multiple HTTP requests.
- Testing successful workflows and error scenarios.

### What I Implemented

**1. Service Layer Unit Tests**

- Created unit tests for `TaskService` using JUnit and Mockito.
- Created unit tests for `UserService`.
- Mocked repository and mapper dependencies to isolate service logic.
- Tested successful operations, duplicate-user handling, missing records and exception scenarios.
- Used interaction verification and argument capturing where appropriate.
- Verified that the TaskService test suite passed all 16 test cases.

**2. Repository and Entity Tests**

- Added repository tests for Task and User persistence.
- Tested repository retrieval and custom query behaviour.
- Added entity tests for default Task status and User task-list initialization.
- Used the H2 in-memory database to run isolated JPA tests.

**3. Controller Tests**

- Added MockMvc tests for the REST controllers.
- Verified endpoint responses, HTTP status codes and request handling.
- Tested validation and error-response behaviour at the HTTP layer.

**4. Application Integration Tests**

- Created `TaskManagerIntegrationTest` using `@SpringBootTest` and `@AutoConfigureMockMvc`.
- Configured an H2 database for the integration test environment.
- Tested the complete User–Task workflow through HTTP requests:
  - Created a user.
  - Created a task associated with that user.
  - Retrieved the user's tasks.
  - Updated the task and verified persisted changes.
  - Deleted the task and verified that it was removed.
- Tested the not-found response when requesting tasks for an unknown user.
- Verified database state across multiple requests.

**5. Test Execution and Git**

- Ran the relevant test classes and verified their results.
- Added the testing work to Git with separate commits for service tests, repository/entity tests and integration tests.

### Day 7 Outcome

The Task Manager now has automated tests across the service, repository, controller and application integration layers. The tests cover isolated business logic, database operations, HTTP behaviour and a complete User–Task workflow.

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
- [x] Basic Spring Data JPA and Hibernate
- [x] Bean Validation fundamentals
- [x] Custom exception handling
- [x] Global exception handling
- [x] DTO-based API design
- [x] MapStruct integration
- [x] JPA entity relationships
- [x] Transaction management using `@Transactional`
- [x] JPA fetch strategies and Hibernate fundamentals
- [x] N+1 query problem and optimization concepts
- [x] Service-layer unit testing using JUnit and Mockito
- [x] Repository and entity testing
- [x] Controller testing using MockMvc
- [x] Application integration testing using `@SpringBootTest`
- [x] Task Manager applied exercise with automated test coverage
- [ ] Final M03 review and evidence organization

## T03-M04: Advanced Specialization

- [ ] Spring Security fundamentals
- [ ] JWT authentication
- [ ] Role-Based Access Control (RBAC)
- [ ] OAuth 2.0 fundamentals
- [ ] Caching
- [ ] Asynchronous processing

## T03-M05: Production Readiness

- [ ] System design
- [ ] Automated testing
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

**Status:** CRUD endpoints implemented with DTO-based request and response handling using MapStruct, User–Task relationships, service-level transaction management, validation, centralized exception handling and automated tests across service, repository, controller and integration layers.

**Repository:** [Add your GitHub repository link here]

### Current Architecture

- **Entity:** Represents the Task and User database models.
- **Repository:** Handles database operations through Spring Data JPA.
- **Service:** Contains application logic and coordinates repository and mapper operations.
- **Controller:** Exposes REST endpoints and handles HTTP requests and responses.
- **DTOs:** Define the API request and response structures.
- **Mapper:** Uses MapStruct to convert between DTOs and entities.
- **Exception Handler:** Centralizes application exception handling.
- **Tests:** Verify service logic, repository behaviour, controller endpoints and complete application workflows.

### Remaining Improvements

- Pagination and sorting.
- Further review of error response consistency.
- API documentation using OpenAPI and Swagger UI (optional for the current M03 scope).
- Security using Spring Security and JWT.
- Logging and application monitoring.

The Task Manager application will serve as a practical foundation for understanding Spring Boot backend development before progressing to more advanced backend concepts and the LedgerX capstone.

---

# Next Steps

## Remaining Work – T03-M03

- Run the complete test suite using `./mvnw clean test`.
- Review test failures, assertions and edge-case coverage.
- Verify that the Task Manager works from a clean application startup.
- Review the complete implementation and be prepared to explain the architecture and testing decisions.
- Organize milestone evidence, including test results and relevant Git commits.
- Update the Daily Learning Log and finalize the M03 checklist.

*Swagger/OpenAPI documentation is being deferred; it is not a blocker for the current M03 work.*

## Next – T03-M04: Advanced Backend Specialization

**1. Spring Security Fundamentals**

- Understanding authentication and authorization.
- Learning the Spring Security filter chain.
- Understanding `SecurityContext` and `Authentication`.
- Configuring endpoint access rules.

**2. JWT Authentication**

- Understanding JWT structure: Header, Payload and Signature.
- Learning token generation, validation and expiration.
- Implementing login and authentication flows.
- Understanding stateless authentication.
- Password hashing using BCrypt.
- Implementing a JWT authentication filter.

**3. Role-Based Access Control (RBAC)**

- Understanding roles and authorities.
- Implementing role-based endpoint restrictions.
- Learning method-level security.
- Applying access restrictions to different user roles.
- Testing authorized and unauthorized requests.

**4. OAuth 2.0 Fundamentals**

- Understanding OAuth 2.0 and its purpose.
- Learning the authorization flow and its components.
- Understanding the relationship and differences between OAuth 2.0 and JWT.

**5. Additional Backend Concepts**

- Understanding caching and Spring Cache.
- Learning cache invalidation.
- Introduction to asynchronous processing.
- Understanding background tasks and event-driven processing.
