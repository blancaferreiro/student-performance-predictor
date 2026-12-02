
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

public class SubjectController implements HttpHandler {

    private final SubjectService service;
    private final Gson gson = new Gson();

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            System.out.println(
                    "SUBJECT REQUEST: " + method + " " + path
            );

            String[] parts = path.split("/");

            // GET /api/subjects
            // POST /api/subjects
            if (parts.length == 3
                    && "api".equals(parts[1])
                    && "subjects".equals(parts[2])) {

                handleCollection(exchange, method);
                return;
            }

            // GET /api/subjects/{id}
            // PUT /api/subjects/{id}
            // DELETE /api/subjects/{id}
            if (parts.length == 4
                    && "api".equals(parts[1])
                    && "subjects".equals(parts[2])) {

                int id = Integer.parseInt(parts[3]);
                handleSubject(exchange, method, id);
                return;
            }

            sendError(exchange, 404, "Route not found");

        } catch (NumberFormatException exception) {
            exception.printStackTrace();
            sendError(exchange, 400, "Invalid subject identifier");

        } catch (JsonParseException exception) {
            exception.printStackTrace();
            sendError(exchange, 400, "Invalid JSON input");

        } catch (IllegalArgumentException exception) {
            exception.printStackTrace();
            sendError(exchange, 400, exception.getMessage());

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
            System.out.println("SUBJECT: GET ALL");

            sendJson(
                    exchange,
                    200,
                    gson.toJson(service.getAllSubjects())
            );
            return;
        }

        if ("POST".equals(method)) {
            System.out.println("SUBJECT: CREATE");

            Subject input = readSubject(exchange);
            Subject created = service.createSubject(input);

            sendJson(exchange, 201, gson.toJson(created));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    private void handleSubject(
            HttpExchange exchange,
            String method,
            int id) throws IOException {

        System.out.println(
                "SUBJECT INDIVIDUAL: " + method + " ID=" + id
        );

        if ("GET".equals(method)) {
            System.out.println("BUSCANDO SUBJECT ID: " + id);

            Subject subject = service.getSubjectById(id);

            System.out.println("SUBJECT ENCONTRADO: " + subject);

            sendJson(exchange, 200, gson.toJson(subject));
            return;
        }

        if ("PUT".equals(method)) {
            System.out.println("ACTUALIZANDO SUBJECT ID: " + id);

            Subject input = readSubject(exchange);

            System.out.println(
                    "DATOS RECIBIDOS: " + gson.toJson(input)
            );

            Subject updated = service.updateSubject(id, input);

            System.out.println("SUBJECT ACTUALIZADO: " + updated);

            sendJson(exchange, 200, gson.toJson(updated));
            return;
        }

        if ("DELETE".equals(method)) {
            System.out.println("ELIMINANDO SUBJECT ID: " + id);

            service.deleteSubject(id);

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    private Subject readSubject(HttpExchange exchange) {
        InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8
        );

        return gson.fromJson(reader, Subject.class);
    }

    private void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        System.out.println("ENVIANDO RESPUESTA HTTP: " + status);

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

        System.out.println(
                "SUBJECT ERROR HTTP " + status + ": " + message
        );

        sendJson(
                exchange,
                status,
                gson.toJson(Map.of("error", message))
        );
    }
}
