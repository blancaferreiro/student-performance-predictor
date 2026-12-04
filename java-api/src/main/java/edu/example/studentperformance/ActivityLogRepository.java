package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistencia del historial de actividad académica en MySQL.
 */
public class ActivityLogRepository implements Repository<ActivityLogEntry, Long> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public ActivityLogEntry create(ActivityLogEntry entry) {
        String sql = "INSERT INTO activity_log "
                + "(event_type, student_id, student_name, description, "
                + "created_at) VALUES (?, ?, ?, ?, ?)";

        Timestamp createdAt = timestamp(entry.getCreatedAt());

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, entry.getType().name());

            if (entry.getStudentId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, entry.getStudentId());
            }

            statement.setString(3, entry.getStudentName());
            statement.setString(4, entry.getDescription());
            statement.setTimestamp(5, createdAt);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    entry.setId(keys.getLong(1));
                }
            }

            entry.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));

            return entry;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not create activity log entry", exception);
        }
    }

    @Override
    public ActivityLogEntry findById(Long id) {
        String sql = "SELECT * FROM activity_log WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapRow(rows) : null;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not read activity log entry", exception);
        }
    }

    @Override
    public List<ActivityLogEntry> findAll() {
        String sql = "SELECT * FROM activity_log "
                + "ORDER BY created_at DESC, id DESC";

        List<ActivityLogEntry> entries = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                entries.add(mapRow(rows));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not read activity log", exception);
        }

        return entries;
    }

    @Override
    public ActivityLogEntry update(Long id, ActivityLogEntry entry) {
        String sql = "UPDATE activity_log SET event_type = ?, student_id = ?, "
                + "student_name = ?, description = ?, created_at = ? "
                + "WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, entry.getType().name());

            if (entry.getStudentId() == null) {
                statement.setNull(2, Types.INTEGER);
            } else {
                statement.setInt(2, entry.getStudentId());
            }

            statement.setString(3, entry.getStudentName());
            statement.setString(4, entry.getDescription());
            statement.setTimestamp(5, timestamp(entry.getCreatedAt()));
            statement.setLong(6, id);

            if (statement.executeUpdate() == 0) {
                return null;
            }

            entry.setId(id);
            return entry;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not update activity log entry", exception);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM activity_log WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not delete activity log entry", exception);
        }
    }

    private ActivityLogEntry mapRow(ResultSet rows) throws SQLException {
        ActivityLogEntry entry = new ActivityLogEntry();

        entry.setId(rows.getLong("id"));
        entry.setType(
                AcademicEventType.valueOf(rows.getString("event_type")));

        if (rows.getObject("student_id") != null) {
            entry.setStudentId(rows.getInt("student_id"));
        }

        entry.setStudentName(rows.getString("student_name"));
        entry.setDescription(rows.getString("description"));

        Timestamp createdAt = rows.getTimestamp("created_at");
        if (createdAt != null) {
            entry.setCreatedAt(
                    createdAt.toLocalDateTime().format(DATE_FORMAT));
        }

        return entry;
    }

    private Timestamp timestamp(String value) {
        if (value == null || value.isBlank()) {
            return Timestamp.valueOf(LocalDateTime.now());
        }

        return Timestamp.valueOf(value);
    }
}
