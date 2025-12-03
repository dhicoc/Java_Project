# Data Layer Configuration

This document describes the data layer setup including MySQL, MyBatis-Plus, Flyway, and Redis.

## Overview

The application now supports multiple data access patterns:
- **Spring Data JPA**: Primary ORM for authentication entities
- **MyBatis-Plus**: Enhanced MyBatis with CRUD operations and pagination
- **MySQL**: Production database with connection pooling (HikariCP)
- **H2**: In-memory database for development and testing
- **Flyway**: Database version control and migrations
- **Redis**: Caching and session management with Lettuce pool

## Configuration

### Database Profiles

#### Development Profile (default)
- Profile: `dev`
- Database: H2 in-memory
- Flyway: Disabled
- Auto DDL: create-drop

#### Production Profile
- Profile: `prod`
- Database: MySQL 8.0+
- Flyway: Enabled
- Auto DDL: validate

#### Test Profile
- Profile: `test`
- Database: H2 in-memory
- Flyway: Disabled
- Auto DDL: create-drop

### Environment Variables

#### MySQL Configuration
```bash
export DB_URL=jdbc:mysql://localhost:3306/authdb?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

#### Redis Configuration
```bash
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=your_password
export REDIS_DB=0
```

#### Profile Selection
```bash
export ACTIVE_PROFILE=prod
```

## Database Schema

### Core Tables

#### users
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `username` (VARCHAR(50), UNIQUE, NOT NULL)
- `email` (VARCHAR(100), UNIQUE, NOT NULL)
- `password` (VARCHAR(255), NOT NULL)
- `email_verified` (BOOLEAN, DEFAULT FALSE)
- `email_verification_token` (VARCHAR(255))
- `email_verification_token_expiry` (TIMESTAMP)
- `created_at` (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP)
- `updated_at` (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)

#### roles
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(50), UNIQUE, NOT NULL)
- `description` (VARCHAR(255))
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)

#### user_roles
- `user_id` (BIGINT, FK -> users.id)
- `role_id` (BIGINT, FK -> roles.id)
- PRIMARY KEY (user_id, role_id)

#### refresh_tokens
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `user_id` (BIGINT, FK -> users.id)
- `token` (VARCHAR(255), UNIQUE, NOT NULL)
- `expiry_date` (TIMESTAMP, NOT NULL)
- `created_at` (TIMESTAMP)

### Application Tables

#### articles
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `title` (VARCHAR(255), NOT NULL)
- `content` (TEXT, NOT NULL)
- `summary` (VARCHAR(500))
- `author_id` (BIGINT, FK -> users.id)
- `category` (VARCHAR(100))
- `tags` (VARCHAR(500))
- `status` (VARCHAR(20), DEFAULT 'DRAFT')
- `view_count` (BIGINT, DEFAULT 0)
- `like_count` (BIGINT, DEFAULT 0)
- `comment_count` (BIGINT, DEFAULT 0)
- `published_at` (TIMESTAMP)
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)
- `deleted` (TINYINT, DEFAULT 0)

#### games
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `name` (VARCHAR(255), NOT NULL)
- `description` (TEXT)
- `genre` (VARCHAR(100))
- `platform` (VARCHAR(100))
- `release_date` (DATE)
- `developer` (VARCHAR(255))
- `publisher` (VARCHAR(255))
- `price` (DECIMAL(10, 2))
- `rating` (DECIMAL(3, 2))
- `image_url` (VARCHAR(500))
- `status` (VARCHAR(20), DEFAULT 'ACTIVE')
- `created_at` (TIMESTAMP)
- `updated_at` (TIMESTAMP)
- `deleted` (TINYINT, DEFAULT 0)

## MyBatis-Plus Configuration

### Features Enabled
- **BaseMapper**: Provides CRUD operations without boilerplate code
- **Pagination**: Built-in pagination support with `PaginationInnerInterceptor`
- **Logical Delete**: Automatic soft delete handling via `@TableLogic`
- **Auto Fill**: Automatic timestamp filling for created_at and updated_at
- **Camel Case**: Automatic underscore to camel case conversion

### Configuration Class
Location: `src/main/java/com/example/authservice/config/MyBatisPlusConfig.java`

Features:
- Mapper scanning for package `com.example.authservice.mapper`
- Pagination interceptor with max limit of 500 records
- MySQL database type configuration

### Using MyBatis-Plus Mappers

```java
@Autowired
private ArticleMapper articleMapper;

// Insert
Article article = Article.builder()
    .title("Sample Article")
    .content("Content here")
    .authorId(userId)
    .build();
articleMapper.insert(article);

// Select by ID
Article found = articleMapper.selectById(1L);

// Select with conditions
QueryWrapper<Article> wrapper = new QueryWrapper<>();
wrapper.eq("author_id", userId)
       .eq("status", "PUBLISHED")
       .orderByDesc("created_at");
List<Article> articles = articleMapper.selectList(wrapper);

// Pagination
Page<Article> page = new Page<>(1, 10);
Page<Article> result = articleMapper.selectPage(page, wrapper);

// Update
article.setTitle("Updated Title");
articleMapper.updateById(article);

