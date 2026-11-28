# 2. Technology stack

| Technology | Confirmed use |
|---|---|
| Java 17 | `pom.xml` compiler property |
| Spring Boot 4.1.1 | Maven parent and application |
| Spring MVC/Web | REST controllers |
| Spring Data JPA/Hibernate | Entity persistence and repositories |
| Spring Security | Authentication and authorization |
| JJWT 0.12.6 | JWT creation and parsing |
| BCrypt | Password hashing |
| Spring Mail | Password-reset email |
| MySQL connector | Runtime database driver |
| H2 | In-memory integration tests |
| Maven | Build and test tool |
| HTML/CSS/JavaScript | Static frontend |
| Bootstrap 5.3.3 and Bootstrap Icons 1.11.3 | UI components/icons loaded from CDN |
| Fetch API | Browser-to-backend requests |
| Postman assets | Request examples under `backend/postman` |

`pom.xml` also declares WebFlux and Web Services starters. Their presence is confirmed, but the inspected application flow is MVC-based and no separate reactive or SOAP feature is documented as part of SmartFix.

## How the pieces cooperate

The browser calls `http://localhost:8080` from [config.js](../smartfix-frontend/js/config.js). [api.js](../smartfix-frontend/js/api.js) adds JSON headers and, when available, `Authorization: Bearer <token>`. Spring Security verifies the token before a controller calls a service. Services use repositories, and JPA maps entity objects to MySQL rows.

