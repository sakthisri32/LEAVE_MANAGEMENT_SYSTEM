# Employee Leave Management System — Softnix Round 2 Backend

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Data JPA](https://img.shields.io/badge/Spring%20Data-JPA-blue.svg)](https://spring.io/projects/spring-data-jpa)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg)](LICENSE)

A complete, production-quality **Employee Leave Management System REST API** built for the **Softnix Solutions Round 2 Backend Technical Assessment**.

---

## 1. Overview

The **Employee Leave Management System** tracks employee leave balances and manages leave requests through an approval workflow. 

### Core Workflow:
1. **Employee Initialization**: Every employee starts with a default balance of **12 Casual Leave** days and **10 Sick Leave** days.
2. **Leave Application**: Employees apply for leaves with a start and end date. The server calculates the requested days and initializes the request in `PENDING` status.
3. **Approval / Rejection Workflow**:
   - **`APPROVED`**: Deducts the calculated `requestedDays` from the employee's balance atomically.
   - **`REJECTED`**: Preserves the employee's balance with zero deduction.
   - **Balance Invariant**: Balances are deducted **ONLY** upon approval, never at the time of application or rejection.

---

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| **Java 21** | Modern LTS Java runtime |
| **Spring Boot 3.3.3** | Web framework and dependency injection |
| **Spring Data JPA / Hibernate** | ORM, persistence, entity relationships |
| **MySQL 8.0** | Relational database (production / local) |
| **H2 Database** | In-memory database for isolated automated test execution |
| **Bean Validation (Jakarta)** | Declarative request payload validation (`@NotNull`, `@NotBlank`, `@Size`, etc.) |
| **SLF4J + Logback** | Structured enterprise logging |
| **Springdoc OpenAPI / Swagger 3** | Interactive API documentation and UI |
| **JUnit 5 + Mockito + MockMvc** | Comprehensive unit & integration testing |
| **Maven** | Dependency management and build tool |
| **Docker Compose** | One-command isolated MySQL container setup |

---

## 3. Architecture & Package Structure

The system follows a strict layered architecture:

$$\text{HTTP Request} \longrightarrow \textbf{Controller} \longrightarrow \textbf{Service} \longrightarrow \textbf{Repository} \longrightarrow \textbf{MySQL Database}$$

```
com.softnix.leavemanagement
│
├── config
│   └── OpenApiConfig.java              # Swagger 3 / OpenAPI UI configuration
│
├── controller
│   ├── EmployeeController.java         # REST endpoints for employee and balance operations
│   └── LeaveController.java            # REST endpoints for leave application, decisions, history
│
├── dto
│   ├── request
│   │   ├── CreateEmployeeRequest.java  # DTO for employee creation
│   │   ├── ApplyLeaveRequest.java      # DTO for leave application
│   │   └── LeaveDecisionRequest.java   # DTO for approve/reject decisions
│   └── response
│       ├── EmployeeResponse.java       # Employee entity response
│       ├── LeaveBalanceResponse.java   # Dedicated balance response
│       ├── LeaveRequestResponse.java   # Leave request detailed response
│       └── ErrorResponse.java          # Centralized error response schema
│
├── entity
│   ├── Employee.java                   # JPA Entity with @OneToMany leaveRequests
│   └── LeaveRequest.java               # JPA Entity with @ManyToOne employee relationship
│
├── enums
│   ├── LeaveType.java                  # CASUAL, SICK
│   ├── LeaveStatus.java                # PENDING, APPROVED, REJECTED
│   └── DecisionType.java               # APPROVED, REJECTED
│
├── exception
│   ├── ResourceNotFoundException.java          # HTTP 404
│   ├── InsufficientLeaveBalanceException.java  # HTTP 400
│   ├── InvalidLeaveRequestException.java       # HTTP 400
│   ├── InvalidLeaveStatusException.java        # HTTP 400
│   ├── OverlappingLeaveException.java          # HTTP 409
│   └── GlobalExceptionHandler.java             # @RestControllerAdvice centralized handler
│
├── repository
│   ├── EmployeeRepository.java         # Spring Data JPA repository for Employee
│   └── LeaveRequestRepository.java     # Spring Data JPA with custom overlap query
│
├── service
│   ├── EmployeeService.java            # Employee business logic interface
│   ├── LeaveService.java               # Leave business logic interface
│   └── impl
│       ├── EmployeeServiceImpl.java    # Employee service implementation
│       └── LeaveServiceImpl.java       # Leave service implementation with @Transactional safety
│
├── util
│   └── DateUtils.java                  # Date range calculations and validation helpers
│
└── LeaveManagementApplication.java     # Spring Boot application entry point
```

---

## 4. Database Entities & Relationships

### `Employee`
- `employeeId` (Long, PK, Auto-Increment)
- `name` (String, Not Null)
- `casualBalance` (Integer, Default 12)
- `sickBalance` (Integer, Default 10)
- `@OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)` `List<LeaveRequest> leaveRequests`

### `LeaveRequest`
- `requestId` (Long, PK, Auto-Increment)
- `@ManyToOne(fetch = FetchType.LAZY, optional = false)` `@JoinColumn(name = "employee_id")` `Employee employee`
- `type` (`LeaveType`: `CASUAL`, `SICK`)
- `fromDate` (`LocalDate`, Not Null)
- `toDate` (`LocalDate`, Not Null)
- `requestedDays` (`Integer`, Not Null, calculated server-side)
- `status` (`LeaveStatus`: `PENDING`, `APPROVED`, `REJECTED`)
- `reason` (`String`, max 500 characters)
- `createdAt` (`LocalDateTime`, timestamp)
- `updatedAt` (`LocalDateTime`, timestamp)

---

## 5. REST API Endpoints

| HTTP Method | Endpoint | Description | Status Code |
|---|---|---|---|
| `POST` | `/api/employees` | Create a new employee (auto-initializes balances) | `201 CREATED` |
| `GET` | `/api/employees/{employeeId}` | Get employee profile & balances | `200 OK` |
| `GET` | `/api/employees/{employeeId}/balance` | Get employee leave balances | `200 OK` |
| `POST` | `/api/leaves` | Apply for leave (calculates days, sets `PENDING`) | `201 CREATED` |
| `PUT` | `/api/leaves/{requestId}/decision` | Approve or Reject a `PENDING` request | `200 OK` |
| `GET` | `/api/leaves/employee/{employeeId}` | Get leave history ordered by `fromDate DESC` | `200 OK` |

### Sample Requests & Responses

#### 1. Create Employee
**`POST /api/employees`**
```json
// Request Body
{
  "name": "Sakthisri"
}

// Response (201 CREATED)
{
  "employeeId": 1,
  "name": "Sakthisri",
  "casualBalance": 12,
  "sickBalance": 10
}
```

#### 2. Get Leave Balance
**`GET /api/employees/1/balance`**
```json
// Response (200 OK)
{
  "employeeId": 1,
  "casualBalance": 12,
  "sickBalance": 10
}
```

#### 3. Apply for Leave
**`POST /api/leaves`**
```json
// Request Body
{
  "employeeId": 1,
  "type": "CASUAL",
  "fromDate": "2026-08-27",
  "toDate": "2026-08-29",
  "reason": "Personal work"
}

// Response (201 CREATED)
{
  "requestId": 1,
  "employeeId": 1,
  "employeeName": "Sakthisri",
  "type": "CASUAL",
  "fromDate": "2026-08-27",
  "toDate": "2026-08-29",
  "requestedDays": 3,
  "status": "PENDING",
  "reason": "Personal work",
  "createdAt": "2026-08-26T19:00:00"
}
```

#### 4. Approve Leave Request
**`PUT /api/leaves/1/decision`**
```json
// Request Body
{
  "decision": "APPROVED"
}

// Response (200 OK)
{
  "requestId": 1,
  "employeeId": 1,
  "employeeName": "Sakthisri",
  "type": "CASUAL",
  "fromDate": "2026-08-27",
  "toDate": "2026-08-29",
  "requestedDays": 3,
  "status": "APPROVED",
  "reason": "Personal work",
  "createdAt": "2026-08-26T19:00:00"
}
```

---

## 6. Business Rules & Innovations

### Server-Side Business Rules
1. **Default Balances**: Casual = 12, Sick = 10 for every newly created employee.
2. **Server-Side Days Calculation**: `requestedDays = ChronoUnit.DAYS.between(fromDate, toDate) + 1`. The client cannot pass or alter `requestedDays` or `status`.
3. **Date Validation**: `fromDate` must be on or before `toDate`. `requestedDays` must always be $> 0$.
4. **Balance Sufficiency**: A leave application is rejected if `requestedDays > availableBalance`.
5. **State Transition Integrity**: Only requests in `PENDING` status can be decided. Attempting to approve or reject an already approved/rejected request results in `400 BAD REQUEST`.
6. **Balance Deductions**:
   - `APPROVED`: Deducts `requestedDays` from the respective leave balance.
   - `REJECTED`: Leave balance remains untouched.

### Innovations Implemented
- 🌟 **Innovation 1 — Overlapping Leave Prevention**:
  Prevents an employee from booking conflicting dates when they already have an existing `PENDING` or `APPROVED` leave request for that timeframe. Returns `409 CONFLICT` with details of the conflicting period. (`REJECTED` leaves are excluded from overlap checks).
- 🌟 **Innovation 2 — Leave Balance API**:
  Dedicated lightweight endpoint `GET /api/employees/{employeeId}/balance` for quick UI balance dashboards.
- 🌟 **Innovation 3 — Enhanced Validation & Error Messages**:
  Comprehensive field-level validation and contextual error responses through `@RestControllerAdvice`.
- 🌟 **Innovation 4 — Safe Atomic Approval (`@Transactional`)**:
  Re-validates current balance atomically inside the database transaction before deducting, preventing concurrency race conditions.
- 🌟 **Innovation 5 — Meaningful Leave History**:
  `GET /api/leaves/employee/{employeeId}` is always sorted chronologically by `fromDate DESC`.

---

## 7. Structured SLF4J Logging

All key events are logged with structured context:
- `INFO`: Successful employee creation, leave application, approval, rejection, and balance deduction.
- `WARN`: Validation failures, insufficient balance attempts, overlapping leave conflicts, invalid state transitions, and 404s.
- `ERROR`: Unhandled server exceptions.

Sample log output:
```log
2026-08-26 19:00:01.123 [http-nio-8080-exec-1] INFO  c.s.l.s.i.EmployeeServiceImpl - Employee created successfully | employeeId: 1 | name: 'Sakthisri' | casualBalance: 12 | sickBalance: 10
2026-08-26 19:00:02.456 [http-nio-8080-exec-2] INFO  c.s.l.s.i.LeaveServiceImpl - Leave request created successfully | requestId: 1 | employeeId: 1 | type: CASUAL | requestedDays: 3 | status: PENDING
2026-08-26 19:00:03.789 [http-nio-8080-exec-3] INFO  c.s.l.s.i.LeaveServiceImpl - Leave request approved | requestId: 1 | employeeId: 1 | leaveType: CASUAL | deductedDays: 3 | newCasualBalance: 9 | newSickBalance: 10
2026-08-26 19:00:04.012 [http-nio-8080-exec-4] WARN  c.s.l.s.i.LeaveServiceImpl - Overlapping leave conflict: Employee already has a leave request overlapping this date range: [2026-08-27 to 2026-08-29] with status APPROVED | employeeId: 1
```

---

## 8. Database Setup

### Option A: Using Docker (Recommended)
Launch the pre-configured MySQL 8 container:
```bash
docker compose up -d
```

### Option B: Local MySQL Server
1. Start your local MySQL instance.
2. Create the database:
```sql
CREATE DATABASE IF NOT EXISTS leave_management;
```
3. Set environment variables or configure `.env`:
```properties
DB_HOST=localhost
DB_PORT=3306
DB_NAME=leave_management
DB_USERNAME=root
DB_PASSWORD=yourpassword
```

---

## 9. Running the Application

### 1. Build and Run Tests
```bash
mvn clean test
```

### 2. Run the Spring Boot Application
```bash
mvn spring-boot:run
```
The application will start on `http://localhost:8080`.

---

## 10. API Documentation (Swagger / OpenAPI)

Once the application is running, access Swagger UI in your browser:

- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **OpenAPI 3 Spec (JSON)**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

---

## 11. Postman Collection

A complete Postman collection is provided at:
📂 `postman/Employee_Leave_Management_System.postman_collection.json`

### 13 Automated Test Scenarios Included:
1. **Create employee** (`POST /api/employees`)
2. **Get employee** (`GET /api/employees/{id}`)
3. **Get leave balance** (`GET /api/employees/{id}/balance`)
4. **Apply casual leave** (`POST /api/leaves` — 3 days)
5. **Apply sick leave** (`POST /api/leaves` — 2 days)
6. **Apply leave exceeding balance** (Negative test — `400 Bad Request`)
7. **Apply invalid date range** (`fromDate > toDate`, Negative test — `400 Bad Request`)
8. **Approve leave** (`PUT /api/leaves/{id}/decision` — status `APPROVED`, balance deducted)
9. **Reject leave** (`PUT /api/leaves/{id}/decision` — status `REJECTED`, balance unchanged)
10. **Try approving an already approved request** (Negative test — `400 Bad Request`)
11. **Try rejecting an already rejected request** (Negative test — `400 Bad Request`)
12. **Get leave history** (`GET /api/leaves/employee/{id}` — ordered `fromDate DESC`)
13. **Test overlapping leave** (Innovation 1 — `409 Conflict`)

### How to Import & Run in Postman:
1. Open Postman.
2. Click **Import** → Choose `postman/Employee_Leave_Management_System.postman_collection.json`.
3. Set the `baseUrl` variable (defaults to `http://localhost:8080`).
4. Click **Run Collection** to execute all 13 test scenarios sequentially with automated assertions!

---

## 12. Automated Testing

Run the comprehensive unit and integration test suite:
```bash
mvn test
```
The test suite executes against the in-memory H2 database with zero external dependencies.