// Logical delete (sets deleted=1)
articleMapper.deleteById(1L);
```

## Redis Configuration

### Configuration Class
Location: `src/main/java/com/example/authservice/config/RedisConfig.java`

Features:
- Jackson2JsonRedisSerializer for value serialization
- StringRedisSerializer for key serialization
- Connection pooling with Lettuce
- Caching enabled via @EnableCaching

### Redis Utility Class
Location: `src/main/java/com/example/authservice/util/RedisUtils.java`

Provides convenient methods for:
- String operations (get, set, delete)
- Hash operations (hGet, hSet, hGetAll)
- List operations (push, pop, range)
- Set operations (add, remove, members)
- Expiration management
- Key pattern matching

### Using Redis

```java
@Autowired
private RedisUtils redisUtils;

// Store value with expiration
redisUtils.set("user:session:" + userId, sessionData, 30, TimeUnit.MINUTES);

// Get value
Object sessionData = redisUtils.get("user:session:" + userId);

// Store hash
redisUtils.hSet("user:profile:" + userId, "name", userName);
redisUtils.hSet("user:profile:" + userId, "email", userEmail);

// Get entire hash
Map<Object, Object> profile = redisUtils.hGetAll("user:profile:" + userId);

// Increment counter
redisUtils.increment("article:views:" + articleId);

// Check if key exists
boolean exists = redisUtils.hasKey("user:session:" + userId);

// Delete key
redisUtils.delete("user:session:" + userId);
```

## Flyway Migrations

### Migration Files
Location: `src/main/resources/db/migration/`

Files:
- `V1__create_users_and_roles_tables.sql` - Core authentication tables
- `V2__create_refresh_tokens_table.sql` - JWT refresh token storage
- `V3__create_articles_table.sql` - Article content management
- `V4__create_games_table.sql` - Game catalog

### Naming Convention
Format: `V{version}__{description}.sql`
- Version: Sequential number (1, 2, 3...)
- Description: Snake_case description
- Example: `V5__add_user_profile_fields.sql`

### Running Migrations

#### Automatic (Recommended)
Migrations run automatically on application startup when:
- Spring profile is `prod`
- `spring.flyway.enabled=true`

#### Manual
```bash
mvn flyway:migrate        # Apply pending migrations
mvn flyway:info          # Show migration status
mvn flyway:validate      # Validate applied migrations
mvn flyway:clean         # Drop all objects (DANGEROUS!)
mvn flyway:repair        # Repair metadata table
```

### Creating New Migrations

1. Create new file: `src/main/resources/db/migration/V{n}__{description}.sql`
2. Write SQL statements
3. Test locally with dev profile
4. Commit to version control
5. Deploy to production

Best practices:
- Never modify existing migration files
- Keep migrations small and focused
- Test on development/staging first
- Backup production database before migrating
- Add comments for complex operations

## Connection Pooling

### HikariCP (MySQL)
Configuration in `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### Lettuce (Redis)
Configuration in `application.yml`:
```yaml
spring:
  data:
    redis:
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          min-idle: 0
          max-wait: -1ms
```

## Testing

### Unit Tests
- Use H2 in-memory database
- Flyway disabled
- JPA auto DDL: create-drop
- Mock Redis operations

### Integration Tests
- Use H2 in-memory database
- Test both JPA and MyBatis-Plus operations
- Use embedded Redis or mock for cache tests

## Performance Considerations

1. **Connection Pooling**: Properly configured for both MySQL and Redis
2. **Pagination**: Use MyBatis-Plus pagination for large datasets
3. **Caching**: Utilize Redis for frequently accessed data
4. **Indexes**: All foreign keys and commonly queried fields are indexed
5. **Logical Deletes**: Use soft deletes to maintain referential integrity
6. **Query Optimization**: Use QueryWrapper for efficient queries

## Security Considerations

1. **Database Credentials**: Use environment variables, never hardcode
2. **Connection Encryption**: Enable SSL for production MySQL
3. **Redis Authentication**: Set password for Redis in production
4. **SQL Injection**: MyBatis-Plus uses prepared statements
5. **Principle of Least Privilege**: Database user should have minimum required permissions

## Monitoring and Maintenance

### Database
- Monitor connection pool usage
- Track slow queries
- Regular backups
- Monitor disk space

### Redis
- Monitor memory usage
- Set eviction policy
- Monitor hit/miss ratio
- Regular backups for persistent data

### Flyway
- Track migration history
- Validate checksums
- Monitor migration execution time
- Keep migration scripts in version control

## Troubleshooting

### MySQL Connection Issues
- Check if MySQL is running
- Verify credentials
- Check firewall rules
- Verify connection URL

### Redis Connection Issues
- Check if Redis is running
- Verify host and port
- Check Redis password
- Monitor Redis logs

### Flyway Migration Failures
- Check SQL syntax
- Verify database permissions
- Review Flyway metadata table
- Use `mvn flyway:repair` if needed

### MyBatis-Plus Issues
- Verify mapper scanning package
- Check entity annotations
- Review SQL logs
- Validate configuration

## References

- [MyBatis-Plus Documentation](https://baomidou.com/)
- [Flyway Documentation](https://flywaydb.org/documentation/)
- [Spring Data Redis](https://spring.io/projects/spring-data-redis)
- [HikariCP Configuration](https://github.com/brettwooldridge/HikariCP)
