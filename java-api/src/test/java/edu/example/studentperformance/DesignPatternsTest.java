package edu.example.studentperformance;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class DesignPatternsTest {

    @Test
    void appConfigInstanceIsNotNull() {
        assertNotNull(AppConfig.getInstance());
    }

    @Test
    void appConfigReturnsSameInstance() {
        assertSame(AppConfig.getInstance(), AppConfig.getInstance());
    }

    @Test
    void reportFactoryCreatesCsvReport() {
        AcademicReport report = ReportFactory.createReport(
                "csv", 1, "Ana", "2025-2026", List.of());

        assertInstanceOf(CsvReport.class, report);
    }

    @Test
    void reportFactoryCreatesJsonReport() {
        AcademicReport report = ReportFactory.createReport(
                "json", 1, "Ana", "2025-2026", List.of());

        assertInstanceOf(JsonReport.class, report);
    }

    @Test
    void reportFactoryRejectsNullFormat() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ReportFactory.createReport(
                        null, 1, "Ana", "2025-2026", List.of())
        );
    }

    @Test
    void reportFactoryRejectsUnsupportedFormat() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ReportFactory.createReport(
                        "pdf", 1, "Ana", "2025-2026", List.of())
        );
    }

    @Test
    void reportAdapterTransformsStudentDataCorrectly() throws Exception {
        ReportClient client = mock(ReportClient.class);
        when(client.requestReport(anyString(), any(ReportFormat.class)))
                .thenReturn(result());
        PythonReportAdapter adapter = new PythonReportAdapter(client);
        AcademicReport report = ReportFactory.createReport(
                "json", 7, "Ana", "2025-2026", List.of(record()));

        adapter.generate(report, ReportFormat.JSON);

        JsonObject payload = capturedPayload(client);
        assertEquals(7, payload.get("student").getAsInt());
        assertEquals("Ana", payload.get("name").getAsString());
        assertEquals(
                "2025-2026", payload.get("academic_year").getAsString());
    }

    @Test
    void reportAdapterTransformsEnrollmentsCorrectly() throws Exception {
        ReportClient client = mock(ReportClient.class);
        when(client.requestReport(anyString(), any(ReportFormat.class)))
                .thenReturn(result());
        PythonReportAdapter adapter = new PythonReportAdapter(client);
        AcademicReport report = ReportFactory.createReport(
                "json", 7, "Ana", "2025-2026", List.of(record()));

        adapter.generate(report, ReportFormat.JSON);

        JsonArray records = capturedPayload(client)
                .getAsJsonArray("records");
        assertEquals(1, records.size());

        JsonObject item = records.get(0).getAsJsonObject();
        assertEquals("Algoritmos", item.get("subject").getAsString());
        assertEquals("1º", item.get("course").getAsString());
        assertEquals(
                "2025-2026", item.get("academic_year").getAsString());
        assertEquals(8.5, item.get("score").getAsDouble(), 0.001);
        assertEquals(12.0, item.get("study_hours").getAsDouble(), 0.001);
    }

    @Test
    void reportAdapterCallsClientWithRequestedFormat() throws Exception {
        ReportClient client = mock(ReportClient.class);
        when(client.requestReport(anyString(), any(ReportFormat.class)))
                .thenReturn(result());
        PythonReportAdapter adapter = new PythonReportAdapter(client);
        AcademicReport report = ReportFactory.createReport(
                "csv", 7, "Ana", "2025-2026", List.of(record()));

        adapter.generate(report, ReportFormat.CSV);

        verify(client).requestReport(anyString(), eq(ReportFormat.CSV));
    }

    @Test
    void reportFacadeGeneratesReportForExistingStudent() throws Exception {
        StudentRepository studentRepository = mock(StudentRepository.class);
        SubjectRepository subjectRepository = mock(SubjectRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);
        PredictionProvider predictionProvider = mock(PredictionProvider.class);

        Student student = studentWithEnrollment();
        when(studentRepository.findById(1)).thenReturn(student);
        when(subjectRepository.findById(1L))
                .thenReturn(new Subject(1, "Algoritmos", Difficulty.MEDIUM));
        when(courseRepository.findById(1))
                .thenReturn(new Course(
                        1, "1º", "2025-09-01", "2026-06-30"));
        when(generator.generate(any(AcademicReport.class), eq(ReportFormat.JSON)))
                .thenReturn(result());

        AcademicReportFacade facade = new AcademicReportFacade(
                studentRepository,
                subjectRepository,
                courseRepository,
                generator,
                predictionProvider
        );

        ReportResult report = facade.generateReport(1, "json");

        assertNotNull(report);
        verify(generator).generate(any(AcademicReport.class), eq(ReportFormat.JSON));
    }

    @Test
    void reportFacadeRejectsNonExistingStudent() throws Exception {
        StudentRepository studentRepository = mock(StudentRepository.class);
        SubjectRepository subjectRepository = mock(SubjectRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);
        PredictionProvider predictionProvider = mock(PredictionProvider.class);

        when(studentRepository.findById(99)).thenReturn(null);

        AcademicReportFacade facade = new AcademicReportFacade(
                studentRepository,
                subjectRepository,
                courseRepository,
                generator,
                predictionProvider
        );

        assertThrows(
                NoSuchElementException.class,
                () -> facade.generateReport(99, "json")
        );
        verifyNoInteractions(generator);
    }

    @Test
    void reportFacadeHandlesReportClientFailure() throws Exception {
        StudentRepository studentRepository = mock(StudentRepository.class);
        SubjectRepository subjectRepository = mock(SubjectRepository.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        ReportGenerator generator = mock(ReportGenerator.class);
        PredictionProvider predictionProvider = mock(PredictionProvider.class);

        when(studentRepository.findById(1)).thenReturn(studentWithEnrollment());
        when(subjectRepository.findById(1L))
                .thenReturn(new Subject(1, "Algoritmos", Difficulty.MEDIUM));
        when(courseRepository.findById(1))
                .thenReturn(new Course(
                        1, "1º", "2025-09-01", "2026-06-30"));
        when(generator.generate(any(AcademicReport.class), any(ReportFormat.class)))
                .thenThrow(new IOException("Report service unavailable"));

        AcademicReportFacade facade = new AcademicReportFacade(
                studentRepository,
                subjectRepository,
                courseRepository,
                generator,
                predictionProvider
        );

        assertThrows(
                IOException.class,
                () -> facade.generateReport(1, "json")
        );
    }

    private Student studentWithEnrollment() {
        Student student = new Student(1, "Ana", 10);
        Enrollment enrollment = new Enrollment(1L, 1, 10, 8.5);
        enrollment.setStudentId(1);
        enrollment.setCourse("1º");
        enrollment.setAcademicYear("2025-2026");
        student.setEnrollments(List.of(enrollment));
        return student;
    }

    private ReportRecord record() {
        return new ReportRecord(
                "Algoritmos", "1º", "2025-2026", 8.5, 1L, 1, 12);
    }

    private ReportResult result() {
        return new ReportResult(
                "report.json",
                ReportFormat.JSON.getMediaType(),
                "{}"
        );
    }

    private JsonObject capturedPayload(ReportClient client) throws Exception {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(client).requestReport(captor.capture(), any(ReportFormat.class));
        return JsonParser.parseString(captor.getValue()).getAsJsonObject();
    }
}
