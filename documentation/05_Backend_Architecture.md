# 5. Backend architecture

## Layered request path

```mermaid
flowchart LR
  C[Controller] --> D[DTO validation]
  D --> S[Service]
  S --> R[Repository]
  R --> E[JPA entity]
  E --> DB[(Database)]
  DB --> R --> S --> C
```

### Entity layer

Entities in `com.smartfix.entity` describe state that is persisted. For example, `Complaint` holds the title and status while references to `User` and `Department` become foreign keys. Entities are not automatically the same as API responses; services select DTOs or projections where appropriate.

### Repository layer

Interfaces such as `ComplaintRepository` extend Spring Data JPA. Spring creates their implementations at runtime. A method such as `findByCreatedByEmail` is parsed from its name into a query; no SQL method body is required. `JpaSpecificationExecutor` supports the optional admin filters.

### Service layer

Services are the important business boundary. `ComplaintService` creates, reads, filters, and compares complaints. `AssignmentService` checks active staff and department compatibility. `ComplaintStatusService` enforces status transitions. `FeedbackService` controls ownership, timing, and one-feedback rules. `UserService` owns registration, login support, profile updates, and account management.

### Controller layer

Controllers translate HTTP into service calls. `@RestController` enables JSON responses, `@RequestMapping` supplies a URL prefix, and annotations such as `@PostMapping`, `@PathVariable`, `@RequestParam`, and `@RequestBody` describe the request. `@Valid` activates Bean Validation on DTOs.

## Concrete trace: create complaint

1. `student/create-complaint.html` gathers form fields.
2. `StudentPage.createComplaint` in [student.js](../smartfix-frontend/js/student.js) calls `POST /api/complaints`.
3. `ComplaintController` receives a `CreateComplaintRequest` and authenticated principal.
4. `ComplaintService` resolves the creator and department, applies default `MEDIUM` and `SUBMITTED`, and saves a `Complaint`.
5. `ComplaintRepository` delegates persistence to JPA/Hibernate.
6. The controller returns the saved representation and the browser renders the result.

## Errors

`GlobalExceptionHandler` maps validation and illegal-argument failures to 400, `ResponseStatusException` to its requested status, and access denial to 403. Authentication failures are handled by Spring Security/filter logic and return 401.

