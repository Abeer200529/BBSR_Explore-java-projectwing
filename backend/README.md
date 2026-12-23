# Backend — BBSR-explore

This directory contains the Spring Boot backend foundation for **BBSR-explore**.

> **Status:** Spring Boot project initialized. Core application configuration, dependencies, Maven Wrapper, database profiles, and an application context test are in place. Feature APIs and business logic are not yet implemented.

---

## Technology Stack

| Technology | Role |
|---|---|
| Java 25 | Primary backend language |
| Spring Boot 3.5.16 | REST API framework and application lifecycle |
| Spring Security | Authentication and authorization |
| Spring Data JPA / Hibernate | ORM and database persistence |
| MySQL | Primary relational database |
| H2 | Local development and automated test database |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |

---

## Planned Responsibilities

The backend will be responsible for:

- Exposing versioned REST APIs for place discovery, search, comparison, reviews, favorites, and itineraries.
- Implementing user authentication, role-based access control, and profile/preference management.
- Running the Java-based recommendation engine.
- Integrating external Maps/Routing and LLM APIs securely on the server side.
- Supporting administrative venue management, category management, moderation, and audit logging.

---

## Prerequisites

- JDK 25
- Windows PowerShell or Command Prompt (commands below use Windows syntax).
- MySQL Server for the default database configuration.

Maven does not need to be installed separately because the project includes the Maven Wrapper.

---

## Project Structure

```text
backend/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/com/bbsrexplore/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── BbsrExploreApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── application-dev.properties
│   └── test/
│       ├── java/com/bbsrexplore/
│       │   └── BbsrExploreApplicationTests.java
│       └── resources/
│           └── application.properties
├── .env.example
├── mvnw
├── mvnw.cmd
└── pom.xml
```

---

## Configuration

### Default MySQL profile

The default application configuration uses MySQL.

1. Install and start MySQL Server.
2. Create a database named `bbsr_explore`.
3. Configure the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `SERVER_PORT` | Application port (default: 8080) |

The `.env.example` file provides a template. Spring Boot does not automatically load `.env` files; set these variables in your environment before starting the application.

### Local development profile

A local H2 in-memory database is configured for development without requiring MySQL.

Run the application with:

```cmd
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The H2 database is in-memory and its data is lost when the application stops.

---

## Build and Run

Run these commands from the `backend` directory.

### Run automated tests

```cmd
.\mvnw.cmd test
```

### Build the project

```cmd
.\mvnw.cmd clean package
```

### Run with the development H2 profile

```cmd
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

### Run with the default MySQL configuration

```cmd
.\mvnw.cmd spring-boot:run
```

The application runs on `http://localhost:8080` by default.

---

## Testing

The initial automated test verifies that the Spring application context loads successfully.

The test uses an H2 in-memory database so it does not require a running MySQL instance.

---

## Notes

- Spring Security is included. Until custom security configuration and API endpoints are implemented, requests to the root URL may return `401 Unauthorized`. This is expected with the default security configuration.
- The development H2 profile is intended for development, not production.
- Do not commit real database credentials or API keys.
- Swagger/OpenAPI and feature-specific APIs are planned for future implementation.


## Access Control (RBAC)

The API uses JWT authentication with two roles, `USER` and `ADMIN`. The roles are stored in the `roles` table and seeded in `database/seed.sql`.

### Route rules

| Access level | Endpoints |
|---|---|
| Public (no login) | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `GET /api/v1/places/**`, `GET /api/v1/categories/**`, Swagger UI and `/v3/api-docs/**` |
| Admin only | `/api/v1/admin/**`, and `POST`, `PUT`, `PATCH` and `DELETE` on `/api/v1/places/**` and `/api/v1/categories/**` |
| Any logged-in user | Every other endpoint (least privilege: anything not listed above requires a valid JWT) |

### Error responses

- `401 Unauthorized`: no token, or an invalid, expired or blacklisted token.
- `403 Forbidden`: logged in, but the role or ownership check does not allow the action.

### Method-level security

Method security is enabled with `@EnableMethodSecurity`, so controllers and services can use `@PreAuthorize`, for example `@PreAuthorize("hasRole('ADMIN')")`.

### Ownership checks

Endpoints for user-owned resources (reviews, favorites, itineraries) should use `OwnershipChecker`:

- In a service: `ownershipChecker.requireOwnerOrAdmin(resource.getUser().getUserId());`
- On a method: `@PreAuthorize("@ownershipChecker.isOwnerOrAdmin(#ownerId)")`

