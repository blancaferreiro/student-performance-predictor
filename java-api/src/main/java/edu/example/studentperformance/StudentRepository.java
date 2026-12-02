
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository implements Repository<Student, Integer> {

    private final EnrollmentRepository enrollmentRepository =
            new EnrollmentRepository();

    @Override
    public List<Student> findAll() {
        String sql = "SELECT id, name, study_hours FROM students ORDER BY id";
        List<Student> students = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                students.add(toStudent(rows));
            }

            for (Student student : students) {
                loadEnrollments(connection, student);
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not read students", exception);
        }

        return students;
    }

    @Override
    public Student findById(Integer id) {
        String sql = "SELECT id, name, study_hours FROM students WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            Student student = null;

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    student = toStudent(rows);
                }
            }

            if (student != null) {
                loadEnrollments(connection, student);
            }

            return student;

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not read student " + id, exception);
        }
    }

    @Override
    public Student create(Student student) {
        String sql = "INSERT INTO students (name, study_hours) VALUES (?, ?)";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, student.getName());
                    statement.setDouble(2, student.getStudyHours());
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (keys.next()) {
                            student.setId(keys.getInt(1));
                        }
                    }
                }

                enrollmentRepository.saveForStudent(connection, student);

                connection.commit();

                return student;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create student", exception);
        }
    }

    @Override
    public Student update(Integer id, Student student) {
        String sql = "UPDATE students SET name = ?, study_hours = ? WHERE id = ?";

        try (Connection connection = Database.getConnection()) {
            connection.setAutoCommit(false);

            try {
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, student.getName());
                    statement.setDouble(2, student.getStudyHours());
                    statement.setInt(3, id);
                    statement.executeUpdate();
                }

                student.setId(id);

                enrollmentRepository.saveForStudent(connection, student);

                connection.commit();

                return student;

            } catch (SQLException | RuntimeException exception) {
                connection.rollback();
                throw exception;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not update student " + id, exception);
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not delete student " + id, exception);
        }
    }

    /**
     * Delega la recuperación de matrículas en EnrollmentRepository.
     */
    private void loadEnrollments(Connection connection, Student student)
            throws SQLException {

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(connection, student.getId());

        student.setEnrollments(enrollments);
    }

    private Student toStudent(ResultSet rows) throws SQLException {
        return new Student(
                rows.getInt("id"),
                rows.getString("name"),
                rows.getDouble("study_hours")
        );
    }
}
