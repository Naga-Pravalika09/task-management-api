# Task Management API

A RESTful Task Management application built using **Java, Spring Boot, Spring Data JPA, and MySQL**. The application allows users to manage tasks, assign tasks to users, track task statuses, and retrieve tasks using different filters.

## Features

### User Management
- Create a user.
- Retrieve all users.
- Retrieve a user by ID.
- Update user details.
- Delete a user.
- Prevent duplicate email addresses.
- Prevent deletion of users who have associated tasks.

### Task Management
- Create tasks and assign them to users.
- Retrieve all tasks.
- Retrieve a task by ID.
- Update task details.
- Delete tasks.
- Search tasks by status.
- Search tasks by user ID.
- Validate task details and due dates.
- Validate task status transitions.

### Additional Features
- DTO-based request and response handling.
- Centralized exception handling.
- Input validation using Jakarta Bean Validation.
- Automatic creation and modification timestamps.
- Lazy loading for task-user relationships.
- Transaction management.
- Unit and controller testing.
- Code coverage and static code analysis.

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Backend | Spring MVC, REST APIs |
| ORM | Hibernate, Spring Data JPA |
| Database | MySQL / TiDB Cloud |
| Build Tool | Maven |
| Validation | Jakarta Bean Validation |
| Testing | JUnit 5, Mockito, Spring MVC Test |
| Code Coverage | JaCoCo |
| Code Quality | SonarCloud |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Version Control | Git, GitHub |
| Boilerplate Reduction | Lombok |

## Project Architecture

The application follows a layered architecture to separate responsibilities.

```text
src/main/java/com/example/task_management/
│
├── controller/
│   ├── TaskController.java
│   └── UserController.java
│
├── dto/
│   ├── TaskRequestDTO.java
│   ├── TaskResponseDTO.java
│   └── UserResponseDTO.java
│
├── exception/
│   ├── DuplicateResourceException.java
│   ├── ResourceConflictException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java
│
├── mapper/
│   ├── TaskMapper.java
│   └── UserMapper.java
│
├── model/
│   ├── Task.java
│   ├── User.java
│   └── TaskStatus.java
│
├── repository/
│   ├── TaskRepository.java
│   └── UserRepository.java
│
├── service/
│   ├── TaskService.java
│   ├── UserService.java
│   └── TaskStatusTransitionValidator.java
│
└── TaskManagementApplication.java
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Controller | Handles HTTP requests and responses |
| DTO | Transfers data between client and application |
| Service | Contains business logic |
| Repository | Performs database operations |
| Model | Represents database entities |
| Mapper | Converts entities into response DTOs |
| Exception | Handles application errors centrally |

## Database Design

The application uses a relational database with two main entities.

### Users Table

| Column | Description |
|---|---|
| id | Primary key |
| name | User name |
| email | Unique email address |
| created_at | Creation timestamp |
| updated_at | Last modification timestamp |

### Tasks Table

| Column | Description |
|---|---|
| id | Primary key |
| title | Task title |
| description | Task description |
| status | Current task status |
| user_id | Foreign key referencing users |
| due_date | Task due date |
| created_at | Creation timestamp |
| updated_at | Last modification timestamp |

### Entity Relationship

One user can have multiple tasks, but each task belongs to one user.

**Relationship: One-to-Many**

```text
Users
-----
id (PK)
name
email
   |
   | 1
   |
   | M
Tasks
-----
id (PK)
title
description
status
user_id (FK)
due_date
```

The relationship is implemented using `@ManyToOne` in the Task entity.

## Task Status Workflow

Available task statuses:

- TODO
- IN_PROGRESS
- IN_REVIEW
- DONE
- CANCELLED

Allowed transitions:

| Current Status | Allowed Next Status |
|---|---|
| TODO | IN_PROGRESS, CANCELLED |
| IN_PROGRESS | IN_REVIEW, DONE, CANCELLED |
| IN_REVIEW | IN_PROGRESS, DONE, CANCELLED |
| DONE | No further transitions |
| CANCELLED | No further transitions |

Invalid transitions are rejected by the application.

## REST API Endpoints

Base URL:

```text
/api
```

### User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Task APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | Get all tasks |
| GET | `/api/tasks/{id}` | Get task by ID |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/status/{status}` | Filter tasks by status |
| GET | `/api/tasks/user/{userId}` | Filter tasks by user ID |

