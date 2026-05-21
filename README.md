# URL Shortener - Spring Boot

A lightweight and scalable URL Shortener application built using Spring Boot and MongoDB.  
This project allows users to create shortened URLs and redirect users to the original links using unique short codes.

---

## 🚀 Features

- Shorten long URLs
- Automatic short code generation
- Redirect to original URL
- RESTful APIs
- Layered architecture
- DTO-based request/response handling
- Health check endpoint

---

## 🛠️ Tech Stack

- Java 17
- Spring Boot
- Spring Web
- Spring Data MongoDB
- Maven
- MongoDB

---

## 📂 Project Structure

```bash
src/main/java/com/example/urlshortener
│
├── api
│   ├── dto
│   │   ├── CreateLinkRequest.java
│   │   └── CreateLinkResponse.java
│   │
│   ├── HealthController.java
│   ├── RedirectController.java
│   └── UrlController.java
│
├── domain
│   └── UrlMapping.java
│
├── repository
│   └── UrlMappingRepository.java
│
├── service
│   └── UrlShortenerService.java
│
└── UrlShortenerApplication.java

resources
└── application.yml
```

---

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/urlshortener.git
```

### 2. Navigate to Project Directory

```bash
cd urlshortener
```

### 3. Configure MongoDB

Update `src/main/resources/application.yml`

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/urlshortener
```

---

## ▶️ Run the Application

### Using Maven

```bash
mvn spring-boot:run
```

### Or Run Jar File

```bash
mvn clean package
java -jar target/urlshortener-0.0.1-SNAPSHOT.jar
```

---

## 📡 API Endpoints

### Health Check

```http
GET /health
```

#### Response

```json
{
  "status": "UP"
}
```

---

### Create Short URL

```http
POST /api/urls
```

#### Request Body

```json
{
  "url": "https://example.com"
}
```

#### Response

```json
{
  "shortCode": "abc123",
  "shortUrl": "http://localhost:8080/abc123"
}
```

---

### Redirect to Original URL

```http
GET /{shortCode}
```

Redirects the user to the original URL.

---

## 🧩 Architecture

The project follows a layered architecture:

- **API Layer** → Handles HTTP requests/responses
- **Service Layer** → Business logic
- **Repository Layer** → Database operations
- **Domain Layer** → MongoDB entities
- **DTO Layer** → Data transfer objects

---

## 🗄️ Database Schema

### UrlMapping

| Field       | Type   | Description              |
|-------------|--------|--------------------------|
| id          | String | MongoDB document ID      |
| originalUrl | String | Original long URL        |
| shortCode   | String | Generated unique code    |
| createdAt   | Date   | Creation timestamp       |

---

## 🧪 Example Curl Request

### Create Short Link

```bash
curl -X POST http://localhost:8080/api/urls \
-H "Content-Type: application/json" \
-d "{\"url\":\"https://google.com\"}"
```

---

## 🔮 Future Improvements

- Custom aliases
- URL expiration
- Click analytics
- Authentication & authorization
- Docker support
- Rate limiting

---

## 🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Create a new branch

```bash
git checkout -b feature-name
```

3. Commit changes

```bash
git commit -m "Added new feature"
```

4. Push to GitHub

```bash
git push origin feature-name
```

5. Open a Pull Request

---

## 👨‍💻 Author

Developed by **Yashwanth Pichika**# url-shortener
