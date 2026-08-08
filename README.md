# 🔗 URL Shortener API

A production-style URL Shortener REST API built with **Spring Boot 4**, **PostgreSQL**, **Docker**, and **Swagger**.

The application allows users to shorten long URLs, create custom aliases, set expiration dates, track click analytics, and redirect using short links.

---

# 🚀 Features

- Create short URLs
- Custom aliases
- Automatic short code generation
- URL expiration
- Redirect to original URL
- Click analytics
- Request validation
- Global exception handling
- PostgreSQL persistence
- Docker & Docker Compose support
- Swagger/OpenAPI documentation
- Unit testing with JUnit & Mockito
- Controller testing with MockMvc

---

# 🛠 Tech Stack

| Category | Technology |
|-----------|------------|
| Language | Java 21 |
| Framework | Spring Boot 4 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Validation |
| API Docs | Swagger OpenAPI |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, MockMvc |
| Containerization | Docker |
| Orchestration | Docker Compose |

---

# 📂 Project Structure

```
src
├── controller
├── service
├── repository
├── entity
├── dto
├── exception
└── config
```

---

# ⚙️ Architecture

```
               Client
                  │
                  ▼
        REST Controllers
                  │
                  ▼
          Service Layer
                  │
                  ▼
        Spring Data JPA
                  │
                  ▼
            PostgreSQL
```

---

# 📌 API Endpoints

## Create Short URL

```
POST /api/urls
```

Example Request

```json
{
  "originalUrl":"https://www.google.com",
  "customAlias":"google",
  "expiresAt":"2026-12-31T23:59:59"
}
```

---

## Redirect

```
GET /{shortCode}
```

Returns

```
302 Found
```

---

## Analytics

```
GET /api/urls/{shortCode}
```

Returns

- Original URL
- Short URL
- Click Count
- Created Time
- Expiration Time

---

# 📖 Swagger

After running the application, open

```
http://localhost:8080/swagger-ui/index.html
```

---

# 🐳 Running with Docker

Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/url-shortener.git
```

Go into the project

```bash
cd url-shortener
```

Start everything

```bash
docker compose up --build
```

Application

```
http://localhost:8080
```

Swagger

```
http://localhost:8080/swagger-ui/index.html
```

---

# ⚙ Environment Variables

Create a `.env` file.

```env
POSTGRES_DB=url_shortener_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
```

---

# 🧪 Running Tests

Run all tests

```bash
mvn test
```

Tests include

- Service Layer
- Controller Layer
- Validation
- Exception Handling

---

# 📊 Current Features

- ✅ Short URL Generation
- ✅ Custom Alias
- ✅ URL Expiration
- ✅ Redirect
- ✅ Analytics
- ✅ PostgreSQL
- ✅ Docker
- ✅ Swagger
- ✅ Unit Tests
- ✅ Controller Tests

---

# 🚀 Future Improvements

- JWT Authentication
- User Accounts
- QR Code Generation
- Redis Caching
- Rate Limiting
- Custom Domains
- CI/CD Deployment
- URL Management Dashboard

---

# 👨‍💻 Author

**Gowtham N**

Backend Developer | Java | Spring Boot | PostgreSQL | Docker

GitHub:
https://github.com/gowtham-devadiga

