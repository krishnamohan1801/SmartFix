# 7. API documentation

All URLs below are relative to `http://localhost:8080`. Protected calls require `Authorization: Bearer <JWT>` unless stated otherwise. Exact DTO validation is implemented in `src/main/java/com/smartfix/dto`.

## Authentication and profile

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create a student |
| POST | `/api/auth/login` | Public | Return JWT and profile |
| POST | `/api/auth/forgot-password` | Public | Request reset email |
| POST | `/api/auth/reset-password` | Public | Consume reset token |
| GET | `/api/profile` | Authenticated | Read current profile |
| PATCH | `/api/profile/email` | Authenticated | Change email |
| PATCH | `/api/profile/password` | Authenticated | Change password |

Example login body: `{"email":"student@example.com","password":"ExamplePassword1"}`. The response is a `LoginResponse`; inspect `LoginResponse.java` for the exact fields.

## Departments, complaints, history, and feedback

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/departments` | Student/staff/admin |
| POST | `/api/complaints` | Student |
| GET | `/api/complaints/my-complaints` | Student |
| GET | `/api/complaints/my-status-counts` | Student |
| GET | `/api/complaints/public` | Student |
| POST | `/api/complaints/similar` | Student |
| GET | `/api/complaints` | Admin; optional `status`, `priority`, `departmentId` |
| GET | `/api/complaints/{id}` | Owner, assigned staff, admin |
| GET | `/api/complaints/{id}/history` | Authorized viewer |
| GET | `/api/complaints/{id}/feedback` | Authorized viewer |
| POST | `/api/complaints/{id}/feedback` | Complaint owner |
| PATCH | `/api/complaints/{id}/priority` | Admin |
| PATCH | `/api/complaints/{id}/status` | Assigned staff |
| PATCH | `/api/complaints/{id}/close` | Admin |
| PATCH | `/api/complaints/{id}/reopen` | Admin |

Admin complaint responses use response DTOs rather than serializing complaint relationships directly. When the filer or history actor is a student, the admin receives `name: "XXXXXXXXX"` and `email: "XXXXXXXX"`; the user ID and role remain available for complaint management. Assigned staff receive the actual student name and email with only the user ID and role as other identity fields. History, feedback, and assignment responses do not include nested complainant `User` entities.

Create complaint body uses `CreateComplaintRequest`: title, description, location, and department ID, with optional priority as allowed by validation. Staff status body uses `{"status":"IN_PROGRESS","remarks":"Work started"}`.

## Assignments and administration

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/assignments` | Admin |
| GET | `/api/assignments/assigned-to-me` | Staff |
| GET | `/api/assignments/status-counts` | Staff |
| GET | `/api/admin/dashboard/summary` | Admin |
| GET | `/api/admin/dashboard/users` | Admin |
| GET | `/api/admin/dashboard/staff` | Admin |
| GET | `/api/admin/dashboard/assignments` | Admin |
| GET | `/api/admin/staff` | Admin |
| POST | `/api/admin/staff` | Admin |
| PUT | `/api/admin/staff/{id}` | Admin |
| PATCH | `/api/admin/staff/{id}/activate` | Admin |
| PATCH | `/api/admin/staff/{id}/deactivate` | Admin |
| PATCH | `/api/admin/dashboard/users/{id}/status` | Admin |
| POST | `/api/admin/admins` | Admin |

The authoritative method names, status codes, and response fields are in the corresponding controller and DTO files. This avoids inventing fields when DTOs evolve. Invalid input commonly produces 400, unauthenticated requests 401, and forbidden requests 403.

`GET /api/admin/dashboard/users` and its status-update endpoint return admin-specific user DTOs. Student names and emails are masked in both responses; staff and admin names and emails remain visible. `/api/profile` continues returning the authenticated user's actual profile.