### Example: Create User

Request:

```http
POST /api/users
Content-Type: application/json
```

```json
{
  "name": "Alice",
  "email": "alice@example.com"
}
```

### Example: Create Task

Request:

```http
POST /api/tasks
Content-Type: application/json
```

```json
{
  "title": "Learn Spring Boot",
  "description": "Understand REST APIs and JPA",
  "status": "TODO",
  "userId": 1,
  "dueDate": "2027-01-15"
}
```

## Exception Handling

The application uses centralized exception handling through `GlobalExceptionHandler`.

| Exception | Purpose |
|---|---|
| ResourceNotFoundException | Resource does not exist |
| DuplicateResourceException | Duplicate user email |
| ResourceConflictException | Business rule conflict |
| Validation errors | Invalid request data |
| Malformed request | Invalid JSON or request format |

HTTP status codes include:

- `200 OK`
- `201 Created`
- `204 No Content`
- `400 Bad Request`
- `404 Not Found`
- `409 Conflict`
- `500 Internal Server Error`

## Getting Started

### Prerequisites

Install the following:

- Java 25
- Git
- MySQL or a compatible MySQL database
- IntelliJ IDEA or another Java IDE

### 1. Clone the Repository

```bash
git clone https://github.com/Naga-Pravalika09/task-management-api.git
```

Navigate into the project:

```bash
cd task-management-api
```

### 2. Configure Database

Create a database:

```sql
CREATE DATABASE task_management;
```

Configure the following environment variables:

```text
DB_HOST=localhost
DB_PORT=3306
DB_NAME=task_management
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

The application reads database connection details from environment variables.

### 3. Run the Application

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The application uses port `8081` by default unless the `PORT` environment variable is provided.

Base URL:

```text
http://localhost:8081
```

## Testing

The project uses JUnit 5, Mockito, and Spring MVC Test.

Testing covers:

- Service-layer business logic.
- Controller endpoints.
- Repository behavior.
- DTO mapping.
- Input validation.
- Exception handling.
- Task status transitions.

Run all tests:

```powershell
.\mvnw.cmd clean test
```

Run the complete Maven verification lifecycle:

```powershell
.\mvnw.cmd clean verify
```

JaCoCo generates code coverage reports.

Report location:

```text
target/site/jacoco/index.html
```

The project is configured to enforce 100% line and branch coverage through its JaCoCo verification rules.

## Code Quality

SonarCloud is integrated to analyze:

- Code duplication.
- Code smells.
- Bugs.
- Maintainability.
- Test coverage.

The analysis runs through the GitHub Actions workflow.

## Docker

The application is packaged as a Docker image.

Published image:

```text
yaganagapravalika/task-management-api:1.0
```

Pull the image:

```bash
docker pull yaganagapravalika/task-management-api:1.0
```

Run the container with the required database environment variables:

```bash
docker run -p 8081:8081 \
  -e PORT=8081 \
  -e DB_HOST=your_database_host \
  -e DB_PORT=4000 \
  -e DB_NAME=test \
  -e DB_USERNAME=your_username \
  -e DB_PASSWORD=your_password \
  yaganagapravalika/task-management-api:1.0
```

Replace the database values with your actual configuration.

## CI/CD Pipeline

GitHub Actions is used to automate the build, test, quality analysis, and Docker image publishing workflows.

The pipeline includes:

1. Checkout source code.
2. Set up the required Java environment.
3. Build the Spring Boot application.
4. Execute automated tests.
5. Generate JaCoCo coverage reports.
6. Perform SonarCloud analysis.
7. Validate commit messages and pull request titles.
8. Build and publish the Docker image.

The workflows help maintain consistent code quality and automate project delivery.

## Deployment

The application is deployed using:

- **Render** – application hosting.
- **Docker Hub** – container image registry.
- **TiDB Cloud** – managed MySQL-compatible database.

Deployed application:

https://task-management-api-d7x5.onrender.com

API base path:

```text
https://task-management-api-d7x5.onrender.com/api
```

Database credentials and other sensitive configuration are supplied through environment variables rather than committed to the repository.


*Built as a Spring Boot backend project to practice REST API development, relational database integration, layered architecture, automated testing, code quality, and CI/CD.*