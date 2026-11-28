# 13. Viva and project defense

## Short answers

**What is SmartFix?** A role-based college maintenance system that reports, assigns, tracks, resolves, and audits complaints.

**Why use DTOs?** They define safe API contracts and prevent sensitive entity fields such as password hashes from being exposed.

**What does JWT do?** It lets the stateless backend verify a signed identity on each protected request.

**Where is business logic?** In services, not in HTML pages or controllers.

**Why `ddl-auto=validate`?** The application verifies an existing schema instead of silently changing it at startup.

**How does assignment protect departments?** The service checks that the active staff member and complaint belong to the same department.

**How is a complaint audited?** Status changes create `ComplaintHistory` rows containing old/new status, actor, remarks, and time.

## Detailed discussion points

Explain the browser -> controller -> service -> repository -> entity path using a real Wi-Fi complaint. Then explain authentication (identity) separately from authorization (role and ownership). Mention that registration forces `STUDENT`, while admins create staff/admin accounts.

## Honest limitations and future scope

The repository has no production deployment definition or authoritative live schema dump. The frontend is static, and the backup contains manual SQL rather than Flyway/Liquibase migrations. Future work could add managed migrations, automated API documentation, stronger frontend build/deployment, notifications, and richer reporting—but these are future scope, not claims about the current implementation.

