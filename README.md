# Task Management API

## 1. Project Overview

The Task Management API is a backend application developed using Java and Spring Boot. It allows users to manage their tasks through RESTful APIs.

Each task is associated with a user. The application supports creating, retrieving, updating, deleting, and searching users and tasks.

## 2. Technologies Used

- **Java 25** – Programming language.
- **Spring Boot 4.2.0** – Backend application framework.
- **Spring WebMVC** – Creating REST APIs and handling HTTP requests.
- **Spring Validation** – Validating incoming request data.
- **Maven** – Dependency management and project build tool.
- **Postman** – Testing REST API endpoints.
- **HashMap** – Temporary in-memory data storage.

## 3. Features

### User Management
- Create a user.
- Retrieve all users.
- Retrieve a user by ID.
- Update user details.
- Delete a user.
- Prevent duplicate email addresses.

### Task Management
- Create a task for an existing user.
- Retrieve all tasks.
- Retrieve a task by ID.
- Update task details.
- Delete a task.
- Search tasks by status.
- Search tasks by user ID.

### Validation and Exception Handling
- Validate user names and email addresses.
- Validate task title, description, status, and user ID.
- Handle resources that do not exist.
- Handle duplicate email addresses.
- Handle invalid request data.
- Prevent deletion of users who still have associated tasks (after implementing the deletion protection change).

## 4. Project Architecture

The project follows a layered architecture.

```text
Client(Postman)
       |
       v
   Controller
       |
       v
    Service
       |
       v
   Repository
       |
       v
 HashMap (In-memory storage)
```

### Package Structure

```text
com.example.task_management
|
|-- controller
|   |-- UserController.java
|   |-- TaskController.java
|
|-- service
|   |-- UserService.java
|   |-- TaskService.java
|
|-- repository
|   |-- UserRepository.java
|   |-- TaskRepository.java
|
|-- model
|   |-- User.java
|   |-- Task.java
|
|-- dto
|   |-- UserRequestDTO.java
|   |-- UserResponseDTO.java
|   |-- TaskRequestDTO.java
|   |-- TaskResponseDTO.java
|
|-- exception
|   |-- ResourceNotFoundException.java
|   |-- DuplicateResourceException.java
|   |-- ResourceConflictException.java
|   |-- GlobalExceptionHandler.java
|
|-- TaskManagementApplication.java
```

### Layer Responsibilities

**Controller Layer**
- Receives HTTP requests.
- Maps URLs to Java methods.
- Passes request data to the Service layer.
- Returns API responses.

**Service Layer**
- Contains business logic.
- Checks whether users and tasks exist.
- Prevents duplicate email addresses.
- Associates tasks with users.
- Converts Model objects into Response DTOs.

**Repository Layer**
- Stores and retrieves data.
- Uses HashMap for in-memory storage.
- Performs operations such as save, find, and delete.

**Model Layer**
- Represents User and Task objects.
- Defines the data maintained by the application.

**DTO Layer**
- Defines the structure of incoming requests and outgoing responses.
- Separates API data from internal Model objects.
- Applies validation rules to incoming data.

**Exception Layer**
- Defines custom exceptions.
- Handles errors centrally using GlobalExceptionHandler.

## 5. User and Task Relationship

The application implements a many-to-one relationship between Task and User.

- One user can have multiple tasks.
- Each task belongs to one user.

In the current in-memory implementation, the Task model holds a reference to a User object.

## 6. API Base URL

```text
http://localhost:8081
```

User API base path:

```text
/api/users
```

Task API base path:

```text
/api/tasks
```

Refer to API_DOCUMENTATION.md for complete endpoint details and request examples.

## 7. Data Storage

The application currently uses Java HashMap collections in the Repository layer.

- UserRepository stores users.
- TaskRepository stores tasks.
- Integer IDs are generated using an incrementing ID variable.

**Note:** This is in-memory storage. Data is lost when the application restarts. The current implementation does not use PostgreSQL, MySQL, or another persistent database.

## 8. Validation

The application uses Jakarta Bean Validation annotations such as:

- @NotBlank
- @NotNull
- @Email
- @Pattern

Validation is triggered through @Valid in Controller methods.

## 9. Exception Handling

The application uses centralized exception handling with @RestControllerAdvice.

| Exception | HTTP Status |
|---|---:|
| ResourceNotFoundException | 404 Not Found |
| DuplicateResourceException | 409 Conflict |
| ResourceConflictException | 409 Conflict |
| MethodArgumentNotValidException | 400 Bad Request |

The ResourceConflictException entry applies after adding the user-deletion protection change.

## 10. Running the Application

### Prerequisites

- Java 25
- Maven
- IntelliJ IDEA or another Java IDE
- Postman

### Steps

1. Clone or download the project.
2. Open the project in IntelliJ IDEA.
3. Ensure Java 25 is configured.
4. Allow Maven to download dependencies.
5. Run `TaskManagementApplication.java`.



The application starts at:

```text
http://localhost:8081
```

## 11. API Testing

The REST APIs can be tested using Postman.

Use the requests and sample JSON bodies provided in API_DOCUMENTATION.md.



## 12. Conclusion

The Task Management API demonstrates the development of RESTful backend services using Spring Boot and Java. It applies layered architecture, DTOs, dependency injection, validation, custom exception handling, and in-memory data storage.
