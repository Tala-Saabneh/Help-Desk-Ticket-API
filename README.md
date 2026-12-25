# Help Desk Ticket API

### Spring Boot REST API | SQL Server | MongoDB

A backend application for managing employee support tickets through a structured workflow. The system allows requesters to create tickets, administrators to assign agents, and agents to process and resolve issues. It also maintains comments and an activity timeline using MongoDB while storing users and ticket records in Microsoft SQL Server.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Key Features](#2-key-features)
3. [Technology Stack](#3-technology-stack)
4. [System Architecture](#4-system-architecture)
5. [Database Design](#5-database-design)
6. [Ticket Workflow](#6-ticket-workflow)
7. [API Documentation](#7-api-documentation)
8. [Configuration](#8-configuration)
9. [Getting Started](#9-getting-started)
10. [Running the Application](#10-running-the-application)
11. [Testing](#11-testing)
12. [Postman Collection](#12-postman-collection)
13. [Monitoring and Health Checks](#13-monitoring-and-health-checks)
14. [Logging and Scheduling](#14-logging-and-scheduling)
15. [Project Structure](#15-project-structure)
16. [Error Handling](#16-error-handling)

---

## 1. Project Overview

The Help Desk Ticket API is a versioned RESTful backend application designed to manage support requests within an organization.

The application follows a role-based ticket management workflow involving three user roles:

- **REQUESTER:** Creates support tickets, follows their progress, and closes resolved tickets.
- **AGENT:** Claims available tickets, works on assigned tickets, updates their status, and adds comments.
- **ADMIN:** Assigns support tickets to agents.

The system uses a hybrid database architecture:

- **Microsoft SQL Server** stores users and the current state of tickets.
- **MongoDB** stores ticket comments and immutable activity events.

This separation keeps relational business data independent from document-based activity and communication records.

## 2. Key Features

### Ticket Management
- Create support tickets with a title, description, and priority.
- Automatically assign an initial status and due date.
- Retrieve tickets with pagination and optional filters.
- Assign tickets to agents through an administrator.
- Allow agents to claim unassigned tickets.

### Ticket Workflow
- Enforce the permitted ticket status transitions.
- Prevent invalid, skipped, or reversed transitions.
- Restrict operations according to user roles.
- Allow requesters to close tickets after resolution.

### Comments and Activity Timeline
- Add comments to tickets.
- Retrieve comments associated with a ticket.
- Record important ticket activities in MongoDB.
- Store activity events separately from the relational ticket record.

### Overdue Ticket Monitoring
- Periodically scan unresolved tickets.
- Identify tickets that have passed their due dates.
- Record a WARNING activity for overdue tickets.
- Avoid creating duplicate warnings during normal scheduled execution.
- Handle MongoDB failures without preventing later retry attempts.

### Supporting Engineering Features
- Layered application architecture.
- Constructor-based dependency injection.
- Request validation.
- Centralized exception handling.
- Aspect-oriented logging (AOP).
- Scheduled background processing.
- Swagger / OpenAPI documentation.
- Spring Boot Actuator endpoints.

## 3. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Application framework |
| Spring Web MVC | REST API development |
| Spring Data JPA | Relational data access |
| Hibernate | ORM implementation |
| Microsoft SQL Server | Relational database |
| Spring Data MongoDB | Document database access |
| MongoDB | Comments and activity storage |
| Maven | Dependency and build management |
| Jakarta Validation | Request validation |
| Spring AOP | Operation logging |
| Spring Scheduling | Background scheduled tasks |
| Springdoc OpenAPI | API documentation |
| Spring Boot Actuator | Application monitoring |
| JUnit / Mockito | Automated testing |
| Postman | API testing |

## 4. System Architecture

The application follows a layered architecture that separates HTTP handling, business logic, data access, and database responsibilities.

### Architecture Overview

```text
                  Client / Postman
                         |
                         v
                  REST Controller
                         |
                         v
                     Service
                    /       \
                   v         v
           JPA Repository   Event Publisher
                   |              |
                   v              v
              SQL Server     After Commit Event
                                  |
                                  v
                           Activity Listener
                                  |
                                  v
                           Mongo Repository
                                  |
                                  v
                               MongoDB

                  Scheduled Ticket Scanner
                           |
                           v
                     SQL Server Query
                           |
                           v
                    MongoDB WARNING Event
```

### Main Layers

**Controller Layer**

Handles incoming HTTP requests, reads headers and request bodies, validates input, and returns HTTP responses.

**Service Layer**

Contains business logic, role checks, ticket workflow rules, and coordination between repositories.

**Repository Layer**

Provides database access through Spring Data JPA and Spring Data MongoDB.

**Mapper Layer**

Converts entities and MongoDB documents into API response DTOs.

**Event Layer**

Publishes and processes ticket activity events after successful SQL transactions.

**Scheduler Layer**

Periodically checks unresolved tickets and records overdue warnings.

**Aspect Layer**

Logs mutating service operations using Spring AOP without changing business behavior.

## 5. Database Design

The application uses two databases, each responsible for a specific type of data.

### 5.1 Microsoft SQL Server

SQL Server is the primary relational database.

It stores:

**Users**

Contains the application users and their roles.

| Field | Description |
|---|---|
| id | Unique user identifier |
| name | User name |
| email | User email address |
| role | ADMIN, AGENT, or REQUESTER |

**Tickets**

Stores the current state and main information of each support ticket.

| Field | Description |
|---|---|
| id | Unique ticket identifier |
| title | Ticket title |
| description | Detailed issue description |
| status | Current ticket status |
| priority | Ticket priority |
| requester_id | ID of the user who created the ticket |
| assigned_agent_id | ID of the assigned agent |
| created_at | Ticket creation date |
| due_at | Expected resolution deadline |

JPA and Hibernate manage the relational entities and schema generation.

### 5.2 MongoDB

MongoDB stores document-based information associated with tickets.

**Ticket Comments**

Stores comments added by requesters and assigned agents.

**Activity Events**

Stores important events in the ticket lifecycle, including creation, assignment, claiming, status changes, and overdue warnings.

Activity documents contain the ticket identifier and event information rather than a complete copy of the ticket.

### Data Ownership

| Database | Responsibility |
|---|---|
| SQL Server | Users and current ticket records |
| MongoDB | Comments and immutable activity events |

SQL Server remains the source of truth for user roles, ticket ownership, assignment, and workflow decisions.

## 6. Ticket Workflow

The application enforces the following ticket lifecycle:

```text
OPEN
  |
  v
IN_PROGRESS
  |
  v
RESOLVED
  |
  v
CLOSED
```

### Status Descriptions

| Status | Description |
|---|---|
| OPEN | Ticket has been created and is awaiting processing |
| IN_PROGRESS | An agent is working on the ticket |
| RESOLVED | The reported issue has been resolved |
| CLOSED | The requester has closed the resolved ticket |

### Role Responsibilities

| Operation | Authorized Role |
|---|---|
| Create a ticket | REQUESTER |
| Assign a ticket | ADMIN |
| Claim an unassigned ticket | AGENT |
| Move a ticket through processing | Assigned AGENT |
| Close a resolved ticket | REQUESTER |
| Add a comment | REQUESTER or assigned AGENT |

Invalid transitions and unauthorized operations are rejected by the service layer.

## 7. API Documentation

### Base URL

```text
http://localhost:8081/api/v1
```

All ticket endpoints are versioned under `/api/v1`.

### 7.1 Create a Ticket

**POST** `/tickets`

Creates a new support ticket.

Required header:

```http
X-Requester-Id: 1
Content-Type: application/json
```

Request body:

```json
{
  "title": "Cannot access my account",
  "description": "I cannot log in to my account.",
  "priority": "HIGH"
}
```

Priority values:

- HIGH
- MEDIUM
- LOW

Success response: `201 Created`

### 7.2 Assign a Ticket

**PUT** `/tickets/{ticketId}/assign`

Assigns a ticket to an agent. This operation requires an administrator.

Required header:

```http
X-Admin-Id: 3
Content-Type: application/json
```

Request body:

```json
{
  "agentId": 2
}
```

Success response: `200 OK`

### 7.3 Claim a Ticket

**PATCH** `/tickets/{ticketId}/claim`

Allows an agent to claim an unassigned ticket.

Required header:

```http
X-Agent-Id: 2
```

Success response: `200 OK`

### 7.4 Update Ticket Status

**PUT** `/tickets/{ticketId}/status`

Updates the ticket status according to the permitted workflow.

Required header:

```http
X-Actor-Id: 2
Content-Type: application/json
```

Request body:

```json
{
  "status": "IN_PROGRESS"
}
```

Supported status values:

- IN_PROGRESS
- RESOLVED
- CLOSED

Success response: `200 OK`

### 7.5 Add a Comment

**POST** `/tickets/{ticketId}/comments`

Adds a comment to a ticket.

Required header:

```http
X-Actor-Id: 2
Content-Type: application/json
```

Request body:

```json
{
  "content": "I am investigating this issue."
}
```

Success response: `201 Created`

### 7.6 Retrieve Ticket Comments

**GET** `/tickets/{ticketId}/comments`

Returns the comments associated with the specified ticket.

Success response: `200 OK`

### 7.7 Retrieve Ticket Activities

**GET** `/tickets/{ticketId}/activities`

Returns the activity timeline associated with the specified ticket.

Success response: `200 OK`

### 7.8 Retrieve Tickets with Filtering and Pagination

**GET** `/tickets`

Returns a paginated list of tickets.

Available query parameters:

| Parameter | Description | Default |
|---|---|---|
| page | Page number (zero-based) | 0 |
| size | Number of records per page | 10 |
| status | Filter by ticket status | Optional |
| priority | Filter by ticket priority | Optional |

Examples:

```http
GET /api/v1/tickets
```

```http
GET /api/v1/tickets?page=0&size=10
```

```http
GET /api/v1/tickets?status=OPEN
```

```http
GET /api/v1/tickets?priority=HIGH
```

```http
GET /api/v1/tickets?status=IN_PROGRESS&priority=MEDIUM&page=0&size=5
```

The response uses a generic `PageResponse<T>` structure.

### API Endpoint Summary

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/tickets` | Create ticket |
| PUT | `/api/v1/tickets/{id}/assign` | Assign ticket |
| PATCH | `/api/v1/tickets/{id}/claim` | Claim ticket |
| PUT | `/api/v1/tickets/{id}/status` | Update status |
| POST | `/api/v1/tickets/{id}/comments` | Add comment |
| GET | `/api/v1/tickets/{id}/comments` | Get comments |
| GET | `/api/v1/tickets/{id}/activities` | Get activity timeline |
| GET | `/api/v1/tickets` | Get tickets with filters and pagination |

### Swagger UI

Interactive API documentation is available at:

```text
http://localhost:8081/swagger-ui.html
```

OpenAPI documentation:

```text
http://localhost:8081/v3/api-docs
```

## 8. Configuration

The application uses `application.properties` for configuration.

### SQL Server Configuration

```properties
spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=helpdesk_db;encrypt=true;trustServerCertificate=true
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.datasource.driver-class-name=com.microsoft.sqlserver.jdbc.SQLServerDriver
```

### JPA Configuration

```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### MongoDB Configuration

```properties
spring.data.mongodb.uri=mongodb://localhost:27017/helpdesk_db
```

### Scheduler Configuration

```properties
ticket.scheduler.fixed-delay=60000
```

The scheduled task runs with a configurable fixed delay. The default value is 60,000 milliseconds (60 seconds).

### Server Configuration

```properties
server.port=8081
```

### Actuator Configuration

```properties
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=never

management.info.env.enabled=true

info.app.name=Help Desk Ticket API
info.app.description=Support ticket management system using SQL Server and MongoDB
info.app.version=1.0.0
```

### Environment Variables

Set the following environment variables before starting the application:

| Variable | Description |
|---|---|
| DB_USERNAME | SQL Server database username |
| DB_PASSWORD | SQL Server database password |

Do not commit real database credentials or other secrets to version control.

## 9. Getting Started

### Prerequisites

Make sure the following software is installed:

- Java Development Kit (JDK) 21
- Microsoft SQL Server
- MongoDB
- Git
- Maven Wrapper (included in the project)

### Step 1: Clone the Repository

```bash
git clone https://github.com/Tala-Saabneh/Help-Desk-Ticket-API.git
```

Navigate to the project directory:

```bash
cd Help-Desk-Ticket-API
```

### Step 2: Create the SQL Server Database

Create the database:

```sql
CREATE DATABASE helpdesk_db;
```

The application uses Hibernate schema generation with:

```properties
spring.jpa.hibernate.ddl-auto=update
```

The required relational tables are generated or updated when the application starts.

### Step 3: Prepare User Records

Create the required users in the `users` table before testing the API.

Example SQL:

```sql
USE helpdesk_db;

IF NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'requester@test.com'
)
INSERT INTO users (name, email, role)
VALUES ('Test Requester', 'requester@test.com', 'REQUESTER');

IF NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'agent@test.com'
)
INSERT INTO users (name, email, role)
VALUES ('Test Agent', 'agent@test.com', 'AGENT');

IF NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'admin@test.com'
)
INSERT INTO users (name, email, role)
VALUES ('Test Admin', 'admin@test.com', 'ADMIN');

SELECT * FROM users;
```

Use the actual generated user IDs in API request headers.

### Step 4: Start MongoDB

Make sure the MongoDB service is running locally and accessible at:

```text
mongodb://localhost:27017
```

### Step 5: Configure Environment Variables

On Windows CMD:

```cmd
set "DB_USERNAME=your_sql_username"
set "DB_PASSWORD=your_sql_password"
```

On Linux or macOS:

```bash
export DB_USERNAME=your_sql_username
export DB_PASSWORD=your_sql_password
```

Replace the example values with your local database credentials.

## 10. Running the Application

### Run with Maven Wrapper

On Windows:

```cmd
mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

The application starts on:

```text
http://localhost:8081
```

### Build the Application

Windows:

```cmd
mvnw.cmd clean package
```

Linux or macOS:

```bash
./mvnw clean package
```

### Run the Executable JAR

```bash
java -jar target/help-desk-api-0.0.1-SNAPSHOT.jar
```

## 11. Testing

The project includes automated tests using JUnit and Mockito.

The current service test suite covers happy-path scenarios, including:

- Successful ticket creation.
- Successful ticket claiming.

### Run Tests

Windows:

```cmd
mvnw.cmd clean test
```

Linux or macOS:

```bash
./mvnw clean test
```

### Build and Verify

```bash
./mvnw clean package
```

The Maven build executes the configured tests before packaging the application.

## 12. Postman Collection

An exported Postman Collection is included in:

```text
postman/Help-Desk-Ticket-API.postman_collection.json
```

### Import the Collection

1. Open Postman.
2. Click **Import**.
3. Select **Files**.
4. Choose the collection JSON file.
5. Click **Import**.

### Configure Collection Variables

Set the following collection variables according to your local database:

| Variable | Example |
|---|---|
| baseUrl | `http://localhost:8081` |
| requesterId | `1` |
| agentId | `2` |
| adminId | `3` |
| ticketId | Set after creating a ticket |

The user IDs are examples. Replace them with the actual IDs returned by your SQL Server database.

Run the requests in the intended order to test the complete ticket lifecycle.

## 13. Monitoring and Health Checks

Spring Boot Actuator provides endpoints for basic application monitoring.

### Health Endpoint

```http
GET http://localhost:8081/actuator/health
```

Returns the application's health status.

### Info Endpoint

```http
GET http://localhost:8081/actuator/info
```

Returns application information, including its name, description, and version.

Only the `health` and `info` endpoints are exposed through the web configuration.

## 14. Logging and Scheduling

### 14.1 Aspect-Oriented Logging

The application uses a custom Spring AOP aspect to monitor mutating service operations.

The aspect records:

- Operation name.
- Current actor ID.
- Execution duration.
- Success or exception type.

Logging is implemented separately from business logic, allowing service methods to remain focused on their responsibilities.

### 14.2 Scheduled Overdue Ticket Monitoring

A scheduled task periodically checks tickets whose status is either `OPEN` or `IN_PROGRESS`.

The task compares each ticket's `dueAt` value with the current date and time.

Default target durations:

| Priority | Default Target |
|---|---|
| HIGH | 4 hours |
| MEDIUM | 24 hours |
| LOW | 72 hours |

When a ticket passes its due date, the scheduler records a `WARNING` activity in MongoDB.

The ticket status remains unchanged.

The scheduler checks whether a warning already exists before inserting another one. If a MongoDB operation fails, the exception is logged and a later scheduled execution can retry.

## 15. Project Structure

```text
Help-Desk-Ticket-API/
├── database/
│   ├── mongodb-indexes.js
│   └── sql-server-schema.sql
│
├── .mvn/
│   └── wrapper/
│
├── postman/
│   └── Help-Desk-Ticket-API.postman_collection.json
│
├── src/
│   ├── main/
│   │   ├── java/com/example/help_desk_api/
│   │   │
│   │   ├── aspect/
│   │   │   └── TicketLoggingAspect.java
│   │   │
│   │   ├── controller/
│   │   │   └── TicketController.java
│   │   │
│   │   ├── document/
│   │   │   ├── ActivityEvent.java
│   │   │   └── TicketComment.java
│   │   │
│   │   ├── dto/
│   │   │   ├── request/
│   │   │   └── response/
│   │   │
│   │   ├── entity/
│   │   │   ├── Ticket.java
│   │   │   └── User.java
│   │   │
│   │   ├── enums/
│   │   │
│   │   ├── event/
│   │   │   ├── ActivityEventListener.java
│   │   │   └── TicketActivityEvent.java
│   │   │
│   │   ├── exception/
│   │   │   ├── BusinessRuleException.java
│   │   │   ├── ResourceNotFoundException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   │
│   │   ├── mapper/
│   │   │
│   │   ├── repository/
│   │   │
│   │   ├── scheduler/
│   │   │   └── TicketScheduler.java
│   │   │
│   │   ├── service/
│   │   │   └── TicketService.java
│   │   │
│   │   └── HelpDeskApiApplication.java
│   │
│   ├── resources/
│   │   └── application.properties
│   │
│   └── test/
│       └── java/com/example/help_desk_api/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## 16. Error Handling

The application uses centralized exception handling through `@RestControllerAdvice`.

The global exception handler manages:

- Resource not found exceptions.
- Business rule violations.
- Request validation errors.

### Error Response Structure

Example:

```json
{
  "timestamp": "2026-12-24T13:16:32.732",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/tickets",
  "validationErrors": {
    "title": "Title is required"
  }
}
```
## Database Setup

The application uses two databases:

- **Microsoft SQL Server:** Stores users and support tickets.
- **MongoDB:** Stores ticket comments and activity events.

### 1. SQL Server Schema

The SQL Server database is named `helpdesk_db`.

The database schema is provided in:

`database/sql-server-schema.sql`

The script creates the following tables:

| Table | Description |
|---|---|
| `users` | Stores user information, including name, email, and role. |
| `tickets` | Stores ticket details, status, priority, requester, assigned agent, and timestamps. |

The `tickets` table includes two foreign key relationships:

- `requester_id` references `users.id` and is required.
- `agent_id` references `users.id` and is optional.

**How to create the database:**

1. Open SQL Server Management Studio (SSMS).
2. Connect to your SQL Server instance.
3. Open `database/sql-server-schema.sql`.
4. Execute the script.

Hibernate is configured with `spring.jpa.hibernate.ddl-auto=update` to automatically update the database schema based on the JPA entities when the application starts.

### 2. MongoDB Indexes

MongoDB stores ticket comments and activity events in the following collections:

- `ticket_activities`
- `ticket_comments`

The index definitions are provided in:

`database/mongodb-indexes.js`

The following indexes are created to improve query performance:

| Collection | Index | Purpose |
|---|---|---|
| `ticket_activities` | `{ ticketId: 1, createdAt: 1 }` | Supports retrieving ticket activities in chronological order. |
| `ticket_activities` | `{ ticketId: 1, activityType: 1 }` | Supports checking whether a specific activity type exists for a ticket. |
| `ticket_comments` | `{ ticketId: 1, createdAt: 1 }` | Supports retrieving ticket comments in chronological order. |

**How to create the indexes:**

1. Connect to MongoDB using `mongosh`.
2. Select the application database:

```javascript
use helpdesk_db
```

3. Execute the commands in `database/mongodb-indexes.js`.

**How to verify the indexes:**

```javascript
db.ticket_activities.getIndexes()
db.ticket_comments.getIndexes()
```

MongoDB automatically creates the default `_id` index for each collection.

### Main HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 400 Bad Request | Invalid input or business rule violation |
| 404 Not Found | Requested resource does not exist |

---

## Author

**Tala Saabneh**

Computer Engineering

**GitHub Repository:**  
https://github.com/Tala-Saabneh/Help-Desk-Ticket-API

---

*Help Desk Ticket API — A Spring Boot application demonstrating REST API development, relational and document database integration, ticket workflow management, and backend engineering practices.*
