package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SystemEntitiesTest {

    @Test
    void studentCanBeCreatedWithValidData() {
        Student student = new Student(1, "Ana", 12.5);

        assertEquals(1, student.getId());
        assertEquals("Ana", student.getName());
        assertEquals(12.5, student.getStudyHours(), 0.001);
    }

    @Test
    void studentCannotBeCreatedWithNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Student(1, null, 10)
        );
    }

    @Test
    void studentCannotBeCreatedWithEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Student(1, "", 10)
        );
    }

    @Test
    void studentCannotBeCreatedWithBlankName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Student(1, "   ", 10)
        );
    }

    @Test
    void studentNameCanBeUpdated() {
        Student student = new Student(1, "Ana", 10);

        student.setName("Luis");

        assertEquals("Luis", student.getName());
    }

    @Test
    void studentNameCannotBeUpdatedToNull() {
        Student student = new Student(1, "Ana", 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> student.setName(null)
        );
    }

    @Test
    void studentNameCannotBeUpdatedToEmpty() {
        Student student = new Student(1, "Ana", 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> student.setName("")
        );
    }

    @Test
    void subjectCanBeCreatedWithValidData() {
        Subject subject = new Subject(1, "Algoritmos", Difficulty.MEDIUM);

        assertEquals(1, subject.getId());
        assertEquals("Algoritmos", subject.getName());
        assertEquals(Difficulty.MEDIUM, subject.getDifficulty());
    }

    @Test
    void subjectCannotBeCreatedWithNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Subject(1, null, Difficulty.MEDIUM)
        );
    }

    @Test
    void subjectCannotBeCreatedWithEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Subject(1, "", Difficulty.MEDIUM)
        );
    }

    @Test
    void subjectCannotBeCreatedWithNullDifficulty() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Subject(1, "Algoritmos", (Difficulty) null)
        );
    }

    @Test
    void subjectAcceptsEasyDifficulty() {
        Subject subject = new Subject(1, "Algoritmos", Difficulty.EASY);

        assertEquals(Difficulty.EASY, subject.getDifficulty());
    }

    @Test
    void subjectAcceptsMediumDifficulty() {
        Subject subject = new Subject(1, "Algoritmos", Difficulty.MEDIUM);

        assertEquals(Difficulty.MEDIUM, subject.getDifficulty());
    }

    @Test
    void subjectAcceptsHardDifficulty() {
        Subject subject = new Subject(1, "Algoritmos", Difficulty.HARD);

        assertEquals(Difficulty.HARD, subject.getDifficulty());
    }

    @Test
    void subjectRejectsInvalidDifficulty() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Subject(1, "Algoritmos", "EXTREME")
        );
    }

    @Test
    void courseCanBeCreatedWithValidData() {
        Course course = new Course(
                1, "2025-2026", "2025-09-01", "2026-06-30");

        assertEquals(1, course.getId());
        assertEquals("2025-2026", course.getName());
        assertEquals("2025-09-01", course.getStartDate());
        assertEquals("2026-06-30", course.getEndDate());
    }

    @Test
    void courseCannotBeCreatedWithNullName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(1, null, "2025-09-01", "2026-06-30")
        );
    }

    @Test
    void courseCannotBeCreatedWithEmptyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(1, "", "2025-09-01", "2026-06-30")
        );
    }

    @Test
    void courseCannotBeCreatedWithNullStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(1, "2025-2026", null, "2026-06-30")
        );
    }

    @Test
    void courseCannotBeCreatedWithNullEndDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(1, "2025-2026", "2025-09-01", null)
        );
    }

    @Test
    void courseEndDateCannotBeBeforeStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(
                        1, "2025-2026", "2026-06-30", "2025-09-01")
        );
    }

    @Test
    void courseEndDateCannotEqualStartDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Course(
                        1, "2025-2026", "2025-09-01", "2025-09-01")
        );
    }

    @Test
    void enrollmentCanBeCreatedWithValidData() {
        Enrollment enrollment = new Enrollment(1L, 1, 10, 8.5);

        assertEquals(1L, enrollment.getSubjectId());
        assertEquals(1, enrollment.getCourseId());
        assertEquals(10, enrollment.getStudyHours(), 0.001);
        assertEquals(8.5, enrollment.getGrade(), 0.001);
    }

    @Test
    void enrollmentAcceptsZeroStudyHours() {
        Enrollment enrollment = new Enrollment(1L, 1, 0, null);

        assertEquals(0, enrollment.getStudyHours(), 0.001);
    }

    @Test
    void enrollmentRejectsNegativeStudyHours() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Enrollment(1L, 1, -1, null)
        );
    }

    @Test
    void enrollmentCanBeCreatedWithoutGrade() {
        Enrollment enrollment = new Enrollment(1L, 1, 10, null);

        assertNull(enrollment.getGrade());
    }

    @Test
    void enrollmentAcceptsZeroGrade() {
        Enrollment enrollment = new Enrollment(1L, 1, 10, 0.0);

        assertNotNull(enrollment.getGrade());
        assertEquals(0.0, enrollment.getGrade(), 0.001);
    }

    @Test
    void enrollmentAcceptsMaximumGrade() {
        Enrollment enrollment = new Enrollment(1L, 1, 10, 10.0);

        assertEquals(10.0, enrollment.getGrade(), 0.001);
    }

    @Test
    void enrollmentRejectsNegativeGrade() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Enrollment(1L, 1, 10, -0.1)
        );
    }

    @Test
    void enrollmentRejectsGradeAboveTen() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Enrollment(1L, 1, 10, 10.1)
        );
    }
}
