# 📚 Library Management System

A comprehensive RESTful API-based Library Management System built with Spring Boot, providing complete functionality for managing books, borrowers, and borrowing operations.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.5-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9+-blue)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)
![Test Coverage](https://img.shields.io/badge/Test%20Coverage-81%25-brightgreen)

## 🎯 Features

### 📖 Book Management
- ✅ Register new books with ISBN validation
- ✅ Support for multiple copies of the same book
- ✅ Search books by title, author, or ISBN
- ✅ Track book availability status
- ✅ Get book statistics and analytics

### 👥 Borrower Management
- ✅ Register and manage borrowers
- ✅ Unique email validation
- ✅ Update borrower information
- ✅ Track borrower history

### 🔄 Borrowing Operations
- ✅ Borrow and return book workflows
- ✅ Business rule enforcement (availability, conflicts)
- ✅ Complete borrowing history tracking
- ✅ Active borrowings monitoring
- ✅ Comprehensive audit trail

### 🔧 Technical Features
- ✅ RESTful API design
- ✅ Comprehensive input validation
- ✅ Global exception handling
- ✅ Structured logging
- ✅ Health monitoring with Spring Actuator
- ✅ Docker containerization
- ✅ 81% test coverage

## 🏗️ Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Controllers   │───▶│    Services     │───▶│  Repositories   │
│  (REST Layer)   │    │ (Business Logic)│    │  (Data Layer)   │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   DTOs/Requests │    │    Entities     │    │   H2 Database   │
│   Responses     │    │   (JPA Models)  │    │  (In-Memory)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker (optional)

### 1. Clone and Build
```bash
git clone <repository-url>
cd library-management-system
mvn clean install
```

### 2. Run Application
```bash
# Using Maven
mvn spring-boot:run

# Using JAR
java -jar target/library-management-system-*.jar

# Using Docker
docker-compose up --build
```

### 3. Access Application
- **Application**: http://localhost:8080
- **H2 Console**: http://localhost:8080/h2-console
- **Health Check**: http://localhost:8080/actuator/health
- **API Base**: http://localhost:8080/api/v1

## 📡 API Documentation

### 📚 Books API

#### Get All Books
```http
GET /api/v1/books
```
**Response**: Array of book objects

#### Get Book by ID
```http
GET /api/v1/books/{bookId}
```
**Parameters:**
- `bookId` (path): Book ID

**Response Example:**
```json
{
  "id": 1,
  "isbn": "978-0134685991",
  "title": "Effective Java",
  "author": "Joshua Bloch",
  "isAvailable": true,
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-15T10:30:00"
}
```

#### Register New Book
```http
POST /api/v1/books
Content-Type: application/json
```
**Request Body:**
```json
{
  "isbn": "978-0134685991",
  "title": "Effective Java",
  "author": "Joshua Bloch"
}
```

#### Get Available Books
```http
GET /api/v1/books/available
```

#### Search Books by Title
```http
GET /api/v1/books/search/title?title={searchTerm}
```

#### Search Books by Author
```http
GET /api/v1/books/search/author?author={searchTerm}
```

#### Get Books by ISBN
```http
GET /api/v1/books/isbn/{isbn}
```

#### Get Book Statistics
```http
GET /api/v1/books/stats/isbn/{isbn}
```
**Response Example:**
```json
{
  "totalCopies": 5,
  "availableCopies": 3,
  "borrowedCopies": 2
}
```

### 👥 Borrowers API

#### Get All Borrowers
```http
GET /api/v1/borrowers
```

#### Get Borrower by ID
```http
GET /api/v1/borrowers/{borrowerId}
```

#### Register New Borrower
```http
POST /api/v1/borrowers
Content-Type: application/json
```
**Request Body:**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com"
}
```

**Response Example:**
```json
{
  "id": 1,
  "name": "John Doe",
  "email": "john.doe@example.com",
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-15T10:30:00"
}
```

#### Update Borrower
```http
PUT /api/v1/borrowers/{borrowerId}
Content-Type: application/json
```

#### Check if Borrower Exists
```http
GET /api/v1/borrowers/exists?email={email}
```

### 🔄 Borrowing Operations API

#### Borrow a Book
```http
POST /api/v1/borrowings/borrow
Content-Type: application/json
```
**Request Body:**
```json
{
  "borrowerId": 1,
  "bookId": 1
}
```

**Response Example:**
```json
{
  "borrowingRecordId": 1,
  "borrowerId": 1,
  "borrowerName": "John Doe",
  "bookId": 1,
  "bookTitle": "Effective Java",
  "bookAuthor": "Joshua Bloch",
  "borrowedAt": "2025-01-15T10:30:00",
  "returnedAt": null,
  "status": "ACTIVE"
}
```

#### Return a Book
```http
POST /api/v1/borrowings/return
Content-Type: application/json
```
**Request Body:**
```json
{
  "borrowerId": 1,
  "bookId": 1
}
```

#### Get Borrowing History
```http
GET /api/v1/borrowings/borrower/{borrowerId}/history
```

#### Get Current Borrowings
```http
GET /api/v1/borrowings/borrower/{borrowerId}/current
```

#### Get All Active Borrowings
```http
GET /api/v1/borrowings/active
```

#### Check Book Borrowing Status
```http
GET /api/v1/borrowings/book/{bookId}/status
```

#### Get Current Borrower for Book
```http
GET /api/v1/borrowings/book/{bookId}/current-borrower
```

#### Get Active Borrowing Count
```http
GET /api/v1/borrowings/borrower/{borrowerId}/count
```

#### Alternative Borrowing Endpoints
```http
# Borrow using path parameters
POST /api/v1/borrowings/borrower/{borrowerId}/borrow/{bookId}

