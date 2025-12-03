# Testing Guide

This document provides comprehensive testing instructions for the Authentication Service.

## Automated Tests

### Running All Tests

```bash
mvn test
```

### Running Specific Test Classes

```bash
# Run JWT Utils tests
mvn test -Dtest=JwtUtilsTest

# Run Auth Service tests
mvn test -Dtest=AuthServiceTest

# Run Integration tests
mvn test -Dtest=AuthControllerIntegrationTest
```

### Test Coverage

The test suite includes:

1. **JwtUtilsTest** - Unit tests for JWT token operations
   - Token generation
   - Token validation
   - Username extraction from token
   - Invalid token handling

2. **AuthServiceTest** - Unit tests for authentication service
   - User registration (success and failure cases)
   - User authentication
   - Duplicate username/email handling

3. **AuthControllerIntegrationTest** - Integration tests for REST API
   - User registration endpoint
   - Login endpoint
   - Input validation
   - Public/protected endpoints
   - Authentication failures

## Manual Testing

### Setup

1. Start the application:
```bash
mvn spring-boot:run
```

2. The application will be available at: `http://localhost:8080`

### Test Scenarios

#### Scenario 1: Complete User Registration and Login Flow

**Step 1: Register a new user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser1",
    "email": "testuser1@example.com",
    "password": "Test@123"
  }'
```

Expected: 200 OK with success message

**Step 2: Login with the registered user**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser1",
    "password": "Test@123"
  }'
```

Expected: 200 OK with JWT tokens and user info
Save the `accessToken` and `refreshToken` from response

**Step 3: Access protected endpoint**
```bash
curl http://localhost:8080/api/test/user \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

Expected: 200 OK with success message

#### Scenario 2: Role-Based Access Control

**Step 1: Register regular user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "regular_user",
    "email": "regular@example.com",
    "password": "Test@123"
  }'
```

**Step 2: Login as regular user**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "regular_user",
    "password": "Test@123"
  }'
```

Save the token.

**Step 3: Try to access admin endpoint (should fail)**
```bash
curl http://localhost:8080/api/test/admin \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

Expected: 403 Forbidden

**Step 4: Register admin user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_user",
    "email": "admin@example.com",
    "password": "Admin@123",
    "roles": ["admin"]
  }'
```

**Step 5: Login as admin**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin_user",
    "password": "Admin@123"
  }'
```

**Step 6: Access admin endpoint (should succeed)**
```bash
curl http://localhost:8080/api/test/admin \
  -H "Authorization: Bearer YOUR_ADMIN_ACCESS_TOKEN"
```

Expected: 200 OK with success message

#### Scenario 3: Token Refresh

**Step 1: Login and get tokens**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser1",
    "password": "Test@123"
  }'
```

Save both `accessToken` and `refreshToken`.

**Step 2: Use refresh token to get new access token**
```bash
curl -X POST http://localhost:8080/api/auth/refresh-token \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN"
  }'
```

Expected: 200 OK with new access token

**Step 3: Verify new token works**
```bash
curl http://localhost:8080/api/test/user \
  -H "Authorization: Bearer YOUR_NEW_ACCESS_TOKEN"
```

Expected: 200 OK

#### Scenario 4: Error Handling

**Test 1: Invalid credentials**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser1",
    "password": "WrongPassword"
  }'
```

Expected: 401 Unauthorized with error message

**Test 2: Duplicate username**
```bash
# First, register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "duplicate_user",
    "email": "duplicate1@example.com",
    "password": "Test@123"
  }'

# Try to register with same username
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "duplicate_user",
    "email": "duplicate2@example.com",
    "password": "Test@123"
  }'
```

Expected: 400 Bad Request with error message "Username is already taken"

**Test 3: Invalid input validation**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ab",
    "email": "invalid-email",
    "password": "123"
  }'
```

Expected: 400 Bad Request with validation errors

**Test 4: Access without token**
```bash
curl http://localhost:8080/api/test/user
```

Expected: 401 Unauthorized

**Test 5: Invalid token**
```bash
curl http://localhost:8080/api/test/user \
  -H "Authorization: Bearer invalid.token.here"
