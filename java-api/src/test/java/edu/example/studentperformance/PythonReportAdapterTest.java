package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PythonReportAdapterTest {

    @Test
    void serializesSelectedExtrasForPython() throws IOException, InterruptedException {
        CapturingReportClient client = new CapturingReportClient();
        PythonReportAdapter adapter = new PythonReportAdapter(client);

        AcademicReport report = ReportFactory.createReport(
                "json",
                1,
                "Ana",
                "2026-2027",
                List.of(new ReportRecord(
                        "Redes", "2º", "2026-2027", null, 3L, 2, 6
                ))
        );

        report = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(
                        ReportExtra.STATISTICS,
                        ReportExtra.PREDICTIONS,
                        ReportExtra.SUMMARY
                ),
                new FixedPredictionProvider(),
                new FakeCourseRepository()
        );

        adapter.generate(report, ReportFormat.JSON);

        assertTrue(client.body.contains("\"statistics\""));
        assertTrue(client.body.contains("\"total_enrollments\":1"));
        assertTrue(client.body.contains("\"predictions\""));
        assertTrue(client.body.contains("\"predicted_grade\":7.5"));
        assertTrue(client.body.contains("\"strategy_used\":\"difficulty\""));
        assertTrue(client.body.contains("\"summary\""));
        assertTrue(client.body.contains("\"course_count\":1"));
        assertEquals(1, client.calls);
    }

    @Test
    void basicReportDoesNotIncludeExtras() throws IOException, InterruptedException {
        CapturingReportClient client = new CapturingReportClient();
        PythonReportAdapter adapter = new PythonReportAdapter(client);

        AcademicReport report = ReportFactory.createReport(
                "json",
                1,
                "Ana",
                "2025-2026",
                List.of(new ReportRecord(
                        "Algoritmos", "1º", "2025-2026", 8.5
                ))
        );

        adapter.generate(report, ReportFormat.JSON);

        assertFalse(client.body.contains("\"statistics\""));
        assertFalse(client.body.contains("\"predictions\""));
        assertFalse(client.body.contains("\"summary\""));
    }

    private static class CapturingReportClient extends ReportClient {

        private String body;
        private int calls;

        CapturingReportClient() {
            super("http://localhost:8001");
        }

        @Override
        public ReportResult requestReport(
                String requestBody,
                ReportFormat format) {
            body = requestBody;
            calls++;
            return new ReportResult(
                    "report.json",
                    format.getMediaType(),
                    "{}"
            );
        }
    }

    private static class FixedPredictionProvider implements PredictionProvider {

        @Override
        public PredictionResult predict(
                int studentId,
                long subjectId,
                int courseId,
                String strategy) {
            return new PredictionResult(7.5, "difficulty");
        }
    }

    private static class FakeCourseRepository extends CourseRepository {

        @Override
        public Course findById(Integer id) {
            return new Course(
                    id, "2º", "2026-09-01", "2027-06-30"
            );
        }
    }
}