# Return using path parameters
POST /api/v1/borrowings/borrower/{borrowerId}/return/{bookId}
```

## 🗃️ Database Schema

### Books Table
```sql
CREATE TABLE books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150) NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### Borrowers Table
```sql
CREATE TABLE borrowers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);
```

### Borrowing Records Table
```sql
CREATE TABLE borrowing_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    borrower_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrowed_at TIMESTAMP NOT NULL,
    returned_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    FOREIGN KEY (borrower_id) REFERENCES borrowers(id),
    FOREIGN KEY (book_id) REFERENCES books(id)
);
```

## 🚨 Error Handling

The API uses consistent error response format:

```json
{
  "timestamp": "2025-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Book not found with ID: 999",
  "path": "/api/v1/books/999"
}
```

### HTTP Status Codes
- `200 OK` - Successful request
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `409 Conflict` - Business rule violation
- `500 Internal Server Error` - Server error

### Common Error Scenarios
- **Book not found**: When requesting non-existent book
- **Borrower not found**: When requesting non-existent borrower
- **Duplicate email**: When registering borrower with existing email
- **Book not available**: When trying to borrow unavailable book
- **Book already borrowed**: When trying to borrow already borrowed book
- **Invalid ISBN data**: When ISBN conflicts with existing book data

## 🔧 Configuration

### Application Properties
```properties
# Database Configuration
spring.datasource.url=jdbc:h2:mem:librarydb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA Configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# Actuator Configuration
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always

# Logging Configuration
logging.level.com.assigment.library_management_system=DEBUG
logging.level.org.springframework=INFO
```

### Environment Variables
| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `default` | Active Spring profile |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:mem:librarydb` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password |
| `LOGGING_LEVEL_COM_ASSIGMENT_LIBRARY_MANAGEMENT_SYSTEM` | `DEBUG` | Application log level |

## 🐳 Docker Deployment

### Quick Docker Start
```bash
# Using Docker Compose
docker-compose up --build

# Using deployment script (Linux/macOS)
./deploy.sh

# Using deployment script (Windows)
deploy.bat
```

### Docker Configuration
- **Base Image**: `eclipse-temurin:17-jre-alpine`
- **Build Type**: Multi-stage build
- **Security**: Non-root user execution
- **Health Checks**: Enabled
- **Resource Limits**: Configurable

See [DOCKER_DEPLOYMENT.md](DOCKER_DEPLOYMENT.md) for detailed Docker documentation.

## 🧪 Testing

### Test Coverage: 81%
```bash
# Run all tests
mvn test

