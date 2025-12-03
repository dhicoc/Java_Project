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
- MyBatis-Plus 3.5.5
- JWT (JJWT 0.12.3)
- MySQL 8.0+ (Production)
- H2 Database (Development/Testing)
- Redis (Caching & Session Management)
- Flyway (Database Migrations)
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
- **Article**: Content management entity with author, category, tags, and engagement metrics
- **Game**: Game catalog entity with metadata, pricing, and ratings

### Data Layer Configuration

1. **MyBatis-Plus**: Enhanced MyBatis framework with CRUD operations and pagination support
2. **Spring Data JPA**: Coexists with MyBatis-Plus for flexible data access patterns
3. **Flyway**: Database version control with migration scripts
4. **Redis**: Caching layer with connection pooling and utility methods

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
- MySQL 8.0+ (for production profile)
- Redis Server (optional, for caching)

### Database Configuration

The application supports multiple profiles with different database configurations:

#### Development Profile (default)

Uses H2 in-memory database. No additional setup required.

```bash
mvn spring-boot:run
```

#### Production Profile

Uses MySQL database. Set the following environment variables:

```bash
export ACTIVE_PROFILE=prod
export DB_URL=jdbc:mysql://localhost:3306/authdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
export DB_USERNAME=root
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=your_redis_password
```

Or use the default values in `application.yml`:
- Database URL: `jdbc:mysql://localhost:3306/authdb`
- Database Username: `root`
- Database Password: `password`
- Redis Host: `localhost`
- Redis Port: `6379`

#### Flyway Migrations

Database migrations are automatically applied on startup when using the production profile. Migration scripts are located in `src/main/resources/db/migration`.

To manually run migrations:

```bash
mvn flyway:migrate
```

### Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Run the application:

**Development mode (H2):**
```bash
mvn spring-boot:run
```

**Production mode (MySQL):**
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=prod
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

### Database Configuration Properties

#### MySQL (Production)

Environment variables (recommended):
- `DB_URL`: MySQL connection URL (default: `jdbc:mysql://localhost:3306/authdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USERNAME`: Database username (default: `root`)
- `DB_PASSWORD`: Database password (default: `password`)

HikariCP connection pool settings:
- `spring.datasource.hikari.maximum-pool-size`: Maximum pool size (default: 10)
- `spring.datasource.hikari.minimum-idle`: Minimum idle connections (default: 5)
- `spring.datasource.hikari.connection-timeout`: Connection timeout in ms (default: 30000)

#### Redis Configuration

Environment variables:
- `REDIS_HOST`: Redis server host (default: `localhost`)
- `REDIS_PORT`: Redis server port (default: `6379`)
- `REDIS_PASSWORD`: Redis password (default: empty)
- `REDIS_DB`: Redis database index (default: `0`)

Connection pool settings:
- `spring.data.redis.lettuce.pool.max-active`: Maximum active connections (default: 8)
- `spring.data.redis.lettuce.pool.max-idle`: Maximum idle connections (default: 8)
- `spring.data.redis.lettuce.pool.min-idle`: Minimum idle connections (default: 0)

#### MyBatis-Plus Configuration

- `mybatis-plus.mapper-locations`: Mapper XML file locations (default: `classpath*:/mapper/**/*.xml`)
- `mybatis-plus.type-aliases-package`: Package for type aliases (default: `com.example.authservice.domain.model`)
- `mybatis-plus.configuration.map-underscore-to-camel-case`: Enable camel case mapping (default: `true`)
- `mybatis-plus.global-config.db-config.id-type`: Primary key generation strategy (default: `auto`)
- `mybatis-plus.global-config.db-config.logic-delete-field`: Logical delete field name (default: `deleted`)

#### Flyway Configuration

- `spring.flyway.enabled`: Enable/disable Flyway migrations (default: `true` in production, `false` in dev/test)
- `spring.flyway.baseline-on-migrate`: Create baseline on first migration (default: `true`)
- `spring.flyway.locations`: Migration script locations (default: `classpath:db/migration`)

### JWT Configuration

- `jwt.secret`: Secret key for JWT signing (should be changed in production)
- `jwt.expiration`: Access token expiration time in milliseconds (default: 24 hours)
- `jwt.refresh-expiration`: Refresh token expiration time in milliseconds (default: 7 days)

### Application Configuration

- `app.email-verification.enabled`: Enable/disable email verification (default: true)

## Security Features

1. **Password Encryption**: BCrypt with default strength
2. **JWT Authentication**: Stateless authentication using JWT tokens
3. **Token Refresh**: Separate refresh tokens for obtaining new access tokens
4. **Role-Based Access Control**: Method-level and URL-level security
5. **CSRF Protection**: Disabled for stateless API (enable for session-based apps)
6. **Exception Handling**: Global exception handler for authentication errors

## Database

### Development Environment

The application uses H2 in-memory database for development. The H2 console is accessible at:
`http://localhost:8080/h2-console`

Connection details:
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: (empty)

### Production Environment

Uses MySQL 8.0+ with Flyway for database migrations. The following tables are created:

#### Core Tables

1. **users**: User accounts with authentication information
2. **roles**: Role definitions (USER, MODERATOR, ADMIN)
3. **user_roles**: Many-to-many relationship between users and roles
4. **refresh_tokens**: JWT refresh tokens for session management

#### Application Tables

5. **articles**: Content management with author, category, tags, and engagement metrics
6. **games**: Game catalog with metadata, pricing, and ratings

All tables include:
- `created_at`: Timestamp of record creation
- `updated_at`: Timestamp of last update
- `deleted`: Soft delete flag (for logical deletion)

### MyBatis-Plus Usage

MyBatis-Plus is configured alongside Spring Data JPA for flexible data access:

```java
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    // Inherits CRUD operations from BaseMapper
}
```

Features:
- **BaseMapper**: Provides common CRUD operations without boilerplate code
- **Pagination**: Built-in pagination support with `PaginationInnerInterceptor`
- **Logical Delete**: Automatic handling of soft deletes via `@TableLogic`
- **Field Fill**: Auto-fill for `created_at` and `updated_at` timestamps

### Redis Cache

Redis is integrated for caching and session management. A utility class `RedisUtils` provides convenient methods:

```java
@Autowired
private RedisUtils redisUtils;

// Basic operations
redisUtils.set("key", value, 60, TimeUnit.SECONDS);
Object value = redisUtils.get("key");

// Hash operations
redisUtils.hSet("hash", "field", value);
Object fieldValue = redisUtils.hGet("hash", "field");
```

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
2. Configure MySQL database with proper credentials
3. Set up Redis for caching and session management
4. Implement actual email sending service
5. Enable HTTPS/TLS
6. Configure CORS properly
7. Add rate limiting
8. Implement account lockout after failed login attempts
9. Add logging and monitoring
10. Use environment variables for sensitive configuration
11. Implement token blacklisting for logout functionality
12. Configure database connection pooling appropriately
13. Set up database backups and replication
14. Monitor Redis memory usage and configure eviction policies
