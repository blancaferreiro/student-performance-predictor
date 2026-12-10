package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ObserverPublishingTest {

    private final AcademicEventPublisher publisher = new AcademicEventPublisher();
    private final AcademicObserver observer = mock(AcademicObserver.class);
    private final EnrollmentRepository enrollmentRepository =
            mock(EnrollmentRepository.class);
    private final StudentRepository studentRepository =
            mock(StudentRepository.class);
    private final SubjectRepository subjectRepository =
            mock(SubjectRepository.class);
    private final CourseRepository courseRepository =
            mock(CourseRepository.class);

    @Test
    void eventPublisherNotifiesRegisteredObserver() {
        AcademicEvent event = event();
        publisher.register(observer);

        publisher.publish(event);

        verify(observer).onEvent(event);
    }

    @Test
    void eventPublisherNotifiesAllRegisteredObservers() {
        AcademicObserver second = mock(AcademicObserver.class);
        AcademicEvent event = event();
        publisher.register(observer);
        publisher.register(second);

        publisher.publish(event);

        verify(observer).onEvent(event);
        verify(second).onEvent(event);
    }

    @Test
    void eventPublisherWorksWithoutObservers() {
        publisher.publish(event());
    }

    @Test
    void enrollmentCreationPublishesAcademicEvent() {
        publisher.register(observer);
        Enrollment enrollment = enrollment(1, null);
        stubExistingReferences();
        when(enrollmentRepository.findById(new EnrollmentId(1, 1L, 1)))
                .thenReturn(null);
        when(enrollmentRepository.create(enrollment)).thenReturn(enrollment);

        enrollmentService().createEnrollment(enrollment);

        ArgumentCaptor<AcademicEvent> captor =
                ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer).onEvent(captor.capture());
        assertEquals(
                AcademicEventType.ENROLLMENT_CREATED,
                captor.getValue().getType()
        );
        assertEquals(1, captor.getValue().getStudentId());
    }

    @Test
    void gradeCreationPublishesAcademicEvent() {
        publisher.register(observer);
        Enrollment enrollment = enrollment(1, 8.5);
        stubExistingReferences();
        when(enrollmentRepository.findById(new EnrollmentId(1, 1L, 1)))
                .thenReturn(null);
        when(enrollmentRepository.create(enrollment)).thenReturn(enrollment);

        enrollmentService().createEnrollment(enrollment);

        ArgumentCaptor<AcademicEvent> captor =
                ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer, times(2)).onEvent(captor.capture());
        assertTrue(
                captor.getAllValues().stream().anyMatch(
                        event -> event.getType()
                                == AcademicEventType.GRADE_REGISTERED)
        );
        assertTrue(
                captor.getAllValues().stream().anyMatch(
                        event -> event.getType()
                                == AcademicEventType.ENROLLMENT_CREATED)
        );
    }

    @Test
    void gradeUpdatePublishesAcademicEvent() {
        publisher.register(observer);
        EnrollmentId id = new EnrollmentId(1, 1L, 1);
        Enrollment existing = enrollment(1, 5.0);
        Enrollment updated = enrollment(1, 8.0);
        when(enrollmentRepository.findById(id)).thenReturn(existing);
        stubExistingReferences();
        when(enrollmentRepository.update(id, updated)).thenReturn(updated);

        enrollmentService().updateEnrollment(id, updated);

        verify(observer).onEvent(argThat(event ->
                event.getType() == AcademicEventType.GRADE_UPDATED
                        && event.getStudentId() == 1
        ));
    }

    @Test
    void failedEnrollmentDoesNotPublishAcademicEvent() {
        publisher.register(observer);
        when(studentRepository.findById(1)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> enrollmentService().createEnrollment(enrollment(1, null))
        );
        verify(observer, never()).onEvent(any(AcademicEvent.class));
    }

    @Test
    void failedGradeUpdateDoesNotPublishAcademicEvent() {
        publisher.register(observer);
        EnrollmentId id = new EnrollmentId(1, 1L, 1);
        Enrollment existing = enrollment(1, 5.0);
        Enrollment updated = enrollment(1, 8.0);
        when(enrollmentRepository.findById(id)).thenReturn(existing);
        stubExistingReferences();
        when(enrollmentRepository.update(id, updated)).thenReturn(null);

        assertThrows(
                NoSuchElementException.class,
                () -> enrollmentService().updateEnrollment(id, updated)
        );
        verify(observer, never()).onEvent(any(AcademicEvent.class));
    }

    private EnrollmentService enrollmentService() {
        return new EnrollmentService(
                enrollmentRepository,
                studentRepository,
                subjectRepository,
                courseRepository,
                publisher
        );
    }

    private void stubExistingReferences() {
        Student student = new Student(1, "Ana", 10);
        student.setEnrollments(List.of());
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(subjectRepository.findById(1L))
                .thenReturn(new Subject(1, "Algoritmos", Difficulty.MEDIUM));
        when(courseRepository.findById(1)).thenReturn(
                new Course(1, "1º", "2025-09-01", "2026-06-30"));
    }

    private Enrollment enrollment(int studentId, Double grade) {
        Enrollment enrollment = new Enrollment(1L, 1, 10, grade);
        enrollment.setStudentId(studentId);
        return enrollment;
    }

    private AcademicEvent event() {
        return new AcademicEvent(
                AcademicEventType.GRADE_REGISTERED,
                1,
                "Ana",
                1L,
                "Algoritmos",
                1,
                "1º",
                8.5,
                "Grade registered",
                "2026-12-10 10:00:00"
        );
    }
}
