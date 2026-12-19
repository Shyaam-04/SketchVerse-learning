# Sketchverse Interns 2027

## Track
**T03 – Backend Engineering**

## Learning Goal
Understand asynchronous processing in Spring Boot and implement background event handling to improve API responsiveness. Learn thread-pool management and transaction-aware event handling.

## Technology Stack
- Java
- Spring Boot 4.x
- Spring Data JPA
- PostgreSQL
- Spring Async (`@Async`)
- `ThreadPoolTaskExecutor`
- Spring Application Events
- Spring Transaction Management

---

## Daily Learning Log

### Day 13 – Asynchronous Processing and Transactional Event Handling

**Date:** 19 December 2026

### 1. Topics Covered

- Synchronous vs asynchronous processing.
- Asynchronous execution using Spring Boot's `@Async`.
- Background execution using separate threads.
- Thread-pool configuration and behaviour.
- `ThreadPoolTaskExecutor` and its configuration parameters.
- Spring application events and asynchronous event handlers.
- `@TransactionalEventListener`.
- Transaction phases and transaction-aware event handling.
- Understanding the importance of executing event listeners after successful transaction completion.

### 2. Practical Implementation

Implemented asynchronous notification functionality in the existing Task Management Backend application.

**Feature:** Asynchronous notification after task creation.

- Integrated asynchronous notification functionality into the task creation operation.
- Implemented an asynchronous event handler to process notifications independently of the HTTP request.
- Simulated notification processing with a 3-second delay.
- Configured a custom thread pool using `ThreadPoolTaskExecutor`.
- Configured core pool size, maximum pool size, queue capacity and custom thread naming.
- Implemented `@TransactionalEventListener` for the same task notification scenario.
- Studied the theoretical concepts behind transactional event listeners and their relationship with database transaction completion.

### 3. Thread Pool Configuration

Created a separate `AsyncConfig` configuration class.

**Configuration details:**

| Parameter | Configured Value | Purpose |
|---|---:|---|
| Core pool size | 5 | Core worker threads |
| Maximum pool size | 10 | Maximum worker threads |
| Queue capacity | 25 | Maximum queued tasks |
| Thread name prefix | `AsyncThread-` | Identifies background worker threads |

**Key learning:**

- Thread pools manage background tasks using reusable worker threads.
- Tasks are submitted to the executor for execution.
- Tasks wait in the queue when core worker threads are occupied.
- The pool can grow beyond its core size when the queue becomes full, up to its configured maximum.
- Additional tasks are subject to the executor's rejection policy when both the maximum thread count and queue capacity are exhausted.

### 4. Synchronous vs Asynchronous Execution – Comparison

Tested the task creation operation with and without asynchronous execution.

| Metric | With `@Async` | Without `@Async` |
|---|---:|---:|
| API Response Time | **0.26 seconds** | **3.28 seconds** |
| Executing Thread | `AsyncThread-1` | `http-nio-8081-exec-2` |

**Observation:**

- With asynchronous execution, the API returned without waiting for the 3-second notification operation.
- Without asynchronous execution, the HTTP request thread remained occupied until the notification operation completed.
- The experiment demonstrated how background execution can reduce API response latency when handling independent operations.

### 5. Key Learnings

- Asynchronous execution allows independent operations to run without blocking the original request.
- `@Async` enables background method execution through Spring's asynchronous execution support.
- Thread pools help manage background execution using a controlled set of worker threads.
- `ThreadPoolTaskExecutor` provides configuration for core threads, maximum threads and queue capacity.
- Spring application events help decouple event publishers from event listeners.
- `@TransactionalEventListener` allows event listeners to execute at specific transaction phases.
- `AFTER_COMMIT` ensures that the listener executes after the publishing transaction successfully commits.

---

## Internship Progress

### T03-M04 – Advanced Backend Specialization

**Progress made today:**
- [x] Studied synchronous and asynchronous processing.
- [x] Implemented asynchronous execution using `@Async`.
- [x] Implemented asynchronous event handling.
- [x] Configured a custom thread pool using `ThreadPoolTaskExecutor`.
- [x] Compared synchronous and asynchronous API response times.
- [x] Implemented `@TransactionalEventListener`.
- [x] Studied transaction-aware event handling theoretically.

---

## Capstone Connection – LedgerX

The concepts learned today are relevant to LedgerX's reliable event-processing architecture.

- Asynchronous execution provides a foundation for processing independent background operations.
- Thread-pool management helps control background task execution.
- Event-driven processing helps decouple business operations from subsequent actions.
- Transaction-aware event handling introduces the importance of executing events in relation to database transaction completion.

These concepts will be useful when implementing LedgerX's transactional outbox and reliable background processing.

---

## Evidence

**Task Management Backend – Day 13**

- Asynchronous task notification implementation.
- Custom thread-pool configuration.
- Synchronous vs asynchronous execution comparison.
- `@TransactionalEventListener` implementation.

**Performance observation:**
- Asynchronous response: 0.26 seconds.
- Synchronous response: 3.28 seconds.

---

## Next Steps

Continue learning advanced asynchronous processing concepts, including `CompletableFuture`, asynchronous exception handling, thread-pool saturation and rejection policies.