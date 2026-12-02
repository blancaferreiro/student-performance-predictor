
package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.NoSuchElementException;

public class EnrollmentController implements HttpHandler {

    private final EnrollmentService service;
    private final Gson gson = new Gson();

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            String[] parts = path.split("/");

            // GET /api/enrollments
            // POST /api/enrollments
            if (parts.length == 3
                    && "api".equals(parts[1])
                    && "enrollments".equals(parts[2])) {

                handleCollection(exchange, method);
                return;
            }

            // GET /api/enrollments/{studentId}/{subjectId}/{courseId}
            // PUT /api/enrollments/{studentId}/{subjectId}/{courseId}
            // DELETE /api/enrollments/{studentId}/{subjectId}/{courseId}
            if (parts.length == 6
                    && "api".equals(parts[1])
                    && "enrollments".equals(parts[2])) {

                int studentId = Integer.parseInt(parts[3]);
                long subjectId = Long.parseLong(parts[4]);
                int courseId = Integer.parseInt(parts[5]);

                EnrollmentId id = new EnrollmentId(
                        studentId,
                        subjectId,
                        courseId
                );

                handleItem(exchange, method, id);
                return;
            }

            sendError(exchange, 404, "Route not found");

        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid enrollment identifier");

        } catch (JsonParseException exception) {
            sendError(exchange, 400, "Invalid JSON input");

        } catch (NoSuchElementException exception) {
            sendError(exchange, 404, exception.getMessage());

        } catch (IllegalArgumentException exception) {
            sendError(exchange, 400, exception.getMessage());

        } catch (IllegalStateException exception) {
            exception.printStackTrace();
            sendError(exchange, 500, "Database error");
        }
    }

    private void handleCollection(
            HttpExchange exchange,
            String method) throws IOException {

        if ("GET".equals(method)) {
            sendJson(
                    exchange,
                    200,
                    gson.toJson(service.getAllEnrollments())
            );
            return;
        }

        if ("POST".equals(method)) {
            Enrollment input = readEnrollment(exchange);

            Enrollment created = service.createEnrollment(input);

            sendJson(exchange, 201, gson.toJson(created));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    private void handleItem(
            HttpExchange exchange,
            String method,
            EnrollmentId id) throws IOException {

        if ("GET".equals(method)) {
            Enrollment enrollment = service.getEnrollment(id);

            sendJson(exchange, 200, gson.toJson(enrollment));
            return;
        }

        if ("PUT".equals(method)) {
            Enrollment input = readEnrollment(exchange);

            Enrollment updated = service.updateEnrollment(id, input);

            sendJson(exchange, 200, gson.toJson(updated));
            return;
        }

        if ("DELETE".equals(method)) {
            service.deleteEnrollment(id);

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    private Enrollment readEnrollment(HttpExchange exchange) {
        InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8
        );

        return gson.fromJson(reader, Enrollment.class);
    }

    private void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=utf-8"
        );

        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        sendJson(
                exchange,
                status,
                gson.toJson(Map.of("error", message))
        );
    }
}
