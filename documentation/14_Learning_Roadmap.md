# 14. Learning roadmap

Study in this order and verify each checkpoint before moving on.

| Stage | Open | Be able to explain | Exercise |
|---|---|---|---|
| 1. System | [overview](./01_Project_Overview.md), landing page | The complete complaint story | Draw the architecture |
| 2. Structure | [project structure](./03_Project_Structure.md) | Why packages and frontend folders exist | Locate one file per layer |
| 3. Database | [database design](./04_Database_Design.md), SQL | Rows, keys, and foreign keys | Trace one complaint ID |
| 4. Entities | `entity/*.java` | How Java fields map to columns | Explain `Complaint` relationships |
| 5. Repositories | `repository/*.java` | Derived query names | Predict a query from its method name |
| 6. Services | `service/*.java` | Why rules are not in controllers | Find one validation and its error |
| 7. Controllers | `controller/*.java` | HTTP methods and DTO binding | Trace one endpoint |
| 8. REST | [API documentation](./07_API_Documentation.md) | Headers, JSON, status codes | Recreate login in Postman |
| 9. Security | [security](./06_Authentication_and_Security.md) | JWT filter and roles | Decode a test token without exposing secrets |
| 10. Frontend | `js/*.js` and one role page | Fetch, storage, rendering | Trace login in DevTools |
| 11. Lifecycle | [workflow](./09_Complaint_Workflow.md) | Allowed transitions | Draw the state machine |
| 12. Testing | [testing](./12_Testing_and_Debugging.md) | H2 integration testing | Run `mvnw.cmd test` |

At the end, you should be able to answer: which class receives a request, which service rule runs, which repository query executes, which table changes, and why the caller is allowed to perform the action.
