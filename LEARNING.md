# Project 4 — Task Management API

## Before you code (45–60 minutes)

Read Application.java, pom.xml and application.properties. Spring Boot assembles the application context using auto-configuration and dependency management. A **bean** is an object managed by Spring. The constructor of TaskController requires TaskService, which itself needs TaskRepository. This is dependency injection: the framework supplies dependencies rather than each class constructing its own.

An HTTP request has a method, URL, headers and optionally a body. GET reads; POST creates; PUT replaces; DELETE removes. REST resources use IDs and meaningful response codes. A DTO is a Java record that describes JSON structure. @RequestBody deserializes JSON; @Valid runs validation. The service is called only after request binding succeeds.

Trace one POST with a debugger:
1. TaskController.create accepts the DTO.
2. TaskService.create normalizes and coordinates the operation.
3. TaskRepository.create assigns and stores an immutable Task.
4. TaskResponse.from builds the response shape, and the controller sets 201/Location.

## Milestone 1 — Boot and request flow (45–60 min)

Run mvn test, then start the app. Investigate how tests currently fail in starter; compilation should succeed. Read controller annotations and explain @RestController, @RequestMapping and @RequestBody. Use curl or a GUI API client. Try invalid JSON; @RestControllerAdvice handles it even before your implementation is complete.

## Milestone 2 — Read and create (60–90 min)

Complete TaskService.create, list and get. Strip title and description; missing description becomes "". Use repository methods instead of managing a second collection. Return DTOs, not storage models. Translate missing ID via ApiException.notFound. Review Optional.orElseThrow and Stream.map. Run mvn -Dtest=TaskApiTest#createAndGet test.

## Milestone 3 — Update and delete (45–60 min)

Complete update/delete using repository.replace/delete. PUT must not reset or regenerate IDs. Return 404 when absent, 204 after deletion. Filter by status (null means all). Try the API walkthrough and execute the full suite.

## Milestone 4 — Testing and debugging (45–60 min)

Read TaskApiTest and explain arrange, act, assert. Distinguish MVC integration tests from pure unit tests. Use breakpoints in controller/service/repository. Try invalid status, blank title, missing status, and nonexistent ID. Add at least three tests of your own (e.g. boundaries, ordering, update preserves ID).

## Independent extensions (90–120 min)

- Add priority as an enum and a query filter, including tests.
- Implement PATCH /api/tasks/{id}/status with a documented transition rule and conflict handling.
- Introduce pagination (page and size). Explain why ordering is needed.
- Write a new pure JUnit service test without creating a Spring context.

## Completion gate

- [ ] Explain Spring's context, dependency injection and constructor injection.
- [ ] Trace a JSON request through every layer and explain HTTP 201, 200, 204, 400 and 404.
- [ ] All provided tests pass; practice one extension without copying main.
- [ ] Explain why the repository is not durable and why thread-safe individual map operations do not imply multi-step database transactions.

Reference limitations: the concurrent map guarantees individual thread-safe operations but listing is not an atomic snapshot across all concurrent updates. No persistence, login, authorization, pagination or external deployment. These are deliberate learning boundaries.

Further reading: https://docs.spring.io/spring-boot/4.0/reference/ and https://docs.spring.io/spring-framework/reference/web/webmvc.html
