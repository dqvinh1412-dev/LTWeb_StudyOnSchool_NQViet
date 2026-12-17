# Email List JPA Implementation Plan

> **For agentic workers:** Implement this plan task-by-task in the current session. Preserve existing unrelated work.

**Goal:** Replace Email List JDBC persistence with JPA while preserving existing behavior.

**Architecture:** A dedicated `EmailSubscriber` entity maps the existing subscriber table. `EmailSubscriberRepository` uses a per-operation `EntityManager`; `JpaUtil` creates a lazy, application-scoped Hibernate persistence factory backed by the existing Hikari `DataSource`.

**Tech Stack:** Java 17, Servlet 4 (`javax.servlet`), JPA 2.2 (`javax.persistence`), Hibernate 5.6, PostgreSQL, HikariCP.

**Spec:** `docs/superpowers/specs/2026-12-17-email-list-jpa-design.md`

## Global Constraints

- Keep `User` a survey bean; do not map its survey-only date of birth to `email_subscribers`.
- Keep SQL Gateway on JDBC.
- Map only `first_name`, `last_name`, `email`, and `ip_address`; treat `email` as the entity identifier.
- Do not generate schema or connect to the configured database during implementation.
- Do not add or run tests unless requested.

## Review Focus

- Missing `DATABASE_URL`: preserve lazy startup and surface a controlled persistence error through the current form error path.
- JPA insert failure: roll back the active transaction and close the `EntityManager`.
- Application shutdown: close the `EntityManagerFactory` before the Hikari pool.
- Duplicate email: retain current duplicate feedback.
- Survey flow: retain `User` fields and JSP-facing properties unchanged.

---

### Task 1: Add JPA configuration and entity

**Files:**
- Modify: `pom.xml`
- Create: `src/main/resources/META-INF/persistence.xml`
- Create: `src/main/java/murach/data/EmailSubscriber.java`

- [x] Add Hibernate 5.6.15.Final as a runtime dependency compatible with `javax.persistence`.
- [x] Define resource-local persistence unit `StudyOnSchoolPU` with the Hibernate provider and the `EmailSubscriber` entity; disable schema generation.
- [x] Map email as `@Id`, and map the four existing subscriber columns using explicit `@Column` names.

### Task 2: Add JPA lifecycle and repository

**Files:**
- Create: `src/main/java/murach/data/JpaUtil.java`
- Create: `src/main/java/murach/data/EmailSubscriberRepository.java`
- Delete: `src/main/java/murach/data/UserDB.java`
- Modify: `src/main/java/murach/data/DatabasePoolListener.java`

- [x] Create the persistence factory lazily with `ConnectionPool.getDataSource()` passed as Hibernate's datasource.
- [x] Implement email lookup with `EntityManager.find` and insertion with a resource-local transaction, rollback on failure, and `EntityManager.close()` in `finally`.
- [x] Close the persistence factory before closing `ConnectionPool` on context shutdown.

### Task 3: Route Email List through repository

**Files:**
- Modify: `src/main/java/murach/email/EmailListServlet.java`

- [x] Replace `UserDB` calls with `EmailSubscriberRepository`, passing the existing `User` values and request IP.
- [x] Preserve validation, duplicate handling, cookie/session updates, JSP forwards, and show the existing database error message when JPA raises a persistence error.
- [x] Leave `SurveyServlet`, `User`, and SQL Gateway untouched.

### Task 4: Review source consistency

**Files:** modified files above.

- [x] Inspect all imports, entity column names, persistence-unit names, and listener shutdown order for consistency.
- [x] Do not run tests or access the database unless the user requests verification.
