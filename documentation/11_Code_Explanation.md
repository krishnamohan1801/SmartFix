# 11. Code explanation

## Dependency injection

Spring creates objects and supplies constructor parameters. For example, controllers receive services and services receive repositories. This is constructor injection: a class states what it needs instead of constructing database objects itself. It is easier to test and makes dependencies visible.

## Entity to DTO boundary

`User` contains a password hash, so returning it directly would be unsafe. `LoginResponse` and `ProfileResponse` expose the fields the browser needs. Request DTOs such as `CreateComplaintRequest` constrain incoming data before service logic runs.

## Repository-derived queries

Interfaces such as `UserRepository` and `ComplaintRepository` use Spring Data method names. `findByEmailIgnoreCase`, `existsByEmailIgnoreCase`, creator/status lookups, and assignment lookups become generated queries. `ComplaintSpecification` combines optional admin filters without concatenating SQL strings.

## Service reasoning

- `UserService`: identity, BCrypt checks, profile changes, account rules.
- `ComplaintService`: complaint creation, visibility, filtering, duplicate similarity.
- `AssignmentService`: staff/department checks and assignment records.
- `ComplaintStatusService`: legal transitions and history.
- `FeedbackService`: ownership, resolution timing, rating, reopening support.
- `PasswordResetService`: rate limiting, hashed tokens, expiry, email.

## Java concepts visible in the code

- `Optional` represents a repository lookup that may have no row; services turn absence into a clear error.
- Collections hold complaint lists, counts, and history rows.
- Streams/lambdas are used for mapping and filtering response data.
- Exceptions allow the global handler to produce consistent HTTP errors.
- JPA annotations describe object-relational relationships.

## How to study a method

Start at a frontend call, find its controller route, then follow the service call, repository method, entity fields, and response DTO. For example, follow `StudentPage.createComplaint` -> `ComplaintController` -> `ComplaintService` -> `ComplaintRepository` -> `Complaint`. This is more useful than reading classes in isolation.

