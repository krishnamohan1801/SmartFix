# 8. Frontend architecture

The frontend is a static multi-page application. Each HTML page loads shared scripts and, where needed, a role module.

## Shared modules

- [config.js](../smartfix-frontend/js/config.js) defines the backend base URL and storage keys.
- [api.js](../smartfix-frontend/js/api.js) wraps `fetch`, serializes JSON, parses responses, redirects on 401, and exposes `get`, `post`, `patch`, `put`, and `delete`.
- [auth.js](../smartfix-frontend/js/auth.js) saves login data, checks authentication/roles, and redirects to role dashboards.
- [common.js](../smartfix-frontend/js/common.js) escapes dynamic HTML, formats dates, shows alerts/loading states, and builds the authenticated shell.

## Three real operations

### Login

`login.html` listens for submit, calls `SmartFixAuth.login`, which sends `POST /api/auth/login` without a token. The result is stored in `localStorage`, then `redirectToRoleDashboard` navigates according to the returned role.

### Create complaint

`student/create-complaint.html` loads departments, validates form values, optionally calls `StudentPage.findSimilarComplaints`, and submits through `StudentPage.createComplaint`. The API wrapper adds the stored JWT.

### Update status

`staff/complaint-details.html` collects a status and remarks, then `StaffPage.updateStatus` sends `PATCH /api/complaints/{id}/status`. The backend—not the browser—enforces that the staff member is assigned and that the transition is legal.

## Safety and UX details

Rendered user content is passed through `escapeHtml`. Errors from the API become alerts. A 401 clears the session and redirects to login. Role checks in the browser improve navigation, but backend authorization remains the security boundary.

Bootstrap 5.3.3, Bootstrap Icons 1.11.3, and some pages' styles are loaded directly from CDN. The frontend is served as files, commonly through VS Code Live Server.

