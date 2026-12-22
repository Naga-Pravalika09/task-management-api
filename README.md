# Task Management API

A RESTful task management backend built with Java 25, Spring Boot, Spring Data JPA and MySQL-compatible TiDB Cloud. It supports user and task management, JWT authentication, Nginx rate limiting, idempotent task creation, cursor pagination and asynchronous email delivery using a transactional outbox.

## Features

- User CRUD, unique email validation and protection against deleting users with associated tasks.
- Task CRUD, assignment, status and user filters, due-date validation and status-transition validation.
- DTO mapping, centralized exception handling, automatic timestamps and transaction management.
- Stateless JWT authentication and role-based endpoint authorization.
- Nginx reverse proxy and per-IP rate limiting.
- Idempotent task creation with a 24-hour replay window.
- Cursor-based pagination with optional status filtering.
- Database-backed email jobs, mock email delivery, exponential retries and dead-letter recovery.
- Automated testing, coverage checks, static analysis and CI/CD.

## Technology Stack

| Category | Technology |
|---|---|
| Language / framework | Java 25, Spring Boot 4.2.0, Spring MVC |
| Security | Spring Security, JWT (HS256), BCrypt |
| Persistence | Spring Data JPA, Hibernate, TiDB Cloud (MySQL-compatible) |
| Validation / mapping | Jakarta Bean Validation, DTOs, Lombok |
| Gateway | Nginx |
| Build / deployment | Maven, Docker, Docker Compose |
| Testing | JUnit, Mockito, Spring MVC Test, Python concurrent request test |
| Quality / CI | JaCoCo, SonarCloud, GitHub Actions |
| Version control | Git, GitHub |

## Architecture

```mermaid
flowchart TD
    C[Client / Postman] --> N[Nginx - host port 8080]
    N --> S[Spring Boot - internal port 8081]
    S --> J[JWT filter and security rules]
    J --> A[Controllers]
    A --> B[Services]
    B --> R[Repositories]
    R --> D[(TiDB Cloud)]
    W[Background email worker] --> D
    W --> M[Mock email endpoint]
```

The task, idempotency record and email job are persisted in one transaction. Email delivery is performed separately by a background worker, so the task creation request does not wait for the provider.

### Project structure

```text
src/main/java/com/example/task_management/
|-- controller/     HTTP endpoints
|-- dto/            Request and response objects
|-- exception/      Centralized error handling
|-- mapper/         Entity-to-DTO conversion
|-- model/          Database entities and enums
|-- repository/     Database queries
|-- security/       JWT authentication and access rules
|-- service/        Business logic and email processing
`-- TaskManagementApplication.java
nginx/default.conf  Reverse proxy and rate limiting
Dockerfile          Application image definition
docker-compose.yml  Application and Nginx services
.env.example        Configuration template
rate_limit_test.py  Concurrent request test
```

## Getting Started

### Prerequisites

- Java 25, Maven (or the Maven wrapper), Git and Docker Desktop.
- Access to a TiDB Cloud database with valid credentials.
- Postman for API testing; Python 3 for the concurrent request test.
- IntelliJ IDEA is optional. A separate native Nginx installation is not required.

### 1. Clone the repository

```powershell
git clone https://github.com/Naga-Pravalika09/task-management-api.git
cd task-management-api
git switch feature/system-design
```

### 2. Configure environment variables

```powershell
Copy-Item .env.example .env
```

Edit `.env` locally using the following configuration. Replace placeholders with your own values.

```dotenv
DB_HOST=your-database-host
DB_PORT=4000
DB_NAME=test
DB_USERNAME=your-database-username
DB_PASSWORD=your-database-password
PORT=8081
JWT_SECRET_BASE64=your-base64-encoded-random-secret
BOOTSTRAP_ADMIN_NAME=Local Admin
BOOTSTRAP_ADMIN_EMAIL=admin@example.test
BOOTSTRAP_ADMIN_PASSWORD=replace-with-a-strong-password
NGINX_PORT=8080
MOCK_FAILURE_RATE=0.3
MOCK_DELAY_MS=3000
EMAIL_WORKER_ENABLED=true
```

Generate a random 32-byte JWT secret in PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Use a bootstrap admin password of at least 12 characters. Never commit `.env`, JWTs or real credentials. The bootstrap settings initialize an admin account; they do not reset an existing account's password.

### 3. Build and run

```powershell
mvn clean package
docker compose up -d --build
docker compose ps
```

The Dockerfile copies the Maven-built JAR, so rebuild it before rebuilding the image after Java code changes.

API base URL: `http://localhost:8080/api`

Spring Boot listens on port 8081 inside the Docker network; Nginx exposes port 8080 on the host.

```powershell
docker compose logs --tail=100 app
docker compose exec nginx nginx -t
curl.exe -i http://localhost:8080/api/tasks
```

