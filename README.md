# Infrastructure Utilities Demo

This project demonstrates the implementation of essential infrastructure utilities for a Spring Boot application including:

## Features

### 1. Global Exception Handler
Comprehensive exception handling for:
- **Validation Errors**: `@Valid` annotation failures, constraint violations
- **Business Errors**: Custom business logic exceptions
- **Generic Errors**: Unexpected runtime exceptions

### 2. Standardized API Response Wrapper
Consistent response format with:
- Response codes and messages
- Data payload
- Timestamp
- HTTP status mapping

### 3. Logging Configuration
- **Development**: Detailed logging with console output
- **Production**: Optimized logging with file rotation and async appenders
- SLF4J + Logback integration

### 4. Swagger 3/OpenAPI Documentation
- Grouped APIs (Public, Admin, Demo)
- Interactive API documentation
- Request/response examples

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+

### Running the Application

```bash
# Development mode
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production mode
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Access Points

- **Application**: http://localhost:8080/api
- **Swagger UI**: http://localhost:8080/api/swagger-ui.html
- **OpenAPI Docs**: http://localhost:8080/api/api-docs
- **Health Check**: http://localhost:8080/api/public/health

## API Endpoints

### Public APIs
- `GET /api/public/health` - Basic health check
- `GET /api/public/health/detailed` - Detailed health information

### User Management APIs
- `GET /api/demo/users` - Get all users
- `GET /api/demo/users/{id}` - Get user by ID
- `POST /api/demo/users` - Create new user
- `PUT /api/demo/users/{id}` - Update user
- `DELETE /api/demo/users/{id}` - Delete user
- `GET /api/demo/users/search?name={term}` - Search users by name

### Error Demonstration APIs
- `GET /api/demo/users/error-demo/business` - Business error demo
- `GET /api/demo/users/error-demo/validation` - Validation error demo
- `GET /api/demo/users/error-demo/generic` - Generic error demo

## Response Format

All API responses follow this standard format:

```json
{
  "code": 200,
  "message": "Success",
  "data": { ... },
  "timestamp": "2023-12-03T10:30:00"
}
```

### Error Response Format

```json
{
  "code": 422,
  "message": "Validation Error",
  "data": {
    "name": "Name is required",
    "email": "Email should be valid"
  },
  "timestamp": "2023-12-03T10:30:00"
}
```

## Configuration

### Profiles
- **dev**: Development configuration with detailed logging
- **prod**: Production configuration with optimized logging

### Logging
- Development logs to console and files
- Production uses async appenders for better performance
- Error logs are separated for easier monitoring
- Log files are rotated daily and by size

## Technology Stack

- **Spring Boot 3.2.0**
- **Java 17**
- **Spring Validation**
- **SpringDoc OpenAPI 3**
- **SLF4J + Logback**
- **Maven**

## Project Structure

```
src/main/java/com/example/demo/
├── config/          # Configuration classes (Swagger)
├── controller/      # REST controllers
├── dto/            # Data Transfer Objects
├── enum/           # Enums (Response codes)
├── exception/      # Custom exceptions and handlers
└── DemoApplication.java # Main application class

src/main/resources/
├── application.properties    # Application configuration
├── logback-dev.xml          # Development logging config
├── logback-prod.xml         # Production logging config
```

## Testing the Implementation

1. Start the application
2. Visit Swagger UI: http://localhost:8080/api/swagger-ui.html
3. Try the following test cases:
   - Create a user with invalid data to see validation errors
   - Try to get a non-existent user to see business errors
   - Use the error demo endpoints to see different error types
   - Verify all responses are wrapped in the standard format

## Logging

Log files are created in the `./logs` directory:
- `demo-app.log` - Application logs
- `demo-app-error.log` - Error logs only
- Files are rotated daily and by size limits