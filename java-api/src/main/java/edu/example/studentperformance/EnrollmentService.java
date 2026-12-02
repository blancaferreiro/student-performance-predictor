
package edu.example.studentperformance;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Reglas de negocio de las matrículas (HU-01).
 */
public class EnrollmentService {

    private final EnrollmentRepository repository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(
            EnrollmentRepository repository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            CourseRepository courseRepository) {

        this.repository = repository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
    }

    public List<Enrollment> getAllEnrollments() {
        return repository.findAll();
    }

    public Enrollment getEnrollment(EnrollmentId id) {
        Enrollment enrollment = repository.findById(id);

        if (enrollment == null) {
            throw new NoSuchElementException("Enrollment not found");
        }

        return enrollment;
    }

    public Enrollment createEnrollment(Enrollment enrollment) {
        validateEnrollment(enrollment);

        EnrollmentId id = new EnrollmentId(
                enrollment.getStudentId(),
                enrollment.getSubjectId(),
                enrollment.getCourseId()
        );

        if (repository.findById(id) != null) {
            throw new IllegalArgumentException(
                    "This enrollment already exists"
            );
        }

        return repository.create(enrollment);
    }

    public Enrollment updateEnrollment(
            EnrollmentId id,
            Enrollment enrollment) {

        if (repository.findById(id) == null) {
            throw new NoSuchElementException("Enrollment not found");
        }

        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment is required");
        }

        if (!id.studentId().equals(enrollment.getStudentId())
                || !id.subjectId().equals(enrollment.getSubjectId())
                || !id.courseId().equals(enrollment.getCourseId())) {
            throw new IllegalArgumentException(
                    "Enrollment identifiers cannot be changed"
            );
        }

        validateEnrollment(enrollment);

        Enrollment updated = repository.update(id, enrollment);

        if (updated == null) {
            throw new NoSuchElementException("Enrollment not found");
        }

        return updated;
    }

    public void deleteEnrollment(EnrollmentId id) {
        if (!repository.delete(id)) {
            throw new NoSuchElementException("Enrollment not found");
        }
    }

    private void validateEnrollment(Enrollment enrollment) {

        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment is required");
        }

        Integer studentId = enrollment.getStudentId();
        Long subjectId = enrollment.getSubjectId();
        Integer courseId = enrollment.getCourseId();

        if (studentId == null || studentId <= 0) {
            throw new IllegalArgumentException("Invalid student ID");
        }

        if (subjectId == null || subjectId <= 0) {
            throw new IllegalArgumentException("Invalid subject ID");
        }

        if (courseId == null || courseId <= 0) {
            throw new IllegalArgumentException("Invalid course ID");
        }

        if (studentRepository.findById(studentId) == null) {
            throw new IllegalArgumentException("Student not found");
        }

        if (!subjectRepository.existsById(subjectId)) {
            throw new IllegalArgumentException("Subject not found");
        }

        if (courseRepository.findById(courseId) == null) {
            throw new IllegalArgumentException("Course not found");
        }

        if (!Double.isFinite(enrollment.getStudyHours())
                || enrollment.getStudyHours() < 0) {
            throw new IllegalArgumentException(
                    "Study hours must be a non-negative number"
            );
        }

        Double grade = enrollment.getGrade();

        if (grade != null
                && (!Double.isFinite(grade) || grade < 0 || grade > 10)) {
            throw new IllegalArgumentException(
                    "Grade must be between 0 and 10"
            );
        }
    }
}
