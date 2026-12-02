# SmartFix API Integration Reference

Base URL:

```text
http://localhost:8080
```

All protected requests require:

```text
Authorization: Bearer <jwt-token>
Content-Type: application/json
```

Authentication is stateless. The backend verifies the JWT signature and expiry, then loads the current user from MySQL for active status and role.

## Authentication

### Register

- Endpoint: `POST /api/auth/register`
- Authentication: No
- Role: None
- Request:

```json
{
  "name": "Student Name",
  "email": "student@college.edu",
  "password": "minimum6",
  "role": "STUDENT",
  "departmentId": 1
}
```

`role` is validated by the backend. Public registration allows `STUDENT`, `TEACHER`, and `STAFF`. `departmentId` is optional.

- Success: `201` with a `User` JSON object.
- Password: never returned by the API.
- Errors: `400` for invalid fields or duplicate email.

### Login

- Endpoint: `POST /api/auth/login`
- Authentication: No
- Request:

```json
{
  "email": "student@college.edu",
  "password": "minimum6"
}
```

- Success: `200`

```json
{
  "token": "<jwt>",
  "id": 1,
  "name": "Student Name",
  "email": "student@college.edu",
  "role": "STUDENT"
}
```

- Errors: `400` for invalid credentials (`Invalid email or password`); correct credentials for a deactivated account return `Your account has been deactivated by the administrator. Please contact your college administrator for assistance.` No token is returned in either failure case.

## Departments

### List departments

- Endpoint: `GET /api/departments`
- Authentication: Yes
- Role: `STUDENT`, `STAFF`, or `ADMIN`
- Success: `200` array of departments.
- `Department` fields: `id`, `name`, `description`, `active`.
- Errors: `401` unauthenticated; `403` unsupported role such as TEACHER.

## Complaints

### List my complaints

- Endpoint: `GET /api/complaints/my-complaints`
- Authentication: Yes
- Role: `STUDENT`
- Success: `200` array of `Complaint` objects.
- Errors: `401`, `403`, `404`.

### List/filter complaints

- Endpoint: `GET /api/complaints`
- Authentication: Yes
- Role: `ADMIN`
- Query parameters:
  - `status` optional
  - `priority` optional
  - `departmentId` optional
- Example: `GET /api/complaints?status=SUBMITTED&priority=HIGH&departmentId=1`
- Success: `200` array of complaints.
- For an administrator, filer names and emails for student complaints are returned as `XXXXXXXXX` and `XXXXXXXX`. The response contains no nested original student identity.
- Errors: `401`, `403`.

### Create complaint

- Endpoint: `POST /api/complaints`
- Authentication: Yes
- Role: `STUDENT`
- Request:

```json
{
  "title": "Projector not working",
  "description": "Projector has no display",
  "location": "Room 204",
  "departmentId": 1,
}
```

Validation:

- `title`: required, maximum 150 characters.
- `description`: required.
- `location`: required.
- `departmentId`: required, positive integer.

- Success: `201` with a `Complaint`.
- Errors: `400` validation or invalid department, `401`, `403`, `404`.

Teacher registration does not grant complaint creation permission because this endpoint requires `STUDENT`.

### Get complaint details

- Endpoint: `GET /api/complaints/{id}`
- Authentication: Yes
- Allowed:
  - Complaint owner
  - Assigned staff
  - Admin
- Success: `200` with a `Complaint`.
- For an administrator, the complainant's student name and email are masked as `XXXXXXXXX` and `XXXXXXXX`. Assigned staff receive the actual student name and email in a limited identity summary; the complaint owner retains the existing detail response.
- Errors: `401`, `403`, `404`.

### Update complaint priority

- Endpoint: `PATCH /api/complaints/{id}/priority`
- Authentication: Yes
- Role: `ADMIN`
- Request:

```json
{
  "priority": "HIGH"
}
```

Allowed values: `LOW`, `MEDIUM`, `HIGH`.

- Success: `200` with a `Complaint`.
- For an administrator, the complaint response masks a student filer's name and email.
- Errors: `400`, `401`, `403`, `404`.

## Complaint status and history

### Update status

- Endpoint: `PATCH /api/complaints/{id}/status`
- Authentication: Yes
- Role: `STAFF`
- Request:

```json
{
  "status": "IN_PROGRESS",
  "remarks": "Work has started"
}
```

Allowed requested values:

- `IN_PROGRESS`
- `RESOLVED`

Valid staff transitions:

- `ASSIGNED -> IN_PROGRESS`
- `REOPENED -> IN_PROGRESS`
- `IN_PROGRESS -> RESOLVED`

Staff must be active and assigned to the complaint.

- Success: `200` with a `Complaint`.
- Errors: `400` invalid transition, `401` inactive/missing user, `403` role/assignment, `404`.

### Close complaint

- Endpoint: `PATCH /api/complaints/{id}/close`
- Authentication: Yes
- Role: `ADMIN`
- Request body: None
- Requirements:
  - Complaint status must be `RESOLVED`.
  - Feedback must exist.
  - Feedback satisfaction must be `true`.
- Success: `200` with a `Complaint`; status becomes `CLOSED`.
- Errors: `400` business validation, `401`, `403`, `404`.

### Reopen complaint

