# Authentication Service with Spring Security and JWT

A comprehensive authentication and authorization service built with Spring Boot, Spring Security, and JWT (JSON Web Tokens).

## Features

- User registration with email verification (placeholder service)
- User authentication with JWT access tokens
- Refresh token mechanism for token renewal
- Role-based access control (RBAC)
- Password encryption using BCrypt
- H2 in-memory database for development
- Comprehensive error handling
- Unit and integration tests

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- JWT (JJWT 0.12.3)
- H2 Database
- Lombok
- Maven

## Architecture

### Security Components

1. **SecurityConfig**: Configures the security filter chain, authentication manager, and password encoder
2. **JwtUtils**: Handles JWT token generation, validation, and parsing
3. **JwtAuthenticationFilter**: Intercepts requests to validate JWT tokens
4. **JwtAuthenticationEntryPoint**: Handles authentication errors
5. **UserDetailsServiceImpl**: Loads user details for authentication

### Domain Models

- **User**: Represents application users with username, email, password, and roles
- **Role**: Defines user roles (USER, MODERATOR, ADMIN)
- **RefreshToken**: Stores refresh tokens for token renewal

### API Endpoints

#### Public Endpoints

- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Authenticate user and get tokens
- `POST /api/auth/refresh-token` - Refresh access token
- `GET /api/auth/verify-email?token=<token>` - Verify email address
- `GET /api/test/public` - Public test endpoint

#### Protected Endpoints

- `GET /api/test/user` - Accessible to USER, MODERATOR, and ADMIN roles
- `GET /api/test/moderator` - Accessible to MODERATOR and ADMIN roles
- `GET /api/test/admin` - Accessible to ADMIN role only

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Running Tests

```bash
mvn test
```

## Manual Testing Steps

### 1. Register a New User

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123"
  }'
```

**Expected Response:**
```json
{
  "message": "User registered successfully!"
}
```

### 2. Register a User with Admin Role

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_user",
    "email": "admin@example.com",
    "password": "admin123",
    "roles": ["admin"]
  }'
```

### 3. Login

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

**Expected Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

**Save the `accessToken` for subsequent requests**

### 4. Access Public Endpoint

**Request:**
```bash
curl http://localhost:8080/api/test/public
```

**Expected Response:**
```
Public Content - Accessible to everyone
```

### 5. Access Protected Endpoint (User Role)

**Request:**
```bash
curl http://localhost:8080/api/test/user \
  -H "Authorization: Bearer <your-access-token>"
```

**Expected Response:**
```
User Content - Accessible to users with USER, MODERATOR, or ADMIN role
```

### 6. Access Admin Endpoint without Admin Role (Should Fail)

**Request:**
```bash
curl http://localhost:8080/api/test/admin \
  -H "Authorization: Bearer <your-access-token>"
```

**Expected Response:** 403 Forbidden

### 7. Access Admin Endpoint with Admin Role

First, login as admin:

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_user",
    "password": "admin123"
  }'
```

Then access admin endpoint:

**Request:**
```bash
curl http://localhost:8080/api/test/admin \
  -H "Authorization: Bearer <admin-access-token>"
```

**Expected Response:**
```
Admin Content - Accessible only to users with ADMIN role
```

### 8. Refresh Access Token

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/refresh-token \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<your-refresh-token>"
  }'
```

**Expected Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "550e8400-e29b-41d4-a716-446655440000",
  "tokenType": "Bearer",
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

### 9. Test Invalid Login Credentials

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "wrongpassword"
  }'
```

**Expected Response:** 401 Unauthorized
```json
{
  "error": "Authentication Failed",
  "message": "Invalid username or password"
}
```

### 10. Test Accessing Protected Endpoint without Token

**Request:**
```bash
curl http://localhost:8080/api/test/user
```

**Expected Response:** 401 Unauthorized

## Email Verification

The application includes a placeholder email verification service. When email verification is enabled (`app.email-verification.enabled=true` in `application.yml`):

1. Upon registration, a verification token is generated
2. The `EmailService` logs the verification URL (in production, this would send an actual email)
3. Users must verify their email before they can log in
4. Check the application logs for the verification URL after registration

To enable email verification, update `application.yml`:
```yaml
app:
  email-verification:
    enabled: true
```

## Configuration

Key configuration properties in `application.yml`:

- `jwt.secret`: Secret key for JWT signing (should be changed in production)
- `jwt.expiration`: Access token expiration time in milliseconds (default: 24 hours)
- `jwt.refresh-expiration`: Refresh token expiration time in milliseconds (default: 7 days)
- `app.email-verification.enabled`: Enable/disable email verification (default: true)

## Security Features

1. **Password Encryption**: BCrypt with default strength
2. **JWT Authentication**: Stateless authentication using JWT tokens
3. **Token Refresh**: Separate refresh tokens for obtaining new access tokens
4. **Role-Based Access Control**: Method-level and URL-level security
5. **CSRF Protection**: Disabled for stateless API (enable for session-based apps)
6. **Exception Handling**: Global exception handler for authentication errors

## Database

The application uses H2 in-memory database for development. The H2 console is accessible at:
`http://localhost:8080/h2-console`

Connection details:
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: (empty)

## Testing

The project includes:

1. **Unit Tests**: Testing individual components (JwtUtils, AuthService)
2. **Integration Tests**: Testing the full authentication flow with MockMvc

Test coverage includes:
- JWT token generation and validation
- User registration and authentication
- Token refresh mechanism
- Role-based access control
- Error handling and validation

## Production Considerations

Before deploying to production:

1. Change the `jwt.secret` to a secure random value
2. Use a production database (PostgreSQL, MySQL, etc.)
3. Implement actual email sending service
4. Enable HTTPS/TLS
5. Configure CORS properly
6. Add rate limiting
7. Implement account lockout after failed login attempts
8. Add logging and monitoring
9. Use environment variables for sensitive configuration
10. Implement token blacklisting for logout functionality
