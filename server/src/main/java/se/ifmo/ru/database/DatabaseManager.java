package se.ifmo.ru.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

public class DatabaseManager {
    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());
    private static HikariDataSource dataSource;

    private static final String DB_HOST = System.getenv("DB_HOST") != null ? System.getenv("DB_HOST") : "pg";
    private static final String DB_NAME = System.getenv("DB_NAME") != null ? System.getenv("DB_NAME") : "studs";
    private static final String DB_USER = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : System.getProperty("user.name");
    private static final String DB_PASSWORD = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : System.getProperty("user.name");

    static {
        initializeDataSource();
        createTables();
    }

    private static void initializeDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://" + DB_HOST + "/" + DB_NAME);
        config.setUsername(DB_USER);
        config.setPassword(DB_PASSWORD);
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);

        dataSource = new HikariDataSource(config);
        logger.info("Database connection pool initialized");
    }

    private static void createTables() {
        try (Connection connection = getConnection()) {
            // Создание таблицы пользователей
            String createUsersTable = """
                    CREATE TABLE IF NOT EXISTS users (
                        id SERIAL PRIMARY KEY,
                        username VARCHAR(50) UNIQUE NOT NULL,
                        password_hash VARCHAR(128) NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            // Создание таблицы коллекции
            String createCollectionTable = """
                    CREATE TABLE IF NOT EXISTS collection (
                        id SERIAL PRIMARY KEY,
                        key_name VARCHAR(100) NOT NULL,
                        name VARCHAR(100) NOT NULL,
                        coordinates_x INTEGER NOT NULL,
                        coordinates_y INTEGER NOT NULL,
                        creation_date TIMESTAMP NOT NULL,
                        impact_speed INTEGER NOT NULL,
                        weapon_type VARCHAR(20),
                        mood VARCHAR(20),
                        car_cool BOOLEAN NOT NULL,
                        minutes_of_waiting INTEGER NOT NULL,
                        owner_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            connection.createStatement().execute(createUsersTable);
            connection.createStatement().execute(createCollectionTable);

            logger.info("Database tables created successfully");
        } catch (SQLException e) {
            logger.severe("Error creating database tables: " + e.getMessage());
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Database connection pool closed");
        }
    }
}
