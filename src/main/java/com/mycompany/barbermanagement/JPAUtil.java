package com.mycompany.barbermanagement;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import org.flywaydb.core.Flyway;

/**
 * Single place that connects the app to PostgreSQL.
 * Reads database.properties, runs Flyway migrations, then creates the JPA EntityManagerFactory.
 */
public class JPAUtil {

    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    private static Properties loadConfig() {
        Properties props = new Properties();
        try (InputStream in = JPAUtil.class.getClassLoader().getResourceAsStream("database.properties")) {
            if (in == null) {
                throw new IllegalStateException("database.properties not found in src/main/resources");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read database.properties", e);
        }
        return props;
    }

    public static synchronized void init() {
        if (emf != null) {
            return;
        }
        Properties db = loadConfig();
        String url = db.getProperty("db.url");
        String user = db.getProperty("db.user");
        String password = db.getProperty("db.password");

        // 1. Apply any new SQL scripts from src/main/resources/db/migration
        Flyway.configure(JPAUtil.class.getClassLoader())
                .dataSource(url, user, password)
                .load()
                .migrate();

        // 2. Start JPA (persistence.xml) using the same connection settings
        Map<String, String> overrides = new HashMap<>();
        overrides.put("javax.persistence.jdbc.driver", "org.postgresql.Driver");
        overrides.put("javax.persistence.jdbc.url", url);
        overrides.put("javax.persistence.jdbc.user", user);
        overrides.put("javax.persistence.jdbc.password", password);
        emf = Persistence.createEntityManagerFactory("my_persistence_unit", overrides);
    }

    public static EntityManager em() {
        init();
        return emf.createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
    }
}
