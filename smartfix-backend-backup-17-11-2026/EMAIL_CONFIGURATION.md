# Password reset email configuration

Set these environment variables before starting the backend:

- `SMTP_HOST`
- `SMTP_PORT` (normally `587`)
- `SMTP_USERNAME`
- `SMTP_PASSWORD` (use a provider app password rather than a personal password)
- `SMTP_FROM`
- `FRONTEND_BASE_URL` (for example, `http://localhost:5500`)
- `PASSWORD_RESET_EXPIRY_MINUTES` (optional, defaults to `15`)

The backend returns a configuration error instead of pretending that a reset email was sent when SMTP is unavailable. Reset tokens are never written to logs or stored in plaintext. For local testing, use a test SMTP account such as MailHog or a provider sandbox and set `SMTP_FROM` to a permitted sender.

Before starting with `spring.jpa.hibernate.ddl-auto=validate`, run [password-reset-token.sql](src/main/resources/password-reset-token.sql) once against the existing SmartFix database.
