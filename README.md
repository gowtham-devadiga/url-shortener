# 🔗 GoShort — Full-Stack URL Shortener

GoShort is a full-stack URL shortening application built with **Spring Boot, React, PostgreSQL, and Docker**.

Users can create short URLs through a web interface, define custom aliases and expiration times, redirect using generated short links, and view click analytics.

---

## 🚀 Features

- Shorten long URLs
- Automatic 6-character short-code generation
- Custom URL aliases
- Optional link expiration
- Friendly expired-link page
- Redirect short URLs to original URLs
- Click tracking and analytics
- React-based user interface
- Request validation
- Global exception handling
- PostgreSQL persistence
- Swagger/OpenAPI documentation
- Dockerized frontend, backend, and database
- Automated testing with JUnit, Mockito, and MockMvc
- GitHub Actions CI

---

## 🛠 Tech Stack

| Category | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Frontend | React |
| Database | PostgreSQL 17 |
| ORM | Spring Data JPA / Hibernate |
| API Documentation | Swagger / OpenAPI |
| Validation | Jakarta Validation |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, MockMvc |
| Containerization | Docker |
| Orchestration | Docker Compose |
| CI | GitHub Actions |

---

## 🏗 Architecture

```text
                 User
                   │
                   ▼
            React Frontend
                   │
                   ▼
          Spring Boot REST API
             │           │
             │           └── Redirect Service
             ▼
        Service Layer
             │
             ▼
       Spring Data JPA
             │
             ▼
        PostgreSQL 17
```

Docker Compose runs the frontend, backend, and PostgreSQL database as separate containers.

---

## 📂 Project Structure

```text
url-shortener/
│
├── frontend/                 # React frontend
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/gowtham/url_shortener/
│   │           ├── config/
│   │           ├── controller/
│   │           ├── dto/
│   │           ├── entity/
│   │           ├── exception/
│   │           ├── repository/
│   │           └── service/
│   │
│   └── test/                 # Backend tests
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## 📌 API Endpoints

### Create Short URL

```http
POST /api/urls
```

Example request:

```json
{
  "originalUrl": "https://www.google.com",
  "customAlias": "google",
  "expiresAt": "2026-12-31T23:59:59"
}
```

Example response:

```json
{
  "id": 1,
  "originalUrl": "https://www.google.com",
  "shortCode": "google",
  "shortUrl": "http://localhost:8080/google",
  "createdAt": "2026-08-08T18:00:00"
}
```

Both `customAlias` and `expiresAt` are optional.

---

### Redirect Short URL

```http
GET /{shortCode}
```

For a valid link:

```text
302 Found → Original URL
```

If the link has expired:

```text
410 Gone → Friendly "Link Expired" page
```

---

### Get URL Analytics

```http
GET /api/urls/{shortCode}
```

Returns information including:

- Original URL
- Short URL
- Short code
- Click count
- Creation time
- Expiration time

---

## 📖 API Documentation

Swagger UI is available after starting the application:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger can be used to explore and test the REST endpoints directly.

---

## 🐳 Running with Docker

### 1. Clone the repository

```bash
git clone https://github.com/gowtham-devadiga/url-shortener.git
```

```bash
cd url-shortener
```

### 2. Create the environment file

Create a `.env` file in the project root:

```env
POSTGRES_DB=url_shortener_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_password
```

The `.env` file is excluded from Git.

### 3. Start the application

```bash
docker compose up -d --build
```

Docker Compose starts:

```text
React Frontend   → localhost:3000
Spring Boot API  → localhost:8080
PostgreSQL       → localhost:5433
```

Open the application:

```text
http://localhost:3000
```

### 4. Stop the application

```bash
docker compose down
```

---

## 🧪 Testing

Run the backend test suite with:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw test
```

The test suite covers service logic, controllers, redirects, expiration behavior, validation, and exception handling.

---

## 🔄 Continuous Integration

The project uses **GitHub Actions** for continuous integration.

Every push or pull request to `main` automatically:

1. Creates a Java 21 environment
2. Starts PostgreSQL 17
3. Builds the Spring Boot project
4. Runs the Maven test suite
5. Reports whether the build passed or failed

This helps prevent changes that break existing functionality from being merged unnoticed.

---

## 📸 Screenshots

### Home Page

> Screenshot will be added after final deployment.

### URL Analytics

> Screenshot will be added after final deployment.

### Expired Link

> Screenshot will be added after final deployment.

---

## 🚀 Future Improvements

Possible future additions include:

- User authentication
- User accounts and saved URLs
- Redis caching
- Rate limiting
- QR code generation
- Custom domains
- Advanced analytics
- URL management dashboard

---

## 👨‍💻 Author

**Gowtham N**

Java | Spring Boot | React | PostgreSQL | Docker

GitHub: https://github.com/gowtham-devadiga