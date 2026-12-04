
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
    private final AcademicEventPublisher eventPublisher;

    public EnrollmentService(
            EnrollmentRepository repository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            CourseRepository courseRepository,
            AcademicEventPublisher eventPublisher) {

        this.repository = repository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.eventPublisher = eventPublisher;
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

        Enrollment created = repository.create(enrollment);

        Student student = studentRepository.findById(
                created.getStudentId()
        );

        publishEnrollmentChanges(student, List.of(), List.of(created));

        return created;
    }

    public Enrollment updateEnrollment(
            EnrollmentId id,
            Enrollment enrollment) {

        Enrollment existing = repository.findById(id);

        if (existing == null) {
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

        Student student = studentRepository.findById(id.studentId());

        publishEnrollmentChanges(
                student,
                List.of(existing),
                List.of(updated)
        );

        return updated;
    }

    public void deleteEnrollment(EnrollmentId id) {
        if (!repository.delete(id)) {
            throw new NoSuchElementException("Enrollment not found");
        }
    }

    private void publishEnrollmentChanges(
            Student student,
            List<Enrollment> before,
            List<Enrollment> after) {

        List<AcademicEvent> events = EnrollmentEventDetector.detect(
                student,
                before,
                after,
                subjectId -> {
                    Subject subject = subjectRepository.findById(
                            subjectId.longValue());
                    return subject == null ? null : subject.getName();
                },
                courseId -> {
                    Course course = courseRepository.findById(courseId);
                    return course == null ? null : course.getName();
                }
        );

        eventPublisher.publishAll(events);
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
