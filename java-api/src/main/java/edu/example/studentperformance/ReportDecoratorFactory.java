package edu.example.studentperformance;

import java.util.Set;

public final class ReportDecoratorFactory {

    private ReportDecoratorFactory() {
    }

    public static AcademicReport decorate(
            AcademicReport report,
            Set<ReportExtra> extras,
            PredictionProvider predictionProvider,
            CourseRepository courseRepository) {

        AcademicReport decorated = report;

        if (extras.contains(ReportExtra.STATISTICS)) {
            decorated = new StatisticsReportDecorator(decorated);
        }

        if (extras.contains(ReportExtra.PREDICTIONS)) {
            decorated = new PredictionReportDecorator(
                    decorated,
                    predictionProvider,
                    courseRepository
            );
        }

        if (extras.contains(ReportExtra.SUMMARY)) {
            decorated = new PerformanceSummaryReportDecorator(decorated);
        }

        return decorated;
    }
}
