# Summit Home Loans Spring Boot Sample

This project is a sample Summit Home Loans style loan-application service built with:

- Java 17
- Spring Boot
- REST/JSON web services
- Gradle
- Spring Data JPA
- SQL schema scripts
- MySQL database
- Validation and centralized error handling

It is intentionally designed as an interview-ready learning project. The code shows a clean layered structure, common enterprise patterns, realistic API behavior, and guidance on how the design can evolve when traffic and complexity grow.

## 1. What the application does

The sample exposes APIs to manage home loan applications:

- Create a loan application
- Get all applications
- Get a specific application by id
- Update the application status
- Delete an application when business rules allow it
- Check service health

The domain is simple enough to understand quickly, but realistic enough to discuss architecture, validation, database integration, and scale-out improvements in an interview.

## 2. Project structure

```text
src/main/java/com/summithomeloans/loan/api
├── controller   -> REST endpoints
├── dto          -> request/response payloads
├── entity       -> JPA entities and enums
├── exception    -> custom exceptions and global handler
├── repository   -> SQL data access
├── service      -> business rules and orchestration
└── LoanApiApplication.java
```

## 3. Technology choices explained

### Why Spring Boot?

Spring Boot reduces setup effort and is widely used in enterprise Java teams. It gives:

- embedded server support
- auto configuration
- validation
- actuator support
- excellent test support

### Why Gradle?

Gradle is flexible, fast for multi-module growth, and common in modern Java projects. This sample uses a simple `build.gradle` so you can learn the essentials first.

### Why MySQL with SQL scripts?

MySQL is a more realistic default for interview practice and enterprise-style local development. The `schema.sql` and `data.sql` files help you understand the actual SQL layer clearly. H2 is still documented as an optional fallback for quick experiments and tests.

## 4. Main flow in simple language

1. A client sends JSON to the REST controller.
2. The controller validates the request body.
3. The service layer applies business rules.
4. The repository layer persists data in SQL.
5. The controller returns JSON to the client.
6. If something goes wrong, the global exception handler returns a structured error response.

## 5. Request Flow Diagram

The diagram below shows the most important application paths:

- successful request
- validation or business failure
- exception response generation
- database failure

```mermaid
flowchart TD
    A["Client Sends HTTP JSON Request"] --> B["Controller Receives Request"]
    B --> C{"Request DTO Valid?"}
    C -- "No" --> V["MethodArgumentNotValidException"]
    V --> H["GlobalExceptionHandler"]
    H --> R1["400 Bad Request JSON Error"]

    C -- "Yes" --> D["Service Layer Applies Business Rules"]
    D --> E{"Business Rule Valid?"}
    E -- "No" --> X["DuplicateResourceException or InvalidStateTransitionException or ResourceNotFoundException"]
    X --> H
    H --> R2["404 or 409 JSON Error"]

    E -- "Yes" --> F["Repository Calls JPA / MySQL"]
    F --> G{"Database Operation Successful?"}
    G -- "Yes" --> I["Entity Saved or Loaded"]
    I --> J["Service Builds Response DTO"]
    J --> K["Controller Returns Success Response"]
    K --> R3["200 / 201 / 204 Success JSON"]

    G -- "No" --> DBX["DataIntegrityViolationException or DB/System Exception"]
    DBX --> H
    H --> R4["409 or 500 JSON Error"]
```

## 6. Detailed Request Flows

### 6.1 Successful flow

1. Client sends a valid request such as `POST /api/loan-applications`
2. [LoanApplicationController.java](src/main/java/com/summithomeloans/loan/api/controller/LoanApplicationController.java) receives it
3. Spring validates [LoanApplicationRequest.java](src/main/java/com/summithomeloans/loan/api/dto/LoanApplicationRequest.java)
4. [LoanApplicationService.java](src/main/java/com/summithomeloans/loan/api/service/LoanApplicationService.java) checks business rules
5. [LoanApplicationRepository.java](src/main/java/com/summithomeloans/loan/api/repository/LoanApplicationRepository.java) saves data through JPA
6. MySQL stores the row in `loan_applications`
7. Service converts entity into response DTO
8. Controller returns success response

