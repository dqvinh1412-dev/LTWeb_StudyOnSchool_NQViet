package murach.data;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;

public final class ConnectionPool {
    private static volatile HikariDataSource dataSource;

    private ConnectionPool() {
    }

    public static DataSource getDataSource() throws SQLException {
        HikariDataSource current = dataSource;
        if (current != null && !current.isClosed()) {
            return current;
        }

        synchronized (ConnectionPool.class) {
            current = dataSource;
            if (current != null && !current.isClosed()) {
                return current;
            }

            String jdbcUrl = System.getenv("DB_URL");
            if (jdbcUrl == null || jdbcUrl.isBlank()) {
                jdbcUrl = System.getenv("DATABASE_URL");
            }
            if (jdbcUrl == null || jdbcUrl.isBlank()) {
                throw new SQLException("DB_URL (or DATABASE_URL) is not configured.");
            }

            HikariConfig config = new HikariConfig();
            config.setPoolName("StudyOnSchoolPool");
            config.setJdbcUrl(jdbcUrl);
            String username = System.getenv("DB_USER");
            if (username != null && !username.isBlank()) {
                config.setUsername(username);
            }
            String password = System.getenv("DB_PASSWORD");
            if (password != null) {
                config.setPassword(password);
            }
            config.setMaximumPoolSize(5);
            config.setMinimumIdle(0);
            config.setConnectionTimeout(10_000);
            config.setInitializationFailTimeout(-1);

            try {
                dataSource = new HikariDataSource(config);
                return dataSource;
            } catch (RuntimeException e) {
                throw new SQLException("Unable to initialize the database connection pool.", e);
            }
        }
    }

    public static synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
        }
    }
}
