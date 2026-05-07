# Internship Hub Pro — Java Spring Boot Backend

A complete Java backend that replaces the Supabase auto-generated REST API for the
Internship Hub Pro application. The React+Vite frontend stays unchanged — you only swap
out the Supabase calls for calls to this server.

---

## Tech Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Language     | Java 17                             |
| Framework    | Spring Boot 3.2                     |
| Security     | Spring Security + JWT (jjwt 0.12)   |
| Persistence  | Spring Data JPA + Hibernate         |
| Database     | PostgreSQL (your existing Supabase) |
| Build        | Maven                               |

---

## Prerequisites

- Java 17+
- Maven 3.8+
- Your existing Supabase project (same PostgreSQL DB)

---

## Quick Start

### 1. Configure the database

Open `src/main/resources/application.properties` and fill in:

```properties
spring.datasource.url=jdbc:postgresql://db.YOUR_PROJECT_ID.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=YOUR_SUPABASE_DB_PASSWORD   # from Supabase Dashboard → Settings → Database
app.jwt.secret=your-256-bit-secret-change-this          # generate: openssl rand -base64 64
app.cors.allowed-origins=http://localhost:5173           # your React dev server
```

> **Find your DB password:** Supabase Dashboard → Settings → Database → Connection string (choose JDBC)

### 2. Run the database migration for auth

Since we're replacing Supabase Auth with our own JWT system, run this SQL once in your
Supabase SQL editor to add a password credentials table:

```sql
-- Run this in Supabase SQL Editor (Dashboard → SQL Editor)
CREATE TABLE IF NOT EXISTS public.user_credentials (
  user_id  UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
  password_hash TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

ALTER TABLE public.user_credentials ENABLE ROW LEVEL SECURITY;
CREATE POLICY "Users manage own credentials"
  ON public.user_credentials FOR ALL USING (auth.uid() = user_id);
```

> **Note:** The current implementation stores the password hash prefixed in the `bio` field
> as a zero-migration approach. For production, use the table above and update `AuthService`.

### 3. Build and run

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/internship-hub-backend-1.0.0.jar

# Or with Maven
mvn spring-boot:run
```

The server starts on **http://localhost:8080**

---

## API Reference

All authenticated endpoints require:
```
Authorization: Bearer <jwt_token>
```

### Auth

| Method | Endpoint             | Auth | Description        |
|--------|----------------------|------|--------------------|
| POST   | `/api/auth/register` | ❌   | Register new user  |
| POST   | `/api/auth/login`    | ❌   | Login, get token   |
| GET    | `/api/health`        | ❌   | Health check       |

**Register body:**
```json
{
  "email": "student@example.com",
  "password": "password123",
  "fullName": "John Doe",
  "phone": "9876543210",
  "dateOfBirth": "2000-01-15"
}
```

**Login response:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGci...",
    "userId": "uuid",
    "email": "student@example.com",
    "fullName": "John Doe",
    "role": "student",
    "studentStatus": "pending"
  }
}
```

---

### Profile

| Method | Endpoint                         | Role          | Description           |
|--------|----------------------------------|---------------|-----------------------|
| GET    | `/api/profile`                   | Any           | Get own profile       |
| PUT    | `/api/profile`                   | Any           | Update own profile    |
| GET    | `/api/profile/student`           | Student       | Get student profile   |
| GET    | `/api/profiles`                  | Admin/Faculty | All profiles          |
| GET    | `/api/profiles/{userId}`         | Admin/Faculty | Specific profile      |
| PATCH  | `/api/admin/users/{userId}/role` | Admin         | Change user role      |

---

### Diary (Internship)

| Method | Endpoint           | Role          | Description           |
|--------|--------------------|---------------|-----------------------|
| GET    | `/api/diary`       | Student       | My diary entries      |
| GET    | `/api/diary/all`   | Admin/Faculty | All diary entries     |
| POST   | `/api/diary`       | Student       | Create entry          |
| PUT    | `/api/diary/{id}`  | Student       | Update own entry      |
| DELETE | `/api/diary/{id}`  | Student       | Delete own entry      |

**Create diary body:**
```json
{
  "weekNumber": 1,
  "entryDate": "2026-05-07",
  "workDescription": "Worked on React components",
  "hoursWorked": 8.0,
  "learningOutcome": "Learned hooks"
}
```

---

### Leave Requests

| Method | Endpoint                    | Role          | Description        |
|--------|-----------------------------|---------------|--------------------|
| GET    | `/api/leaves`               | Student       | My leaves          |
| GET    | `/api/leaves/all`           | Admin/Faculty | All leaves         |
| POST   | `/api/leaves`               | Student       | Request leave      |
| PATCH  | `/api/leaves/{id}/review`   | Admin/Faculty | Approve/reject     |
| DELETE | `/api/leaves/{id}`          | Student       | Delete request     |

