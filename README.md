
git commit -m "Added Integration Testing for the whole Application using @SpringBootTest"

Is this a good commit message

It's understandable, but use a cleaner conventional commit message:

git commit -m "test: add application integration tests using SpringBootTest"

Why:

    test: clearly identifies the change type.

    add is more appropriate than Added.

    SpringBootTest is written without the @ in the message.

Use this one.
Integration testing is done too.

Good. That completes the testing layer for your Task Manager API:

    Done
     Service unit tests — JUnit + Mockito

    Done
     Repository and entity tests — JPA

    Done
     Controller tests — MockMvc

    Done
     Application integration tests — @SpringBootTest

Next: API documentation with Swagger/OpenAPI, followed by a final M03 review against the tracker.

Before moving on, make sure ./mvnw clean test passes and commit the integration tests.
1 selection
is this necessary?

No, Swagger/OpenAPI is not mandatory for completing T03-M03.

I checked your roadmap:

    T03-M03: Spring Boot, REST APIs, JPA and database relationships. Evidence: working applied exercise with test or review notes.

    T03-M05: Production readiness explicitly includes testing, documentation and deployment.

You've already completed service, repository, controller and integration tests. That gives you strong M03 evidence.

My recommendation: Skip Swagger for now. Move to the remaining M03 evidence and review. We can add API documentation during M05, where it directly aligns with the roadmap.
Pasted text(5).txtDocument
ok. Ig this is enough for today. Now its time to draft the readme file for day 7. Modify the contents in this. Preserve the remaining contents, but cut out the length of all the days except day 7. Just give a gist of all other days. Just the subheadings of what we have done in clear and simple terms. Dont need the explanation. Just what we learnt on that day and what we implemented in TaskManagement system. But clearly explain DAy 7. Also update the checklist and the next steps!
Worked for 12s
for p in ["/mnt/data/Pasted text(5).txt","/mnt/data/Pasted text(4).txt"]:
    print("\n---",p,"---")
    with open(p, encoding="utf-8") as f:
        print(f.read()[:30000])

tication flows.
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

### Learning Discipline

- Maintain clean Git commits for every meaningful implementation.
- Update the Daily Learning Log consistently.
- Maintain verifiable milestone evidence for T03-M01 through T03-M06.
- Document implementation decisions and important debugging lessons.
- Ensure that every implemented feature can be explained and defended during a technical review.

--- /mnt/data/Pasted text(4).txt ---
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

### What I Completed

- Set up the Java development environment.
- Installed and verified Maven.
- Configured Git and GitHub.
- Reviewed the internship roadmap and milestones.

### What I Learned

- Git fundamentals and repository management.
- Maven dependency management and project structure.
- Java development environment setup.

## Day 2 – Core Backend Fundamentals

### What I Learned

- Object-Oriented Programming concepts in Java.
- Data Structures and Algorithms fundamentals.
- SQL commands and relational database concepts.
- PostgreSQL database and table creation.
- Primary keys, foreign keys and database constraints.
- Joins and timestamps.
- HTTP fundamentals and REST API concepts.
- HTTP methods: GET, POST, PUT, PATCH and DELETE.

## Day 3 – Introduction to Spring Boot

### What I Learned

- Introduction to the Spring Framework and Spring Boot.
- Inversion of Control (IoC) and Dependency Injection (DI).
- Spring Boot project structure and Maven dependencies.
- Introduction to Spring Beans and component annotations.
- Controller-Service-Repository architecture.
- Introduction to Spring Data JPA and Hibernate.
- Connecting Spring Boot applications to PostgreSQL.

## Day 4 – Task Manager REST API

### Project Overview

Built a basic Task Manager REST API using Java, Spring Boot, Spring Data JPA and PostgreSQL to apply the backend concepts learned so far.

### Technology Used

- Java 25
- Spring Boot 4.2.0
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Postman

### What I Implemented

**1. Entity Layer**

