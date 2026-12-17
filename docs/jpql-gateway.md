# JPQL Gateway

The `/database-gateway` page demonstrates JPQL against two read-only sample subscribers. It accepts a restricted query form and returns at most 100 rows:

```text
SELECT u FROM User u
SELECT u FROM User u WHERE u.email = 'do.vinh@example.com'
SELECT u FROM User u WHERE u.firstName LIKE 'V%' ORDER BY u.lastName DESC
```

Only `email`, `firstName`, and `lastName` are accepted as filter/sort fields. The input is parsed into a parameterized JPQL query; arbitrary JPQL and update statements are rejected.

The `/database-gateway/manage` page manages records in the `email_list_users` table through the JPA `User` entity and `UserDB`. Set `GATEWAY_PASSWORD` in the application environment to enable its login. The route uses a session token for management actions. This is separate from the raw SQL Gateway and its `SQL_GATEWAY_*` configuration.

The email signup form is the application home page. It posts to `/join-email`, saves through `UserDB`, and redirects to `joined.jsp` after a successful insert. Configure PostgreSQL with `DB_URL`, `DB_USER`, and `DB_PASSWORD`; `DATABASE_URL` remains accepted as a JDBC URL fallback.