---

### Queries (to Admin)

| Method | Endpoint                       | Role    | Description      |
|--------|--------------------------------|---------|------------------|
| GET    | `/api/queries`                 | Student | My queries       |
| GET    | `/api/queries/all`             | Admin   | All queries      |
| POST   | `/api/queries`                 | Any     | Submit query     |
| PATCH  | `/api/queries/{id}/resolve`    | Admin   | Resolve query    |

---

### Batches

| Method | Endpoint                          | Role          | Description         |
|--------|-----------------------------------|---------------|---------------------|
| GET    | `/api/batches`                    | Any auth      | List all batches    |
| GET    | `/api/batches/{id}`               | Any auth      | Single batch        |
| GET    | `/api/batches/{id}/student-count` | Admin/Faculty | Count of students   |
| POST   | `/api/batches`                    | Admin         | Create batch        |
| PUT    | `/api/batches/{id}`               | Admin         | Update batch        |
| DELETE | `/api/batches/{id}`               | Admin         | Delete batch        |

---

### Projects

| Method | Endpoint                       | Role          | Description           |
|--------|--------------------------------|---------------|-----------------------|
| GET    | `/api/projects`                | Any auth      | My projects           |
| GET    | `/api/projects/all`            | Admin/Faculty | All projects          |
| GET    | `/api/projects/{id}`           | Any auth      | Single project        |
| POST   | `/api/projects`                | Any auth      | Create project        |
| PUT    | `/api/projects/{id}`           | Lead          | Update project        |
| GET    | `/api/projects/{id}/members`   | Any auth      | List members          |
| POST   | `/api/projects/{id}/members`   | Lead          | Add member            |
| DELETE | `/api/projects/{id}/members/{memberId}` | Lead | Remove member      |
| GET    | `/api/projects/{id}/diary`     | Member        | Project diary entries |
| POST   | `/api/projects/{id}/diary`     | Member        | Add diary entry       |
| GET    | `/api/projects/diary/all`      | Admin/Faculty | All project diaries   |

---

### Admin

| Method | Endpoint                              | Role  | Description               |
|--------|---------------------------------------|-------|---------------------------|
| GET    | `/api/admin/stats`                    | Admin | Dashboard stats           |
| GET    | `/api/admin/students`                 | Admin | All students              |
| GET    | `/api/admin/students/pending`         | Admin | Pending approvals         |
| PATCH  | `/api/admin/students/{userId}/review` | Admin | Approve/reject student    |
| DELETE | `/api/admin/students/{userId}`        | Admin | Delete student            |

---

## Connecting Your React Frontend

In your React app, replace all Supabase calls with fetch/axios calls to this server.

**Example — replace login:**
```typescript
// OLD (Supabase)
const { error } = await supabase.auth.signInWithPassword({ email, password });

// NEW (Java backend)
const res = await fetch('http://localhost:8080/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email, password })
});
const { data } = await res.json();
localStorage.setItem('token', data.token);
```

**Example — authenticated request:**
```typescript
const token = localStorage.getItem('token');
const res = await fetch('http://localhost:8080/api/diary', {
  headers: { 'Authorization': `Bearer ${token}` }
});
```

---

## Project Structure

```
src/main/java/com/internshiphub/
├── InternshipHubApplication.java     # Entry point
├── config/
│   ├── SecurityConfig.java           # Spring Security + CORS
│   └── GlobalExceptionHandler.java   # Centralised error handling
├── controller/
│   ├── AuthController.java
│   ├── ProfileController.java
│   ├── DiaryController.java
│   ├── LeaveController.java
│   ├── QueryController.java
│   ├── BatchController.java
│   ├── ProjectController.java
│   └── AdminController.java
├── dto/
│   ├── ApiResponse.java              # Generic wrapper { success, message, data }
│   ├── AuthDtos.java                 # Register/Login/AuthResponse
│   └── RequestDtos.java             # All request bodies
├── entity/                           # JPA entities (1:1 with DB tables)
├── enums/                            # Java enums matching PostgreSQL ENUMs
├── repository/                       # Spring Data JPA repositories
├── security/
│   ├── JwtUtil.java                  # Token generation & validation
│   └── JwtAuthFilter.java            # Request filter
└── service/                          # Business logic
```

---

## Roles Summary

| Role    | Access                                                    |
|---------|-----------------------------------------------------------|
| student | Own diary, leaves, queries, projects, profile             |
| faculty | View all diaries, leaves, students (read-only management) |
| admin   | Full CRUD on everything                                   |
| bde     | Authenticated access (extend as needed for leads module)  |
