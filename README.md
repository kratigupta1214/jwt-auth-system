# JWT Auth System

A **production-style Spring Boot REST API** with **JWT authentication**, **role-based access control (USER / ADMIN)**, BCrypt password encryption, and **stateless Spring Security**. Built as a **portfolio-ready** backend project matching the style of the User Management System.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)
![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-green)
![JWT](https://img.shields.io/badge/JJWT-0.12.5-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

> **Ports:** API **8082** — full matrix in [MASTER_PORTS.md](../MASTER_PORTS.md).

---

## Project Overview

The **JWT Auth System** demonstrates enterprise-grade authentication patterns: user registration, login, JWT token generation/validation, and protected endpoints with role-based authorization. The API is **stateless** — no server-side sessions; every request carries a signed JWT in the `Authorization` header.

**Key capabilities:**

- User registration and login with JWT issuance  
- Roles: `USER` and `ADMIN` with role-based endpoint protection  
- BCrypt password hashing (never store plain text)  
- Custom `JwtAuthenticationFilter` + `JwtService` (JJWT 0.12.x)  
- Protected user endpoints and admin-only endpoints  
- DTOs, Bean Validation, and `GlobalExceptionHandler`  
- Docker Compose on **port 8082** (avoids conflicts with other services)  
- Postman collection with auto-token capture  

---

## Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Language |
| Spring Boot 3.2.5 | Application framework |
| Spring Security 6 | Authentication & authorization |
| Spring Data JPA | Persistence |
| JJWT 0.12.5 | JWT generation & validation |
| MySQL 8 | Relational database |
| Maven | Build & dependency management |
| Lombok | Boilerplate reduction |
| Jakarta Validation | Request validation |
| Docker | Containerized deployment |

---

## Authentication Flow

```
┌──────────┐     POST /auth/register or /auth/login      ┌─────────────────┐
│  Client  │ ────────────────────────────────────────────► │  AuthController │
│ (Postman)│                                               └────────┬────────┘
└──────────┘                                                        │
     ▲                                                              ▼
     │                                                    ┌─────────────────┐
     │                                                    │   AuthService   │
     │                                                    │  BCrypt verify  │
     │                                                    └────────┬────────┘
     │                                                              │
     │                              JWT signed with HMAC-SHA256     ▼
     │ ◄────────────────────────────────────────────────  ┌─────────────────┐
     │   { accessToken, tokenType, expiresIn, role }      │   JwtService    │
     │                                                    └─────────────────┘

Protected Request Flow:
┌──────────┐   Authorization: Bearer <JWT>    ┌──────────────────────────┐
│  Client  │ ───────────────────────────────► │ JwtAuthenticationFilter  │
└──────────┘                                   │  1. Extract token        │
                                               │  2. Validate signature   │
                                               │  3. Load UserDetails     │
                                               │  4. Set SecurityContext  │
                                               └────────────┬─────────────┘
                                                            │
                                                            ▼
                                               ┌──────────────────────────┐
                                               │   SecurityFilterChain    │
                                               │  /admin/** → ROLE_ADMIN  │
                                               │  /users/** → USER|ADMIN  │
                                               └────────────┬─────────────┘
                                                            │
                                                            ▼
                                               ┌──────────────────────────┐
                                               │      Controller          │
                                               └──────────────────────────┘
```

---

## How JWT Works (In This Project)

A **JSON Web Token (JWT)** is a compact, signed string with three Base64URL-encoded parts separated by dots:

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBqd3RhdXRoLmNvbSIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDg2NDAwfQ.signature
        ▲ Header                    ▲ Payload (claims)                                              ▲ Signature
```

| Part | Contents |
|------|----------|
| **Header** | Algorithm (`HS256`) and token type (`JWT`) |
| **Payload** | Claims: `sub` (email), `iat` (issued at), `exp` (expiration) |
| **Signature** | HMAC-SHA256 of header + payload using `jwt.secret` |

**Lifecycle:**

1. **Login** — Server validates credentials, calls `JwtService.generateToken()`, returns token to client.  
2. **Storage** — Client stores token (Postman collection variable, localStorage, etc.).  
3. **Requests** — Client sends `Authorization: Bearer <token>` on every protected call.  
4. **Validation** — `JwtAuthenticationFilter` verifies signature and expiry, loads user, sets `SecurityContext`.  
5. **Authorization** — Spring Security checks `@PreAuthorize` / URL rules for `ROLE_USER` or `ROLE_ADMIN`.  

**Default token expiry:** 24 hours (`jwt.expiration-ms=86400000`)

---

## Folder Structure

```
jwt-auth-system/
├── src/main/java/com/jwtauth/
│   ├── JwtAuthApplication.java           # Main entry + JPA auditing
│   ├── config/
│   │   ├── SecurityConfig.java           # Stateless security + BCrypt
│   │   ├── WebConfig.java                # CORS configuration
│   │   └── DataInitializer.java          # Seed admin & demo user
│   ├── controller/
│   │   ├── AuthController.java           # /auth/register, /auth/login
│   │   ├── UserController.java           # /users/me, /users/profile
│   │   └── AdminController.java          # /admin/** (ADMIN only)
│   ├── dto/
│   │   ├── request/                      # RegisterRequest, LoginRequest
│   │   └── response/                     # AuthResponse, UserResponse, ApiResponse
│   ├── entity/                           # User, Role enum
│   ├── exception/                          # GlobalExceptionHandler + custom exceptions
│   ├── mapper/                           # UserMapper
│   ├── repository/                       # UserRepository
│   ├── security/
│   │   ├── JwtAuthenticationFilter.java  # Custom JWT filter
│   │   ├── JwtAuthenticationEntryPoint.java
│   │   ├── CustomUserDetails.java
│   │   └── CustomUserDetailsService.java
│   └── service/
│       ├── JwtService.java               # Token generate/validate
│       ├── AuthService.java
│       ├── UserService.java
│       └── impl/                         # Service implementations
├── src/main/resources/
│   ├── application.properties
│   └── data.sql
├── src/test/
│   ├── java/com/jwtauth/JwtAuthApplicationTests.java
│   └── resources/application-test.properties
├── sql/schema.sql                        # MySQL DDL
├── postman/JWT-Auth-System.postman_collection.json
├── docs/screenshots/                     # Portfolio screenshot placeholders
├── Dockerfile                            # Multi-stage build
├── docker-compose.yml                    # MySQL + API (port 8082)
├── pom.xml
└── README.md
```

---

## Prerequisites

- **JDK 17** ([Adoptium](https://adoptium.net/) or Oracle JDK)  
- **Maven 3.8+**  
- **MySQL 8.0+** (local install or Docker)  
- **Postman** (optional, for API testing)  
- **Docker** (optional, for containerized run)  

---

## Setup Instructions

### Option A — Local MySQL

1. Create database (optional; app auto-creates):

```sql
CREATE DATABASE IF NOT EXISTS jwt_auth_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

2. Update credentials in `src/main/resources/application.properties` if needed.

3. Build and run:

```bash
cd jwt-auth-system
mvn clean install
mvn spring-boot:run
```

API base URL: **http://localhost:8082/api**

### Option B — Docker Compose

```bash
cd jwt-auth-system
docker compose up --build
```

API: **http://localhost:8082/api**

---

## Default Accounts

Seeded automatically on startup via `DataInitializer`:

| Email | Password | Role |
|-------|----------|------|
| admin@jwtauth.com | Admin@123 | ADMIN |
| user@jwtauth.com | User@123 | USER |

---

## API Documentation

Base URL: `http://localhost:8082/api`

### Public Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/auth/register` | Register new user (assigns ROLE_USER) |
| `POST` | `/auth/login` | Login and receive JWT |
| `GET` | `/users/health` | Health check (no auth) |

### Protected — USER & ADMIN

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/users/me` | Current authenticated user |
| `GET` | `/users/profile` | User profile |

### Protected — ADMIN Only

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/admin/dashboard` | Admin dashboard stats |
| `GET` | `/admin/users` | List all users |
| `GET` | `/admin/users/{id}` | Get user by ID |

---

## Example Requests

### Register

```json
POST /api/auth/register
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Smith",
  "email": "jane.smith@example.com",
  "password": "SecurePass123"
}
```

**Response (201):**

```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400000,
    "userId": 3,
    "email": "jane.smith@example.com",
    "firstName": "Jane",
    "lastName": "Smith",
    "role": "USER"
  },
  "timestamp": "2026-05-19T10:00:00"
}
```

### Login

```json
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@jwtauth.com",
  "password": "Admin@123"
}
```

### Protected Request

```http
GET /api/admin/users
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBqd3RhdXRoLmNvbSIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDg2NDAwfQ.xxxxx
```

---

## Example JWT Tokens

After login, the response `accessToken` looks like:

```
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbkBqd3RhdXRoLmNvbSIsImlhdCI6MTcxNjEwMDAwMCwiZXhwIjoxNzE2MTg2NDAwfQ.SIGNATURE
```

| Claim | Example Value | Meaning |
|-------|---------------|---------|
| `sub` | `admin@jwtauth.com` | Subject (user email) |
| `iat` | `1716100000` | Issued at (Unix epoch) |
| `exp` | `1716186400` | Expiration (24h later) |

Decode tokens at [jwt.io](https://jwt.io) for debugging (never paste production secrets).

---

## Postman Guide

1. Import `postman/JWT-Auth-System.postman_collection.json`  
2. Collection variable `baseUrl` = `http://localhost:8082/api`  
3. Run **Login (Admin)** or **Login (User)** — token auto-saves to `accessToken`  
4. Run protected requests — they use `Bearer {{accessToken}}`  
5. Test **Error Scenarios** folder for 401/403/409 responses  

**Recommended test order:**

1. Health Check (Public)  
2. Login (Admin)  
3. Admin Dashboard  
4. Get All Users  
5. Login (User)  
6. Get Current User (/me)  
7. User Access Admin Endpoint (403)  

---

## Security Considerations

| Topic | Implementation |
|-------|----------------|
| Password storage | BCrypt with strength 10 |
| Session management | Stateless (`SessionCreationPolicy.STATELESS`) |
| Token signing | HMAC-SHA256 with configurable secret |
| Secret management | Use env var `JWT_SECRET` in production (see docker-compose) |
| Role enforcement | URL-based rules + `@EnableMethodSecurity` |
| CSRF | Disabled (stateless JWT API) |
| Public registration | Always assigns `USER`; cannot self-register as `ADMIN` |
| Error responses | Generic "Invalid email or password" on login failure |

**Production checklist:**

- [ ] Rotate `jwt.secret` to a strong random value (256+ bits)  
- [ ] Use HTTPS only  
- [ ] Set shorter token expiry or implement refresh tokens  
- [ ] Store secrets in environment variables / vault  
- [ ] Enable rate limiting on `/auth/login`  
- [ ] Add account lockout after failed attempts  

---

## Screenshots

Portfolio captures (add your own images to `docs/screenshots/`):

| Description | Preview |
|-------------|---------|
| Postman — Login & JWT response | ![Login](docs/screenshots/login-jwt-response.png) |
| Postman — Admin Dashboard | ![Admin Dashboard](docs/screenshots/admin-dashboard.png) |
| Postman — 403 Forbidden (user → admin) | ![403 Forbidden](docs/screenshots/forbidden-403.png) |
| MySQL — users table | ![Database](docs/screenshots/mysql-users.png) |

---

## Configuration Reference

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | `8082` | HTTP port |
| `server.servlet.context-path` | `/api` | API prefix |
| `jwt.secret` | (see properties) | HMAC signing key |
| `jwt.expiration-ms` | `86400000` | Token TTL (24 hours) |
| `jwt.header` | `Authorization` | HTTP header name |
| `jwt.prefix` | `Bearer ` | Token prefix |
| `spring.jpa.hibernate.ddl-auto` | `update` | Schema management |

---

## Testing

```bash
# Unit tests (H2 in-memory)
mvn test

# Quick curl smoke test
curl http://localhost:8082/api/users/health

curl -X POST http://localhost:8082/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@jwtauth.com","password":"Admin@123"}'
```

---

## Future Improvements

- [ ] Refresh token rotation  
- [ ] Email verification & password reset  
- [ ] OpenAPI / Swagger UI  
- [ ] Integration tests with Testcontainers  
- [ ] Flyway/Liquibase migrations  
- [ ] Rate limiting & brute-force protection  
- [ ] OAuth2 / social login  
- [ ] CI/CD pipeline (GitHub Actions)  

---

## Author & Portfolio

Built as a **professional JWT authentication sample** demonstrating enterprise patterns: stateless security, role-based access, DTOs, validation, exception handling, and Docker deployment.

**Skills demonstrated:** Spring Boot, Spring Security, JWT, JPA, MySQL, REST, Maven, Docker, clean code.

---

## License

MIT License — free to use for learning, portfolios, and client demos.
