# 9. Complaint lifecycle

## Implemented states and transitions

The services, rather than the UI labels, define the rules:

```mermaid
flowchart TD
  S[SUBMITTED] -->|Admin assigns| A[ASSIGNED]
  R[REOPENED] -->|Assigned staff starts work| I[IN_PROGRESS]
  A -->|Assigned staff starts work| I
  I -->|Assigned staff resolves| V[RESOLVED]
  V -->|Admin + positive feedback| C[CLOSED]
  V -->|Admin + dissatisfied feedback| R
  R -->|Staff works again| I
```

Creation starts at `SUBMITTED` with default priority `MEDIUM`. Assignment is allowed from `SUBMITTED`, `ASSIGNED`, or `REOPENED`; the complaint and active staff member must belong to the same department. Assignment records history and sets `ASSIGNED`.

Assigned staff may move `ASSIGNED` or `REOPENED` to `IN_PROGRESS`, and `IN_PROGRESS` to `RESOLVED`. Resolving records `resolvedAt`. An administrator closes only a resolved complaint with positive feedback. An administrator reopens a resolved complaint when feedback is dissatisfied; reopening clears `resolvedAt`. Each lifecycle change creates a `ComplaintHistory` row.

## Feedback

Only the original complaint owner can submit feedback, only after resolution, and only one record exists per complaint at a time. The service validates rating and comment constraints. Reopened complaints can receive updated feedback according to the service rules.

## Example: computer-lab Wi-Fi

1. A student submits “Wi-Fi not working” for Computer Lab 2 and selects IT.
2. The backend stores a complaint with `SUBMITTED`.
3. An admin assigns an active IT staff member; history records `SUBMITTED -> ASSIGNED`.
4. Staff starts work (`IN_PROGRESS`) and later resolves it (`RESOLVED`).
5. The student rates the result. Positive feedback enables closure; dissatisfaction enables reopening.
6. If reopened, the same department assignment and history-based audit trail remain available.

`ComplaintService`, `AssignmentService`, `ComplaintStatusService`, `FeedbackService`, and `ComplaintHistoryService` are the source of truth for these rules.

