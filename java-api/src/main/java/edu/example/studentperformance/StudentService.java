
package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

public class StudentService {

    private final StudentRepository repository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final AcademicEventPublisher eventPublisher;

    public StudentService(
            StudentRepository repository,
            SubjectRepository subjectRepository,
            CourseRepository courseRepository,
            AcademicEventPublisher eventPublisher) {

        this.repository = repository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudent(int id) {
        Student student = repository.findById(id);

        if (student == null) {
            throw new NoSuchElementException("Student not found");
        }

        return student;
    }

    public Student createStudent(Student student) {
        if (student != null && student.getEnrollments() == null) {
            student.setEnrollments(new ArrayList<>());
        }

        validateStudent(student);

        Student created = repository.create(student);

        publishEnrollmentChanges(
                created,
                List.of(),
                created.getEnrollments()
        );

        return created;
    }

    public Student updateStudent(int id, Student student) {
        Student existing = repository.findById(id);

        if (existing == null) {
            throw new NoSuchElementException("Student not found");
        }

        if (student != null && student.getEnrollments() == null) {
            student.setEnrollments(existing.getEnrollments());
        }

        validateStudent(student);

        List<Enrollment> previousEnrollments =
                existing.getEnrollments() == null
                        ? List.of()
                        : new ArrayList<>(existing.getEnrollments());

        Student updated = repository.update(id, student);

        if (updated == null) {
            throw new NoSuchElementException("Student not found");
        }

        Student saved = repository.findById(id);
        Student eventStudent = saved == null ? updated : saved;

        publishEnrollmentChanges(
                eventStudent,
                previousEnrollments,
                eventStudent.getEnrollments()
        );

        return updated;
    }

    public boolean deleteStudent(int id) {
        if (!repository.delete(id)) {
            throw new NoSuchElementException("Student not found");
        }

        return true;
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

    private void validateStudent(Student student) {

        if (student == null) {
            throw new IllegalArgumentException("Student is required");
        }

        if (student.getName() == null
                || student.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required");
        }

        if (!Double.isFinite(student.getStudyHours())
                || student.getStudyHours() < 0) {
            throw new IllegalArgumentException("Study hours must be a non-negative number");
        }

        List<Enrollment> enrollments = student.getEnrollments();

        if (enrollments == null) {
            throw new IllegalArgumentException("Enrollments are required");
        }

        Set<String> enrollmentKeys = new HashSet<>();

        for (Enrollment enrollment : enrollments) {

            if (enrollment == null) {
                throw new IllegalArgumentException("Enrollment is required");
            }

            Long subjectId = enrollment.getSubjectId();
            Integer courseId = enrollment.getCourseId();

            if (subjectId == null || subjectId <= 0) {
                throw new IllegalArgumentException("Invalid subject ID");
            }

            if (courseId == null || courseId <= 0) {
                throw new IllegalArgumentException("Invalid course ID");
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
                        "Enrollment study hours must be non-negative"
                );
            }

            Double grade = enrollment.getGrade();

            if (grade != null
                    && (!Double.isFinite(grade) || grade < 0 || grade > 10)) {
                throw new IllegalArgumentException(
                        "Grade must be between 0 and 10"
                );
            }

            String key = subjectId + "-" + courseId;

            if (!enrollmentKeys.add(key)) {
                throw new IllegalArgumentException(
                        "Duplicate enrollment for the same subject and course"
                );
            }
        }
    }
}
