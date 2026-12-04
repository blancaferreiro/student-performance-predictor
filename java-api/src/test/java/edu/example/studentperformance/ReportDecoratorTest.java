package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportDecoratorTest {

    private final FakeCourseRepository courseRepository = new FakeCourseRepository();
    private final RecordingPredictionProvider predictionProvider =
            new RecordingPredictionProvider();

    @Test
    void basicReportHasNoExtras() {
        AcademicReport report = report(records());

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.noneOf(ReportExtra.class),
                predictionProvider,
                courseRepository
        );

        assertSame(report, decorated);
        assertNull(decorated.getExtras().getStatistics());
        assertNull(decorated.getExtras().getPredictions());
        assertNull(decorated.getExtras().getPerformanceSummary());
    }

    @Test
    void statisticsOnlyUseGradedEnrollments() {
        AcademicReport report = report(records());

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(ReportExtra.STATISTICS),
                predictionProvider,
                courseRepository
        );

        ReportStatistics statistics = decorated.getExtras().getStatistics();

        assertNotNull(statistics);
        assertEquals(3, statistics.getTotalEnrollments());
        assertEquals(1, statistics.getPassed());
        assertEquals(1, statistics.getFailed());
        assertEquals(6.25, statistics.getAverage(), 0.001);
        assertNull(decorated.getExtras().getPredictions());
        assertNull(decorated.getExtras().getPerformanceSummary());
    }

    @Test
    void summaryReportsBestWorstAndCourseCount() {
        AcademicReport report = report(records());

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(ReportExtra.SUMMARY),
                predictionProvider,
                courseRepository
        );

        ReportPerformanceSummary summary =
                decorated.getExtras().getPerformanceSummary();

        assertNotNull(summary);
        assertEquals("Algoritmos", summary.getBestSubject());
        assertEquals(8.5, summary.getBestGrade(), 0.001);
        assertEquals("Bases de datos", summary.getWorstSubject());
        assertEquals(4.0, summary.getWorstGrade(), 0.001);
        assertEquals(2, summary.getCourseCount());
        assertNull(summary.getMessage());
    }

    @Test
    void summaryIndicatesWhenThereAreNoGrades() {
        AcademicReport report = report(List.of(
                new ReportRecord(
                        "Redes", "2º", "2026-2027", null, 3L, 2, 6
                )
        ));

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(ReportExtra.SUMMARY),
                predictionProvider,
                courseRepository
        );

        ReportPerformanceSummary summary =
                decorated.getExtras().getPerformanceSummary();

        assertNull(summary.getBestSubject());
        assertNull(summary.getWorstSubject());
        assertEquals(1, summary.getCourseCount());
        assertEquals("No grades registered", summary.getMessage());
    }

    @Test
    void predictionsUseOnlyTheMostRecentCourse() {
        AcademicReport report = report(records());

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(ReportExtra.PREDICTIONS),
                predictionProvider,
                courseRepository
        );

        List<ReportPrediction> predictions =
                decorated.getExtras().getPredictions();

        assertNotNull(predictions);
        assertEquals(1, predictions.size());
        assertEquals("Redes", predictions.get(0).getSubject());
        assertEquals(7.5, predictions.get(0).getPredictedGrade(), 0.001);
        assertEquals("difficulty", predictions.get(0).getStrategyUsed());
        assertEquals(
                List.of("1:3:2:difficulty"),
                predictionProvider.calls
        );
    }

    @Test
    void decoratorsCanBeCombined() {
        AcademicReport report = report(records());

        AcademicReport decorated = ReportDecoratorFactory.decorate(
                report,
                EnumSet.of(
                        ReportExtra.STATISTICS,
                        ReportExtra.PREDICTIONS,
                        ReportExtra.SUMMARY
                ),
                predictionProvider,
                courseRepository
        );

        assertNotNull(decorated.getExtras().getStatistics());
        assertNotNull(decorated.getExtras().getPredictions());
        assertNotNull(decorated.getExtras().getPerformanceSummary());
        assertEquals("json", decorated.getFormat());
        assertEquals(3, decorated.getRecords().size());
    }

    @Test
    void unknownDecoratorIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ReportExtra.parse("statistics,unknown")
        );
    }

    @Test
    void decoratorListIsParsedIgnoringSpaces() {
        Set<ReportExtra> extras = ReportExtra.parse(
                " statistics, predictions ,summary "
        );

        assertTrue(extras.contains(ReportExtra.STATISTICS));
        assertTrue(extras.contains(ReportExtra.PREDICTIONS));
        assertTrue(extras.contains(ReportExtra.SUMMARY));
    }

    private AcademicReport report(List<ReportRecord> records) {
        return ReportFactory.createReport(
                "json",
                1,
                "Ana",
                "2026-2027",
                records
        );
    }

    private List<ReportRecord> records() {
        return List.of(
                new ReportRecord(
                        "Algoritmos", "1º", "2025-2026", 8.5, 1L, 1, 10
                ),
                new ReportRecord(
                        "Bases de datos", "1º", "2025-2026", 4.0, 2L, 1, 8
                ),
                new ReportRecord(
                        "Redes", "2º", "2026-2027", null, 3L, 2, 6
                )
        );
    }

    private static class RecordingPredictionProvider implements PredictionProvider {

        private final List<String> calls = new ArrayList<>();

        @Override
        public PredictionResult predict(
                int studentId,
                long subjectId,
                int courseId,
                String strategy) throws IOException, InterruptedException {

            calls.add(studentId + ":" + subjectId + ":" + courseId + ":" + strategy);
            return new PredictionResult(7.5, strategy);
        }
    }

    private static class FakeCourseRepository extends CourseRepository {

        private final Map<Integer, Course> courses = new HashMap<>();

        FakeCourseRepository() {
            courses.put(1, new Course(
                    1, "1º", "2025-09-01", "2026-06-30"
            ));
            courses.put(2, new Course(
                    2, "2º", "2026-09-01", "2027-06-30"
            ));
        }

        @Override
        public Course findById(Integer id) {
            return courses.get(id);
        }
    }
}
