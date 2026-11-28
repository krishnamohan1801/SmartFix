# 4. Database design

## Important distinction

The application starts with `spring.jpa.hibernate.ddl-auto=validate`, so it expects the database schema to already exist. The supplied [SQL file](../database/smartfix_db queries.sql) is a mixture of initial DDL, sample data, diagnostics, and later experiments. The entity mappings and migration scripts are the strongest application evidence; the SQL file is not proof of the current production schema.

## Entity/table map

| Entity/table | Important columns | Relationships |
|---|---|---|
| `Department` / `departments` | `id`, `name`, `description`, `active` | One department has users and complaints |
| `User` / `users` | `id`, `name`, `email`, `password`, `role`, `department`, `active`, timestamps | Many users may belong to one department |
| `Complaint` / `complaints` | `title`, `description`, `location`, `priority`, `status`, creator, department, timestamps | Many complaints belong to a user and department |
| `Assignment` / `assignments` | complaint, staff, assigning admin, `assignedAt` | Many assignment records reference users and complaints |
| `ComplaintHistory` / `complaint_history` | old/new status, actor, remarks, timestamp | Many history rows per complaint |
| `Feedback` / `feedback` | complaint, user, rating, comment, satisfaction, timestamp | One feedback record per complaint in the entity mapping |
| `PasswordResetToken` / `password_reset_tokens` | user, hashed token, expiry, used time | Many reset tokens can belong to a user |

```mermaid
erDiagram
  DEPARTMENT ||--o{ USER : contains
  DEPARTMENT ||--o{ COMPLAINT : classifies
  USER ||--o{ COMPLAINT : creates
  COMPLAINT ||--o{ ASSIGNMENT : receives
  USER ||--o{ ASSIGNMENT : participates
  COMPLAINT ||--o{ COMPLAINT_HISTORY : records
  USER ||--o{ COMPLAINT_HISTORY : changes
  COMPLAINT ||--o| FEEDBACK : receives
  USER ||--o{ FEEDBACK : submits
  USER ||--o{ PASSWORD_RESET_TOKEN : owns
```

## JPA mapping concepts

`@Entity` tells JPA that a class represents a database row. `@Table` selects the table name. `@Id` identifies the primary key and `@GeneratedValue` lets the database generate IDs. `@ManyToOne` and `@JoinColumn` model foreign keys such as `complaints.department_id`. `@Enumerated` stores enum values such as roles/statuses. `@JsonIgnore` on `User.password` prevents a hashed password from being serialized.

## Schema gaps to verify

The entity includes `User.passwordChangedAt`, `Feedback.satisfied`, and password-reset columns. The repository includes manual scripts such as `add-user-password-changed-at.sql` and `password-reset-token.sql`. Run those scripts against the actual database, or compare the live `SHOW CREATE TABLE` output, before relying on `ddl-auto=validate`.