- Created the Task entity using JPA annotations.
- Configured primary key generation using `@Id` and `@GeneratedValue`.
- Used an enum (`TaskStatus`) to represent task states: PENDING, IN_PROGRESS and COMPLETED.
- Implemented automatic creation and update timestamps using Hibernate annotations.
- Used Lombok for boilerplate code reduction.

**2. Repository Layer**

- Created TaskRepository by extending `JpaRepository`.
- Used built-in methods such as `findAll()`, `findById()`, `save()` and `deleteById()`.

**3. Service Layer**

- Implemented business logic for creating, retrieving, updating and deleting tasks.
- Connected the service layer to the repository.

**4. Controller Layer**

- Implemented REST endpoints using Spring Web annotations.
- Used `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable` and `@RequestBody`.

**5. Database Integration**

- Connected Spring Boot to PostgreSQL.
- Used Hibernate schema generation to create the database table.
- Verified task persistence in PostgreSQL.

**6. API Testing**

- Tested all four CRUD operations using Postman.
- Verified that task creation, retrieval, updating and deletion work correctly.

### Implemented API Endpoints

| Method | Endpoint | Functionality |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Retrieve all tasks |
| GET | `/api/tasks/{taskId}` | Retrieve a task by ID |
| PUT | `/api/tasks/{taskId}` | Update an existing task |
| DELETE | `/api/tasks/{taskId}` | Delete a task |

### What I Learned

- How a Spring Boot application handles HTTP requests.
- How responsibilities are separated across Controller, Service and Repository layers.
- How Spring Data JPA interacts with PostgreSQL.
- How Hibernate maps Java entities to database tables.
- How dependency injection connects application components.
- How REST APIs exchange JSON data through HTTP requests and responses.
- How to test API endpoints using Postman.

## Day 5 – Bean Validation, Exception Handling and DTO Mapping

### What I Learned

**1. Java Bean Validation**

- Introduction to Jakarta Bean Validation.
- Difference between manual validation and annotation-based validation.
- Understanding `@NotBlank` and `@Size`.
- Using `@Valid` in controller request bodies.
- Understanding how validation happens before the request reaches the service layer.
- Difference between Java Bean and Bean Validation.

**2. Custom Exceptions**

- Understanding why application-specific exceptions are useful.
- Creating custom exceptions such as `TaskNotFoundException` and `InvalidTaskInputException`.
- Using `Optional` and `orElseThrow()` to handle missing database records.
- Understanding how custom exceptions can represent application-level errors.

**3. Global Exception Handling**

- Introduction to centralized exception handling in Spring Boot.
- Understanding `@RestControllerAdvice` and `@ExceptionHandler`.
- Handling `MethodArgumentNotValidException`.
- Returning meaningful validation error messages.
- Mapping application exceptions to appropriate HTTP status codes.
- Understanding why exception handling should not be duplicated across controllers.

**4. Data Transfer Objects (DTOs)**

- Understanding the purpose of Data Transfer Objects.
- Difference between JPA entities and DTOs.
- Why directly exposing database entities through REST APIs is not a good design practice.
- Difference between Request DTOs and Response DTOs.
- Moving request validation responsibilities into the Request DTO.
- Separating the API request/response structure from the database entity.

**5. MapStruct – DTO Mapping**

- Introduction to MapStruct and automated object mapping.
- Understanding how MapStruct generates mapper implementations during compilation.
- Using `@Mapper(componentModel = "spring")`.
- Understanding Spring dependency injection for generated mapper components.
- Mapping Request DTOs to entities.
- Mapping entities to Response DTOs.
- Understanding `@MappingTarget` for updating existing entities.
- Understanding the difference between creating a new entity and updating an existing entity.
- Inspecting generated mapper implementations.

### What I Implemented

**1. Request DTO**

- Created `TaskRequestDTO.java`.
- Added `title`, `description` and `status` fields.
- Applied `@NotBlank` and `@Size` validation constraints.
- Used the existing `TaskStatus` enum instead of representing status as a String.

