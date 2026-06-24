# Auth Service

> **Handles all user identity — registration, login, JWT issuance, token refresh, and logout — backed by PostgreSQL.**

---

## Overview

The Auth Service is a standalone Spring Boot application on port `8081`. It owns user credentials and session management for the entire platform. On successful login it issues a short-lived JWT access token and a longer-lived refresh token. The JWT secret is shared with the Gateway so it can validate tokens without making a network call to Auth on every request.

---

## Port

`8081`

---

## Responsibilities

- User registration with password hashing
- Login with JWT + refresh token issuance
- Token refresh (access token rotation)
- Logout (refresh token invalidation)
- Spring Security configuration

---

## API Endpoints

| Method | Endpoint | Auth Required | Description |
|--------|----------|---------------|-------------|
| POST | `/auth/register` | No | Register a new user |
| POST | `/auth/login` | No | Login — returns `accessToken` + `refreshToken` |
| POST | `/auth/refresh` | No | Exchange refresh token for new access token |
| POST | `/auth/logout` | No | Invalidate refresh token |

---

## Database

- **Database:** `authdb` (PostgreSQL)
- **Schema managed by:** Hibernate DDL auto-update
- Stores: users, refresh tokens

---

## Configuration

```yaml
server:
  port: 8081

spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/authdb}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD}

jwt:
  secret: ${JWT_SECRET}
```

---

## Environment Variables

| Variable | Description |
|----------|-------------|
| `DB_URL` | PostgreSQL connection URL (default: `jdbc:postgresql://localhost:5432/authdb`) |
| `DB_USERNAME` | Database username (default: `postgres`) |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret — must match the Gateway's secret (min 32 chars) |

---

## Swagger UI

http://localhost:8081/swagger-ui.html

---

## Running

```bash
cd services/auth
./mvnw spring-boot:run
```
