# 3. Project structure

## Repository

```text
SmartFix/
├── database/smartfix_db queries.sql
├── smartfix-backend-backup-17-11-2026/
│   ├── pom.xml
│   ├── mvnw.cmd
│   ├── src/main/java/com/smartfix/
│   ├── src/main/resources/
│   └── src/test/
├── smartfix-frontend/
│   ├── root authentication pages
│   ├── admin/, student/, staff/, teacher/
│   ├── css/style.css
│   └── js/
└── documentation/
```

## Backend packages

- `entity`: persistent domain objects such as `Complaint` and `User`.
- `dto`: request and response shapes; these avoid using entity objects as every API contract.
- `repository`: database interfaces extending Spring Data repositories.
- `service`: validation, authorization decisions, status transitions, and DTO conversion.
- `controller`: HTTP routes under `/api`.
- `security`: `JwtService` and `JwtAuthenticationFilter`.
- `config`: password encoder and Spring Security filter-chain configuration.
- `exception`: `GlobalExceptionHandler`.
- `specification`: dynamic complaint filtering.

The entry point is [SmartfixBackendApplication.java](../smartfix-backend-backup-17-11-2026/src/main/java/com/smartfix/SmartfixBackendApplication.java).

## Frontend

Root pages handle landing, login, registration, and password reset. Role folders contain dashboards and role-specific pages. Shared behavior is split into:

- [config.js](../smartfix-frontend/js/config.js): base URL and storage keys.
- [api.js](../smartfix-frontend/js/api.js): generic Fetch wrapper.
- [auth.js](../smartfix-frontend/js/auth.js): session and role navigation.
- [common.js](../smartfix-frontend/js/common.js): escaping, alerts, dates, shell, and UI helpers.
- `student.js`, `staff.js`, `admin.js`, `teacher.js`: role API functions and rendering helpers.

There is no frontend package manifest or bundler in the repository; pages load scripts directly.

