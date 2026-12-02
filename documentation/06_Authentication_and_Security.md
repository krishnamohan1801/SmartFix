# 6. Authentication and security

## Authentication versus authorization

Authentication answers “who is this user?” Authorization answers “may this user perform this operation?” SmartFix authenticates with email/password and a JWT, then authorizes by role and service-level ownership checks.

## Login sequence

```mermaid
sequenceDiagram
  participant B as Browser
  participant A as AuthController
  participant U as UserService
  participant J as JwtService
  participant F as JWT filter
  participant P as Protected endpoint
  B->>A: POST /api/auth/login
  A->>U: verify email and BCrypt password
  U->>U: check active status after valid credentials
  U->>J: create token only for active account
  J-->>B: token + user profile
  B->>F: protected request with Bearer token
  F->>J: parse and validate token
  F->>P: authenticated principal
```

`JwtService` creates a token with subject email, `userId`, `role`, issued time, and 24-hour expiry. The actual signing secret comes from `APP_JWT_SECRET` and is intentionally not documented.

The browser stores the token under `smartfix_jwt` and profile data under `smartfix_user`. [api.js](../smartfix-frontend/js/api.js) adds the bearer header unless a request is explicitly public.

Login checks the password before account status. Invalid credentials return the generic `Invalid email or password` response. Correct credentials for a deactivated account return HTTP 400 with `Your account has been deactivated by the administrator. Please contact your college administrator for assistance.` and no JWT. On each protected request, the JWT filter reloads that user's current account status; deactivation blocks the next request without invalidating other users' tokens.

## Spring Security

[SecurityConfig.java](../smartfix-backend-backup-17-11-2026/src/main/java/com/smartfix/config/SecurityConfig.java) configures stateless security, disables CSRF for this API style, configures CORS, permits `/api/auth/**` and `/error`, restricts `/api/admin/**` to `ADMIN`, and installs `JwtAuthenticationFilter`.

The filter also checks that the account is active, rejects tokens invalidated by a later password change, and accepts only supported roles. `PasswordConfig` provides BCrypt through a `PasswordEncoder` bean.

## Password and account rules

- Public registration ignores a requested role and creates `STUDENT`.
- Login rejects missing accounts and bad passwords with the same generic response; it reports deactivation only after valid credentials.
- Profile password changes require the current password, matching confirmation, and a different new password.
- Admins can create staff/admin accounts and activate/deactivate accounts.
- Forgot-password returns a generic response for unknown or inactive accounts.
- Reset tokens are random, hashed with SHA-256 before storage, expire (15 minutes by default), and are single-use.

No secret, real credential, or reset token belongs in documentation. Use placeholders described in [setup](./10_Setup_and_Execution.md).

