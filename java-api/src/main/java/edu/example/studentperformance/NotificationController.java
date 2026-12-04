package edu.example.studentperformance;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class NotificationController implements HttpHandler {

    private final NotificationService service;
    private final Gson gson = new Gson();

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            String[] parts = path.split("/");

            if (parts.length == 3
                    && "api".equals(parts[1])
                    && "notifications".equals(parts[2])) {

                handleCollection(exchange, method);
                return;
            }

            sendError(exchange, 404, "Route not found");

        } catch (IllegalStateException exception) {
            exception.printStackTrace();
            sendError(exchange, 500, "Database error");

        } catch (RuntimeException exception) {
            exception.printStackTrace();
            sendError(exchange, 500, "Unexpected server error");
        }
    }

    private void handleCollection(
            HttpExchange exchange,
            String method) throws IOException {

        if ("GET".equals(method)) {
            sendJson(
                    exchange,
                    200,
                    gson.toJson(service.getAllNotifications())
            );
            return;
        }

        sendError(exchange, 405, "Method not allowed");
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