Typical success results:

- `201 Created` for create
- `200 OK` for fetch and update
- `204 No Content` for delete

### 6.2 Failure flow

Failure can happen at multiple points:

1. Request validation failure
2. Business rule failure
3. Database failure
4. Unexpected server failure

The common pattern is:

1. Something throws an exception
2. [GlobalExceptionHandler.java](src/main/java/com/summithomeloans/loan/api/exception/GlobalExceptionHandler.java) catches it
3. A standard JSON error body is returned

### 6.3 Failure result exception flow

Main exception paths:

- `MethodArgumentNotValidException`
  Result: `400 Bad Request`
- [ResourceNotFoundException.java](src/main/java/com/summithomeloans/loan/api/exception/ResourceNotFoundException.java)
  Result: `404 Not Found`
- [DuplicateResourceException.java](src/main/java/com/summithomeloans/loan/api/exception/DuplicateResourceException.java)
  Result: `409 Conflict`
- [InvalidStateTransitionException.java](src/main/java/com/summithomeloans/loan/api/exception/InvalidStateTransitionException.java)
  Result: `409 Conflict`
- `HttpMessageNotReadableException`
  Result: `400 Bad Request`
- `HttpRequestMethodNotSupportedException`
  Result: `405 Method Not Allowed`
- `HttpMediaTypeNotSupportedException`
  Result: `415 Unsupported Media Type`
- `DataIntegrityViolationException`
  Result: `409 Conflict`
- generic `Exception`
  Result: `500 Internal Server Error`

Example error result:

```json
{
  "timestamp": "2026-03-26T22:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Loan amount cannot exceed property value",
  "path": "/api/loan-applications",
  "fieldErrors": []
}
```

### 6.4 Failure DB flow

Database failure path:

1. Controller receives a valid request
2. Service logic passes
3. Repository tries to execute SQL through JPA
4. MySQL fails because of connection, schema, or data issue
5. Spring throws a database-related exception
6. Exception handler converts it to JSON error output

Typical DB failure scenarios:

- MySQL server is not running
- wrong DB username or password
- duplicate unique key in database
- schema mismatch between entity and table
- timeout or connectivity problem

Typical results:

- `409 Conflict` for a data integrity issue
- `500 Internal Server Error` for an unexpected DB/system failure

### 6.5 Simple summary

- Success flow: Controller -> Service -> Repository -> MySQL -> Response
- Validation failure: Controller validation -> Exception handler -> `400`
- Business failure: Service throws exception -> Exception handler -> `404` or `409`
- DB failure: Repository/JPA/MySQL throws exception -> Exception handler -> `409` or `500`

## 7. API endpoints

### Health

`GET /api/health`

Example response:

```json
{
  "status": "UP",
  "service": "summit-home-loan-api"
}
```

### Get all loan applications

`GET /api/loan-applications`

### Get one loan application

`GET /api/loan-applications/{id}`

### Create a loan application

`POST /api/loan-applications`

Example request:

```json
{
  "borrowerName": "Jamie Brooks",
  "borrowerEmail": "jamie@example.com",
  "loanAmount": 250000,
  "propertyValue": 330000,
  "annualIncome": 110000,
  "creditScore": 725,
  "propertyType": "PRIMARY_RESIDENCE"
}
```

### Update application status

`PATCH /api/loan-applications/{id}/status`

Example request:

```json
{
  "status": "APPROVED",
  "decisionNotes": "Income and assets verified"
}
```

### Delete an application

`DELETE /api/loan-applications/{id}`

Business rule:

- approved applications cannot be deleted

## 8. Error handling scenarios covered

This project handles many common REST API failure cases in one place through `GlobalExceptionHandler`.

### Validation errors

Examples:

- missing borrower name
- invalid email format
- credit score out of range
- null property type

Response:

- HTTP `400 Bad Request`
- field-level validation details returned in JSON

### Record not found

Examples:

- requesting an application id that does not exist
- deleting an id that is not present

Response:

- HTTP `404 Not Found`

### Duplicate resource

Example:

- creating a second application using the same borrower email

Response:

- HTTP `409 Conflict`

