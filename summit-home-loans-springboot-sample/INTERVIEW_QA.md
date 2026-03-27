# Interview Questions and Answers

This file gives you questions, solid answers, weaker answers, and improvement ideas. That way you can learn both the technical topic and how to speak about tradeoffs in an interview.

## 1. Why did you use Spring Boot for this application?

### Good answer

I used Spring Boot because it reduces boilerplate, supports production-ready features, and gives a consistent way to build REST APIs, validation, testing, actuator endpoints, and data access. For a business service, it lets the team focus on domain behavior instead of wiring infrastructure manually.

### Weak answer

I used Spring Boot because everyone uses it.

### Better improvement discussion

If the system grows, I would split common concerns into reusable modules, standardize logging and error contracts, and externalize configuration for different environments.

## 2. Why did you separate controller, service, and repository layers?

### Good answer

The controller layer handles HTTP concerns, the service layer handles business rules, and the repository layer handles data persistence. This separation improves readability, testability, and maintainability. It also avoids mixing transport, business, and database logic in one class.

### Weak answer

I separated them because that is the usual pattern.

### Bad scenario

If business logic is placed directly inside the controller, the code becomes hard to test and reuse, and controllers become too large very quickly.

### Improvement if load increases

As the domain grows, I would split the service layer by bounded capability such as application intake, underwriting decisions, and reporting. That helps scale both the codebase and the team.

## 3. How is error handling implemented?

### Good answer

I used centralized exception handling with `@RestControllerAdvice`. That keeps controllers clean and gives clients a consistent JSON error structure. I covered validation failures, not-found cases, duplicate records, invalid business transitions, malformed JSON, unsupported methods, unsupported media types, and generic server errors.

### Weak answer

I added try/catch blocks where needed.

### Bad scenario

If every controller handles errors differently, clients get inconsistent responses and support becomes harder.

### Improvement if usage increases

I would standardize error codes, add correlation ids, and connect errors to centralized logs and dashboards for faster production diagnosis.

## 4. Why did you use validation annotations?

### Good answer

Bean Validation catches bad input early at the API boundary. That reduces unnecessary service processing and provides clearer feedback to API consumers. It is also easier to maintain than writing repetitive manual validation code in each controller.

### Weak answer

It was faster than writing if statements.

### Improvement

For larger systems, I would combine request validation with deeper business validation in the service layer and possibly add custom validators for cross-field rules.

## 5. Why use JPA in this sample?

### Good answer

JPA improves developer productivity for standard CRUD operations and lets the code stay focused on the domain model. For this sample, it keeps the persistence layer concise while still showing SQL integration via schema scripts.

### Weak answer

I did not want to write SQL.

### Bad scenario

Using JPA blindly without understanding generated queries can lead to performance issues such as N+1 queries or inefficient joins.

### Improvement if data volume increases

I would review query plans, add indexes, use pagination, consider projections for read models, and move hot-path queries to custom SQL where needed.

## 6. Why use MySQL as the default database?

### Good answer

I used MySQL as the default because it is closer to a realistic relational setup than an in-memory database, while still being easy to run locally. It helps demonstrate Spring Boot SQL integration, JPA mapping, schema scripts, and configuration patterns that look more like a real project. I still keep H2 available as an optional lightweight choice for tests and quick experimentation.

### Weak answer

Because it is popular.

### Improvement

To get closer to production, I would add environment profiles, externalized secrets, and integration tests using Testcontainers for the same database engine used in deployment.

## 7. What are the main business rules in this sample?

### Good answer

I enforced duplicate borrower protection, prevented loan amounts from exceeding property value, restricted illegal status changes, and blocked deletion of approved applications. These rules are placed in the service layer because they represent domain behavior, not HTTP behavior.

### Weak answer

The service just saves data and updates status.

### Improvement

If workflow complexity increases, I would model transitions more formally, possibly with a state machine or workflow engine.

## 8. How would you improve this design for higher traffic?

### Good answer

I would improve performance at multiple layers. At the API layer I would add caching, rate limiting, and request tracing. At the service layer I would isolate hot workflows and move expensive work to asynchronous processing. At the database layer I would add indexes, pagination, read replicas, and archival strategies. At the platform layer I would add autoscaling, metrics, and alerting.

### Weak answer

I would increase the server size.

### Bad scenario

Only scaling vertically works for a while, but it becomes expensive and does not solve architectural bottlenecks.

### Better improvement discussion

I would use measurements first. For example:

- if reads are slow, optimize queries and caching
- if writes are slow, review locks, indexing, and transaction scope
- if external dependencies are slow, use retries, circuit breakers, and queues

## 9. What if multiple users create the same record at the same time?

### Good answer

The sample uses application-level duplicate checks plus SQL uniqueness constraints. In a real system, I would rely on the database as the final source of truth and handle race conditions gracefully by translating constraint violations into a client-friendly response.

### Weak answer

That usually will not happen.

### Improvement

For critical flows, I would also support idempotency keys so retried client requests do not create duplicates.

## 10. What is a good transaction boundary here?

### Good answer

The service layer is the right transaction boundary because it coordinates business actions and repository calls. Keeping transactions there avoids putting persistence concerns in controllers and keeps related writes atomic.

### Weak answer

I let Spring handle it automatically.

### Improvement

For larger flows, I would shorten transaction duration, avoid remote calls inside transactions, and separate synchronous transactions from asynchronous downstream processing.

## 11. How would you improve observability?

### Good answer

I would add structured logs, trace ids, metrics for request count and latency, and dashboards for error rates, throughput, and DB performance. Observability is important because scaling is not only about code speed, but also about seeing where failures happen.

### Weak answer

I would print more logs.

### Bad scenario

Excessive unstructured logs create noise and still do not explain system behavior clearly.

## 12. How would you explain a bad design scenario in this application?

### Good answer

A bad design would be mixing controller logic, business rules, and SQL calls in one class. That makes the code tightly coupled, difficult to test, and hard to extend. Another bad scenario would be returning raw exceptions to clients, because that leaks implementation details and creates inconsistent API behavior.

## 13. What if Summit Home Loans traffic grows across multiple layers?

### API layer

Good improvement:

- use load balancers
- add caching for read-heavy endpoints
- enforce rate limits
- use stateless services for horizontal scaling

Bad scenario:

- storing user session state inside one application server instance

### Service layer

Good improvement:

- split heavy workflows
- isolate expensive logic
- use asynchronous messaging for non-immediate tasks
- protect remote calls with circuit breakers and timeouts

Bad scenario:

- doing slow third-party calls synchronously in every request path

### Database layer

Good improvement:

- add indexes based on actual access patterns
- use connection pool tuning
- paginate large result sets
- consider CQRS or read replicas for very heavy reads

Bad scenario:

- `SELECT *` queries on very large tables without pagination or filtering

### Infrastructure layer

Good improvement:

- container orchestration
- autoscaling
- health checks
- metrics and alerting

Bad scenario:

- no monitoring and discovering production issues only from user complaints

## 14. How would you continue improving this project?

Strong answer:

I would prioritize improvements based on risk and usage. First, I would add security, API documentation, and production-grade database migrations. Next, I would add pagination, filtering, and observability. After that, I would evolve the architecture based on usage patterns, not assumptions, by measuring bottlenecks and scaling the right layer.
