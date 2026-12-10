package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.List;

public class PythonReportAdapter implements ReportGenerator {
    private final ReportClient client;
    private final Gson gson;

    public PythonReportAdapter(ReportClient client) {
        this.client = client;
        gson = new Gson();
    }

    @Override
    public ReportResult generate(AcademicReport report, ReportFormat format)
            throws IOException, InterruptedException {

        JsonObject payload = new JsonObject();
        payload.addProperty("student", report.getStudentId());
        payload.addProperty("name", report.getStudentName());
        payload.addProperty("academic_year", report.getAcademicYear());

        JsonArray records = new JsonArray();

        for (ReportRecord record : report.getRecords()) {
            JsonObject item = new JsonObject();
            item.addProperty("subject", record.getSubject());
            item.addProperty("course", record.getCourse());
            item.addProperty("academic_year", record.getAcademicYear());
            item.addProperty("score", record.getScore());
            item.addProperty("study_hours", record.getStudyHours());
            records.add(item);
        }

        payload.add("records", records);

        ReportExtras extras = report.getExtras();

        if (extras != null) {
            if (extras.getStatistics() != null) {
                payload.add("statistics", statisticsToJson(extras.getStatistics()));
            }

            if (extras.getPredictions() != null) {
                payload.add("predictions", predictionsToJson(extras.getPredictions()));
            }

            if (extras.getPerformanceSummary() != null) {
                payload.add("summary", summaryToJson(extras.getPerformanceSummary()));
            }
        }

        return client.requestReport(gson.toJson(payload), format);
    }

    private JsonObject statisticsToJson(ReportStatistics statistics) {
        JsonObject data = new JsonObject();
        data.addProperty("total_enrollments", statistics.getTotalEnrollments());
        data.addProperty("passed", statistics.getPassed());
        data.addProperty("failed", statistics.getFailed());

        if (statistics.getAverage() != null) {
            data.addProperty("average", statistics.getAverage());
        }

        return data;
    }

    private JsonArray predictionsToJson(List<ReportPrediction> predictions) {
        JsonArray data = new JsonArray();

        for (ReportPrediction prediction : predictions) {
            JsonObject item = new JsonObject();

            addIfNotNull(item, "subject", prediction.getSubject());
            addIfNotNull(item, "course", prediction.getCourse());
            addIfNotNull(item, "academic_year", prediction.getAcademicYear());

            if (prediction.getPredictedGrade() != null) {
                item.addProperty(
                        "predicted_grade",
                        prediction.getPredictedGrade()
                );
            }

            addIfNotNull(item, "strategy_used", prediction.getStrategyUsed());
            addIfNotNull(item, "message", prediction.getMessage());

            data.add(item);
        }

        return data;
    }

    private JsonObject summaryToJson(ReportPerformanceSummary summary) {
        JsonObject data = new JsonObject();

        addIfNotNull(data, "best_subject", summary.getBestSubject());

        if (summary.getBestGrade() != null) {
            data.addProperty("best_grade", summary.getBestGrade());
        }

        addIfNotNull(data, "worst_subject", summary.getWorstSubject());

        if (summary.getWorstGrade() != null) {
            data.addProperty("worst_grade", summary.getWorstGrade());
        }

        data.addProperty("course_count", summary.getCourseCount());
        addIfNotNull(data, "message", summary.getMessage());

        return data;
    }

    private void addIfNotNull(JsonObject target, String name, String value) {
        if (value != null) {
            target.addProperty(name, value);
        }
    }
}
