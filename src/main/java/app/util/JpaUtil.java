package app.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.TimeUnit;

public class JpaUtil {

    public static final String DOCKER_UNIT = "docker";
    public static final String XAMPP_UNIT = "xampp";

    private static final String PERSISTENCE_UNIT =
            System.getProperty("db.unit", System.getenv().getOrDefault("DB_UNIT", DOCKER_UNIT));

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
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + name);
        }
        return value;
    }

    public static EntityManager createEntityManager() {
        return getFactory().createEntityManager();
    }

    public static String getPersistenceUnit() {
        return PERSISTENCE_UNIT;
    }

    public static synchronized EntityManagerFactory getFactory() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, databaseProperties());
        }
        return factory;
    }

    public static void startDatabase() {
        if (DOCKER_UNIT.equals(PERSISTENCE_UNIT)) {
            startDatabaseContainer();
        }
        waitForDatabase();
        getFactory();
    }

    public static synchronized void shutdown() {
        if (factory != null) {
            factory.close();
            factory = null;
        }
    }

    private static void startDatabaseContainer() {
        try {
            new ProcessBuilder("docker", "compose", "up", "-d")
                    .redirectErrorStream(true)
                    .start()
                    .waitFor(60, TimeUnit.SECONDS);
        } catch (IOException | InterruptedException e) {
        }
    }

    private static void waitForDatabase() {
        for (int attempt = 0; attempt < 30; attempt++) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress("localhost", 3306), 1000);
                sleep(2000);
                return;
            } catch (IOException e) {
                sleep(1000);
            }
        }
        throw new IllegalStateException(
                "MySQL is not reachable on localhost:3306. Start it with 'docker compose up -d'"
                        + " or from the XAMPP control panel.");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
