# 📋 Job Application Tracker API

A production-grade REST API built with **Spring Boot**, **Hibernate/JPA**, and **MySQL** to track job applications end-to-end — from applying to offer/rejection — with analytics, interview management, and JWT-secured endpoints.

---

## 🚀 Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| ORM | Hibernate / Spring Data JPA |
| Database | MySQL 8 |
| Security | Spring Security + JWT (JJWT) |
| Documentation | Swagger UI (SpringDoc OpenAPI 3) |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, H2 (in-memory) |
| Language | Java 17 |

---

## 📁 Project Structure

```
src/main/java/com/jobtracker/
├── JobTrackerApplication.java         # Entry point
├── config/
│   ├── SecurityConfig.java            # JWT filter chain, CORS, BCrypt
│   └── SwaggerConfig.java             # OpenAPI 3 + Bearer auth scheme
├── controller/
│   ├── AuthController.java            # POST /api/auth/register|login
│   ├── JobApplicationController.java  # CRUD + status patch
│   ├── InterviewController.java       # Nested: /applications/{id}/interviews
│   └── AnalyticsController.java       # GET /api/analytics/dashboard
├── dto/
│   ├── request/                       # AuthRequest, JobApplicationRequest, InterviewRequest
│   └── response/                      # AuthResponse, JobApplicationResponse, AnalyticsResponse, ApiResponse<T>
├── entity/
│   ├── User.java                      # Users table
│   ├── JobApplication.java            # Job applications table
│   └── Interview.java                 # Interviews table
├── exception/
│   ├── AppExceptions.java             # Custom typed exceptions
│   └── GlobalExceptionHandler.java    # @RestControllerAdvice
├── repository/
│   ├── UserRepository.java
│   ├── JobApplicationRepository.java  # JPQL analytics queries + Specifications
│   └── InterviewRepository.java
├── security/
│   ├── JwtUtils.java                  # Token generation & validation
│   ├── JwtAuthFilter.java             # OncePerRequestFilter
│   └── CustomUserDetailsService.java  # Loads user by email
└── service/
    ├── AuthService.java / impl/
    ├── JobApplicationService.java / impl/   # JPA Specifications for dynamic filtering
    ├── InterviewService.java / impl/
    └── AnalyticsService.java / impl/        # Domain stats, reminders, dashboard
```

---

## ⚙️ Setup & Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8 running locally

### 1. Clone & Configure
```bash
git clone https://github.com/your-username/job-application-tracker.git
cd job-application-tracker
```

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

> The database `job_tracker_db` is **auto-created** on first run via `createDatabaseIfNotExist=true`.

### 2. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

Server starts at: `http://localhost:8080`

### 3. Run Tests
```bash
mvn test
```
Tests use an **H2 in-memory database** — no MySQL needed for testing.

---

## 📖 API Documentation (Swagger UI)

Once running, visit:
```
http://localhost:8080/swagger-ui.html
```

All endpoints are documented with request/response schemas. Click **Authorize** and paste your JWT token to test secured endpoints.

---

## 🔐 Authentication Flow

### Register
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "Arjun Sharma",
  "email": "arjun@example.com",
  "password": "securepass"
}
```

### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "arjun@example.com",
  "password": "securepass"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "name": "Arjun Sharma",
    "email": "arjun@example.com"
  }
}
```

Use the token in all subsequent requests:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## 📌 Core API Endpoints

### Job Applications

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/applications` | Add a new application |
| `GET` | `/api/applications` | List all (paginated + filtered) |
| `GET` | `/api/applications/{id}` | Get one (with interviews) |
| `PUT` | `/api/applications/{id}` | Full update |
| `PATCH` | `/api/applications/{id}/status?status=OFFER_RECEIVED` | Update status only |
| `DELETE` | `/api/applications/{id}` | Delete |

#### Filtering & Pagination
```
GET /api/applications?status=APPLIED&domain=FinTech&keyword=google&page=0&size=10&sort=appliedDate,desc
```

#### Application Statuses
`APPLIED` → `UNDER_REVIEW` → `INTERVIEW_SCHEDULED` → `INTERVIEW_DONE` → `OFFER_RECEIVED` → `OFFER_ACCEPTED` / `REJECTED` / `WITHDRAWN`

### Interviews (Nested Resource)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/applications/{id}/interviews` | Add interview round |
| `GET` | `/api/applications/{id}/interviews` | List all rounds |
| `PUT` | `/api/applications/{id}/interviews/{iid}` | Update round |
| `DELETE` | `/api/applications/{id}/interviews/{iid}` | Delete round |

#### Interview Rounds
`SCREENING` → `TECHNICAL_1` → `TECHNICAL_2` → `SYSTEM_DESIGN` → `HR` → `MANAGERIAL` → `FINAL`

### Analytics Dashboard

```http
GET /api/analytics/dashboard
Authorization: Bearer <token>
```

**Response includes:**
```json
{
  "totalApplications": 42,
  "appliedThisMonth": 8,
  "totalInterviews": 15,
  "overallOfferRate": 9.5,
  "statusBreakdown": {
    "APPLIED": 18,
    "INTERVIEW_SCHEDULED": 5,
    "OFFER_RECEIVED": 4,
    "REJECTED": 12,
    "WITHDRAWN": 3
  },
  "domainStats": [
    { "domain": "FinTech", "totalApplications": 10, "totalOffers": 3, "successRate": 30.0 },
    { "domain": "E-Commerce", "totalApplications": 8, "totalOffers": 1, "successRate": 12.5 }
  ],
  "upcomingInterviews": [...],
  "pendingReminders": [...]
}
```

---

## 🗄️ Database Schema

```
users
  id, name, email (unique), password, role, created_at, updated_at

job_applications
  id, company_name, job_title, job_description, job_url,
  domain, status, applied_date, follow_up_date,
  notes, location, salary_min, salary_max,
  user_id (FK → users), created_at, updated_at

interviews
  id, round, scheduled_at, mode, notes, result, feedback,
  job_application_id (FK → job_applications), created_at, updated_at
```

---

## 🌿 Git Branching Strategy

```
main          → stable, production-ready
develop       → integration branch
feature/auth  → JWT auth feature
feature/analytics → analytics dashboard
hotfix/xxx    → urgent fixes
```

---

## ✨ Features Summary

- ✅ JWT Authentication (register/login)
- ✅ Full CRUD for job applications
- ✅ Nested interview management (rounds, modes, results)
- ✅ Status lifecycle tracking
- ✅ Follow-up reminder system
- ✅ Analytics: status breakdown, domain success rates, offer rate
- ✅ Pagination & sorting on all list endpoints
- ✅ Dynamic filtering (status, domain, keyword search)
- ✅ JPA Specifications for composable queries
- ✅ Global exception handling with consistent `ApiResponse<T>` wrapper
- ✅ Bean validation on all request DTOs
- ✅ Swagger UI with Bearer auth support
- ✅ Unit tests (Mockito) + Integration tests (H2)
