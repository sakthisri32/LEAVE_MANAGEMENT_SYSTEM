# Employee Leave Management System — Softnix  Backend

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Data JPA](https://img.shields.io/badge/Spring%20Data-JPA-blue.svg)](https://spring.io/projects/spring-data-jpa)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![Swagger](https://img.shields.io/badge/Swagger-OpenAPI%203.0-green.svg)](http://localhost:8080/swagger-ui.html)
[![License](https://img.shields.io/badge/License-Apache%202.0-lightgrey.svg)](LICENSE)

A complete, production-ready **Employee Leave Management System REST API** developed for the **Softnix Solutions Round 2 Backend Technical Assessment**. Built with Java 21, Spring Boot 3.3.3, Spring Data JPA, Hibernate, MySQL 8.0, OpenAPI 3 (Swagger), and comprehensive automated JUnit 5 & MockMvc test suites.

---

## 📌 Live Demo Link (if deployed)

- **Swagger UI Interactive Documentation**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) (or `http://<deployed-host>:8080/swagger-ui.html`)
- **Root URL Redirect**: [http://localhost:8080/](http://localhost:8080/) (Automatically redirects directly to Swagger UI)
- **OpenAPI 3 JSON Specification**: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- **Live Deployed URL**: *Add your deployed cloud endpoint here if hosted (e.g., `https://leave-management-api.onrender.com` / AWS / Railway / GCP)*

---

## 📋 Table of Contents

1. [Project Title & Overview](#-project-title--overview)
2. [Live Demo Link](#-live-demo-link-if-deployed)
3. [Setup Instructions](#-setup-instructions)
4. [Database Setup](#-database-setup)
5. [API Testing Instructions (Postman)](#-api-testing-instructions)
6. [Test Instructions](#-test-instructions)
7. [System Architecture & Package Structure](#-system-architecture--package-structure)
8. [Database Schema & Data Model](#-database-schema--data-model)
9. [Business Rules & Innovations](#-business-rules--innovations)
10. [REST API Endpoints Reference & Examples](#-rest-api-endpoints-reference--examples)
11. [Error Handling & Status Codes](#-error-handling--status-codes)

---

## 📖 Project Title & Overview

The **Employee Leave Management System** is a robust backend service designed to track employee leave allowances and orchestrate leave requests through a strict approval lifecycle.

### Core Workflow:
1. **Employee Initialization**: Register an employee with auto-assigned allowances of **12 Casual Leave** days and **10 Sick Leave** days.
2. **Leave Application**: Employees submit leave requests specifying `fromDate` and `toDate`. The server validates dates, ensures balance sufficiency, checks for overlapping leaves, calculates `requestedDays` server-side, and records the request in `PENDING` status.
3. **Approval / Rejection Workflow**:
   - **`APPROVED`**: Atomically deducts `requestedDays` from the employee's balance inside a database transaction (`@Transactional`).
   - **`REJECTED`**: Marks the request as rejected without altering the employee's leave balance.
4. **Balance Invariant**: Balances are deducted **ONLY** when a request is approved, never upon application or rejection.

```
+-----------------------------------------------------------------------------------+
|                                 LIFECYCLE FLOW                                    |
+-----------------------------------------------------------------------------------+
|                                                                                   |
|  [ POST /api/employees ] ──► Initial Balance: 12 Casual Leaves, 10 Sick Leaves    |
|                                     │                                             |
|                                     ▼                                             |
|  [ POST /api/leaves ]    ──► Server calculates requestedDays                      |
|                              Validates balance & checks overlapping conflicts     |
|                              Status: PENDING                                      |
|                                     │                                             |
|                     ┌───────────────┴───────────────┐                             |
|                     ▼                               ▼                             |
|      [ PUT .../decision: APPROVED ]   [ PUT .../decision: REJECTED ]              |
|                     │                               │                             |
|                     ▼                               ▼                             |
|      • Atomic balance deduction        • Balance remains unchanged                |
|      • Status: APPROVED                • Status: REJECTED                         |
+-----------------------------------------------------------------------------------+
```

---

## 🚀 Setup Instructions

### Prerequisites
- **Java Development Kit (JDK) 21** or later
- **Maven** (or use the included Maven Wrapper with zero pre-installation)
- **MySQL 8.0** (or **Docker** for running MySQL in a container)

### 1. Clone the Repository
```bash
git clone <repository-url>
cd Backend
```

### 2. Build and Install Dependencies
Compile the project and install all required Maven dependencies:
```bash
# Using standard Maven
mvn clean install

# Using Maven Wrapper (Windows PowerShell / CMD)
.\mvnw.cmd clean install

# Using Maven Wrapper (Linux / macOS)
./mvnw clean install
```

### 3. Run the Spring Boot Application
Launch the backend server:
```bash
# Using standard Maven
mvn spring-boot:run

# Using Maven Wrapper (Windows PowerShell / CMD)
.\mvnw.cmd spring-boot:run

# Using Maven Wrapper (Linux / macOS)
./mvnw spring-boot:run
```
The application will start on: **`http://localhost:8080`**

---

## 🗄️ Database Setup

The application uses **MySQL 8.0** for persistence and **H2 in-memory database** for automated test execution.

### Option A: Docker Compose (Quickest & Isolated)
Start a pre-configured MySQL 8 container with one command:
```bash
docker compose up -d
```
*To stop the container:* `docker compose down`

---

### Option B: Local MySQL Instance
1. Open your MySQL client (e.g., MySQL Workbench, MySQL CLI).
2. Create the database:
```sql
CREATE DATABASE IF NOT EXISTS leave_management;
```

---

### Configuration Details (`application.yml` placeholders)
The database connection is managed via `src/main/resources/application.yml` and can be overridden via environment variables or a `.env` file:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3306}/${DB_NAME:leave_management}?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:ragasapa}
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        format_sql: true
        dialect: org.hibernate.dialect.MySQLDialect
    open-in-view: false
```

#### Environment Variables Reference:
| Variable | Default Value | Description |
|---|---|---|
| `SERVER_PORT` | `8080` | Application HTTP port |
| `DB_HOST` | `localhost` | MySQL host |
| `DB_PORT` | `3306` | MySQL port |
| `DB_NAME` | `leave_management` | Database name |
| `DB_USERNAME` | `root` | Database username |
| `DB_PASSWORD` | `ragasapa` | Database password |
| `LOG_LEVEL` | `INFO` | Application log level (`DEBUG`, `INFO`, `WARN`, `ERROR`) |

---

## 🧪 API Testing Instructions (Postman Collection)

A complete, pre-configured Postman Collection with **13 automated test scenarios** (including assertions) is provided in the repository:
📂 **`postman/Employee_Leave_Management_System.postman_collection.json`**

### Step-by-Step Import & Execution:
1. Open **Postman**.
2. Click the **Import** button in the top-left corner.
3. Choose the file: `postman/Employee_Leave_Management_System.postman_collection.json`.
4. Verify the collection variable `baseUrl` is set to `http://localhost:8080` (default).
5. Right-click the imported collection **Employee Leave Management System** and select **Run collection**.
6. Click **Run Employee Leave Management System** to execute all 13 requests with automated assertions.

### 13 Automated Test Scenarios Covered:
| # | Scenario / Endpoint | Method | Expected HTTP Status | Verified Assertion |
|---|---|---|---|---|
| 1 | Create Employee | `POST /api/employees` | `201 Created` | Returns `employeeId`, default balances (12 casual, 10 sick) |
| 2 | Get Employee Details | `GET /api/employees/{id}` | `200 OK` | Verifies employee profile and balance match |
| 3 | Get Leave Balance | `GET /api/employees/{id}/balance` | `200 OK` | Verifies lightweight balance endpoint |
| 4 | Apply Casual Leave (3 Days) | `POST /api/leaves` | `201 Created` | Server computes `requestedDays = 3`, status `PENDING` |
| 5 | Apply Sick Leave (2 Days) | `POST /api/leaves` | `201 Created` | Server computes `requestedDays = 2`, status `PENDING` |
| 6 | Apply Leave Exceeding Balance | `POST /api/leaves` | `400 Bad Request` | Fails with message explaining insufficient balance |
| 7 | Invalid Date Range (`fromDate > toDate`) | `POST /api/leaves` | `400 Bad Request` | Fails validation when start date is after end date |
| 8 | Approve Leave Request | `PUT /api/leaves/{id}/decision` | `200 OK` | Status becomes `APPROVED`; balance deducted |
| 9 | Reject Leave Request | `PUT /api/leaves/{id}/decision` | `200 OK` | Status becomes `REJECTED`; balance preserved |
| 10 | Re-deciding Already Processed Request | `PUT /api/leaves/{id}/decision` | `400 Bad Request` | Cannot re-approve/reject non-PENDING request |
| 11 | Non-Existent Request Decision | `PUT /api/leaves/{id}/decision` | `404 Not Found` | Returns resource not found error |
| 12 | Get Employee Leave History | `GET /api/leaves/employee/{id}` | `200 OK` | Returns full history sorted by `fromDate DESC` |
| 13 | Overlapping Leave Conflict (Innovation 1) | `POST /api/leaves` | `409 Conflict` | Prevents booking overlapping date ranges |

---

## 🔬 Test Instructions

The project includes an automated test suite featuring unit tests and full-stack MockMvc integration tests. Tests run against an isolated **in-memory H2 database** requiring no external services.

### Run All Tests:
```bash
# Using standard Maven
mvn test

# Using Maven Wrapper (Windows)
.\mvnw.cmd test

# Using Maven Wrapper (Linux / macOS)
./mvnw test
```

### Test Suite Structure:
- **`EmployeeServiceTest`** (`src/test/.../service/EmployeeServiceTest.java`): Unit tests covering employee creation and balance lookup.
- **`LeaveServiceTest`** (`src/test/.../service/LeaveServiceTest.java`): Unit tests for date calculations, balance insufficiency checks, overlapping conflict validation, and atomic approval/rejection logic.
- **`EmployeeControllerIntegrationTest`** (`src/test/.../controller/EmployeeControllerIntegrationTest.java`): MockMvc integration tests for all employee REST endpoints.
- **`LeaveControllerIntegrationTest`** (`src/test/.../controller/LeaveControllerIntegrationTest.java`): MockMvc integration tests for leave applications, lifecycle state transitions, overlap detection (`409`), and error handling.

---

## 🏛️ System Architecture & Package Structure

$$\textbf{HTTP Request} \longrightarrow \textbf{Controller} \longrightarrow \textbf{Service} \longrightarrow \textbf{Repository} \longrightarrow \textbf{MySQL Database}$$

```
com.softnix.leavemanagement
├── config
│   └── OpenApiConfig.java              # Swagger 3 / OpenAPI UI configuration
├── controller
│   ├── EmployeeController.java         # REST endpoints for employees and balances
│   ├── LeaveController.java            # REST endpoints for leave application, decisions & history
│   └── RootController.java             # Root '/' redirect to Swagger UI
├── dto
│   ├── request
│   │   ├── CreateEmployeeRequest.java  # DTO for employee registration
│   │   ├── ApplyLeaveRequest.java      # DTO for leave application
│   │   └── LeaveDecisionRequest.java   # DTO for approve/reject decision
│   └── response
│       ├── EmployeeResponse.java       # Employee entity response
│       ├── LeaveBalanceResponse.java   # Dedicated balance response
│       ├── LeaveRequestResponse.java   # Detailed leave request response
│       └── ErrorResponse.java          # Standardized error response
├── entity
│   ├── Employee.java                   # JPA Entity with @OneToMany leaveRequests
│   └── LeaveRequest.java               # JPA Entity with @ManyToOne employee relationship
├── enums
│   ├── LeaveType.java                  # CASUAL, SICK
│   ├── LeaveStatus.java                # PENDING, APPROVED, REJECTED
│   └── DecisionType.java               # APPROVED, REJECTED
├── exception
│   ├── ResourceNotFoundException.java          # HTTP 404
│   ├── InsufficientLeaveBalanceException.java  # HTTP 400
│   ├── InvalidLeaveRequestException.java       # HTTP 400
│   ├── InvalidLeaveStatusException.java        # HTTP 400
│   ├── OverlappingLeaveException.java          # HTTP 409
│   └── GlobalExceptionHandler.java             # @RestControllerAdvice centralized handler
├── repository
│   ├── EmployeeRepository.java         # Spring Data JPA repository for Employee
│   └── LeaveRequestRepository.java     # JPA repository with custom JPQL overlap query
├── service
│   ├── EmployeeService.java            # Employee business logic interface
│   ├── LeaveService.java               # Leave lifecycle interface
│   └── impl
│       ├── EmployeeServiceImpl.java    # Employee service implementation
│       └── LeaveServiceImpl.java       # Leave service implementation with @Transactional safety
└── util
    └── DateUtils.java                  # Date range calculations and validation helpers
```

---

## 🗃️ Database Schema & Data Model

```
+-----------------------------------+             +---------------------------------------+
|             EMPLOYEE              |             |             LEAVE_REQUEST             |
+-----------------------------------+             +---------------------------------------+
| PK  employee_id  BIGINT AUTO_INC  | 1         * | PK  request_id      BIGINT AUTO_INC   |
|     name         VARCHAR(255) NN  |<------------| FK  employee_id     BIGINT NN         |
|     casual_bal   INT DEFAULT 12   |             |     type            VARCHAR(20) NN    |
|     sick_bal     INT DEFAULT 10   |             |     from_date       DATE NN           |
|     created_at   DATETIME(6)      |             |     to_date         DATE NN           |
|     updated_at   DATETIME(6)      |             |     requested_days  INT NN            |
+-----------------------------------+             |     status          VARCHAR(20) NN    |
                                                  |     reason          VARCHAR(500)      |
                                                  |     created_at      DATETIME(6)       |
                                                  |     updated_at      DATETIME(6)       |
                                                  +---------------------------------------+
```

---

## 💡 Business Rules & Innovations

1. **Default Balances**: Every new employee is initialized with `casualBalance = 12` and `sickBalance = 10`.
2. **Server-Side Inclusive Days Calculation**: `requestedDays = ChronoUnit.DAYS.between(fromDate, toDate) + 1`. The client cannot tamper with `requestedDays` or `status`.
3. **Date Validation**: `fromDate` must be on or before `toDate`. `requestedDays` must always be $\ge 1$.
4. **Sufficiency Check**: A leave request is rejected if `requestedDays > availableBalance`.
5. **State Transition Integrity**: Only requests in `PENDING` status can be decided. Trying to approve/reject an already resolved request returns `400 Bad Request`.
6. **Balance Deductions**:
   - `APPROVED`: Deducts `requestedDays` atomically within a `@Transactional` boundary.
   - `REJECTED`: Retains existing balances intact.
7. **Overlapping Leave Conflict Prevention (`409 Conflict`)**: Prevents an employee from creating conflicting leave periods with existing `PENDING` or `APPROVED` requests.

---

## 📡 REST API Endpoints Reference & Examples

### Summary Table
| Method | Endpoint | Description | Success Status | Error Status |
|---|---|---|---|---|
| `POST` | `/api/employees` | Register a new employee | `201 Created` | `400` |
| `GET` | `/api/employees/{employeeId}` | Get employee profile & balances | `200 OK` | `404` |
| `GET` | `/api/employees/{employeeId}/balance` | Get employee leave balances | `200 OK` | `404` |
| `POST` | `/api/leaves` | Submit a leave application | `201 Created` | `400`, `404`, `409` |
| `PUT` | `/api/leaves/{requestId}/decision` | Approve or Reject a leave request | `200 OK` | `400`, `404` |
| `GET` | `/api/leaves/employee/{employeeId}` | Get employee leave history | `200 OK` | `404` |

---

### Request & Response Examples with cURL

#### 1. Create Employee (`POST /api/employees`)
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{"name": "Sakthisri"}'
```
**Response (`201 Created`):**
```json
{
  "employeeId": 1,
  "name": "Sakthisri",
  "casualBalance": 12,
  "sickBalance": 10
}
```

#### 2. Get Employee Details (`GET /api/employees/{employeeId}`)
```bash
curl -X GET http://localhost:8080/api/employees/1
```
**Response (`200 OK`):**
```json
{
  "employeeId": 1,
  "name": "Sakthisri",
  "casualBalance": 12,
  "sickBalance": 10
}
```

#### 3. Get Leave Balance (`GET /api/employees/{employeeId}/balance`)
```bash
curl -X GET http://localhost:8080/api/employees/1/balance
```
**Response (`200 OK`):**
```json
{
  "employeeId": 1,
  "casualBalance": 12,
  "sickBalance": 10
}
```

#### 4. Apply for Leave (`POST /api/leaves`)
```bash
curl -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "type": "CASUAL",
    "fromDate": "2026-09-01",
    "toDate": "2026-09-03",
    "reason": "Personal work"
  }'
```
**Response (`201 Created`):**
```json
{
  "requestId": 1,
  "employeeId": 1,
  "employeeName": "Sakthisri",
  "type": "CASUAL",
  "fromDate": "2026-09-01",
  "toDate": "2026-09-03",
  "requestedDays": 3,
  "status": "PENDING",
  "reason": "Personal work",
  "createdAt": "2026-08-30T08:00:00"
}
```

#### 5. Approve or Reject Leave Request (`PUT /api/leaves/{requestId}/decision`)
```bash
# To Approve:
curl -X PUT http://localhost:8080/api/leaves/1/decision \
  -H "Content-Type: application/json" \
  -d '{"decision": "APPROVED"}'

# To Reject:
curl -X PUT http://localhost:8080/api/leaves/1/decision \
  -H "Content-Type: application/json" \
  -d '{"decision": "REJECTED"}'
```
**Response (`200 OK`):**
```json
{
  "requestId": 1,
  "employeeId": 1,
  "employeeName": "Sakthisri",
  "type": "CASUAL",
  "fromDate": "2026-09-01",
  "toDate": "2026-09-03",
  "requestedDays": 3,
  "status": "APPROVED",
  "reason": "Personal work",
  "createdAt": "2026-08-30T08:00:00"
}
```

#### 6. Get Leave History (`GET /api/leaves/employee/{employeeId}`)
```bash
curl -X GET http://localhost:8080/api/leaves/employee/1
```
**Response (`200 OK`):**
```json
[
  {
    "requestId": 1,
    "employeeId": 1,
    "employeeName": "Sakthisri",
    "type": "CASUAL",
    "fromDate": "2026-09-01",
    "toDate": "2026-09-03",
    "requestedDays": 3,
    "status": "APPROVED",
    "reason": "Personal work",
    "createdAt": "2026-08-30T08:00:00"
  }
]
```

---

## ⚠️ Error Handling & Status Codes

All errors conform to a unified error schema via `@RestControllerAdvice`:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Requested 15 days exceeds available CASUAL balance of 12 days",
  "timestamp": "2026-08-30T08:15:00",
  "errors": []
}
```

| HTTP Status | Exception Class | Reason |
|---|---|---|
| `400 Bad Request` | `MethodArgumentNotValidException` | Payload validation failure (blank name, null dates, invalid format) |
| `400 Bad Request` | `InvalidLeaveRequestException` | Invalid date range (`fromDate > toDate`) or days $\le 0$ |
| `400 Bad Request` | `InsufficientLeaveBalanceException` | Requested days exceed available balance |
| `400 Bad Request` | `InvalidLeaveStatusException` | Decision attempted on a non-`PENDING` request |
| `404 Not Found` | `ResourceNotFoundException` | Employee ID or Leave Request ID not found |
| `409 Conflict` | `OverlappingLeaveException` | Overlapping active leave request for the specified employee & dates |
| `500 Internal Server Error` | `Exception` | Unhandled internal server error |
