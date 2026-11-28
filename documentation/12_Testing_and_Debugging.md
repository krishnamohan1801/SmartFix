# 12. Testing and debugging

## Existing tests

- `SmartfixBackendApplicationTests`: application context smoke test.
- `JavaMailSenderConfigurationTest`: mail configuration behavior.
- `FeatureIntegrationTests`: 23 end-to-end feature tests covering authentication, complaints, assignments, statuses, feedback, staff/admin management, profile changes, and reset behavior.

The test profile uses H2 in MySQL compatibility mode and `create-drop`, so tests do not require the real MySQL schema. Existing Surefire reports in `target/surefire-reports` show 25 tests, 0 failures, and 0 errors at the time of inspection.

## Run tests

```powershell
Set-Location 'E:\@IIPS DAVV\sem 7\SmartFix\smartfix-backend-backup-17-11-2026'
.\mvnw.cmd test
```

## Debugging sequence

1. Inspect the browser Network panel: URL, method, status, request body, and response.
2. Check that `smartfix_jwt` exists and is not stale.
3. Check backend logs for validation, authorization, or database errors.
4. Compare the request DTO constraints with the submitted JSON.
5. Check role/ownership rules in the relevant service.
6. Check MySQL tables and foreign keys.

Typical statuses: 400 means invalid input/business argument, 401 means missing/invalid/expired authentication, 403 means authenticated but forbidden, and 404 generally means the requested resource was not found.

