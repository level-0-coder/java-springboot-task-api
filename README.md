# Task Management REST API

A **Java 25 and Spring Boot 4.1.0** backend for creating, retrieving, updating, and deleting tasks. The project demonstrates how to build a REST API in Java, persist data in PostgreSQL, and authenticate requests with JSON Web Tokens (JWTs).

## Java and Spring Boot in practice

| Technology | How the project uses it |
| --- | --- |
| Java 25 | Models tasks and users as Java classes and uses generics such as `Optional<User>`, `ResponseEntity<T>`, and `Page<T>` to express lookup, HTTP response, and pagination results. |
| Spring Boot and Spring Web | Configures the application and maps JSON requests to controllers with `@RestController`, `@RequestBody`, `@PathVariable`, and `@RequestParam`. |
| Spring Data JPA and Hibernate | Maps Java entities to PostgreSQL and implements data access through typed `JpaRepository` interfaces. |
| Spring Security and JJWT | Hashes passwords with BCrypt, issues signed JWTs on login, and checks bearer tokens in a request filter. |
| Maven Wrapper | Builds, tests, and runs the application using the repository's Maven configuration. |
| springdoc-openapi | Adds OpenAPI and Swagger UI support. The current security configuration also requires authentication outside `/auth/**`. |

## Source walkthrough

- [Controllers](src/main/java/com/example/todo/controller) map HTTP methods and URLs to Java handlers and return status codes and response bodies.
- [Services](src/main/java/com/example/todo/service) handle task operations and user lookup. The task service uses `PageRequest` to retrieve five records per page.
- [Repositories](src/main/java/com/example/todo/repository) handle persistence. The user repository provides an email lookup used during registration and login.
- [Entities](src/main/java/com/example/todo/models) define the persisted task and user fields.
- [Security configuration](src/main/java/com/example/todo/SecurityConfig.java), [JWT filter](src/main/java/com/example/todo/JWTFilter.java), and [token utility](src/main/java/com/example/todo/utils/JWTUtil.java) connect token validation to Spring Security's authentication context.

A typical task request passes through the JWT filter, reaches a controller, and calls the service and repository. Spring Data JPA reads or writes PostgreSQL data, and Spring Web serializes the controller's response as JSON.

## Run locally

Install **JDK 25**, Git, and PostgreSQL. The repository includes the Maven Wrapper.

```bash
git clone https://github.com/level-0-coder/java-springboot-task-api.git
cd java-springboot-task-api
```

Create a PostgreSQL database, for example `task_api`, and give your database user permission to create and update tables in its schema. Supply your local connection settings through environment variables. The application is configured with `spring.jpa.hibernate.ddl-auto=update`.

### Windows PowerShell

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/task_api'
$env:SPRING_DATASOURCE_USERNAME = 'your_db_user'
$env:SPRING_DATASOURCE_PASSWORD = 'your_db_password'
.\mvnw.cmd spring-boot:run
```

### macOS or Linux

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/task_api'
export SPRING_DATASOURCE_USERNAME='your_db_user'
export SPRING_DATASOURCE_PASSWORD='your_db_password'
./mvnw spring-boot:run
```

Use `http://localhost:8080` as the base URL for the requests below.

## API reference

### Authentication

| Method | Route | Request and success response |
| --- | --- | --- |
| POST | `/auth/register` | Send `email` and `password` as JSON. Returns `201 Created` with a text confirmation. A duplicate email returns `409 Conflict`. |
| POST | `/auth/login` | Send the same credentials as JSON. Returns `200 OK` with a JSON object containing `token`. |

Send `Authorization: Bearer <token>` with task requests. The current token lifetime is **60 seconds**. Sign in again to obtain a fresh token when it expires.

### Task operations

The task route prefix is `/api/v1/todo`. A task has a generated numeric `id`, a `title`, an optional `description`, and a boolean `completed` field.

| Method | Path after the prefix | Behavior |
| --- | --- | --- |
| POST | `/create` | Creates a task from a JSON body. Returns the saved task with `200 OK`. |
| GET | Base path | Returns a JSON array of tasks. |
| GET | `/id/{id}` | Returns a task by ID. A missing task returns `404 Not Found`. |
| PUT | Base path | Saves a task from its JSON representation. Include the existing `id` when updating a record. |
| PATCH | `/update/{id}` | Updates non-null text fields and applies the request's completion state. Send `completed` explicitly to preserve the intended state. |
| DELETE | `/delete?id={id}` | Deletes the task identified by the query parameter. |
| GET | `/page?pageNumber=0` | Returns a Spring Data page with up to five tasks. Page numbers start at zero. |

## Try the API

Run these examples in Bash or Git Bash, or use the same URLs, headers, and JSON bodies in Postman.

**1. Register a local test account**

```bash
curl -i -X POST http://localhost:8080/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","password":"LocalDemoPass123"}'
```

**2. Sign in and copy the token**

```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","password":"LocalDemoPass123"}'
```

The response has the form `{"token":"<jwt>"}`.

**3. Create a task**

```bash
TOKEN='paste-the-token-here'
curl -i -X POST http://localhost:8080/api/v1/todo/create \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Review API requirements","description":"Confirm the response fields","completed":false}'
```

Example response body. The generated ID depends on the database.

```json
{
  "id": 1,
  "title": "Review API requirements",
  "description": "Confirm the response fields",
  "completed": false
}
```

**4. Retrieve the first page**

```bash
curl -s 'http://localhost:8080/api/v1/todo/page?pageNumber=0' \
  -H "Authorization: Bearer $TOKEN"
```

## Build and test

Use the same database environment variables for the Spring Boot context-loading test.

| Action | Windows PowerShell | macOS or Linux |
| --- | --- | --- |
| Run tests | `.\mvnw.cmd test` | `./mvnw test` |
| Build the JAR | `.\mvnw.cmd package` | `./mvnw package` |

Maven writes the packaged JAR under `target/`.

