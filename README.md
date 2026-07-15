# Shift Swap Service

## Overview

Shift Swap Service is a Spring Boot REST API that enables employees to request shift swaps with other employees. Managers can review these requests and either approve or reject them while ensuring all business rules are enforced.

The project demonstrates a clean layered architecture, transaction management, validation, exception handling, REST API development, and deployment using Docker.

---

# Features

* Create a shift swap request
* View all shift swap requests
* View pending requests
* Approve shift swap requests
* Reject shift swap requests
* Validation of business rules
* Global exception handling
* Transaction management using `@Transactional`
* Logging using SLF4J

---

# Technology Stack

* Java 21
* Spring Boot
* Spring Data JPA
* H2 Database
* Maven
* Lombok
* JUnit 5
* Mockito
* Docker

---

# Project Structure

```text
shiftSwap
│
├── src
│   ├── main
│   │   ├── java/com/ukg/shiftSwap
│   │   │   ├── controller
│   │   │   ├── dto
│   │   │   ├── entity
│   │   │   ├── exception
│   │   │   ├── model
│   │   │   ├── repository
│   │   │   ├── service
│   │   │   └── ShiftSwapApplication
│   │   └── resources
│   │       ├── application.yml
│   │       └── data.sql
│   │
│   └── test
│       └── java
│           └── ShiftSwapServiceImplTest.java
│
├── Dockerfile
├── docker-compose.yml
├── DESIGN.md
├── README.md
└── pom.xml
```

---

# Business Rules

* Employees cannot swap shifts with themselves.
* Shift swaps are allowed only between employees having the same designation.
* Both employees must have an assigned shift on the requested date.
* Duplicate pending requests are not allowed.
* Only managers can approve or reject requests.
* Approval swaps employee assignments while preserving the original shift types.
* Rejected requests do not modify any shift assignments.

---

# API Endpoints

| Method | Endpoint                                 | Description               |
| ------ | ---------------------------------------- | ------------------------- |
| POST   | `/api/swaps`                             | Create shift swap request |
| GET    | `/api/swaps`                             | Get all requests          |
| GET    | `/api/swaps/pending`                     | Get pending requests      |
| PUT    | `/api/swaps/{id}/approve?managerId={id}` | Approve request           |
| PUT    | `/api/swaps/{id}/reject?managerId={id}`  | Reject request            |

---

# Assumptions

* Employees are already present in the system.
* Shift schedules are already created.
* Managers are responsible for approving or rejecting requests.
* The application uses an H2 in-memory database for demonstration purposes.
* Authentication is outside the scope of this assignment.

---

# Running the Application

## Build

```bash
mvn clean install
```

## Run

```bash
mvn spring-boot:run
```

Application URL

```
http://localhost:8080
```

---

# H2 Database

Console

```
http://localhost:8080/h2-console
```

Connection

```
JDBC URL : jdbc:h2:mem:shiftdb
Username : sa
Password :
```

---

# Running Tests

Execute

```bash
mvn test
```

Automated tests cover business validation scenarios such as:

* Employee not found
* Same employee validation
* Different designation validation
* Duplicate request validation

Manual verification was performed using:

* Postman
* cURL
* H2 Console

The following workflows were verified manually:

* Create request
* View requests
* View pending requests
* Approve request
* Reject request

---

# Software Development Life Cycle (SDLC)

## Requirements Clarification

The application allows employees to request shift swaps while ensuring only managers can approve or reject those requests and all business rules are enforced.

---

## Design

The application follows a layered architecture consisting of:

* Controller
* Service
* Repository
* Database

Design patterns used:

* DTO Pattern
* Repository Pattern
* Builder Pattern
* Service Layer Pattern

---

## Implementation

The solution was implemented using Java 21 and Spring Boot.

Key implementation highlights:

* RESTful APIs
* Bean Validation
* Custom Exceptions
* Global Exception Handling
* Transaction Management
* Logging
* Repository abstraction

---

## Testing

Testing included:

### Automated Testing

* JUnit 5
* Mockito

### Manual Testing

* Postman
* cURL
* H2 Database

Business scenarios tested:

* Successful request creation
* Approval workflow
* Rejection workflow
* Duplicate requests
* Invalid manager
* Employee not found
* Same employee validation
* Different designation validation

---

## Security & Privacy Review

Current implementation provides:

* Bean Validation
* Manager role validation
* Global exception handling
* DTO-based API responses
* Transactional consistency

Future improvements:

* Spring Security
* OAuth2 / JWT
* HTTPS
* Audit logging
* Role-based authorization

---

## Observability

Current implementation:

* SLF4J Logging
* Exception logging
* HTTP status codes

Future improvements:

* Micrometer
* Prometheus
* Grafana
* Distributed tracing

---

# Deployment

## Local

```bash
mvn spring-boot:run
```

## Docker

```bash
docker build -t shift-swap .
docker run -p 8080:8080 shift-swap
```

## Docker Compose

```bash
docker compose up --build
```

---

# Rollout Strategy

1. Deploy to a staging environment.
2. Execute smoke and integration tests.
3. Deploy to production using a rolling deployment.
4. Monitor application logs and health.
5. Gradually shift production traffic.
6. Roll back immediately if issues are detected.

---

# Rollback Strategy

If deployment fails:

1. Stop the failed deployment.
2. Deploy the previous Docker image.
3. Verify application health.
4. Validate all REST APIs.
5. Monitor logs.

---

# Failure Mode Discussion

### Partial Failure

Approving a request updates multiple database records. The operation is executed inside a single transaction using `@Transactional`. If any update fails, the transaction is rolled back automatically to maintain data consistency.

### Permissions

Only employees with the `MANAGER` role are allowed to approve or reject requests.

### Idempotency

Only requests with `PENDING` status can be approved or rejected. Repeated approval or rejection attempts are rejected.

### Data Leakage

REST APIs expose DTOs instead of JPA entities, preventing unnecessary exposure of internal persistence models.

---

# Post Deployment Monitoring

The following metrics should be monitored:

* API response time
* Error rate
* Request throughput
* CPU utilization
* JVM memory usage
* Container health
* Application logs

---

# Future Enhancements

* PostgreSQL support
* Spring Security
* OAuth2 / JWT Authentication
* Swagger / OpenAPI
* Kafka notifications
* Email notifications
* CI/CD pipeline
* Kubernetes deployment
* Prometheus & Grafana monitoring

---

# AI Assistance

AI assistance was used for:

* Discussing architecture options
* API design guidance
* Documentation drafting
* Docker configuration
* SDLC documentation

All AI-generated suggestions were manually reviewed before implementation. Business logic, debugging, testing, API validation, and final verification were completed manually using Postman, cURL, and the H2 database console.
