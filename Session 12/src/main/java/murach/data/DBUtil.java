package murach.data;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.Map;

@WebListener
public class DBUtil implements ServletContextListener {
    private static EntityManagerFactory emf;

    public static synchronized EntityManagerFactory getEmFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("emailListPU", Map.of(
                    "jakarta.persistence.jdbc.url", required("DB_URL"),
                    "jakarta.persistence.jdbc.user", required("DB_USER"),
                    "jakarta.persistence.jdbc.password", required("DB_PASSWORD")));
        }
        return emf;
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set DB_URL, DB_USER and DB_PASSWORD before using the database.");
        }
        return value;
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (emf != null) {
            emf.close();
        }
    }
}
