# Design Notes

## Architecture

The application follows a layered architecture.

```
REST Client
      │
      ▼
Controller
      │
      ▼
Service
      │
      ▼
Repository
      │
      ▼
H2 Database
```

Responsibilities:

* **Controller** – Handles HTTP requests and responses.
* **Service** – Implements business rules and validation.
* **Repository** – Performs database operations using Spring Data JPA.
* **Database** – Stores employees, shifts, and shift swap requests.

---

# Data Model

## Employee

Represents an employee in the organization.

Attributes:

* id
* name
* role
* designation

---

## Shift

Represents a shift assigned to an employee.

Attributes:

* id
* employee
* shiftDate
* shiftType

---

## ShiftSwapRequest

Represents a shift swap request.

Attributes:

* requester
* targetEmployee
* shiftDate
* requesterShiftType
* targetShiftType
* status
* requestedAt
* processedAt
* manager
* managerRemarks

---

# API Design

The application exposes REST endpoints to perform the following operations:

* Create shift swap request
* Retrieve all requests
* Retrieve pending requests
* Approve request
* Reject request

DTOs are used for all API requests and responses to separate the REST layer from the persistence layer.

---

# Business Logic

The service layer enforces the following validations:

* Employees cannot swap with themselves.
* Only employees having the same designation can swap.
* Both employees must already have a shift assigned.
* Duplicate pending requests are prevented.
* Only managers can approve or reject requests.

Approval updates the shift assignments of both employees.

---

# Transaction Management

The approval and rejection operations are executed using Spring's `@Transactional` annotation.

This ensures:

* Atomic updates
* Automatic rollback on failure
* Consistent database state

---

# Error Handling

The application uses custom exceptions for business validation.

Examples:

* EmployeeNotFoundException
* ShiftNotFoundException
* DuplicateSwapRequestException
* InvalidSwapRequestException

A global exception handler converts exceptions into consistent REST responses.

---

# Operational Concerns

Current implementation includes:

* Logging using SLF4J
* Validation using Bean Validation
* Transaction management
* DTO-based REST responses

Future production improvements:

* Authentication using Spring Security
* OAuth2 / JWT authorization
* Database migrations using Flyway
* Persistent database such as PostgreSQL
* Monitoring using Prometheus and Grafana
* CI/CD pipeline
* Kubernetes deployment
* Audit logging
