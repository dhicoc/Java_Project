# Quick Start Guide

This guide will help you get the Authentication Service up and running quickly.

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- curl (for testing) or Postman

## Installation

### 1. Verify Java Installation

```bash
java -version
```

You should see Java 17 or higher.

### 2. Verify Maven Installation

```bash
mvn -version
```

### 3. Build the Project

```bash
mvn clean install
```

This will:
- Download all dependencies
- Compile the code
- Run all tests
- Package the application

## Running the Application

### Option 1: Using Maven

```bash
mvn spring-boot:run
```

### Option 2: Using the JAR file

```bash
java -jar target/auth-service-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080`

## Quick Test

Once the application is running, test it with these commands:

### 1. Check if the service is up

```bash
curl http://localhost:8080/api/test/public
```

You should see: `Public Content - Accessible to everyone`

### 2. Register a new user

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "quicktest",
    "email": "quick@test.com",
    "password": "password123"
  }'
```

Expected response:
```json
{
  "message": "User registered successfully!"
}
```

### 3. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "quicktest",
    "password": "password123"
  }'
```

Expected response (copy the accessToken):
```json
{
  "accessToken": "eyJhbGc...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "id": 1,
  "username": "quicktest",
  "email": "quick@test.com",
  "roles": ["ROLE_USER"]
}
```

### 4. Access a protected endpoint

Replace `YOUR_TOKEN` with the accessToken from step 3:

```bash
curl http://localhost:8080/api/test/user \
  -H "Authorization: Bearer YOUR_TOKEN"
```

You should see: `User Content - Accessible to users with USER, MODERATOR, or ADMIN role`

## Testing Different Roles

### Create an admin user

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "email": "admin@test.com",
    "password": "admin123",
    "roles": ["admin"]
  }'
```

### Login as admin

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

### Access admin endpoint

```bash
curl http://localhost:8080/api/test/admin \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

You should see: `Admin Content - Accessible only to users with ADMIN role`

## Using Postman

1. Import `postman_collection.json` into Postman
2. The Login request will automatically save tokens
3. All protected endpoints will use the saved token

## Accessing the Database

Open your browser and go to: `http://localhost:8080/h2-console`

Connection details:
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: (leave empty)

## Troubleshooting

### Port 8080 is already in use

Change the port in `src/main/resources/application.yml`:
```yaml
server:
  port: 8081
```

Or set it via environment variable:
```bash
SERVER_PORT=8081 mvn spring-boot:run
```

### Tests are failing

Run tests individually to identify the issue:
```bash
mvn test -Dtest=JwtUtilsTest
```

### Application won't start

Check the logs for detailed error messages:
```bash
mvn spring-boot:run -X
```

## What's Next?

- Read the full [README.md](README.md) for detailed documentation
- Check [TESTING.md](TESTING.md) for comprehensive testing guide
- Review the code to understand the implementation
- Customize the configuration for your needs
- Implement additional features (password reset, account lockout, etc.)

## API Endpoints Summary

| Endpoint | Method | Auth | Description |
|----------|--------|------|-------------|
| /api/auth/register | POST | No | Register new user |
| /api/auth/login | POST | No | Login and get tokens |
| /api/auth/refresh-token | POST | No | Refresh access token |
| /api/test/public | GET | No | Public endpoint |
| /api/test/user | GET | Yes | Requires USER role |
| /api/test/moderator | GET | Yes | Requires MODERATOR role |
| /api/test/admin | GET | Yes | Requires ADMIN role |

## Support

For issues or questions:
1. Check the logs
2. Review the documentation
3. Check the test cases for examples
4. Verify your request format matches the DTOs

## Development Tips

### Hot Reload

Use Spring Boot DevTools for automatic restart on code changes:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

### Custom JWT Secret

In production, change the JWT secret in `application.yml`:
```yaml
jwt:
  secret: YOUR_SECURE_SECRET_KEY_HERE
```

Generate a secure secret:
```bash
openssl rand -base64 64
```

### Enable Email Verification

Set in `application.yml`:
```yaml
app:
  email-verification:
    enabled: true
```

Then implement the `EmailService.sendVerificationEmail()` method with your email provider.
