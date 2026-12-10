package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación en memoria del repositorio de matrículas, pensada para
 * pruebas unitarias independientes de MySQL. El identificador es la clave
 * compuesta (estudiante, asignatura, curso).
 */
public class InMemoryEnrollmentRepository
        implements Repository<Enrollment, EnrollmentId> {

    private final Map<EnrollmentId, Enrollment> enrollments =
            new LinkedHashMap<>();

    @Override
    public Enrollment create(Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment is required");
        }

        EnrollmentId id = idOf(enrollment);

        if (enrollments.containsKey(id)) {
            throw new IllegalArgumentException("This enrollment already exists");
        }

        enrollments.put(id, enrollment);
        return enrollment;
    }

    @Override
    public Enrollment findById(EnrollmentId id) {
        if (id == null) {
            return null;
        }
        return enrollments.get(id);
    }

    @Override
    public List<Enrollment> findAll() {
        return new ArrayList<>(enrollments.values());
    }

    @Override
    public Enrollment update(EnrollmentId id, Enrollment enrollment) {
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment is required");
        }

        if (id == null || !enrollments.containsKey(id)) {
            return null;
        }

        enrollment.setStudentId(id.studentId());
        enrollment.setSubjectId(id.subjectId());
        enrollment.setCourseId(id.courseId());
        enrollments.put(id, enrollment);
        return enrollment;
    }

    @Override
    public boolean delete(EnrollmentId id) {
        if (id == null) {
            return false;
        }
        return enrollments.remove(id) != null;
    }

    private EnrollmentId idOf(Enrollment enrollment) {
        if (enrollment.getStudentId() == null
                || enrollment.getSubjectId() == null
                || enrollment.getCourseId() == null) {
            throw new IllegalArgumentException(
                    "Enrollment identifiers are required");
        }

        return new EnrollmentId(
                enrollment.getStudentId(),
                enrollment.getSubjectId(),
                enrollment.getCourseId());
    }
}