Users can access only their own resources. Admins can access any user's resources.

### Tests

`SecurityRulesTest` covers the 401 and 403 cases, public access, admin access and ownership. Run all tests with `mvn test` from the `backend` folder.

## User Profile and Preferences

All endpoints below require a valid JWT. They always act on the logged-in user, and none of them accepts a user id, so a user can only view or change their own data.

| Method and path | Description |
|---|---|
| `GET /api/v1/users/me` | View the profile |
| `PUT /api/v1/users/me` | Update the profile (full name) |
| `GET /api/v1/users/me/preferences` | View preferences and privacy settings |
| `PUT /api/v1/users/me/preferences` | Update preferences and privacy settings |
| `DELETE /api/v1/users/me` | Deactivate the account |

### Preferences

Example request body for `PUT /api/v1/users/me/preferences`:

```json
{
  "budgetMin": 100.00,
  "budgetMax": 800.00,
  "maxDistanceKm": 10.5,
  "requiresAccessibility": true,
  "mood": "peaceful",
  "trackRecommendationInteractions": false,
  "categoryIds": [1, 2]
}
```

Validation rules (invalid input returns HTTP 400):

- `budgetMin` and `budgetMax` cannot be negative, and `budgetMin` cannot be greater than `budgetMax`.
- `maxDistanceKm` must be greater than 0 and at most 100.
- `mood` can be at most 50 characters.
- `requiresAccessibility` and `trackRecommendationInteractions` are required.
- `categoryIds` can contain at most 20 ids, and every id must be an existing category. If the field is left out, the saved categories are kept. An empty list clears them.

`trackRecommendationInteractions` is the privacy opt-out flag for recommendation interaction tracking.

### Account deactivation

`DELETE /api/v1/users/me` deactivates the account instead of deleting it, so reviews, favorites and itineraries are kept. A deactivated user cannot log in, and tokens issued before deactivation are no longer accepted.

### Database

These features are stored by migration `V2__user_profile_settings.sql`: `is_active` and `deactivated_at` on `users`, and a new `user_profile_settings` table (one row per user). Preferred categories continue to use `user_preferences`.

### Tests

`ProfileServiceTest` covers the profile and preferences logic. Run all tests with `mvn test` from the `backend` folder.

---

## LLM Integration (Server-Side)

BBSR Explore integrates **Google Gemini** (`gemini-2.5-flash` via the REST `generateContent` API) strictly on the Java backend so the API key never leaves the server.

### Environment Variables

| Variable | Default | Description |
| --- | --- | --- |
| `LLM_ENABLED` | `false` | Master switch for calling the external LLM API |
| `LLM_PROVIDER` | `gemini` | Provider identifier |
| `LLM_API_KEY` | *(empty)* | Google Gemini API key (server-side secret; never commit) |
| `LLM_BASE_URL` | `https://generativelanguage.googleapis.com` | Base URL for Gemini REST API |
| `LLM_MODEL` | `gemini-2.5-flash` | Model name |
| `LLM_CONNECT_TIMEOUT_MS` | `5000` | HTTP connect timeout (ms) |
| `LLM_READ_TIMEOUT_MS` | `15000` | HTTP request/read timeout (ms) |
| `LLM_MAX_RETRIES` | `2` | Retries on transient errors (timeout, HTTP 429, 5xx) |
| `LLM_RETRY_BACKOFF_MS` | `300` | Linear backoff base delay between retries (ms) |
| `LLM_MAX_OUTPUT_TOKENS` | `512` | Per-response output token cap |
| `LLM_DAILY_TOKEN_QUOTA` | `100000` | Daily server-side token cap across all users |
| `LLM_RATE_LIMIT_PER_MINUTE` | `10` | Per-user/IP rate limit on `POST /api/v1/chat` |

### Endpoint

- `POST /api/v1/chat` (requires valid JWT)
  - Request body: `{ "message": "Best temples to visit in Bhubaneswar?" }`
  - Response: `{ "success": true, "message": "Chat response generated", "data": { "reply": "...", "fallback": false, "fallbackReason": null, "model": "gemini-2.5-flash" }, "timestamp": "..." }`
  - Resilience: Timeouts, HTTP 429/quota exhaustion, missing key, disabled state, and provider outages return controlled fallback responses (`fallback: true`).
  - Rate limit: Exceeding `LLM_RATE_LIMIT_PER_MINUTE` returns HTTP `429 Too Many Requests`.
