
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {

    private static final String NOTIFICATIONS_TABLE = """
            CREATE TABLE IF NOT EXISTS notifications (
              id BIGINT AUTO_INCREMENT PRIMARY KEY,
              event_type VARCHAR(50) NOT NULL,
              student_id INT NULL,
              student_name VARCHAR(255) NULL,
              subject_id BIGINT NULL,
              subject_name VARCHAR(255) NULL,
              course_id INT NULL,
              course_name VARCHAR(100) NULL,
              grade DOUBLE NULL,
              description VARCHAR(500) NOT NULL,
              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
              INDEX idx_notifications_created_at (created_at)
            )
            """;

    private static final String ACTIVITY_LOG_TABLE = """
            CREATE TABLE IF NOT EXISTS activity_log (
              id BIGINT AUTO_INCREMENT PRIMARY KEY,
              event_type VARCHAR(50) NOT NULL,
              student_id INT NULL,
              student_name VARCHAR(255) NULL,
              description VARCHAR(500) NOT NULL,
              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
              INDEX idx_activity_log_created_at (created_at)
            )
            """;

    private Database() {
    }

    /**
     * Crea de forma idempotente las tablas del patrón Observer.
     * No modifica ni elimina las tablas académicas existentes.
     */
    public static void initializeSchema() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(NOTIFICATIONS_TABLE);
            statement.execute(ACTIVITY_LOG_TABLE);

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not initialize Observer tables", exception);
        }
    }

    public static Connection getConnection() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver not found. Check Maven dependencies.",
                    e
            );
        }

        AppConfig config = AppConfig.getInstance();

        return DriverManager.getConnection(
                config.getDatabaseUrl(),
                config.getDatabaseUser(),
                config.getDatabasePassword()
        );
    }
}
