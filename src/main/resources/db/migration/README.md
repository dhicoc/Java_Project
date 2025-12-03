# Flyway Database Migrations

This directory contains Flyway migration scripts for database schema versioning.

## Naming Convention

Migration files must follow the naming pattern:
- `V{version}__{description}.sql` for versioned migrations
- `U{version}__{description}.sql` for undo migrations (optional)
- `R__{description}.sql` for repeatable migrations

Examples:
- `V1__create_users_and_roles_tables.sql`
- `V2__create_refresh_tokens_table.sql`
- `V3__create_articles_table.sql`

## Migration Files

### V1__create_users_and_roles_tables.sql
Creates the core authentication tables:
- `users`: User accounts
- `roles`: Role definitions
- `user_roles`: User-role relationships

### V2__create_refresh_tokens_table.sql
Creates the refresh tokens table for JWT token management.

### V3__create_articles_table.sql
Creates the articles table for content management with:
- Author relationship to users
- Category and tags for organization
- Engagement metrics (views, likes, comments)
- Soft delete support

### V4__create_games_table.sql
Creates the games table for game catalog with:
- Game metadata (name, description, genre)
- Platform and release information
- Pricing and rating information
- Soft delete support

## Running Migrations

### Automatic Migration (Recommended)

Migrations run automatically on application startup when:
- Spring profile is set to `prod`
- `spring.flyway.enabled=true` (default for production profile)

### Manual Migration

Run migrations manually using Maven:

```bash
mvn flyway:migrate
```

### Migration Information

Check migration status:

```bash
mvn flyway:info
```

### Rollback

Flyway doesn't support automatic rollbacks. To rollback:
1. Create an undo migration or
2. Manually execute SQL to reverse changes

## Best Practices

1. **Never modify existing migrations** - Create new migrations to fix issues
2. **Test migrations** on development/staging environments first
3. **Backup database** before running migrations in production
4. **Version control** all migration scripts
5. **Use descriptive names** for migration files
6. **Keep migrations small** and focused on single changes
7. **Add comments** in SQL for complex operations

## Schema Changes

When adding new tables or modifying schema:

1. Create a new migration file with the next version number
2. Follow the existing table structure patterns:
   - Include `created_at` and `updated_at` timestamps
   - Add `deleted` field for soft deletes (TINYINT)
   - Use appropriate indexes for foreign keys and query fields
   - Use UTF-8 character set and collation
3. Test the migration locally
4. Commit the migration file to version control
