
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestiona la persistencia de matrículas en MySQL.
 */
public class EnrollmentRepository implements Repository<Enrollment, EnrollmentId> {

    @Override
    public Enrollment create(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments "
                + "(student_id, subject_id, course_id, study_hours, grade) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, enrollment.getStudentId());
            statement.setLong(2, enrollment.getSubjectId());
            statement.setInt(3, enrollment.getCourseId());
            statement.setDouble(4, enrollment.getStudyHours());

            if (enrollment.getGrade() == null) {
                statement.setNull(5, Types.DOUBLE);
            } else {
                statement.setDouble(5, enrollment.getGrade());
            }

            statement.executeUpdate();
            return enrollment;

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not create enrollment", exception);
        }
    }

    @Override
    public Enrollment findById(EnrollmentId id) {
        String sql = "SELECT e.student_id, e.subject_id, e.course_id, "
                + "e.study_hours, e.grade, c.name AS course_name "
                + "FROM enrollments e "
                + "LEFT JOIN courses c ON e.course_id = c.id "
                + "WHERE e.student_id = ? AND e.subject_id = ? AND e.course_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id.studentId());
            statement.setLong(2, id.subjectId());
            statement.setInt(3, id.courseId());

            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) {
                    return mapRow(rows);
                }
                return null;
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not read enrollment", exception);
        }
    }

    @Override
    public List<Enrollment> findAll() {
        String sql = "SELECT e.student_id, e.subject_id, e.course_id, "
                + "e.study_hours, e.grade, c.name AS course_name "
                + "FROM enrollments e "
                + "LEFT JOIN courses c ON e.course_id = c.id "
                + "ORDER BY e.student_id, e.course_id, e.subject_id";

        List<Enrollment> enrollments = new ArrayList<>();

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {

            while (rows.next()) {
                enrollments.add(mapRow(rows));
            }

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not read enrollments", exception);
        }

        return enrollments;
    }

    @Override
    public Enrollment update(EnrollmentId id, Enrollment enrollment) {
        String sql = "UPDATE enrollments SET study_hours = ?, grade = ? "
                + "WHERE student_id = ? AND subject_id = ? AND course_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, enrollment.getStudyHours());

            if (enrollment.getGrade() == null) {
                statement.setNull(2, Types.DOUBLE);
            } else {
                statement.setDouble(2, enrollment.getGrade());
            }

            statement.setInt(3, id.studentId());
            statement.setLong(4, id.subjectId());
            statement.setInt(5, id.courseId());

            int updated = statement.executeUpdate();

            if (updated == 0) {
                return null;
            }

            enrollment.setStudentId(id.studentId());
            enrollment.setSubjectId(id.subjectId());
            enrollment.setCourseId(id.courseId());

            return enrollment;

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not update enrollment", exception);
        }
    }

    @Override
    public boolean delete(EnrollmentId id) {
        String sql = "DELETE FROM enrollments "
                + "WHERE student_id = ? AND subject_id = ? AND course_id = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id.studentId());
            statement.setLong(2, id.subjectId());
            statement.setInt(3, id.courseId());

            return statement.executeUpdate() > 0;

        } catch (SQLException exception) {
            throw new IllegalStateException("Could not delete enrollment", exception);
        }
    }

    /**
     * Recupera todas las matrículas de un estudiante
     * utilizando una conexión existente.
     */
    List<Enrollment> findByStudentId(Connection connection, int studentId)
            throws SQLException {

        String sql = "SELECT e.student_id, e.subject_id, e.course_id, "
                + "e.study_hours, e.grade, c.name AS course_name "
                + "FROM enrollments e "
                + "LEFT JOIN courses c ON e.course_id = c.id "
                + "WHERE e.student_id = ?";

        List<Enrollment> enrollments = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    enrollments.add(mapRow(rows));
                }
            }
        }

        return enrollments;
    }

    /**
     * Guarda las matrículas de un estudiante utilizando
     * una conexión y transacción existentes.
     */
    void saveForStudent(Connection connection, Student student)
            throws SQLException {

        int studentId = student.getId();

        Map<String, Double> existingGrades =
                loadExistingGrades(connection, studentId);

        String deleteSql = "DELETE FROM enrollments WHERE student_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(deleteSql)) {
            statement.setInt(1, studentId);
            statement.executeUpdate();
        }

        if (student.getEnrollments() == null ||
                student.getEnrollments().isEmpty()) {
            return;
        }

        String insertSql = "INSERT INTO enrollments "
                + "(student_id, subject_id, course_id, study_hours, grade) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(insertSql)) {

            for (Enrollment enrollment : student.getEnrollments()) {

                enrollment.setStudentId(studentId);

                statement.setInt(1, studentId);
                statement.setLong(2, enrollment.getSubjectId());
                statement.setInt(3, enrollment.getCourseId());
                statement.setDouble(4, enrollment.getStudyHours());

                Double grade = enrollment.getGrade();

                if (grade == null) {
                    grade = existingGrades.get(
                            enrollment.getSubjectId() + "-" +
                            enrollment.getCourseId());
                }

                if (grade == null) {
                    statement.setNull(5, Types.DOUBLE);
                } else {
                    statement.setDouble(5, grade);
                }

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    /**
     * Recupera las calificaciones existentes de un estudiante.
     */
    private Map<String, Double> loadExistingGrades(
            Connection connection, int studentId) throws SQLException {

        Map<String, Double> grades = new HashMap<>();

        String sql = "SELECT subject_id, course_id, grade FROM enrollments "
                + "WHERE student_id = ? AND grade IS NOT NULL";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    grades.put(
                            rows.getLong("subject_id") + "-" +
                            rows.getInt("course_id"),
                            rows.getDouble("grade")
                    );
                }
            }
        }

        return grades;
    }

    /**
     * Convierte una fila de MySQL en un objeto Enrollment.
     */
    private Enrollment mapRow(ResultSet rows) throws SQLException {

        Object gradeValue = rows.getObject("grade");
        String courseName = rows.getString("course_name");

        Enrollment enrollment = new Enrollment(
                rows.getLong("subject_id"),
                rows.getInt("course_id"),
                rows.getDouble("study_hours"),
                gradeValue == null ? null : rows.getDouble("grade")
        );

        enrollment.setStudentId(rows.getInt("student_id"));
        enrollment.setCourse(courseName);
        enrollment.setAcademicYear(courseName);

        return enrollment;
    }
}
