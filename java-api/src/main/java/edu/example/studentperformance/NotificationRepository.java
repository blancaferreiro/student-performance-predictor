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
 * Persistencia de notificaciones académicas en MySQL.
 */
public class NotificationRepository implements Repository<Notification, Long> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Notification create(Notification notification) {
        String sql = "INSERT INTO notifications "
                + "(event_type, student_id, student_name, subject_id, "
                + "subject_name, course_id, course_name, grade, description, "
                + "created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Timestamp createdAt = timestamp(notification.getCreatedAt());

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, notification.getType().name());

            setNullableInt(statement, 2, notification.getStudentId());
            statement.setString(3, notification.getStudentName());
            setNullableLong(statement, 4, notification.getSubjectId());
            statement.setString(5, notification.getSubjectName());
            setNullableInt(statement, 6, notification.getCourseId());
            statement.setString(7, notification.getCourseName());

            if (notification.getGrade() == null) {
                statement.setNull(8, Types.DOUBLE);
            } else {
                statement.setDouble(8, notification.getGrade());
            }

            statement.setString(9, notification.getDescription());
            statement.setTimestamp(10, createdAt);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    notification.setId(keys.getLong(1));
                }
            }

            notification.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));

            return notification;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not create notification", exception);
        }
    }

    @Override
    public Notification findById(Long id) {
        String sql = "SELECT * FROM notifications WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? mapRow(rows) : null;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not read notification", exception);
        }
    }

    @Override
    public List<Notification> findAll() {
        String sql = "SELECT * FROM notifications "
                + "ORDER BY created_at DESC, id DESC";

        List<Notification> notifications = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                notifications.add(mapRow(rows));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not read notifications", exception);
        }

        return notifications;
    }

    @Override
    public Notification update(Long id, Notification notification) {
        String sql = "UPDATE notifications SET event_type = ?, student_id = ?, "
                + "student_name = ?, subject_id = ?, subject_name = ?, "
                + "course_id = ?, course_name = ?, grade = ?, description = ?, "
                + "created_at = ? WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, notification.getType().name());
            setNullableInt(statement, 2, notification.getStudentId());
            statement.setString(3, notification.getStudentName());
            setNullableLong(statement, 4, notification.getSubjectId());
            statement.setString(5, notification.getSubjectName());
            setNullableInt(statement, 6, notification.getCourseId());
            statement.setString(7, notification.getCourseName());

            if (notification.getGrade() == null) {
                statement.setNull(8, Types.DOUBLE);
            } else {
                statement.setDouble(8, notification.getGrade());
            }

            statement.setString(9, notification.getDescription());
            statement.setTimestamp(10, timestamp(notification.getCreatedAt()));
            statement.setLong(11, id);

            if (statement.executeUpdate() == 0) {
                return null;
            }

            notification.setId(id);
            return notification;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not update notification", exception);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM notifications WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new IllegalStateException(
                    "Could not delete notification", exception);
        }
    }

    private Notification mapRow(ResultSet rows) throws SQLException {
        Notification notification = new Notification();

        notification.setId(rows.getLong("id"));
        notification.setType(
                AcademicEventType.valueOf(rows.getString("event_type")));

        if (rows.getObject("student_id") != null) {
            notification.setStudentId(rows.getInt("student_id"));
        }

        notification.setStudentName(rows.getString("student_name"));

        if (rows.getObject("subject_id") != null) {
            notification.setSubjectId(rows.getLong("subject_id"));
        }

        notification.setSubjectName(rows.getString("subject_name"));

        if (rows.getObject("course_id") != null) {
            notification.setCourseId(rows.getInt("course_id"));
        }

        notification.setCourseName(rows.getString("course_name"));

        if (rows.getObject("grade") != null) {
            notification.setGrade(rows.getDouble("grade"));
        }

        notification.setDescription(rows.getString("description"));

        Timestamp createdAt = rows.getTimestamp("created_at");
        if (createdAt != null) {
            notification.setCreatedAt(
                    createdAt.toLocalDateTime().format(DATE_FORMAT));
        }

        return notification;
    }

    private Timestamp timestamp(String value) {
        if (value == null || value.isBlank()) {
            return Timestamp.valueOf(LocalDateTime.now());
        }

        return Timestamp.valueOf(value);
    }

    private void setNullableInt(
            PreparedStatement statement, int index, Integer value)
            throws SQLException {

        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private void setNullableLong(
            PreparedStatement statement, int index, Long value)
            throws SQLException {

        if (value == null) {
            statement.setNull(index, Types.BIGINT);
        } else {
            statement.setLong(index, value);
        }
    }
}
