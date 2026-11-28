# 1. Project overview

## What SmartFix solves

SmartFix is a college maintenance and complaint-management system. A student reports an issue, an administrator assigns it to a suitable staff member, staff update progress, and the student gives feedback. The system replaces scattered messages with one trackable record.

The implemented roles are `STUDENT`, `STAFF`, `ADMIN`, and a partially supported `TEACHER` role. Public registration always creates a student; administrators create staff and administrator accounts.

## Main capabilities

- Registration and JWT login
- Complaint creation, filtering, public viewing, and duplicate-similarity suggestions
- Department-based staff assignment
- Complaint status history
- Feedback, reopening, and administrative closure
- Staff and user activation/deactivation
- Profile email and password changes
- Password reset email flow
- Role-specific dashboards

The public landing page describes these capabilities in [index.html](../smartfix-frontend/index.html), while the implementation is in the backend controllers and frontend JavaScript modules.

## Client-server architecture

- **Frontend:** HTML, CSS, Bootstrap, and browser JavaScript. It displays forms and calls HTTP endpoints.
- **Backend:** Spring Boot REST application. It authenticates users, validates input, applies business rules, and accesses data.
- **Database:** MySQL in normal execution; H2 is used by tests.
- **REST API:** The HTTP contract between browser and backend.

```mermaid
flowchart LR
  Browser[Browser frontend] -->|JSON HTTP + Bearer JWT| API[Spring Boot REST API]
  API --> Security[Spring Security and JWT filter]
  API --> Services[Service business rules]
  Services --> Repositories[Spring Data JPA repositories]
  Repositories --> DB[(MySQL smartfix_db)]
```

## Typical flow

1. A student registers or logs in.
2. The browser stores the returned JWT in `localStorage`.
3. The student submits a complaint with title, description, location, priority, and department.
4. An administrator reviews and assigns it to active staff in the same department.
5. Staff move it through `IN_PROGRESS` and `RESOLVED`.
6. The student submits feedback.
7. The administrator closes a satisfied complaint or reopens a dissatisfied one.

## Scope and limitations

The source confirms the above workflow. It does not prove that every feature described by the marketing page is deployed in a production environment. The backup has no complete live schema dump, no deployment configuration, and no frontend build system; the frontend is static and is normally served by Live Server.

