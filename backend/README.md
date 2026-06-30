# Backend

Maven parent project for the campus secondhand platform.

## Run One Module

```powershell
mvn -pl common-core test
mvn -pl user-service spring-boot:run -Dspring-boot.run.profiles=dev
```

Use JDK 17 for Spring Boot 3.

## Service Ports

| Module | Port |
| --- | ---: |
| api-gateway | 8080 |
| auth-service | 8101 |
| user-service | 8102 |
| product-service | 8103 |
| file-service | 8104 |
| ai-service | 8105 |
| message-service | 8106 |
| favorite-service | 8107 |
| report-service | 8108 |
| admin-service | 8109 |

Each service exposes `GET /internal/health` during phase 0.