### Business rule violation

Examples:

- loan amount greater than property value
- invalid status transition such as `APPROVED -> REJECTED`
- deleting an already approved application

Response:

- HTTP `409 Conflict`

### Malformed JSON or wrong enum value

Examples:

- broken JSON body
- invalid enum string like `propertyType: "HOME"`

Response:

- HTTP `400 Bad Request`

### Wrong HTTP method

Example:

- `PUT` sent to an endpoint that only supports `PATCH`

Response:

- HTTP `405 Method Not Allowed`

### Unsupported media type

Example:

- sending XML instead of JSON

Response:

- HTTP `415 Unsupported Media Type`

### Unexpected server issue

Any unhandled exception falls back to:

- HTTP `500 Internal Server Error`

This gives the client a consistent error structure instead of a raw stack trace.

## 9. SQL layer understanding

The SQL table is defined in `src/main/resources/schema.sql`.

Important columns:

- `application_number` is unique and acts like a business identifier
- `borrower_email` is unique in this sample to keep duplicate detection simple
- `status` and `property_type` are stored as strings for readability
- `created_at` and `updated_at` support auditing

Seed data is added by `src/main/resources/data.sql`, so you have records to query immediately after startup.

## 10. How the layers work

### Controller layer

Responsibilities:

- receives HTTP requests
- validates JSON input
- returns HTTP responses
- delegates work to the service layer

It should stay thin. If too much business logic moves into controllers, the code becomes hard to test and maintain.

### Service layer

Responsibilities:

- enforces business rules
- validates status transitions
- generates the application number
- decides when to save, reject, or delete

This is the best place for interview discussions around clean design.

### Repository layer

Responsibilities:

- fetches and saves data
- hides SQL/JPA persistence details from upper layers

Today it is small, but in a larger system you may add custom queries, pagination, projections, and performance tuning here.

## 11. How to run the project

Open a terminal inside the project:

```bash
cd summit-home-loans-springboot-sample
```

Before starting the application, make sure MySQL is running and the application user below exists:

```yaml
username: summit_home_loans_app
password: SummitHomeLoansApp2026!
database: summit_home_loans
```

The JDBC URL already includes `createDatabaseIfNotExist=true`, and the app defaults can also be overridden with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`.

Run the application:

```bash
./gradlew bootRun
```

Run tests:

```bash
./gradlew test
```

Compile without starting the server:

```bash
./gradlew compileJava
```

Build the application jar:

```bash
./gradlew build
```

Open:

- API base: `http://localhost:8989/api/loan-applications`
- Health: `http://localhost:8989/api/health`

Default MySQL connection values:

- JDBC URL: `jdbc:mysql://localhost:3306/summit_home_loans?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
- User: `summit_home_loans_app`
- Password: `SummitHomeLoansApp2026!`

### Gradle troubleshooting commands

If the project does not start, compile, or test as expected, these commands are usually the fastest way to narrow it down.

Clean previous build output:

```bash
./gradlew clean
```

Compile main source only:

```bash
./gradlew compileJava
```

Compile test source only:

```bash
./gradlew compileTestJava
```

Run all verification steps:

```bash
./gradlew clean test
```

Start the application with more detailed startup logs:

```bash
./gradlew bootRun --debug
```

Show the full Java stacktrace for Gradle failures:

```bash
./gradlew bootRun --stacktrace
```

Show stacktraces plus more build logging:

```bash
./gradlew test --stacktrace --info
```

See deprecation warnings and plugin/script warnings clearly:

```bash
./gradlew build --warning-mode all
```

Check dependency resolution:

```bash
./gradlew dependencies
```

Inspect the runtime classpath only:

```bash
./gradlew dependencies --configuration runtimeClasspath
```

Stop and restart Gradle daemons if the local build feels stuck or stale:

```bash
./gradlew --stop
```

Common troubleshooting ideas:

- If `bootRun` fails with a database error, verify MySQL is running on `localhost:3306` and the `summit_home_loans_app` user can access `summit_home_loans`.
- If `schema.sql` or `data.sql` errors appear, rerun with `./gradlew bootRun --stacktrace` and check whether your local database already contains older manual changes.
- If tests fail after changing dependencies, run `./gradlew clean test --info`.
- If port `8989` is already in use, either stop the other process or temporarily run with `./gradlew bootRun --args='--server.port=8990'`.
- If Gradle behaves oddly after major config changes, run `./gradlew --stop` and then `./gradlew clean build`.

### Optional: enable H2 instead of MySQL

If you want an in-memory database for learning only:

1. Open `src/main/resources/application.yml`
2. Comment the active MySQL `spring.datasource` lines
3. Uncomment the H2 lines directly below them
4. Open `build.gradle`
5. Uncomment `runtimeOnly 'com.h2database:h2'`

After that you can use:

- H2 console: `http://localhost:8989/h2-console`
- JDBC URL: `jdbc:h2:mem:summithomeloansdb`
- User: `sa`
- Password: blank

