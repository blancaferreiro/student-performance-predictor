package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BusinessLogicMockitoTest {

    private final StudentRepository studentRepository =
            mock(StudentRepository.class);
    private final SubjectRepository subjectRepository =
            mock(SubjectRepository.class);
    private final CourseRepository courseRepository =
            mock(CourseRepository.class);
    private final EnrollmentRepository enrollmentRepository =
            mock(EnrollmentRepository.class);
    private final AcademicEventPublisher eventPublisher =
            mock(AcademicEventPublisher.class);
    private final PredictionClient predictionClient =
            mock(PredictionClient.class);

    @Test
    void studentServiceReturnsAllStudents() {
        List<Student> students = List.of(
                new Student(1, "Ana", 10),
                new Student(2, "Luis", 20)
        );
        when(studentRepository.findAll()).thenReturn(students);
        StudentService service = studentService();

        List<Student> result = service.getAllStudents();

        assertEquals(students, result);
        verify(studentRepository).findAll();
    }

    @Test
    void studentServiceReturnsEmptyStudentList() {
        when(studentRepository.findAll()).thenReturn(List.of());
        StudentService service = studentService();

        List<Student> result = service.getAllStudents();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(studentRepository).findAll();
    }

    @Test
    void studentServiceFindsExistingStudent() {
        Student student = new Student(1, "Ana", 10);
        when(studentRepository.findById(1)).thenReturn(student);
        StudentService service = studentService();

        Student result = service.getStudent(1);

        assertSame(student, result);
        verify(studentRepository).findById(1);
    }

    @Test
    void studentServiceHandlesNonExistingStudent() {
        when(studentRepository.findById(99)).thenReturn(null);
        StudentService service = studentService();

        assertThrows(
                NoSuchElementException.class,
                () -> service.getStudent(99)
        );
    }

    @Test
    void studentServiceRejectsNullStudentWithoutSaving() {
        StudentService service = studentService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createStudent(null)
        );
        verify(studentRepository, never()).create(any(Student.class));
    }

    @Test
    void courseServiceCreatesValidCourse() {
        Course input = new Course(
                0, "2025-2026", "2025-09-01", "2026-06-30");
        when(courseRepository.existsByName("2025-2026")).thenReturn(false);
        when(courseRepository.create(any(Course.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        CourseService service = new CourseService(courseRepository);

        Course created = service.createCourse(input);

        assertNotNull(created);
        assertEquals("2025-2026", created.getName());
        verify(courseRepository).create(any(Course.class));
    }

    @Test
    void courseServiceRejectsDuplicatedCourse() {
        Course input = new Course(
                0, "2025-2026", "2025-09-01", "2026-06-30");
        when(courseRepository.existsByName("2025-2026")).thenReturn(true);
        CourseService service = new CourseService(courseRepository);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createCourse(input)
        );
        verify(courseRepository, never()).create(any(Course.class));
    }

    @Test
    void courseServiceDeletesCourseWithoutEnrollments() {
        Course course = new Course(
                1, "2025-2026", "2025-09-01", "2026-06-30");
        when(courseRepository.findById(1)).thenReturn(course);
        when(courseRepository.hasEnrollments(1)).thenReturn(false);
        CourseService service = new CourseService(courseRepository);

        service.deleteCourse(1);

        verify(courseRepository).delete(1);
    }

    @Test
    void courseServiceDoesNotDeleteCourseWithEnrollments() {
        Course course = new Course(
                1, "2025-2026", "2025-09-01", "2026-06-30");
        when(courseRepository.findById(1)).thenReturn(course);
        when(courseRepository.hasEnrollments(1)).thenReturn(true);
        CourseService service = new CourseService(courseRepository);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.deleteCourse(1)
        );
        verify(courseRepository, never()).delete(anyInt());
    }

    @Test
    void enrollmentServiceCreatesValidEnrollment() {
        Enrollment enrollment = enrollment(1, 1L, 1, 10, 8.0);
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.findById(1)).thenReturn(course(1));
        when(enrollmentRepository.findById(new EnrollmentId(1, 1L, 1)))
                .thenReturn(null);
        when(enrollmentRepository.create(enrollment)).thenReturn(enrollment);
        EnrollmentService service = enrollmentService();

        Enrollment created = service.createEnrollment(enrollment);

        assertSame(enrollment, created);
        verify(enrollmentRepository).create(enrollment);
    }

    @Test
    void enrollmentServiceRejectsNonExistingStudent() {
        when(studentRepository.findById(1)).thenReturn(null);
        EnrollmentService service = enrollmentService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createEnrollment(enrollment(1, 1L, 1, 10, null))
        );
        verify(enrollmentRepository, never()).create(any(Enrollment.class));
    }

    @Test
    void enrollmentServiceRejectsNonExistingSubject() {
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(false);
        EnrollmentService service = enrollmentService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createEnrollment(enrollment(1, 1L, 1, 10, null))
        );
        verify(enrollmentRepository, never()).create(any(Enrollment.class));
    }

    @Test
    void enrollmentServiceRejectsNonExistingCourse() {
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.findById(1)).thenReturn(null);
        EnrollmentService service = enrollmentService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createEnrollment(enrollment(1, 1L, 1, 10, null))
        );
        verify(enrollmentRepository, never()).create(any(Enrollment.class));
    }

    @Test
    void enrollmentServiceRejectsDuplicatedEnrollment() {
        Enrollment enrollment = enrollment(1, 1L, 1, 10, null);
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.findById(1)).thenReturn(course(1));
        when(enrollmentRepository.findById(new EnrollmentId(1, 1L, 1)))
                .thenReturn(enrollment);
        EnrollmentService service = enrollmentService();

        assertThrows(
                IllegalArgumentException.class,
                () -> service.createEnrollment(enrollment)
        );
        verify(enrollmentRepository, never()).create(any(Enrollment.class));
    }

    @Test
    void enrollmentServiceAllowsSameSubjectInDifferentCourse() {
        Enrollment enrollment = enrollment(1, 1L, 2, 10, null);
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.findById(2)).thenReturn(course(2));
        when(enrollmentRepository.findById(new EnrollmentId(1, 1L, 2)))
                .thenReturn(null);
        when(enrollmentRepository.create(enrollment)).thenReturn(enrollment);
        EnrollmentService service = enrollmentService();

        Enrollment created = service.createEnrollment(enrollment);

        assertSame(enrollment, created);
        verify(enrollmentRepository).create(enrollment);
    }

    @Test
    void enrollmentServiceUpdatesGradeWithoutChangingOtherEnrollments() {
        EnrollmentId id = new EnrollmentId(1, 1L, 1);
        Enrollment existing = enrollment(1, 1L, 1, 10, 5.0);
        Enrollment updated = enrollment(1, 1L, 1, 10, 8.0);
        when(enrollmentRepository.findById(id)).thenReturn(existing);
        when(studentRepository.findById(1)).thenReturn(student());
        when(subjectRepository.existsById(1L)).thenReturn(true);
        when(courseRepository.findById(1)).thenReturn(course(1));
        when(enrollmentRepository.update(id, updated)).thenReturn(updated);
        EnrollmentService service = enrollmentService();

        Enrollment result = service.updateEnrollment(id, updated);

        assertSame(updated, result);
        verify(enrollmentRepository).update(id, updated);
        verify(enrollmentRepository, never()).create(any(Enrollment.class));
        verify(enrollmentRepository, never()).delete(any(EnrollmentId.class));
    }

    @Test
    void predictionClientReceivesCorrectStudyHours() throws Exception {
        Student student = studentWithEnrollment(5, null);
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.findById(1L)).thenReturn(subject());
        when(predictionClient.predict(
                anyString(), anyDouble(), anyString(), anyList()))
                .thenReturn(new PredictionResult(0.75, "difficulty"));
        PredictionService service = predictionService();

        service.predict(1, 1L, 1, "difficulty");

        verify(predictionClient).predict(
                eq("difficulty"), eq(5.0), eq("MEDIUM"), eq(List.of()));
    }

    @Test
    void predictionClientReceivesCorrectDifficulty() throws Exception {
        Student student = studentWithEnrollment(5, null);
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.findById(1L))
                .thenReturn(new Subject(1, "Algoritmos", Difficulty.HARD));
        when(predictionClient.predict(
                anyString(), anyDouble(), anyString(), anyList()))
                .thenReturn(new PredictionResult(0.6, "difficulty"));
        PredictionService service = predictionService();

        service.predict(1, 1L, 1, "difficulty");

        verify(predictionClient).predict(
                eq("difficulty"), eq(5.0), eq("HARD"), eq(List.of()));
    }

    @Test
    void predictionClientReceivesSelectedStrategy() throws Exception {
        Student student = studentWithEnrollment(5, null);
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.findById(1L)).thenReturn(subject());
        when(predictionClient.predict(
                anyString(), anyDouble(), anyString(), anyList()))
                .thenReturn(new PredictionResult(0.75, "basic"));
        PredictionService service = predictionService();

        service.predict(1, 1L, 1, "basic");

        verify(predictionClient).predict(
                eq("basic"), eq(5.0), eq("MEDIUM"), eq(List.of()));
    }

    @Test
    void predictionServiceHandlesClientFailure() throws Exception {
        Student student = studentWithEnrollment(5, null);
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.findById(1L)).thenReturn(subject());
        when(predictionClient.predict(
                anyString(), anyDouble(), anyString(), anyList()))
                .thenThrow(new IOException("Prediction service unavailable"));
        PredictionService service = predictionService();

        assertThrows(
                IOException.class,
                () -> service.predict(1, 1L, 1, "difficulty")
        );
    }

    private StudentService studentService() {
        return new StudentService(
                studentRepository,
                subjectRepository,
                courseRepository,
                eventPublisher
        );
    }

    private EnrollmentService enrollmentService() {
        return new EnrollmentService(
                enrollmentRepository,
                studentRepository,
                subjectRepository,
                courseRepository,
                eventPublisher
        );
    }

    private PredictionService predictionService() {
        return new PredictionService(
                predictionClient,
                studentRepository,
                subjectRepository
        );
    }

    private Student student() {
        return new Student(1, "Ana", 10);
    }

    private Student studentWithEnrollment(double hours, Double grade) {
        Student student = student();
        Enrollment enrollment = enrollment(1, 1L, 1, hours, grade);
        student.setEnrollments(List.of(enrollment));
        return student;
    }

    private Subject subject() {
        return new Subject(1, "Algoritmos", Difficulty.MEDIUM);
    }

    private Course course(int id) {
        return new Course(id, "Curso " + id, "2025-09-01", "2026-06-30");
    }

    private Enrollment enrollment(
            int studentId,
            Long subjectId,
            int courseId,
            double hours,
            Double grade) {

        Enrollment enrollment = new Enrollment(subjectId, courseId, hours, grade);
        enrollment.setStudentId(studentId);
        return enrollment;
    }
}
