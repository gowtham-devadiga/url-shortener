# 🔗 GoShort — Full-Stack URL Shortener
[![Backend CI](https://github.com/gowtham-devadiga/url-shortener/actions/workflows/ci.yml/badge.svg)](https://github.com/gowtham-devadiga/url-shortener/actions/workflows/ci.yml)

GoShort is a full-stack URL shortening application built with **Java, Spring Boot, React, PostgreSQL, and Docker**.

It allows users to create short URLs, generate custom aliases, configure link expiration, redirect through short links, and track click analytics through a responsive web interface.

## 🌐 Live Demo

**Application:**  
https://url-shortener-psi-ochre.vercel.app/

**Backend API:**  
https://goshort-api.onrender.com/

**Swagger API Documentation:**  
https://goshort-api.onrender.com/swagger-ui/index.html

> The backend is hosted on Render's free tier and may require a short cold start after a period of inactivity.

---

## 🚀 Features

- Shorten long URLs through a React web interface
- Automatic 6-character short-code generation
- Custom URL aliases
- Optional link expiration
- Friendly expired-link page
- HTTP redirect to the original URL
- Click tracking and URL analytics
- Request validation
- Global exception handling
- PostgreSQL persistence
- Swagger/OpenAPI documentation
- Docker and Docker Compose support
- Automated testing with JUnit 5, Mockito, and MockMvc
- Continuous integration using GitHub Actions

---

## 🛠 Tech Stack

| Category | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4 |
| Frontend | React, Vite |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| API Documentation | Swagger / OpenAPI |
| Validation | Jakarta Validation |
| Build Tool | Maven |
| Testing | JUnit 5, Mockito, MockMvc |
| Containerization | Docker |
| Local Orchestration | Docker Compose |
| CI | GitHub Actions |
| Frontend Hosting | Vercel |
| Backend Hosting | Render |
| Production Database | Neon PostgreSQL |

---

## 🏗 Architecture

### Production

```text
                     User
                      │
                      ▼
               React Frontend
                  Vercel
                      │
                      │ HTTPS / REST
                      ▼
              Spring Boot API
                   Render
                 │        │
                 │        └── Redirect Handling
                 ▼
              Service Layer
                 │
                 ▼
            Spring Data JPA
                 │
                 ▼
             PostgreSQL
                 Neon
```

The frontend and backend are deployed independently. The React application communicates with the Spring Boot REST API over HTTPS, while the backend persists URL mappings and analytics in a managed PostgreSQL database.

### Local Development

```text
                 Browser
                    │
                    ▼
             React Frontend
                    │
                    ▼
            Spring Boot API
                    │
                    ▼
              PostgreSQL

          Docker / Docker Compose
```

---

## 🔄 How It Works

1. A user submits a long URL through the React frontend.
2. The frontend sends a request to the Spring Boot REST API.
3. The backend generates a unique 6-character short code or uses the requested custom alias.
4. The URL mapping is persisted in PostgreSQL.
5. Opening the generated short URL sends a request to the backend.
6. The backend checks whether the link exists and whether it has expired.
7. Valid links return an HTTP `302 Found` redirect to the original URL.
8. Successful redirects increment the link's click count.
9. Analytics can be retrieved using the short code.

---

## 📂 Project Structure

```text
url-shortener/
│
├── frontend/                 # React / Vite frontend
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
  "shortUrl": "https://goshort-api.onrender.com/google",
  "createdAt": "2026-08-08T18:00:00"
}
```

`customAlias` and `expiresAt` are optional.

If no alias is supplied, GoShort generates a random 6-character short code.

---

### Redirect Short URL

```http
GET /{shortCode}
```

For a valid URL:

```text
302 Found → Original URL
```

If the URL has expired:

```text
410 Gone → Link Expired page
```

A successful redirect also increments the URL's click count.

---

### Get URL Analytics

```http
GET /api/urls/{shortCode}
```

Returns:

- Original URL
- Generated short URL
- Short code
- Click count
- Creation time
- Expiration time

---

## ⏳ URL Expiration

Expiration is optional.

If no expiration time is supplied, the URL remains active.

When an expiration time is configured, GoShort validates it before redirecting:

```text
Request short URL
       │
       ▼
Does URL exist?
       │
       ▼
Has it expired?
   │          │
  Yes         No
   │          │
   ▼          ▼
410 Gone    302 Redirect
```

Expired URLs display a dedicated page instead of redirecting to the original destination.

---

## 📊 Analytics

Each successful redirect increments the URL's click count.

Users can enter a short code in the frontend to retrieve:

```text
Click Count
Created Time
Expiration Time
Short URL
Original URL
```

---

## 📖 API Documentation

Swagger/OpenAPI documentation is available for exploring and testing the backend API.

### Production

```text
https://goshort-api.onrender.com/swagger-ui/index.html
```

### Local

```text
http://localhost:8080/swagger-ui/index.html
```

---

## 🐳 Running Locally with Docker

### 1. Clone the repository

```bash
git clone https://github.com/gowtham-devadiga/url-shortener.git
cd url-shortener
```

### 2. Create environment variables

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

Docker Compose starts the application services.

```text
React Frontend   → http://localhost:3000
Spring Boot API  → http://localhost:8080
PostgreSQL       → localhost:5433
```

Open:

```text
http://localhost:3000
```

### 4. Stop the application

```bash
docker compose down
```

---

## 🧪 Testing

Run the backend test suite:

```bash
./mvnw test
```

Windows PowerShell:

```powershell
.\mvnw test
```

The test suite covers areas including:

- Service-layer behavior
- Controller endpoints
- Redirect handling
- URL expiration
- Request validation
- Exception handling

---

## 🔄 Continuous Integration

GoShort uses **GitHub Actions** for continuous integration.

Every push or pull request to `main` automatically:

1. Checks out the repository
2. Configures Java 21
3. Restores Maven dependencies
4. Builds the backend
5. Runs the automated test suite
6. Reports whether the workflow passed or failed

This provides automated verification before new changes become part of the main branch.

---

## ☁️ Deployment

GoShort uses separate services for each application layer:

```text
Frontend        → Vercel
Backend         → Render
Database        → Neon PostgreSQL
Source Control  → GitHub
CI              → GitHub Actions
```

Application configuration and database credentials are supplied through environment variables rather than being committed to source control.

---

## 📸 Screenshots

### URL Shortener

![GoShort URL Shortener](docs/screenshots/home.png)

### URL Analytics

![GoShort Analytics](docs/screenshots/analytics.png)

### Expired Link Handling

![GoShort Expired Link](docs/screenshots/expired.png)

---

## 🚀 Future Improvements

Potential future improvements include:

- User authentication and accounts
- Redis caching
- Rate limiting
- QR code generation
- Custom domains
- Detailed click analytics
- URL management dashboard

---

## 👨‍💻 Author

**Gowtham N**

Java | Spring Boot | React | PostgreSQL | Docker