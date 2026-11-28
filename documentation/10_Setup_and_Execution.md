# 10. Setup and execution on Windows

## Prerequisites

Install Java 17, MySQL, and VS Code. Verify Java with:

```powershell
java -version
```

The repository includes Maven Wrapper scripts, so use `mvnw.cmd` from the backend directory rather than relying on a global Maven installation.

## Database

Create the `smartfix_db` database and apply the verified schema needed by the entities. The supplied [SQL file](../database/smartfix_db queries.sql) contains starter DDL and sample data but also contains destructive/diagnostic statements; review it before running. Apply the password-reset migration when using reset functionality and `ddl-auto=validate`.

## Environment variables

Set safe local values (never commit them):

```text
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/smartfix_db
SPRING_DATASOURCE_USERNAME=<database-user>
SPRING_DATASOURCE_PASSWORD=<database-password>
APP_JWT_SECRET=<long-random-secret>
SMTP_HOST=<smtp-host>
SMTP_PORT=587
SMTP_USERNAME=<smtp-user>
SMTP_PASSWORD=<smtp-app-password>
SMTP_FROM=<permitted-sender>
FRONTEND_BASE_URL=http://localhost:5500
PASSWORD_RESET_EXPIRY_MINUTES=15
```

The backend reads these names from [application.properties](../smartfix-backend-backup-17-11-2026/src/main/resources/application.properties). SMTP is required for real password reset emails; a local test SMTP service can be used.

## Start backend

```powershell
Set-Location 'E:\@IIPS DAVV\sem 7\SmartFix\smartfix-backend-backup-17-11-2026'
.\mvnw.cmd spring-boot:run
```

The default server URL is `http://localhost:8080`.

## Start frontend

Open `smartfix-frontend` in VS Code and use Live Server, or serve it with another local static HTTP server. The configured frontend API URL is `http://localhost:8080`; change [config.js](../smartfix-frontend/js/config.js) only if the backend address changes.

Open the served `index.html`, register a student, and test login. Use Postman assets under `backend/postman` for API-level checks.

## Common startup problems

- `ddl-auto=validate` failure: compare entity mappings with live tables and apply the relevant migration.
- Database connection failure: verify MySQL is running and datasource variables.
- JWT startup failure: set `APP_JWT_SECRET`.
- Reset email failure: configure all SMTP variables and a permitted sender.
- Browser connection/CORS failure: serve the frontend over HTTP and verify the backend CORS allowlist.

