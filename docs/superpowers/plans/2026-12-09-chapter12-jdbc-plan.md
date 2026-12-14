# Chapter 12 Email List Implementation Plan

> **For agentic workers:** Use `superpowers:executing-plans` to implement this plan task-by-task. Track steps with checkbox syntax.

**Goal:** Complete the slides' Email List example within the current Maven Servlet project using its existing PostgreSQL table and route.

**Architecture:** `EmailListServlet` owns the form/success flow. `UserDB` uses prepared statements and a single application-scoped HikariCP pool configured from `DATABASE_URL`.

**Tech Stack:** Java 17, Maven WAR, `javax.servlet` 4.0, JSP/JSTL 1.2, PostgreSQL JDBC, HikariCP 7.1.0.

**Spec:** `docs/superpowers/specs/2026-12-09-chapter12-jdbc-design.md`

## Global Constraints

- The project targets Java 17 and PostgreSQL.
- Use the existing table `email_subscribers(first_name, last_name, email, ip_address)`.
- Leave the Survey flow and mappings intact.
- Do not execute SQL against the configured database during implementation.
- Do not add or run tests unless the user asks to test or verify.

## Review Focus

- Missing `DATABASE_URL`: show a useful form error rather than crashing during class initialization.
- Invalid email or missing fields: do not attempt an insert; retain the entered values and show feedback.
- Duplicate email: do not attempt an insert; explain the duplicate and keep the user on the form.
- Database insert failure: show a safe message and do not show the success page.
- User-controlled text: display it through escaped JSP output.

---

### Task 1: Add the shared connection pool and DAO methods

**Files:**
- Modify: `pom.xml`
- Create: `src/main/java/murach/data/ConnectionPool.java`
- Create: `src/main/java/murach/data/DatabasePoolListener.java`
- Modify: `src/main/java/murach/data/UserDB.java`

**Interfaces:**
- Produces: `ConnectionPool.getDataSource() throws SQLException`, `ConnectionPool.close()`, `UserDB.emailExists(String email) throws SQLException`, `UserDB.insert(User user, String ip) throws SQLException`.

- [ ] Add HikariCP 7.1.0 as a runtime dependency and configure a bounded pool lazily from `DATABASE_URL`.
- [ ] Return a controlled `SQLException` when `DATABASE_URL` is absent or invalid; do not fail during servlet class loading.
- [ ] Register `DatabasePoolListener` in `web.xml` and close the pool in `contextDestroyed`.
- [ ] Implement `emailExists` with `SELECT 1 ... WHERE email = ?`; implement `insert` with the current four columns and a `PreparedStatement`.
- [ ] Trace both DAO methods to confirm connections and statements close through try-with-resources without opening a database connection.

### Task 2: Add the Email List form, controller flow, and success page

**Files:**
- Modify: `src/main/java/murach/email/EmailListServlet.java`
- Create: `src/main/webapp/WEB-INF/views/email-list.jsp`
- Create: `src/main/webapp/WEB-INF/views/email-list-thanks.jsp`
- Modify: `src/main/webapp/index.jsp`

**Interfaces:**
- Consumes: DAO methods from Task 1.
- Produces: `GET /emailList` displays the form; `POST /emailList` validates fields, checks duplicates, inserts once, and forwards to the form or success page.

- [ ] Make `doGet` forward to `/WEB-INF/views/email-list.jsp`.
- [ ] Make `doPost` trim and validate required name/email values, retain submitted values on error, check duplicate email, and insert only when valid and unique.
- [ ] Use a dedicated email-list success page; leave the Survey `thanks.jsp` unchanged.
- [ ] Display database failures safely on the form; do not log credentials or show stack traces to the user.
- [ ] Add a context-relative link from `index.jsp` to `/emailList`.
- [ ] Trace form, validation, duplicate, database error, and success request paths and confirm each forwards to an existing JSP.