## 12. Sample curl commands

Create:

```bash
curl -X POST http://localhost:8989/api/loan-applications \
  -H "Content-Type: application/json" \
  -d '{
    "borrowerName":"Jamie Brooks",
    "borrowerEmail":"jamie@example.com",
    "loanAmount":250000,
    "propertyValue":330000,
    "annualIncome":110000,
    "creditScore":725,
    "propertyType":"PRIMARY_RESIDENCE"
  }'
```

List:

```bash
curl http://localhost:8989/api/loan-applications
```

Update status:

```bash
curl -X PATCH http://localhost:8989/api/loan-applications/1/status \
  -H "Content-Type: application/json" \
  -d '{
    "status":"APPROVED",
    "decisionNotes":"Income and assets verified"
  }'
```

## 13. If load increases, what should improve?

This is one of the most important interview discussions.

### Presentation/API layer improvements

- add request tracing and correlation ids
- apply rate limiting for abusive traffic
- add API versioning
- add caching for read-heavy endpoints
- move long-running tasks to asynchronous processing

### Service layer improvements

- split large services into domain-specific services
- add idempotency for retried create requests
- use domain events for workflow steps
- introduce resilience patterns if calling external underwriting systems
- move complex workflow logic into a state machine library or orchestration layer

### Database layer improvements

- add indexes based on query patterns
- tune connection pooling
- use pagination for list endpoints
- introduce read replicas for heavy reads
- archive old records
- consider partitioning for very large datasets
- consider PostgreSQL or another managed relational option if platform standards change

### Deployment and operations improvements

- containerize the app
- add CI/CD pipelines
- configure health probes
- expose metrics to Prometheus/Grafana
- centralize logs
- autoscale on CPU, memory, and request volume

## 14. Good design choices already present

- clear layered architecture
- request validation
- centralized exception handling
- business rule enforcement
- SQL integration
- seed data for local testing
- unit and controller tests

## 15. Limitations of this sample

This is intentionally a teaching project, so some production concerns are simplified:

- authentication and authorization are not implemented
- id generation for business application numbers is simple
- MySQL credentials are local-demo defaults and should be externalized securely
- no paging/filtering/search endpoints yet
- no distributed tracing or caching yet
- no external service integration yet

These are perfect topics to discuss as future improvements in an interview.

## 16. Interview preparation notes

I added a separate file with interview questions and strong answers:

- `INTERVIEW_QA.md`

That document includes:

- Spring Boot questions
- REST questions
- SQL and JPA questions
- error handling questions
- scaling and performance questions
- good and bad implementation scenarios
- improvement ideas when usage increases across multiple layers

## 17. Suggested next improvements

If you want to extend this sample later, good next steps are:

- add pagination and filtering
- add Swagger/OpenAPI documentation
- add environment-specific profiles for MySQL, H2, and production databases
- add Spring Security with OAuth2 or JWT
- add Docker support
- add Flyway or Liquibase database versioning

## 18. Important note about Gradle

This repository includes a lightweight `gradlew` bootstrap script because the current machine did not already have a local Gradle installation or wrapper jar. On a normal internet-connected environment, `./gradlew bootRun` and `./gradlew test` will download Gradle automatically. If your environment blocks downloads, install Gradle 8.10.x locally and rerun the same commands.
