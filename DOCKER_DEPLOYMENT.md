# Docker Deployment Guide

This guide explains how to deploy the Library Management System using Docker.

## Prerequisites

- Docker Engine 20.10+
- Docker Compose 2.0+
- 2GB+ available RAM
- 1GB+ available disk space

## Quick Start

### 1. Build and Run with Docker Compose

```bash
# Navigate to project directory
cd library-management-system

# Build and start the application
docker-compose up --build

# Or run in detached mode
docker-compose up --build -d
```

### 2. Manual Docker Build

```bash
# Build the Docker image
docker build -t library-management-system:latest .

# Run the container
docker run -d \
  --name library-app \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=docker \
  library-management-system:latest
```

## Application Access

Once deployed, the application will be available at:

- **Main Application**: http://localhost:8080
- **H2 Database Console**: http://localhost:8080/h2-console
- **Health Check**: http://localhost:8080/actuator/health
- **API Documentation**: http://localhost:8080/api/v1/*

### H2 Database Connection
- **JDBC URL**: `jdbc:h2:mem:librarydb`
- **Username**: `sa`
- **Password**: *(leave empty)*

## API Endpoints

### Books
- `GET /api/v1/books` - Get all books
- `GET /api/v1/books/{id}` - Get book by ID
- `GET /api/v1/books/available` - Get available books
- `POST /api/v1/books` - Register new book
- `GET /api/v1/books/search/title?title={title}` - Search by title
- `GET /api/v1/books/search/author?author={author}` - Search by author

### Borrowers
- `GET /api/v1/borrowers` - Get all borrowers
- `GET /api/v1/borrowers/{id}` - Get borrower by ID
- `POST /api/v1/borrowers` - Register new borrower
- `PUT /api/v1/borrowers/{id}` - Update borrower

### Borrowing Operations
- `POST /api/v1/borrowings/borrow` - Borrow a book
- `POST /api/v1/borrowings/return` - Return a book
- `GET /api/v1/borrowings/borrower/{id}/history` - Get borrowing history
- `GET /api/v1/borrowings/active` - Get all active borrowings

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `default` | Spring profile to activate |
| `SPRING_DATASOURCE_URL` | `jdbc:h2:mem:librarydb` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `sa` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* | Database password |
| `JAVA_OPTS` | `-Xmx512m -Xms256m` | JVM options |

## Production Deployment

### With PostgreSQL Database

1. Uncomment PostgreSQL service in `docker-compose.yml`
2. Update application environment variables:

```yaml
environment:
  - SPRING_PROFILES_ACTIVE=prod
  - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/librarydb
  - SPRING_DATASOURCE_USERNAME=library_user
  - SPRING_DATASOURCE_PASSWORD=library_password
  - SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver
  - SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect
```

3. Add PostgreSQL dependency to `pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

## Docker Commands

### Management Commands

```bash
# View running containers
docker-compose ps

# View logs
docker-compose logs -f library-app

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# Rebuild and restart
docker-compose up --build --force-recreate
```

### Monitoring

```bash
# Check application health
curl http://localhost:8080/actuator/health

# View application metrics
curl http://localhost:8080/actuator/metrics

# Container resource usage
docker stats library-management-system-library-app-1
```

## Troubleshooting

### Application Won't Start

1. Check container logs:
```bash
docker-compose logs library-app
```

2. Verify Java memory settings:
```bash
# Increase memory if needed
export JAVA_OPTS="-Xmx1g -Xms512m"
```

### Database Connection Issues

1. Verify H2 console access: http://localhost:8080/h2-console
2. Check database configuration in logs
3. Ensure correct JDBC URL format

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process or change port mapping
docker-compose up -p 8081:8080
```

## Security Considerations

- The application runs as a non-root user (appuser:1001)
- Health checks are enabled for container monitoring
- Sensitive data should be passed via Docker secrets in production
- Consider using environment-specific configuration files

## Performance Tuning

### JVM Options
```bash
# For production workloads
JAVA_OPTS="-Xmx2g -Xms1g -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
```

### Container Resources
```yaml
services:
  library-app:
    deploy:
      resources:
        limits:
          memory: 1G
          cpus: '1.0'
        reservations:
          memory: 512M
          cpus: '0.5'
```

## Logs

Application logs are stored in `/app/logs` inside the container and can be mounted to the host:

```yaml
volumes:
  - ./logs:/app/logs
```