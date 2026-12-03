package edu.example.studentperformance;

/**
 * Resultado de una predicción académica junto con la estrategia utilizada.
 */
public class PredictionResult {

    private final double predictedGrade;
    private final String strategyUsed;

    public PredictionResult(double predictedGrade, String strategyUsed) {
        this.predictedGrade = predictedGrade;
        this.strategyUsed = strategyUsed;
    }

    public double getPredictedGrade() {
        return predictedGrade;
    }

    public String getStrategyUsed() {
        return strategyUsed;
    }
}
