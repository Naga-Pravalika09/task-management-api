# Task Management API – API Documentation

## Authentication and authorization

All `/api/**` routes require `Authorization: Bearer <accessToken>`, except `POST /api/auth/login`. The `POST /mock/email` route is also public for the assignment’s mock provider. All other paths are denied unless explicitly configured.

`POST /api/auth/login` accepts:

```json
{
  "email": "admin@example.com",
  "password": "your-provisioned-password"
}
```

Successful response (`200 OK`):

```json
{
  "accessToken": "<signed-token>",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

Invalid credentials return `401 Unauthorized`. The signed HS256 token expires after 15 minutes. Send it in the `Authorization` header on each protected request. No refresh token is issued; log in again after expiry. A valid token without the required role returns `403 Forbidden`.

Only `ADMIN` can create, update, or delete accounts through `/api/users` and can access `/api/admin/**`. Authenticated users retain read access to user endpoints. The last administrator cannot be deleted. Newly provisioned accounts always receive the `USER` role; role input is ignored. `PUT /api/users/{id}` updates only name and email and cannot change a password or role. Admins can set an initial or replacement password through `PUT /api/admin/users/{id}/password` with `{"password":"at-least-12-characters"}`; success is `204 No Content`.

### Required environment variables

| Variable | Purpose |
|---|---|
| `JWT_SECRET_BASE64` | Required Base64 encoding of at least 32 cryptographically random bytes used to sign JWTs. Keep it secret and stable across app instances. |
| `DB_HOST` | MySQL/TiDB host |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `DB_NAME` | Database name; defaults to `test` |
| `DB_PORT` | Database port; defaults to `4000` |
| `PORT` | HTTP port; defaults to `8081` |
| `BOOTSTRAP_ADMIN_NAME` | Optional first-run bootstrap admin name; set all three bootstrap variables together. |
| `BOOTSTRAP_ADMIN_EMAIL` | Optional first-run bootstrap admin email. |
| `BOOTSTRAP_ADMIN_PASSWORD` | Optional first-run password (minimum 12 characters); stored only as a BCrypt hash. |

PowerShell local setup (provide your own database settings):

```powershell
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:DB_HOST = Read-Host "Database host"
$env:DB_USERNAME = Read-Host "Database username"
$env:DB_PASSWORD = Read-Host "Database password"
$env:DB_NAME = Read-Host "Database name"
$env:BOOTSTRAP_ADMIN_NAME = Read-Host "Initial admin name"
$env:BOOTSTRAP_ADMIN_EMAIL = Read-Host "Initial admin email"
$securePassword = Read-Host "Initial admin password" -AsSecureString
$env:BOOTSTRAP_ADMIN_PASSWORD = ConvertFrom-SecureString $securePassword -AsPlainText
mvn spring-boot:run
```

Keep the signing key and bootstrap password in a local secret store or environment; do not commit them. After the first admin exists, bootstrap settings may be omitted. On a restart, an existing matching account is left as-is; the bootstrap flow does not reset its password or promote an existing account.

### Existing database migration and password backfill

Back up the database first. Add `password_hash VARCHAR(100) NULL` and `role VARCHAR(20) NULL` to `users` (or let Hibernate’s existing `ddl-auto=update` add the nullable columns). Do not add a default password and do not delete or recreate user rows. Backfill missing roles as `USER`:

```sql
UPDATE users SET role = 'USER' WHERE role IS NULL;
```

Start the app with a new bootstrap email that does not already belong to a legacy account. The bootstrap process creates one `ADMIN`; if that email already exists, it deliberately leaves that row unchanged. Log in as the new admin and set passwords for retained legacy users through `PUT /api/admin/users/{id}/password`. This stores a BCrypt hash and changes a missing role to `USER`; existing roles are preserved. Legacy users without hashes cannot log in before this step.

Before enforcing database `NOT NULL` constraints, confirm the backfill is complete:

```sql
SELECT COUNT(*) FROM users WHERE password_hash IS NULL OR role IS NULL;
```

Only when the result is zero, a database operator may alter both columns to `NOT NULL`. The application currently keeps the JPA mappings nullable to support the safe staged rollout; authentication rejects records missing either field. No records are removed during this process.

### Postman

1. Send `POST {{baseUrl}}/api/auth/login` with the JSON body above.
2. Save `accessToken` from the response.
3. For protected requests, set Authorization type to **Bearer Token** and paste the token (or use `Authorization: Bearer {{accessToken}}`).
4. To test admin-only routes, log in with the bootstrap admin. A regular user token should receive `403`; a missing, expired, or invalid token should receive `401`.
5. Login and `POST /mock/email` do not need a token. The mock provider controller is part of the later assignment phase.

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

**Persistence:** Users, tasks, idempotency records, mock email receipts and email jobs are stored in the configured database.

---

# 7. System Design APIs and Local Deployment

All requests go through Nginx at `http://localhost:8080` when using Docker Compose. The Spring Boot container is not published to the host. For local development without Compose, use `http://localhost:8081`.

## 7.1 Authentication

`POST /api/auth/login` is public. Send `{"email":"user@example.test","password":"..."}`. A successful response contains `accessToken` and `tokenType` (`Bearer`). Send the token as `Authorization: Bearer <accessToken>` on protected requests. Tokens are HS256 signed and expire after 15 minutes. Do not put complete tokens in logs or shared collections.

All other `/api/**` routes require authentication. `/api/admin/**` and user account creation, update and deletion require an ADMIN token. `POST /mock/email` is public for the assignment's fake provider.

## 7.2 Idempotent Task Creation

`POST /api/tasks` requires an `Idempotency-Key` header containing a UUID. The key is scoped to the authenticated caller and is valid for 24 hours.

```http
POST /api/tasks
Authorization: Bearer <accessToken>
Idempotency-Key: b68832fc-3ed7-4af7-b89e-a66c5f1a14ac
Content-Type: application/json
```

The first request returns `201 Created` and the normal task response. A replay with the same body and key returns the same task response and ID, also with `201`. Reusing the key with a different body returns `422 Unprocessable Entity`. A missing or malformed UUID returns `400 Bad Request`. Task, idempotency response and email job are committed in one database transaction.

## 7.3 ID Cursor Task Pagination

`GET /api/tasks?limit=20&after=<taskId>&status=TODO` returns tasks in descending ID order. `limit` defaults to 20 and is capped at 100. `after` is the last task ID from the prior page; omit it on the first page. `status` is optional.

```json
{"items":[{"id":42,"title":"Example","description":"...","status":"TODO","userId":7,"userName":"User","dueDate":null,"createdAt":"2026-12-20T10:00:00","updatedAt":"2026-12-20T10:00:00"}],"nextCursor":42}
```

`nextCursor` is `null` when there are no more rows. Invalid/nonpositive limits or cursors return `400`. The endpoint uses an ID keyset (`id < after`) and has a composite `(status,id)` database index. Newly inserted tasks do not shift already traversed pages.

## 7.4 Fake Email Provider

`POST /mock/email` accepts `{"to":"user@example.test","subject":"Task assigned","body":"Task details"}` and requires its own `Idempotency-Key` header (the worker uses the email job ID). A successful first send returns `{"sent":true,"duplicate":false}`. Repeated successful keys return `{"sent":true,"duplicate":true}`. Failed simulated sends return a server error and do not consume the key. No real email is sent.

Provider behavior is configurable with `MOCK_FAILURE_RATE` (default `0.3`) and `MOCK_DELAY_MS` (default `3000`). Successful keys are recorded in the database, so deduplication survives application restarts.

## 7.5 Email Job Administration

Task creation enqueues an email job in the same database transaction. A scheduler checks for due work every second and claims at most 10 jobs per batch. Calls to the fake provider happen outside the database transaction and use the job ID as the provider idempotency key. A job retries after 2, 4, 8 and 16 seconds following failures; after five failed attempts it enters `DEAD`.

Admins can inspect dead jobs:

```http
GET /api/admin/jobs?status=DEAD
Authorization: Bearer <adminAccessToken>
```

To requeue a DEAD job (resetting attempts to zero):

```http
POST /api/admin/jobs/{id}/retry
Authorization: Bearer <adminAccessToken>
```

Only DEAD jobs can be manually retried. Other statuses return `409 Conflict`.

## 7.6 Environment and Compose Setup

Copy `.env.example` to `.env`, then replace every placeholder with local values. Set `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, and `DB_PASSWORD` for the existing MySQL/TiDB database. Generate a new secret with `openssl rand -base64 32` and set it as `JWT_SECRET_BASE64`; do not reuse an example or commit `.env`. Set all three `BOOTSTRAP_ADMIN_NAME`, `BOOTSTRAP_ADMIN_EMAIL`, and `BOOTSTRAP_ADMIN_PASSWORD` values only for the first admin bootstrap. Subsequent starts do not reset the existing admin password.

Start the application behind Nginx:

```powershell
Copy-Item .env.example .env
# Edit .env with your database connection, a generated JWT secret, and bootstrap values.
docker compose up --build -d
```

Open `http://localhost:8080`. Set `NGINX_PORT` to change the published proxy port. The backend listens on the internal Compose network at port 8081 and has no host-published port. For direct local Maven execution, supply the same required database and JWT environment variables before running `mvn spring-boot:run`.
