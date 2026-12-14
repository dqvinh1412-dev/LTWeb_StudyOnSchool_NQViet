# Chapter 12 SQL Gateway Implementation Plan

> **For agentic workers:** Use `superpowers:executing-plans` to implement this plan task-by-task. Track steps with checkbox syntax.

**Goal:** Add the slides' SQL Gateway as a separate JSP/Servlet example, isolated from the Email List database configuration.

**Architecture:** `SqlGatewayServlet` reads one submitted SQL string and uses JDBC only with `SQL_GATEWAY_DATABASE_URL`. `SQLUtil` formats query results as escaped HTML; the JSP displays the form and status.

**Tech Stack:** Java 17, Maven WAR, `javax.servlet` 4.0, JSP/JSTL 1.2, PostgreSQL JDBC.

**Spec:** `docs/superpowers/specs/2026-12-09-chapter12-jdbc-design.md`

## Global Constraints

- Require `SQL_GATEWAY_ENABLED=true`, `SQL_GATEWAY_DATABASE_URL`, and a matching `SQL_GATEWAY_TOKEN`; never fall back to `DATABASE_URL`.
- If the enable flag, dedicated URL, or token is absent, or the submitted token is wrong, do not open a connection and show an unavailable message.
- Do not execute SQL against any configured database during implementation.
- Do not add or run tests unless the user asks to test or verify.
- Leave the Survey route and Email List flow intact.

## Review Focus

- Missing enable flag, dedicated URL, or token: the Gateway is unavailable without attempting a connection.
- Wrong token: reject the request without connecting to the database.
- Empty SQL input: show validation feedback without opening a connection.
- SELECT result: render a table with escaped column names and values.
- UPDATE/INSERT/DELETE or DDL: show affected-row count or successful execution status.
- SQL error: show an escaped message without stack trace or credentials.

---

### Task 1: Implement SQL result formatting

**Files:**
- Create: `src/main/java/murach/sql/SQLUtil.java`

**Interfaces:**
- Produces: `public static String getHtmlTable(ResultSet results) throws SQLException`.

- [ ] Read column names from `ResultSetMetaData` and render rows from `ResultSet`.
- [ ] HTML-escape `&`, `<`, `>`, `"`, and `'` in column labels and cell values before adding them to the table.
- [ ] Trace empty and multi-row result sets to confirm the generated table remains valid and contains no raw database HTML.

### Task 2: Implement the SQL Gateway servlet and view

**Files:**
- Create: `src/main/java/murach/sql/SqlGatewayServlet.java`
- Create: `src/main/webapp/WEB-INF/views/sql-gateway.jsp`
- Modify: `src/main/webapp/WEB-INF/web.xml`
- Modify: `src/main/webapp/index.jsp`

**Interfaces:**
- Produces: `GET /sqlGateway` shows the SQL form; `POST /sqlGateway` executes SQL only against `SQL_GATEWAY_DATABASE_URL` and forwards a safe status/result to the JSP.

- [ ] Map `SqlGatewayServlet` to `/sqlGateway`.
- [ ] On GET, forward to `/WEB-INF/views/sql-gateway.jsp`.
- [ ] On POST, reject empty input, require the enable flag, dedicated URL, and a constant-time token match before connecting, and execute SQL with JDBC `Statement` on that separate URL only.
- [ ] When `Statement.execute` returns rows, call `SQLUtil.getHtmlTable`; otherwise report the update count or successful execution.
- [ ] Close `Connection`, `Statement`, and `ResultSet` with try-with-resources; catch SQL/configuration failures and set a safe error attribute.
- [ ] Display result HTML only when produced by `SQLUtil`; render status/error/SQL input through escaped JSP output.
- [ ] Add a context-relative link from `index.jsp` to `/sqlGateway` and trace routes, URL isolation, and result branches without opening a connection.