**2. Response DTO**

- Created `TaskResponseDTO.java`.
- Added `id`, `title`, `description`, `status`, `createdAt` and `updatedAt`.
- Used appropriate Java data types for each field.
- Separated response data from the JPA entity.

**3. MapStruct Integration**

- Added MapStruct to the Maven project.
- Created the `TaskMapper` interface.
- Configured MapStruct using `componentModel = "spring"`.
- Injected the generated mapper implementation into the service layer.
- Used generated mapping methods instead of manually writing repetitive conversion logic.

**4. Updated GET Endpoints**

- Updated GET by ID to return `TaskResponseDTO` instead of the Task entity.
- Updated GET all to return a list of `TaskResponseDTO` objects.
- Used MapStruct to convert individual entities into Response DTOs.
- Learned how Java Streams can simplify collection mapping using `stream()`, `map()` and `toList()`.

**5. Updated POST Endpoint**

- Changed the request body from Task entity to `TaskRequestDTO`.
- Applied `@Valid` to validate incoming requests.
- Used MapStruct to convert the Request DTO into a Task entity.
- Saved the entity using the repository.
- Converted the saved entity into `TaskResponseDTO`.
- Maintained HTTP `201 Created` for successful task creation.

**6. Updated PUT Endpoint**

- Changed the request body to `TaskRequestDTO`.
- Used `@MappingTarget` to update an existing Task entity.
- Retrieved the existing task using its ID before updating.
- Used MapStruct to update the entity without creating a replacement object.
- Saved the updated entity and returned `TaskResponseDTO`.
- Handled null status values using the default `PENDING` status.
- Maintained HTTP `200 OK` for successful updates.

**7. Exception Handling and Validation**

- Implemented custom exceptions for application errors.
- Used a GlobalExceptionHandler for centralized exception handling.
- Integrated Bean Validation with the request DTOs.
- Handled invalid input and missing task records with appropriate error responses.

### What I Learned

- Why API contracts should be separated from database entities.
- How DTOs improve separation of responsibilities.
- How MapStruct generates implementation classes automatically.
- How Spring manages generated mapper components through dependency injection.
- How `@MappingTarget` modifies an existing object.
- Why server-managed fields such as IDs and creation timestamps should not be controlled by clients.
- How Bean Validation reduces repetitive manual validation.
- How global exception handling improves consistency in REST APIs.
- How to return appropriate HTTP status codes for successful operations and errors.

## Day 6 – JPA Relationships, Transactions and Fetch Optimization

### What I Learned

**1. JPA Entity Relationships**

- Understanding bidirectional relationships using `@OneToMany` and `@ManyToOne`.
- Understanding owning and inverse sides of a relationship.
- Understanding how `mappedBy` works.
- Understanding foreign-key mapping using `@JoinColumn`.
- Learning the importance of maintaining relationships between Java entities and database tables.

**2. Transaction Management**

- Understanding what database transactions are and why they are needed.
- Learning how `@Transactional` works in Spring.
- Understanding transaction proxies and how Spring manages transaction boundaries.
- Learning the difference between `REQUIRED` and `REQUIRES_NEW` propagation.
- Understanding rollback behaviour for unchecked and checked exceptions.
- Learning about the self-invocation problem with transactional methods.
- Understanding when service-level transaction boundaries are necessary.

**3. JPA Fetch Strategies and Hibernate**

- Understanding LAZY and EAGER fetching and their default behaviour.
- Learning how Hibernate uses proxies and persistent collection wrappers for lazy loading.
- Understanding lazy initialization and `LazyInitializationException`.
- Understanding how Hibernate's Persistence Context reuses already-loaded entities.
- Learning how accessing relationships can trigger additional SQL queries.

**4. Query Optimization**

- Understanding the N+1 query problem and how it affects performance.
- Learning how `JOIN FETCH` retrieves associated entities together.
- Introduction to `@EntityGraph` and how it controls relationship fetching for specific repository operations.
- Understanding DTO Projection and how it retrieves only the required fields.
- Learning when each approach is useful and why fetch strategies should be chosen according to API requirements.

