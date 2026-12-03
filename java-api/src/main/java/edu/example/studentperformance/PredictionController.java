package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;

/**
 * Expone POST /api/predict para solicitar una predicción indicando la estrategia.
 */
public class PredictionController implements HttpHandler {

    private final PredictionService service;
    private final Gson gson = new Gson();

    public PredictionController(PredictionService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            routeRequest(exchange);

        } catch (JsonParseException exception) {
            sendError(exchange, 400, "Invalid JSON input");

        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid identifier");

        } catch (NoSuchElementException exception) {
            sendError(exchange, 404, exception.getMessage());

        } catch (IllegalArgumentException exception) {
            sendError(exchange, 400, exception.getMessage());

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            sendError(exchange, 503, "Prediction service is unavailable");

        } catch (IOException exception) {
            sendError(exchange, 503, "Prediction service is unavailable");
        }
    }

    private void routeRequest(HttpExchange exchange)
            throws IOException, InterruptedException {
        String method = exchange.getRequestMethod();

        if (!"POST".equals(method)) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }

        JsonObject body = readBody(exchange);

        if (body == null) {
            sendError(exchange, 400, "Invalid JSON input");
            return;
        }

        int studentId = requireInt(body, "studentId");
        int subjectId = requireInt(body, "subjectId");
        int courseId = requireInt(body, "courseId");

        String strategy = body.has("strategy") && !body.get("strategy").isJsonNull()
                ? body.get("strategy").getAsString()
                : null;

        PredictionResult result = service.predict(
                studentId, subjectId, courseId, strategy);

        sendJson(exchange, 200, gson.toJson(result));
    }

    private int requireInt(JsonObject body, String field) {
        if (!body.has(field) || body.get(field).isJsonNull()) {
            throw new IllegalArgumentException("Missing field: " + field);
        }

        return body.get(field).getAsInt();
    }

    private JsonObject readBody(HttpExchange exchange) {
        InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8
        );

        return gson.fromJson(reader, JsonObject.class);
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message);

        sendJson(exchange, status, gson.toJson(error));
    }

    private void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8"
        );

        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