The unauthenticated task request should return HTTP 401. To apply environment changes without rebuilding Java code, use `docker compose up -d --force-recreate app`. To stop the local services, use `docker compose down`.

## Authentication and Authorization

Login through `POST /api/auth/login` with a JSON body:

```json
{
  "email": "admin@example.test",
  "password": "your-local-admin-password"
}
```

The response contains `accessToken`, `tokenType` and `expiresIn`. Tokens use HS256, issuer `task-management`, a user ID subject and a role claim. The token lifetime is 900 seconds (15 minutes). Passwords are hashed with BCrypt.

Include the token in protected requests:

```http
Authorization: Bearer <accessToken>
```

The security filter validates the token signature, issuer, expiry and required claims. Missing or invalid authentication returns 401. Insufficient endpoint privileges return 403. User creation, update and deletion and `/api/admin/**` require ADMIN privileges. Other `/api/**` endpoints require authentication. Endpoint-level authorization should not be confused with per-task ownership enforcement.

## REST API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/auth/login` | Obtain JWT |
| POST | `/api/users` | Create user (admin) |
| GET | `/api/users` | List users |
| GET | `/api/users/{id}` | Get user |
| PUT | `/api/users/{id}` | Update user (admin) |
| DELETE | `/api/users/{id}` | Delete user (admin) |
| PUT | `/api/admin/users/{id}/password` | Set user password (admin) |
| POST | `/api/tasks` | Create task with Idempotency-Key |
| GET | `/api/tasks` | Paginated task list |
| GET | `/api/tasks/{id}` | Get task |
| PUT | `/api/tasks/{id}` | Update task |
| DELETE | `/api/tasks/{id}` | Delete task |
| GET | `/api/tasks/status/{status}` | Filter by status |
| GET | `/api/tasks/user/{userId}` | Filter by assignee |
| GET | `/api/admin/jobs?status=DEAD` | List email jobs by status (admin) |
| POST | `/api/admin/jobs/{id}/retry` | Retry a dead email job (admin) |
| POST | `/mock/email` | Simulated email provider |

### Create a user

```json
{
  "name": "Alice",
  "email": "alice@example.test",
  "password": "replace-with-a-strong-password"
}
```

Send to `POST /api/users` with an admin token and `Content-Type: application/json`.

### Create a task

```http
POST /api/tasks
Authorization: Bearer <accessToken>
Content-Type: application/json
Idempotency-Key: 550e8400-e29b-41d4-a716-446655440001
```

```json
{
  "title": "Learn Spring Boot",
  "description": "Understand REST APIs and JPA",
  "status": "TODO",
  "userId": 1
}
```

Replace `userId` with an existing user ID. An optional `dueDate` must be a valid present or future date. Use a new UUID for each new logical task creation.

## Database Design

| Entity | Purpose / key fields |
|---|---|
| User | ID, name, unique email, password hash, role, timestamps |
| Task | ID, title, description, status, assignee ID, due date, timestamps |
| TaskIdempotencyRecord | Owner ID, key, request hash, stored response, expiry |
| EmailJob | ID, task ID, recipient, subject, body, status, attempts, next attempt, claim token, lock expiry, last error |

A user can have many tasks; each task belongs to one user through a `@ManyToOne` relationship. The idempotency record is scoped to the authenticated caller and key. Email jobs are persisted independently of provider availability.

## Task Status Workflow

| Current status | Allowed next statuses |
|---|---|
| TODO | IN_PROGRESS, CANCELLED |
| IN_PROGRESS | IN_REVIEW, DONE, CANCELLED |
| IN_REVIEW | IN_PROGRESS, DONE, CANCELLED |
| DONE | No further transitions |
| CANCELLED | No further transitions |

Invalid transitions are rejected.

## Nginx Reverse Proxy and Rate Limiting

Configuration: `nginx/default.conf`.

- Nginx forwards requests to `app:8081` and preserves the Authorization header.
- Rate limit: 10 requests per second per client IP, burst 20, `nodelay`.
- Requests exceeding the available allowance receive HTTP 429.
- The limit is applied at the gateway before requests reach Spring Boot.

Run the concurrent request test with a fresh JWT:

```powershell
python rate_limit_test.py
```

The script uses an existing task ID (adjust it for your database) and prompts for a token. A recorded local run of 100 concurrent requests returned 22 HTTP 200 responses and 78 HTTP 429 responses in 1.80 seconds. Exact counts vary with timing.

## Idempotency

`POST /api/tasks` requires a UUID `Idempotency-Key`.

| Scenario | Behavior |
|---|---|
| New key | Create task and email job, return 201 |
| Same caller, key and equivalent payload within 24 hours | Replay stored task response, return 201 |
| Same caller and key, different payload | 422 Unprocessable Entity |
| Missing or invalid key | 400 Bad Request |