### What I Implemented

**1. User–Task Relationship**

- Implemented a bidirectional relationship between User and Task.
- Used `@OneToMany` in the User entity and `@ManyToOne` in the Task entity.
- Configured the foreign-key relationship using `@JoinColumn`.
- Used `mappedBy` to identify the owning side of the relationship.

**2. Transaction Management**

- Introduced service-level `@Transactional` boundaries for operations that require transactional consistency.
- Applied transaction management to task creation, updating and deletion, and user creation.
- Understood the importance of atomicity when multiple database operations form one business operation.

**3. Fetch Strategy**

- Changed the `Task.user` relationship to `FetchType.LAZY`.
- Understood how Hibernate delays retrieving associated entities until required.
- Analysed how our existing `TaskResponseDTO` only needs the associated `userId`, rather than the complete User information.

**4. Evaluated Query Optimization**

- Studied `JOIN FETCH`, `@EntityGraph` and DTO Projection.
- Decided not to introduce EntityGraph or DTO Projection into the current `getAllTasks()` implementation because the existing MapStruct mapping already fulfils the response requirements.
- Retained the existing entity-to-DTO mapping approach instead of introducing unnecessary complexity.

### What I Learned

- How Spring manages database transactions.
- Why transaction boundaries belong around business operations.
- How LAZY fetching helps avoid unnecessary entity loading.
- How accessing relationships can generate additional SQL queries.
- Why the N+1 problem occurs and how it can be addressed.
- How JOIN FETCH, EntityGraph and DTO Projection differ.
- Why query optimization should be based on actual application requirements rather than blindly applying every available technique.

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
- [ ] Automated testing
- [ ] API documentation
- [ ] Complete applied exercise with comprehensive test evidence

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

**Status:** CRUD endpoints implemented with DTO-based request and response handling using MapStruct, User–Task relationships and service-level transaction management.

**Repository:** [Add your GitHub repository link here]

### Current Architecture

- **Entity:** Represents the Task and User database models.
- **Repository:** Handles PostgreSQL operations through Spring Data JPA.
- **Service:** Contains application logic and coordinates repository and mapper operations.
- **Controller:** Exposes REST endpoints and handles HTTP requests and responses.
- **DTOs:** Define the API request and response structures.
- **Mapper:** Uses MapStruct to convert between DTOs and entities.
- **Exception Handler:** Centralizes application exception handling.

### Remaining Improvements

- Constructor-based dependency injection.
- Automated testing using JUnit and Mockito.
- Integration testing using Spring Boot Test.
- API documentation using OpenAPI and Swagger UI.
- Pagination and sorting.
- Improved error response structure.
- Security using Spring Security and JWT.
- Logging and application monitoring.

The Task Manager application will serve as a practical foundation for understanding Spring Boot backend development before progressing to more advanced backend concepts and the LedgerX capstone.

---

# Next Steps

## Remaining Work – T03-M03

- Complete automated testing using JUnit and Mockito.
- Learn service-layer unit testing and repository testing.
- Understand controller testing using MockMvc.
- Implement integration tests using `@SpringBootTest`.
- Test validation failures, exception handling and important edge cases.
- Document REST APIs using OpenAPI and Swagger UI.
- Complete Postman testing and maintain verifiable milestone evidence.
- Review the complete Task Manager implementation and its architecture.

## Next Week – T03-M04: Advanced Backend Specialization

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

### Learning Discipline

- Maintain clean Git commits for every meaningful implementation.
- Update the Daily Learning Log consistently.
- Maintain verifiable milestone evidence for T03-M01 through T03-M06.
- Document implementation decisions and important debugging lessons.
- Ensure that every implemented feature can be explained and defended during a technical review.

from pathlib import Path

content = r"""# Sketchverse Interns 2027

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