# Email List JPA design

## Intent
Move the Email List persistence code from JDBC to JPA while preserving the current servlet and JSP flow.

## Approaches
- Map the existing `User` bean directly to the subscriber table. This mixes survey-only fields such as date of birth with the subscriber schema, so it is not selected.
- Add a dedicated `EmailSubscriber` entity and repository. This keeps the survey bean independent and matches the existing table columns; selected.
- Convert every database feature to JPA. The SQL Gateway executes arbitrary SQL, so JDBC remains the appropriate API for that separate feature.

## Design
- Map `EmailSubscriber` to `email_subscribers(first_name, last_name, email, ip_address)`.
- Use `email` as the entity identifier because the existing DAO inserts no identifier and checks email uniqueness.
- Replace `UserDB` with a JPA repository that uses an `EntityManager` per operation and explicit resource-local transactions for inserts.
- Use Hibernate 5.6 with the `javax.persistence` API to match this Java 17, Servlet 4, Tomcat 9 application.
- Supply the existing Hikari `DataSource` to Hibernate. Keep its `DATABASE_URL` configuration and close the persistence factory before closing the pool.
- Keep `User` as the survey and JSP bean. Keep SQL Gateway on direct JDBC.
- Do not generate or alter database tables; the existing subscriber table must retain the four mapped columns, with email unique.

## Constraints
- Do not change database records or run SQL against the configured database.
- Do not add or run tests unless requested.
- Preserve the existing email validation, duplicate feedback, cookie/session behavior, and JSP routes.
