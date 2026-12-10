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
- [ ] JPA entity relationships
- [ ] Complete applied exercise with validation and test evidence

## T03-M04: Advanced Specialization
- [ ] OAuth
- [ ] JWT authentication
- [ ] Role-Based Access Control (RBAC)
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

**Status:** Basic CRUD implementation completed.

**Repository:** [Add your GitHub repository link here]

### Remaining Improvements

- Exception handling and meaningful HTTP error responses.
- Request validation using Jakarta Validation.
- Appropriate HTTP status codes and ResponseEntity.
- DTOs for request and response handling.
- Constructor-based dependency injection.
- Automated testing.
- API documentation.

The Task Manager application will serve as a practical foundation for understanding Spring Boot backend development before progressing to more advanced backend concepts and the LedgerX capstone.

---

# Next Steps

- Complete exception handling and request validation.
- Improve API response structures and HTTP status codes.
- Understand DTOs and their role in API design.
- Learn JPA entity relationships and transaction management.
- Practise automated testing using Spring Boot testing tools.
- Continue maintaining clean Git commits, daily learning logs and milestone evidence.