# Run tests with coverage report
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

### Test Structure
- **Unit Tests**: Service layer (100% coverage)
- **Integration Tests**: Controller layer (59% coverage)
- **Entity Tests**: JPA entities (100% coverage)
- **Total Tests**: 118 test cases

### Test Categories
- ✅ Service Layer Logic
- ✅ Controller REST APIs
- ✅ Entity Behavior
- ✅ Validation Rules
- ✅ Error Scenarios
- ✅ Business Rules

## 📦 Dependencies

### Core Dependencies
```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
    </dependency>
</dependencies>
```

### Test Dependencies
- Spring Boot Test Starter
- JUnit 5
- Mockito
- AssertJ
- JaCoCo (Code Coverage)

## 🔄 API Usage Examples

### Example Workflow: Complete Book Management

#### 1. Register a Book
```bash
curl -X POST http://localhost:8080/api/v1/books \
  -H "Content-Type: application/json" \
  -d '{
    "isbn": "978-0134685991",
    "title": "Effective Java",
    "author": "Joshua Bloch"
  }'
```

#### 2. Register a Borrower
```bash
curl -X POST http://localhost:8080/api/v1/borrowers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com"
  }'
```

#### 3. Borrow the Book
```bash
curl -X POST http://localhost:8080/api/v1/borrowings/borrow \
  -H "Content-Type: application/json" \
  -d '{
    "borrowerId": 1,
    "bookId": 1
  }'
```

#### 4. Check Borrowing Status
```bash
curl http://localhost:8080/api/v1/borrowings/borrower/1/current
```

#### 5. Return the Book
```bash
curl -X POST http://localhost:8080/api/v1/borrowings/return \
  -H "Content-Type: application/json" \
  -d '{
    "borrowerId": 1,
    "bookId": 1
  }'
```

### Example: Search and Statistics

#### Search Books by Title
```bash
curl "http://localhost:8080/api/v1/books/search/title?title=Java"
```

#### Get Book Statistics
```bash
curl http://localhost:8080/api/v1/books/stats/isbn/978-0134685991
```

#### Get Active Borrowings
```bash
curl http://localhost:8080/api/v1/borrowings/active
```

## 🛠️ Development

### Setup Development Environment
```bash
# Clone repository
git clone <repository-url>
cd library-management-system

# Install dependencies
mvn clean install

# Run in development mode
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Run tests
mvn test

# Generate test coverage
mvn clean test jacoco:report
```

### IDE Configuration
- **Java Version**: 17+
- **Annotation Processing**: Enable Lombok
- **Code Style**: Google Java Style
- **Test Runner**: JUnit 5

### Build Commands
```bash
# Clean build
mvn clean compile

# Run tests
mvn test

# Package application
mvn package

# Run application
mvn spring-boot:run

# Build Docker image
docker build -t library-management-system .
```

## 📊 Monitoring

### Health Checks
```bash
# Application health
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info

# Application metrics
curl http://localhost:8080/actuator/metrics
```

### Logging
- **Log Level**: Configurable via environment variables
- **Log Format**: Structured JSON format available
- **Log Locations**: Console output, optional file output

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass (`mvn test`)
6. Commit your changes (`git commit -m 'Add amazing feature'`)
7. Push to the branch (`git push origin feature/amazing-feature`)
8. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 📞 Support

For support and questions:
- Create an issue in the repository
- Check the documentation in `/docs`
- Review the test cases for usage examples

## 🗺️ Roadmap

### Planned Features
- [ ] Authentication and authorization
- [ ] PostgreSQL integration
- [ ] Book categories and tags
- [ ] Advanced search filters
- [ ] Borrowing duration limits
- [ ] Email notifications
- [ ] RESTful API versioning
- [ ] Pagination support
- [ ] Advanced analytics

### Technical Improvements
- [ ] Caching implementation
- [ ] Performance optimization
- [ ] Enhanced monitoring
- [ ] CI/CD pipeline
- [ ] API documentation (OpenAPI/Swagger)
- [ ] Rate limiting
- [ ] Enhanced security

---

**Built with ❤️ using Spring Boot**