package app.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final String PERSISTENCE_UNIT =
            System.getProperty("db.unit", Dotenv.getOrDefault("DB_UNIT", "docker"));

    private static EntityManagerFactory factory;

    private JpaUtil() {
    }

    private static Map<String, String> databaseProperties() {
        Map<String, String> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.url", requiredEnvironment("DB_URL"));
        properties.put("jakarta.persistence.jdbc.user", requiredEnvironment("DB_USERNAME"));
        properties.put("jakarta.persistence.jdbc.password", requiredEnvironment("DB_PASSWORD"));
        return properties;
    }

    private static String requiredEnvironment(String name) {
        String value = Dotenv.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable or .env entry: " + name);
        }
        return value;
    }

    public static EntityManager createEntityManager() {
        return getFactory().createEntityManager();
    }

    public static synchronized EntityManagerFactory getFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, databaseProperties());
        }
        return factory;
    }

    public static synchronized void shutdown() {
        if (factory != null) {
            factory.close();
            factory = null;
        }
    }
}