`TaskCreationService` and `TaskCreationWriter` use a request fingerprint, database uniqueness and a transaction to prevent duplicate task creation. The transaction includes the task, email job and replay record. Expired keys can be reused. Concurrent replay is a required verification scenario.

## Cursor-Based Pagination

```http
GET /api/tasks?limit=10
GET /api/tasks?limit=10&after=60001
GET /api/tasks?limit=10&status=TODO
```

Use the actual `nextCursor` from the previous response as `after`.

```json
{
  "items": [],
  "nextCursor": null
}
```

Tasks are ordered by descending ID. Default page size is 20; maximum is 100. Nonpositive limits and cursors are rejected. A null cursor indicates the final page. Keyset pagination avoids offset shifting when newer tasks are inserted between page requests.

## Transactional Outbox and Background Jobs

The task creation transaction writes a PENDING email job. The worker polls for due jobs approximately every second, claims up to 10 jobs, and calls the mock provider outside the claim transaction. A claim token and lease support recovery of abandoned PROCESSING jobs. The native locking query in `EmailJobRepository` uses `FOR UPDATE` without a Hibernate-generated table alias for TiDB compatibility.

```mermaid
flowchart LR
    P[PENDING] --> R[PROCESSING]
    R -->|Success| D[DONE]
    R -->|Failure below 5 attempts| P
    R -->|Fifth failure| X[DEAD]
    X -->|Admin retry| P
```

The mock provider simulates latency and failures. The email job ID is sent as its idempotency key. Successful simulated sends are logged; no real email is delivered. Mock deduplication is in memory, so it is not a durable exactly-once guarantee across provider restarts.

### Exponential backoff

After each failure the attempt count increases. Retry delay is `2^attempts` seconds: 2, 4, 8 and 16 seconds. The fifth failure marks the job DEAD.

### Manual recovery demonstration

1. In a test environment, set `MOCK_FAILURE_RATE=1` and recreate the app container.
2. Create a task with a fresh UUID. Task creation should succeed independently of email delivery.
3. Wait approximately 60–90 seconds and query `GET /api/admin/jobs?status=DEAD` with an admin JWT. Expect five failed attempts.
4. Set `MOCK_FAILURE_RATE=0` and recreate the app container.
5. Send `POST /api/admin/jobs/{id}/retry` using the email job ID, not the task ID. The job returns to PENDING with attempts reset.
6. Query `GET /api/admin/jobs?status=DONE` and inspect `docker compose logs app` for the successful mock send.

Restore the intended failure rate after testing. Do not run destructive failure tests against production data.

## Error Handling

Centralized exception handling is implemented through `GlobalExceptionHandler`.

| HTTP status | Meaning |
|---|---|
| 200 / 201 / 204 | Successful retrieval or update / creation / deletion |
| 400 | Invalid input, malformed request or invalid key |
| 401 / 403 | Authentication failure / insufficient permissions |
| 404 | Resource not found |
| 409 | Duplicate resource or business rule conflict |
| 422 | Idempotency payload mismatch |
| 429 | Nginx rate limit exceeded |
| 500 | Internal server error |

## Testing and Code Quality

```powershell
mvn clean test
mvn clean verify
Start-Process target/site/jacoco/index.html
```

Tests cover services, controllers, repositories, mapping, validation, status transitions and system design behavior. JaCoCo is configured with 100% line and branch coverage thresholds for its configured scope; actual coverage must be verified from the current report. SonarCloud analyzes maintainability, bugs, duplication and coverage.

### Recorded local verification

| Scenario | Observed result |
|---|---|
| Maven test suite after TiDB query and date fixes | Build successful |
| Docker Compose | App and Nginx running |
| Missing JWT | HTTP 401 |
| Authenticated existing task | HTTP 200 |
| 100 concurrent requests | 22 HTTP 200, 78 HTTP 429 |
| Mock email delivery | Successful send logged |
| Forced email failure | Task created; job DEAD after 5 attempts |

Final coverage, two-user access checks, explicit wrong-issuer rejection, concurrent idempotency, pagination under concurrent insertion and manual recovery should be independently confirmed before sign-off.

## CI/CD and Deployment

GitHub Actions automates build, tests, JaCoCo reports, SonarCloud analysis, commit/PR validation and Docker image publishing according to the repository workflows.

Previously documented deployment resources:

- Docker Hub: `yaganagapravalika/task-management-api:1.0`
- Render: https://task-management-api-d7x5.onrender.com
- Database: TiDB Cloud

These resources refer to the previously documented deployment; availability and deployment of the latest system-design branch have not been verified. For the current system design demonstration, use the local Docker Compose setup. Keep all deployment credentials in environment variables or CI secrets.

---

Built as a Spring Boot backend project to practice REST API development, relational persistence, authentication, API resilience, asynchronous processing, testing and CI/CD.
