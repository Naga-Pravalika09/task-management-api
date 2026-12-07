# Task Management API – API Documentation

## 1. Base URL

```text
http://localhost:8081
```

All request bodies should use JSON.

In Postman, select:

**Body → raw → JSON**

---

# 2. User APIs

## 2.1 Create User

**Method:** POST

**URL:**

```http
/api/users
```

**Full URL:**

```text
http://localhost:8081/api/users
```

**Request Body:**

```json
{
    "name": "pravalika",
    "email": "pravalika@gmail.com"
}
```

**Success Response:** `201 Created`

```json
{
    "id": 1,
    "name": "pravalika",
    "email": "pravalika@gmail.com"
}
```

**Possible Errors:**

- `400 Bad Request` – Invalid or missing name/email.
- `409 Conflict` – Email already exists.

## 2.2 Get All Users

**Method:** GET

**URL:**

```http
/api/users
```

**Full URL:**

```text
http://localhost:8081/api/users
```

**Success Response:** `200 OK`

```json
[
    {
        "id": 1,
        "name": "pravalika",
        "email": "pravalika@gmail.com"
    }
]
```

## 2.3 Get User By ID

**Method:** GET

**URL:**

```http
/api/users/{id}
```

**Example:**

```text
http://localhost:8081/api/users/1
```

**Success Response:** `200 OK`

```json
{
    "id": 1,
    "name": "pravalika",
    "email": "pravalika@gmail.com"
}
```

**Possible Error:**

- `404 Not Found` – User does not exist.

## 2.4 Update User

**Method:** PUT

**URL:**

```http
/api/users/{id}
```

**Example:**

```text
http://localhost:8081/api/users/1
```

**Request Body:**

```json
{
    "name": "pravalika Updated",
    "email": "pravalika_updated@gmail.com"
}
```

**Success Response:** `200 OK`

```json
{
    "id": 1,
    "name": "pravalika Updated",
    "email": "pravalika_updated@gmail.com"
}
```

**Possible Errors:**

- `400 Bad Request` – Invalid request data.
- `404 Not Found` – User does not exist.
- `409 Conflict` – Email already belongs to another user.

## 2.5 Delete User

**Method:** DELETE

**URL:**

```http
/api/users/{id}
```

**Example:**

```text
http://localhost:8081/api/users/1
```

**Success Response:** `204 No Content`

**Possible Errors:**

- `404 Not Found` – User does not exist.
- `409 Conflict` – User still has associated tasks (after implementing deletion protection).

The user must have no associated tasks before deletion.

---

# 3. Task APIs

## 3.1 Create Task

**Method:** POST

**URL:**

```http
/api/tasks
```

**Full URL:**

```text
http://localhost:8081/api/tasks
```

**Request Body:**

```json
{
    "title": "Learn Spring Boot",
    "description": "Complete backend training",
    "status": "pending",
    "userId": 1
}
```

**Allowed Status Values:**

- `pending`
- `in_progress`
- `completed`

**Success Response:** `201 Created`

```json
{
    "id": 1,
    "title": "Learn Spring Boot",
    "description": "Complete backend training",
    "status": "pending",
    "userId": 1,
    "userName": "pravalika"
}
```

**Possible Errors:**

- `400 Bad Request` – Invalid or missing fields.
- `404 Not Found` – User ID does not exist.

## 3.2 Get All Tasks

**Method:** GET

**URL:**

```http
/api/tasks
```

**Full URL:**

```text
http://localhost:8081/api/tasks
```

**Success Response:** `200 OK`

```json
[
    {
        "id": 1,
        "title": "Learn Spring Boot",
        "description": "Complete backend training",
        "status": "pending",
        "userId": 1,
        "userName": "pravalika"
    }
]
```

## 3.3 Get Task By ID

**Method:** GET

**URL:**

```http
/api/tasks/{id}
```

**Example:**

```text
http://localhost:8081/api/tasks/1
```

**Success Response:** `200 OK`

Returns the task with the specified ID.

**Possible Error:**

- `404 Not Found` – Task does not exist.

## 3.4 Update Task

**Method:** PUT

**URL:**

```http
/api/tasks/{id}
```

**Example:**

```text
http://localhost:8081/api/tasks/1
```

**Request Body:**

```json
{
    "title": "Learn Spring Boot",
    "description": "Complete Spring Boot project",
    "status": "in_progress",
    "userId": 1
}
```

**Success Response:** `200 OK`

Returns the updated task.

**Possible Errors:**

- `400 Bad Request` – Invalid request data.
- `404 Not Found` – Task or associated user does not exist.

## 3.5 Delete Task

**Method:** DELETE

**URL:**

```http
/api/tasks/{id}
```

**Example:**

```text
http://localhost:8081/api/tasks/1
```

**Success Response:** `204 No Content`

**Possible Error:**

- `404 Not Found` – Task does not exist.

## 3.6 Search Tasks By Status

**Method:** GET

**URL:**

```http
/api/tasks/status/{status}
```

**Examples:**

```text
http://localhost:8081/api/tasks/status/pending
```

```text
http://localhost:8081/api/tasks/status/in_progress
```

```text
http://localhost:8081/api/tasks/status/completed
```

**Success Response:** `200 OK`

Returns a list of tasks matching the requested status. An empty list is returned if there are no matching tasks.

## 3.7 Search Tasks By User ID

**Method:** GET

**URL:**

```http
/api/tasks/user/{userId}
```

**Example:**

```text
http://localhost:8081/api/tasks/user/1
```

**Success Response:** `200 OK`

Returns all tasks associated with the specified user.

**Possible Error:**

- `404 Not Found` – User does not exist.

---

# 4. HTTP Status Codes

| Status | Meaning | Example |
|---|---|---|
| 200 | OK | Successful GET or PUT |
| 201 | Created | User or task created |
| 204 | No Content | Successful deletion |
| 400 | Bad Request | Validation failure |
| 404 | Not Found | User or task does not exist |
| 409 | Conflict | Duplicate email or user has tasks |
| 500 | Internal Server Error | Unexpected server-side error |

---

# 5. Validation Rules

## User Request

| Field | Validation |
|---|---|
| name | Must not be blank |
| email | Must not be blank and must be a valid email |

## Task Request

| Field | Validation |
|---|---|
| title | Must not be blank |
| description | Must not be blank |
| status | Must be pending, in_progress, or completed |
| userId | Must not be null and must refer to an existing user |

---

# 6. Recommended Testing Sequence

To test the relationship between users and tasks, follow this order:

1. Create a user.
2. Get all users.
3. Get the user by ID.
4. Create a task using that user's ID.
5. Get all tasks.
6. Get the task by ID.
7. Search tasks by status.
8. Search tasks by user ID.
9. Try deleting the user while the task exists. Expect `409 Conflict` after adding deletion protection.
10. Delete the task.
11. Delete the user.
12. Try getting the deleted user. Expect `404 Not Found`.

**Important:** The application currently uses in-memory storage. Restarting the application clears all users and tasks.