```

Expected: 401 Unauthorized

#### Scenario 5: Email Verification (with email verification enabled)

To test email verification, first enable it in `application.yml`:
```yaml
app:
  email-verification:
    enabled: true
```

**Step 1: Register a user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "verify_user",
    "email": "verify@example.com",
    "password": "Test@123"
  }'
```

Expected: Message about email verification

**Step 2: Check application logs for verification token**
Look in console output for log line like:
```
Verification URL: http://localhost:8080/api/auth/verify-email?token=<token>
```

**Step 3: Try to login before verification (should fail)**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "verify_user",
    "password": "Test@123"
  }'
```

Expected: 401 Unauthorized (account disabled)

**Step 4: Verify email**
```bash
curl "http://localhost:8080/api/auth/verify-email?token=<token-from-logs>"
```

Expected: 200 OK with success message

**Step 5: Login after verification (should succeed)**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "verify_user",
    "password": "Test@123"
  }'
```

Expected: 200 OK with tokens

### Testing with Postman

1. Import the `postman_collection.json` file into Postman
2. Set the `baseUrl` environment variable to `http://localhost:8080`
3. The collection includes all endpoints with pre-configured requests
4. Login request automatically saves tokens to environment variables

### Testing All Endpoints

| Endpoint | Method | Auth Required | Role Required | Description |
|----------|--------|---------------|---------------|-------------|
| /api/auth/register | POST | No | None | Register new user |
| /api/auth/login | POST | No | None | Authenticate user |
| /api/auth/refresh-token | POST | No | None | Refresh access token |
| /api/auth/verify-email | GET | No | None | Verify email address |
| /api/test/public | GET | No | None | Public endpoint |
| /api/test/user | GET | Yes | USER, MODERATOR, ADMIN | User-level endpoint |
| /api/test/moderator | GET | Yes | MODERATOR, ADMIN | Moderator-level endpoint |
| /api/test/admin | GET | Yes | ADMIN | Admin-only endpoint |

## Database Verification

Access H2 Console at `http://localhost:8080/h2-console`

Connection settings:
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: (empty)

Useful queries:
```sql
-- View all users
SELECT * FROM users;

-- View all roles
SELECT * FROM roles;

-- View user-role mappings
SELECT u.username, r.name FROM users u
JOIN user_roles ur ON u.id = ur.user_id
JOIN roles r ON r.id = ur.role_id;

-- View refresh tokens
SELECT u.username, rt.token, rt.expiry_date FROM refresh_tokens rt
JOIN users u ON rt.user_id = u.id;
```

## Performance Testing

### Load Testing with Apache Bench

```bash
# Test login endpoint
ab -n 100 -c 10 -p login.json -T application/json http://localhost:8080/api/auth/login

# Content of login.json:
# {"username":"testuser1","password":"Test@123"}
```

## Security Testing Checklist

- [ ] Passwords are encrypted (check database)
- [ ] JWT tokens expire correctly
- [ ] Refresh tokens expire correctly
- [ ] Invalid tokens are rejected
- [ ] Role-based access control works correctly
- [ ] CSRF protection is properly configured
- [ ] SQL injection is prevented (using JPA)
- [ ] XSS protection via content type headers
- [ ] Proper error messages (no sensitive info leakage)
- [ ] Rate limiting considerations (for production)

## Troubleshooting

### Common Issues

1. **Application won't start**
   - Check Java version (requires Java 17+)
   - Check port 8080 is not in use
   - Verify all dependencies downloaded

2. **Tests fail**
   - Ensure test database is clean
   - Check test configuration
   - Run with `-X` flag for detailed logs

3. **Authentication fails**
   - Verify user exists and is verified
   - Check password is correct
   - Verify JWT secret is configured

4. **Token validation fails**
   - Check token hasn't expired
   - Verify Bearer prefix in Authorization header
   - Check JWT secret matches

## Next Steps

After successful testing:

1. Review security configuration
2. Implement production database
3. Configure email service
4. Add comprehensive logging
5. Set up monitoring
6. Implement rate limiting
7. Configure CORS for frontend
8. Add API documentation (Swagger/OpenAPI)
