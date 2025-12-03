# Backend Application

Spring Boot 3.x backend application with Maven, configured for Vue3 frontend integration.

## Tech Stack

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Build Tool**: Maven
- **Database**: MySQL (MyBatis-Plus)
- **Cache**: Redis
- **Security**: Spring Security + JWT
- **API Documentation**: SpringDoc OpenAPI (Swagger)

## Project Structure

```
src/main/java/com/example/backend/
├── config/          # Configuration classes (CORS, Security, MyBatis, Redis, Swagger)
├── controller/      # REST API controllers
├── service/         # Business logic services
│   └── impl/        # Service implementations
├── mapper/          # MyBatis-Plus mappers
├── entity/          # Database entities
├── dto/             # Data Transfer Objects (for requests)
├── vo/              # Value Objects (for responses)
└── utils/           # Utility classes (JWT, Response)
```

## Features

- ✅ RESTful API architecture
- ✅ CORS configuration for Vue3 frontend
- ✅ JWT-based authentication (placeholder)
- ✅ MyBatis-Plus for database operations
- ✅ Redis integration for caching
- ✅ Swagger UI for API documentation
- ✅ Input validation with Jakarta Validation
- ✅ Environment-specific profiles (dev/test)
- ✅ Lombok for reducing boilerplate code

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

## Configuration

### Database Setup

1. Create a MySQL database:
```sql
CREATE DATABASE backend_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE backend_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. Update database credentials in `src/main/resources/application-dev.yml` or `application-test.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/backend_dev
    username: your_username
    password: your_password
```

### Redis Setup

Update Redis credentials in the profile configuration files:
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password
```

### JWT Configuration

Update JWT secret in `src/main/resources/application.yml`:
```yaml
jwt:
  secret: your-secret-key-must-be-at-least-256-bits-long-for-hs256
  expiration: 86400000  # 24 hours in milliseconds
```

## Running the Application

### Development Mode

```bash
mvn spring-boot:run
```

Or with a specific profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Build

```bash
mvn clean package
```

### Run the JAR

```bash
java -jar target/backend-app-1.0.0-SNAPSHOT.jar
```

## API Documentation

Once the application is running, access the Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

API docs JSON available at:

```
http://localhost:8080/v3/api-docs
```

## Available Endpoints

### Health Check
- `GET /api/health` - Check application health status

### User Management (Example)
- `POST /api/users` - Create a new user
- `GET /api/users/{id}` - Get user by ID

## Development

### Active Profile

The default active profile is set to `dev` in `application.yml`. Change it as needed:

```yaml
spring:
  profiles:
    active: dev  # or test
```

### Adding New Modules

1. Create entity in `entity/` package
2. Create mapper interface in `mapper/` package
3. Create DTO in `dto/` package for request data
4. Create VO in `vo/` package for response data
5. Create service interface and implementation in `service/` package
6. Create controller in `controller/` package

## Security

By default, Spring Security is configured to permit all requests for development purposes. 
To enable authentication:

1. Update `SecurityConfig.java` to require authentication for specific endpoints
2. Implement authentication logic using `JwtUtil`
3. Add JWT filter to validate tokens on each request

## License

This project is licensed under the MIT License.
