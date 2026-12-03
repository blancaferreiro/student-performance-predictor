package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Cliente HTTP del microservicio Python de predicciones.
 */
public class PredictionClient {

    private final String serviceUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public PredictionClient(String serviceUrl) {
        this.serviceUrl = serviceUrl;
        httpClient = HttpClient.newHttpClient();
        gson = new Gson();
    }

    public PredictionResult predict(
            String strategy,
            double studyHours,
            String difficulty,
            List<Double> historicalGrades)
            throws IOException, InterruptedException {

        JsonObject body = new JsonObject();
        body.addProperty("study_hours", studyHours);
        body.addProperty("difficulty", difficulty);

        if (strategy != null && !strategy.isBlank()) {
            body.addProperty("strategy", strategy);
        }

        JsonArray grades = new JsonArray();
        if (historicalGrades != null) {
            for (Double grade : historicalGrades) {
                grades.add(grade);
            }
        }
        body.add("historical_grades", grades);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serviceUrl + "/predict"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(body)))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 400) {
            throw new IllegalArgumentException(
                    "Unknown prediction strategy: " + strategy);
        }

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Prediction service returned " + response.statusCode());
        }

        JsonObject data = gson.fromJson(response.body(), JsonObject.class);

        if (data == null
                || !data.has("predicted_grade")
                || !data.has("strategy_used")) {
            throw new IOException("Invalid prediction response");
        }

        return new PredictionResult(
                data.get("predicted_grade").getAsDouble(),
                data.get("strategy_used").getAsString());
    }
}
