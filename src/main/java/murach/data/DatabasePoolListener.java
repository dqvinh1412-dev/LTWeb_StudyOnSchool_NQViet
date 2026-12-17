package murach.data;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

public class DatabasePoolListener implements ServletContextListener {
    @Override
    public void contextDestroyed(ServletContextEvent event) {
        JpaUtil.close();
        ConnectionPool.close();
    }
}