- Endpoint: `PATCH /api/complaints/{id}/reopen`
- Authentication: Yes
- Role: `ADMIN`
- Request body: None
- Requirements:
  - Complaint status must be `RESOLVED`.
  - Feedback must exist.
  - Feedback satisfaction must be `false`.
- Success: `200` with a `Complaint`; status becomes `REOPENED` and `resolvedAt` becomes null.
- Errors: `400` business validation, `401`, `403`, `404`.

### View complaint history

- Endpoint: `GET /api/complaints/{id}/history`
- Authentication: Yes
- Allowed:
  - Student or teacher complaint owner
  - Assigned staff
  - Admin
- Success: `200` array of `ComplaintHistory` objects.
- `ComplaintHistory` fields: `id`, `complaint`, `oldStatus`, `newStatus`, `changedBy`, `remarks`, `changedAt`.
- Admin and assigned-staff history responses expose only a complaint ID and a shallow actor summary. Student actor names and emails are masked for admins and remain visible to assigned staff; no nested complainant object is returned.
- Errors: `401`, `403`, `404`.

## Assignments

### View assigned complaints

- Endpoint: `GET /api/assignments/assigned-to-me`
- Authentication: Yes
- Role: `STAFF`
- Success: `200` array of complaint response DTOs with the actual filer name/email and a limited identity summary.
- Errors: `401`, `403`, `404`.

### Assign complaint

- Endpoint: `POST /api/assignments`
- Authentication: Yes
- Role: `ADMIN`
- Request:

```json
{
  "complaintId": 1,
  "staffId": 3
}
```

Requirements:

- Complaint exists and is `SUBMITTED`.
- Complaint must not already be assigned.
- Staff exists, has `STAFF` role, is active, and belongs to the complaint department.
- Assigning user must be an active admin.

- Success: `201` with an assignment response containing assignment/complaint/staff IDs and display fields; it does not contain a nested complaint or filer identity.
- Errors: `400`, `401`, `403`, `404`, `409`.

## Feedback

### Submit or update feedback

- Endpoint: `POST /api/complaints/{id}/feedback`
- Authentication: Yes
- Complaint must be `RESOLVED`.
- Requester must be the original complaint filer.
- Request:

```json
{
  "rating": 5,
  "comment": "Issue resolved quickly",
  "satisfied": true
}
```

Validation:

- `rating`: required, 1 through 5.
- `comment`: optional, maximum 500 characters.
- `satisfied`: required boolean.

- Success: `201` with a `Feedback`.
- Errors: `400`, `401`, `403`, `404`.

### View feedback

- Endpoint: `GET /api/complaints/{id}/feedback`
- Authentication: Yes
- Allowed: complaint owner, assigned staff, or admin.
- Success: `200` with feedback fields. Administrator and assigned-staff responses do not contain nested user or complaint entities.
- Errors: `401`, `403`, `404`.

## Admin dashboard

All endpoints require `ADMIN`.

| Endpoint | Method | Success |
|---|---|---|
| `/api/admin/dashboard/summary` | GET | `200` object containing total and grouped counts |
| `/api/admin/dashboard/total-complaints` | GET | `200` number |
| `/api/admin/dashboard/status-counts` | GET | `200` status count object |
| `/api/admin/dashboard/priority-counts` | GET | `200` priority count object |
| `/api/admin/dashboard/department-counts` | GET | `200` department count object |
| `/api/admin/dashboard/status/{status}` | GET | `200` number |
| `/api/admin/dashboard/staff` | GET | `200` staff user array |
| `/api/admin/dashboard/users` | GET | `200` user array |
| `/api/admin/dashboard/assignments` | GET | `200` assignment response array |
| `/api/admin/dashboard/users/{id}/status` | PATCH | `200` updated user |

Student `name` and `email` fields are masked in both administrator user responses; staff and admin identity fields remain visible. `/api/profile` continues returning the authenticated user's actual profile.

Update user status request:

```json
{
  "active": false
}
```

## Complaint JSON shape

Student-owned complaint responses may include:

```json
{
  "id": 1,
  "title": "Projector not working",
  "description": "Projector has no display",
  "location": "Room 204",
  "priority": "MEDIUM",
  "status": "SUBMITTED",
  "createdBy": {
    "id": 1,
    "name": "Student Name",
    "email": "student@college.edu",
    "role": "STUDENT",
    "department": null,
    "active": true,
    "createdAt": "2026-11-18T12:00:00"
  },
  "department": {
    "id": 1,
    "name": "Electrical",
    "description": "Electrical maintenance",
    "active": true
  },
  "createdAt": "2026-11-18T12:00:00",
  "updatedAt": null,
  "resolvedAt": null
}
```

Admin complaint endpoints use a narrower response DTO with student filer identity masked. Assigned-staff endpoints use a limited identity summary that retains the student's actual name and email.

## Error format

Validation, business exceptions, and most backend errors return:

```json
{
  "error": "Human-readable message"
}
```

Spring Security can return status-only responses for unauthenticated requests.

## Confirmed missing backend functionality

- No profile retrieval endpoint.
- No profile update endpoint.
- No teacher complaint creation endpoint.
- No department creation or update endpoint.
- No complaint deletion endpoint.
- No assignment deletion or reassignment endpoint.
- No dedicated feedback list for all complaints.
- No password reset or change-password endpoint.
