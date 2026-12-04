package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

public class ReportExtras {

    private ReportStatistics statistics;
    private List<ReportPrediction> predictions;
    private ReportPerformanceSummary performanceSummary;

    public ReportExtras() {
        predictions = null;
    }

    public ReportExtras copy() {
        ReportExtras copy = new ReportExtras();
        copy.statistics = statistics;
        copy.predictions = predictions == null
                ? null
                : new ArrayList<>(predictions);
        copy.performanceSummary = performanceSummary;
        return copy;
    }

    public ReportStatistics getStatistics() {
        return statistics;
    }

    public void setStatistics(ReportStatistics statistics) {
        this.statistics = statistics;
    }

    public List<ReportPrediction> getPredictions() {
        return predictions;
    }

    public void setPredictions(List<ReportPrediction> predictions) {
        this.predictions = predictions == null
                ? null
                : new ArrayList<>(predictions);
    }

    public ReportPerformanceSummary getPerformanceSummary() {
        return performanceSummary;
    }

    public void setPerformanceSummary(ReportPerformanceSummary performanceSummary) {
        this.performanceSummary = performanceSummary;
    }
}
