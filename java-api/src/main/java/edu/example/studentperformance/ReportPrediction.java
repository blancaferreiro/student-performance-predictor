package edu.example.studentperformance;

public class ReportPrediction {

    private final String subject;
    private final String course;
    private final String academicYear;
    private final Double predictedGrade;
    private final String strategyUsed;
    private final String message;

    public ReportPrediction(
            String subject,
            String course,
            String academicYear,
            Double predictedGrade,
            String strategyUsed,
            String message) {
        this.subject = subject;
        this.course = course;
        this.academicYear = academicYear;
        this.predictedGrade = predictedGrade;
        this.strategyUsed = strategyUsed;
        this.message = message;
    }

    public String getSubject() {
        return subject;
    }

    public String getCourse() {
        return course;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public Double getPredictedGrade() {
        return predictedGrade;
    }

    public String getStrategyUsed() {
        return strategyUsed;
    }

    public String getMessage() {
        return message;
    }
}
