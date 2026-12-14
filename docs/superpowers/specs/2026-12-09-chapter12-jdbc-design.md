# Chapter 12 JDBC examples — design

## Intent
Apply both Chapter 12 examples in the existing Maven/Servlet project: a SQL Gateway and an Email List flow backed by PostgreSQL.

## Approaches
- **Share one database URL for both examples:** closest to the book, but arbitrary SQL from the Gateway could alter or erase the Email List data. Not selected.
- **Use separate database configuration:** Email List uses the existing `DATABASE_URL`; SQL Gateway requires `SQL_GATEWAY_ENABLED=true`, a separate `SQL_GATEWAY_DATABASE_URL`, and a configured `SQL_GATEWAY_TOKEN`. This keeps both examples while protecting the app database. Selected by the user choosing both examples.
- **Implement only Email List:** smallest change, but omits the requested SQL Gateway. Not selected.

## Scope and design
- Add a `/sqlGateway` servlet and a separate JSP page to submit one SQL statement and display a ResultSet as a table or an update count. Escape database values before rendering them as HTML. Require `SQL_GATEWAY_ENABLED=true`, `SQL_GATEWAY_DATABASE_URL`, and a matching token; do not fall back to `DATABASE_URL`.
- Complete the existing `/emailList` flow with its own JSP form and success page, duplicate-email feedback, and prepared statements against the existing `email_subscribers(first_name, last_name, email, ip_address)` table.
- Replace per-request connections in the Email List data access layer with an application-scoped HikariCP pool configured from the existing JDBC `DATABASE_URL`, with a bounded pool and clean shutdown.
- Leave the Survey flow, its data model, and its route unchanged. Do not execute SQL against either database as part of implementation.

## Constraints and risks
- The slides' Gateway accepts arbitrary SQL, including data-changing statements. It remains disabled unless `SQL_GATEWAY_ENABLED=true`, the separate database URL and a secret token are configured; it must never silently use the app database URL.
- The project targets Java 17 and PostgreSQL. Use the current HikariCP Java 11+ artifact line, compatible with the configured Java level.
- The current project contains no database schema/migration file. The Email List implementation will use the table and column names already present in `UserDB`; the database must have that table before the flow can store records.

## Acceptance
- `/sqlGateway` is mapped and its separate JSP can submit SQL; it reports rows for queries, affected rows for updates, and a useful message when disabled, missing its dedicated URL/token, or given an invalid token.
- `/emailList` opens a form, handles invalid and duplicate emails, stores a new subscriber with a prepared statement, and shows a success page.
- Survey pages and mappings remain intact.
