package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnrollmentEventDetectorTest {

    private final Student student = new Student(1, "Ana", 10);

    @Test
    void newEnrollmentWithGradeEmitsEnrollmentAndGradeEvents() {
        Enrollment enrollment = enrollment(1L, 1, 12, 8.5);

        List<AcademicEvent> events = detect(List.of(), List.of(enrollment));

        assertEquals(2, events.size());
        assertEquals(AcademicEventType.ENROLLMENT_CREATED, events.get(0).getType());
        assertEquals(AcademicEventType.GRADE_REGISTERED, events.get(1).getType());
        assertTrue(events.get(0).getDescription().contains("New enrollment"));
        assertTrue(events.get(1).getDescription().contains("8.5"));
    }

    @Test
    void newEnrollmentWithoutGradeEmitsOnlyEnrollmentEvent() {
        Enrollment enrollment = enrollment(1L, 1, 12, null);

        List<AcademicEvent> events = detect(List.of(), List.of(enrollment));

        assertEquals(1, events.size());
        assertEquals(AcademicEventType.ENROLLMENT_CREATED, events.get(0).getType());
    }

    @Test
    void gradeRegisteredWhenPreviousGradeWasNull() {
        Enrollment before = enrollment(1L, 1, 12, null);
        Enrollment after = enrollment(1L, 1, 12, 7.0);

        List<AcademicEvent> events = detect(List.of(before), List.of(after));

        assertEquals(1, events.size());
        assertEquals(AcademicEventType.GRADE_REGISTERED, events.get(0).getType());
    }

    @Test
    void gradeUpdatedWhenValueChanges() {
        Enrollment before = enrollment(1L, 1, 12, 6.0);
        Enrollment after = enrollment(1L, 1, 12, 8.0);

        List<AcademicEvent> events = detect(List.of(before), List.of(after));

        assertEquals(1, events.size());
        assertEquals(AcademicEventType.GRADE_UPDATED, events.get(0).getType());
        assertTrue(events.get(0).getDescription().contains("6.0"));
        assertTrue(events.get(0).getDescription().contains("8.0"));
    }

    @Test
    void studyHoursChangeDoesNotEmitEvents() {
        Enrollment before = enrollment(1L, 1, 12, 8.0);
        Enrollment after = enrollment(1L, 1, 20, 8.0);

        List<AcademicEvent> events = detect(List.of(before), List.of(after));

        assertTrue(events.isEmpty());
    }

    @Test
    void identicalEnrollmentDoesNotEmitEvents() {
        Enrollment before = enrollment(1L, 1, 12, 8.0);
        Enrollment after = enrollment(1L, 1, 12, 8.0);

        List<AcademicEvent> events = detect(List.of(before), List.of(after));

        assertTrue(events.isEmpty());
    }

    private List<AcademicEvent> detect(
            List<Enrollment> before,
            List<Enrollment> after) {

        return EnrollmentEventDetector.detect(
                student,
                before,
                after,
                subjectId -> "Subject " + subjectId,
                courseId -> "Course " + courseId
        );
    }

    private Enrollment enrollment(
            Long subjectId, Integer courseId, double hours, Double grade) {

        return new Enrollment(subjectId, courseId, hours, grade);
    }
}
