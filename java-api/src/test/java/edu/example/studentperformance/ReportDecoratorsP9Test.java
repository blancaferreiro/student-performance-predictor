package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReportDecoratorsP9Test {

    @Test
    void statisticsDecoratorCalculatesTotalEnrollments() {
        AcademicReport decorated = new StatisticsReportDecorator(
                report(sampleRecords()));

        assertEquals(
                5,
                decorated.getExtras().getStatistics().getTotalEnrollments()
        );
    }

    @Test
    void statisticsDecoratorCalculatesPassedSubjects() {
        AcademicReport decorated = new StatisticsReportDecorator(
                report(sampleRecords()));

        assertEquals(3, decorated.getExtras().getStatistics().getPassed());
    }

    @Test
    void statisticsDecoratorCalculatesFailedSubjects() {
        AcademicReport decorated = new StatisticsReportDecorator(
                report(sampleRecords()));

        assertEquals(1, decorated.getExtras().getStatistics().getFailed());
    }

    @Test
    void statisticsDecoratorCalculatesAverageIgnoringNullGrades() {
        AcademicReport decorated = new StatisticsReportDecorator(
                report(sampleRecords()));

        assertEquals(
                5.75,
                decorated.getExtras().getStatistics().getAverage(),
                0.001
        );
    }

    @Test
    void statisticsDecoratorHandlesEmptyAcademicHistory() {
        AcademicReport decorated = new StatisticsReportDecorator(
                report(List.of()));

        ReportStatistics statistics = decorated.getExtras().getStatistics();
        assertEquals(0, statistics.getTotalEnrollments());
        assertEquals(0, statistics.getPassed());
        assertEquals(0, statistics.getFailed());
        assertNull(statistics.getAverage());
    }

    @Test
    void summaryDecoratorFindsHighestGrade() {
        AcademicReport decorated = new PerformanceSummaryReportDecorator(
                report(sampleRecords()));

        ReportPerformanceSummary summary =
                decorated.getExtras().getPerformanceSummary();
        assertEquals("Math", summary.getBestSubject());
        assertEquals(8.0, summary.getBestGrade(), 0.001);
    }

    @Test
    void summaryDecoratorFindsLowestGrade() {
        AcademicReport decorated = new PerformanceSummaryReportDecorator(
                report(sampleRecords()));

        ReportPerformanceSummary summary =
                decorated.getExtras().getPerformanceSummary();
        assertEquals("Physics", summary.getWorstSubject());
        assertEquals(4.0, summary.getWorstGrade(), 0.001);
    }

    @Test
    void summaryDecoratorCountsDifferentAcademicCourses() {
        AcademicReport decorated = new PerformanceSummaryReportDecorator(
                report(sampleRecords()));

        assertEquals(
                2,
                decorated.getExtras().getPerformanceSummary().getCourseCount()
        );
    }

    @Test
    void predictionDecoratorUsesMostRecentCourse() throws Exception {
        PredictionProvider provider = mock(PredictionProvider.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        stubCourses(courseRepository);
        when(provider.predict(anyInt(), anyLong(), anyInt(), anyString()))
                .thenReturn(new PredictionResult(7.5, "difficulty"));

        new PredictionReportDecorator(
                report(sampleRecords()), provider, courseRepository);

        verify(provider, times(2)).predict(
                eq(1), anyLong(), eq(2), eq("difficulty"));
        verify(provider, never()).predict(
                eq(1), anyLong(), eq(1), anyString());
    }

    @Test
    void predictionDecoratorHandlesMissingEnrollments() {
        PredictionProvider provider = mock(PredictionProvider.class);
        CourseRepository courseRepository = mock(CourseRepository.class);

        AcademicReport decorated = new PredictionReportDecorator(
                report(List.of()), provider, courseRepository);

        verifyNoInteractions(provider);
        assertEquals(
                1,
                decorated.getExtras().getPredictions().size()
        );
        assertEquals(
                "No enrollments available",
                decorated.getExtras().getPredictions().get(0).getMessage()
        );
    }

    @Test
    void combinedDecoratorsPreserveAllReportInformation() throws Exception {
        PredictionProvider provider = mock(PredictionProvider.class);
        CourseRepository courseRepository = mock(CourseRepository.class);
        stubCourses(courseRepository);
        when(provider.predict(anyInt(), anyLong(), anyInt(), anyString()))
                .thenReturn(new PredictionResult(7.5, "difficulty"));

        AcademicReport base = report(sampleRecords());
        AcademicReport decorated = ReportDecoratorFactory.decorate(
                base,
                EnumSet.allOf(ReportExtra.class),
                provider,
                courseRepository
        );

        assertEquals(1, decorated.getStudentId());
        assertEquals("Ana", decorated.getStudentName());
        assertEquals(5, decorated.getRecords().size());
        assertNotNull(decorated.getExtras().getStatistics());
        assertNotNull(decorated.getExtras().getPredictions());
        assertNotNull(decorated.getExtras().getPerformanceSummary());
        assertTrue(decorated.getExtras().getPredictions().size() > 0);
    }

    private void stubCourses(CourseRepository courseRepository) {
        when(courseRepository.findById(1))
                .thenReturn(new Course(
                        1, "1º", "2025-09-01", "2026-06-30"));
        when(courseRepository.findById(2))
                .thenReturn(new Course(
                        2, "2º", "2026-09-01", "2027-06-30"));
    }

    private AcademicReport report(List<ReportRecord> records) {
        return ReportFactory.createReport(
                "json", 1, "Ana", "2025-2026", records);
    }

    private List<ReportRecord> sampleRecords() {
        return List.of(
                new ReportRecord("Math", "1º", "2025-2026", 8.0, 1L, 1, 10),
                new ReportRecord("Physics", "1º", "2025-2026", 4.0, 2L, 1, 8),
                new ReportRecord("Chemistry", "1º", "2025-2026", 6.0, 3L, 1, 9),
                new ReportRecord("Biology", "2º", "2026-2027", 5.0, 4L, 2, 7),
                new ReportRecord("History", "2º", "2026-2027", null, 5L, 2, 6)
        );
    }
}
