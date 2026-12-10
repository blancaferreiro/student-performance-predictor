package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryContractsTest {

    private final InMemoryStudentRepository studentRepository =
            new InMemoryStudentRepository();
    private final InMemorySubjectRepository subjectRepository =
            new InMemorySubjectRepository();
    private final InMemoryCourseRepository courseRepository =
            new InMemoryCourseRepository();
    private final InMemoryEnrollmentRepository enrollmentRepository =
            new InMemoryEnrollmentRepository();

    @Test
    void studentRepositoryFindAllNeverReturnsNull() {
        assertNotNull(studentRepository.findAll());
    }

    @Test
    void studentRepositoryFindAllReturnsEmptyList() {
        assertTrue(studentRepository.findAll().isEmpty());
    }

    @Test
    void studentRepositoryCannotCreateNullStudent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> studentRepository.create(null)
        );
    }

    @Test
    void studentRepositoryCreatesStudentWithId() {
        Student created = studentRepository.create(new Student(0, "Ana", 10));

        assertTrue(created.getId() > 0);
        assertSame(created, studentRepository.findById(created.getId()));
    }

    @Test
    void studentRepositoryFindByIdReturnsExistingStudent() {
        Student created = studentRepository.create(new Student(0, "Ana", 10));

        Student found = studentRepository.findById(created.getId());

        assertNotNull(found);
        assertEquals("Ana", found.getName());
    }

    @Test
    void studentRepositoryDeleteRemovesStudent() {
        Student created = studentRepository.create(new Student(0, "Ana", 10));

        assertTrue(studentRepository.delete(created.getId()));
        assertNull(studentRepository.findById(created.getId()));
    }

    @Test
    void subjectRepositoryFindAllNeverReturnsNull() {
        assertNotNull(subjectRepository.findAll());
    }

    @Test
    void subjectRepositoryFindAllReturnsEmptyList() {
        assertTrue(subjectRepository.findAll().isEmpty());
    }

    @Test
    void subjectRepositoryCannotCreateNullSubject() {
        assertThrows(
                IllegalArgumentException.class,
                () -> subjectRepository.create(null)
        );
    }

    @Test
    void subjectRepositoryCreatesSubjectWithId() {
        Subject created = subjectRepository.create(
                new Subject(0, "Algoritmos", Difficulty.MEDIUM));

        assertTrue(created.getId() > 0);
        assertSame(created, subjectRepository.findById(created.getId()));
    }

    @Test
    void subjectRepositoryFindByIdReturnsExistingSubject() {
        Subject created = subjectRepository.create(
                new Subject(0, "Algoritmos", Difficulty.MEDIUM));

        Subject found = subjectRepository.findById(created.getId());

        assertNotNull(found);
        assertEquals("Algoritmos", found.getName());
    }

    @Test
    void subjectRepositoryUpdateModifiesSubject() {
        Subject created = subjectRepository.create(
                new Subject(0, "Algoritmos", Difficulty.MEDIUM));

        Subject updated = subjectRepository.update(
                created.getId(),
                new Subject(created.getId(), "Algoritmos II", Difficulty.HARD)
        );

        assertNotNull(updated);
        assertEquals("Algoritmos II", updated.getName());
        assertEquals(
                "Algoritmos II",
                subjectRepository.findById(created.getId()).getName()
        );
    }

    @Test
    void courseRepositoryFindAllNeverReturnsNull() {
        assertNotNull(courseRepository.findAll());
    }

    @Test
    void courseRepositoryFindAllReturnsEmptyList() {
        assertTrue(courseRepository.findAll().isEmpty());
    }

    @Test
    void courseRepositoryCannotCreateNullCourse() {
        assertThrows(
                IllegalArgumentException.class,
                () -> courseRepository.create(null)
        );
    }

    @Test
    void courseRepositoryCreatesCourseWithId() {
        Course created = courseRepository.create(
                new Course(0, "2025-2026", "2025-09-01", "2026-06-30"));

        assertTrue(created.getId() > 0);
        assertSame(created, courseRepository.findById(created.getId()));
    }

    @Test
    void courseRepositoryFindByIdReturnsExistingCourse() {
        Course created = courseRepository.create(
                new Course(0, "2025-2026", "2025-09-01", "2026-06-30"));

        Course found = courseRepository.findById(created.getId());

        assertNotNull(found);
        assertEquals("2025-2026", found.getName());
    }

    @Test
    void courseRepositoryDeleteRemovesCourse() {
        Course created = courseRepository.create(
                new Course(0, "2025-2026", "2025-09-01", "2026-06-30"));

        assertTrue(courseRepository.delete(created.getId()));
        assertNull(courseRepository.findById(created.getId()));
    }

    @Test
    void enrollmentRepositoryFindAllNeverReturnsNull() {
        assertNotNull(enrollmentRepository.findAll());
    }

    @Test
    void enrollmentRepositoryFindAllReturnsEmptyList() {
        assertTrue(enrollmentRepository.findAll().isEmpty());
    }

    @Test
    void enrollmentRepositoryCannotCreateNullEnrollment() {
        assertThrows(
                IllegalArgumentException.class,
                () -> enrollmentRepository.create(null)
        );
    }

    @Test
    void enrollmentRepositoryCreatesEnrollmentWithId() {
        Enrollment enrollment = enrollment(1, 2L, 3, 10, null);

        Enrollment created = enrollmentRepository.create(enrollment);
        EnrollmentId id = new EnrollmentId(1, 2L, 3);

        assertSame(created, enrollmentRepository.findById(id));
    }

    @Test
    void enrollmentRepositoryFindByIdReturnsExistingEnrollment() {
        Enrollment enrollment = enrollment(1, 2L, 3, 10, 7.5);
        enrollmentRepository.create(enrollment);

        Enrollment found = enrollmentRepository.findById(
                new EnrollmentId(1, 2L, 3));

        assertNotNull(found);
        assertEquals(7.5, found.getGrade(), 0.001);
    }

    @Test
    void enrollmentRepositoryUpdateModifiesEnrollment() {
        enrollmentRepository.create(enrollment(1, 2L, 3, 10, null));

        Enrollment updated = enrollmentRepository.update(
                new EnrollmentId(1, 2L, 3),
                enrollment(1, 2L, 3, 20, 9.0)
        );

        assertNotNull(updated);
        assertEquals(20, updated.getStudyHours(), 0.001);
        assertEquals(
                9.0,
                enrollmentRepository.findById(
                        new EnrollmentId(1, 2L, 3)).getGrade(),
                0.001
        );
    }

    private Enrollment enrollment(
            int studentId,
            Long subjectId,
            int courseId,
            double studyHours,
            Double grade) {

        Enrollment enrollment = new Enrollment(
                subjectId, courseId, studyHours, grade);
        enrollment.setStudentId(studentId);
        return enrollment;
    }
}
