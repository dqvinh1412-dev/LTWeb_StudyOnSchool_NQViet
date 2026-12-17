package murach.data;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.PersistenceException;

public final class JpaUtil {
    private static volatile EntityManagerFactory entityManagerFactory;

    private JpaUtil() {
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        EntityManagerFactory current = entityManagerFactory;
        if (current != null && current.isOpen()) {
            return current;
        }

        synchronized (JpaUtil.class) {
            current = entityManagerFactory;
            if (current != null && current.isOpen()) {
                return current;
            }

            try {
                Map<String, Object> properties = new HashMap<>();
                properties.put("hibernate.connection.datasource",
                        ConnectionPool.getDataSource());
                entityManagerFactory = Persistence.createEntityManagerFactory(
                        "StudyOnSchoolPU", properties);
                return entityManagerFactory;
            } catch (SQLException e) {
                throw new PersistenceException(
                        "Unable to obtain the application data source.", e);
            }
        }
    }

    public static synchronized void close() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
            entityManagerFactory = null;
        }
    }
}
