package web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import exceptions.DuplicateTeamException;
import exceptions.InvalidScoreException;
import exceptions.TeamNotFoundException;
import service.Tournament;

/**
 * Base class for all API handlers. It does the work that is the same everywhere:
 * check the request, turn exceptions into error messages and send the new state.
 * A subclass only says what to change in the tournament.
 */
abstract class ApiHandler implements HttpHandler {

    protected final Tournament tournament;
    private final String method;

    ApiHandler(Tournament tournament, String method) {
        this.tournament = tournament;
        this.method = method;
    }

    /** The only part that is different in each handler. */
    protected abstract void change(FormReader form)
            throws InvalidScoreException, DuplicateTeamException, TeamNotFoundException;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            // HttpServer also sends longer paths here, for example "/api/state/abc".
            if (!exchange.getRequestURI().getPath().equals(exchange.getHttpContext().getPath())) {
                sendError(exchange, 404, "Not found");
                return;
            }
            if (!exchange.getRequestMethod().equals(method)) {
                exchange.getResponseHeaders().set("Allow", method);
                sendError(exchange, 405, "Use " + method + " for this address");
                return;
            }
            change(new FormReader(exchange.getRequestBody()));
            send(exchange, 200, new StateJson(tournament).write());
        } catch (InvalidScoreException | DuplicateTeamException | TeamNotFoundException
                | IllegalStateException | IllegalArgumentException e) {
            // Expected problems: the browser shows this message to the user.
            sendError(exchange, 400, e.getMessage());
        } catch (RuntimeException e) {
            // A bug in our code: details go to the console, not to the browser.
            e.printStackTrace();
            sendError(exchange, 500, "Something went wrong on the server");
        } finally {
            exchange.close();
        }
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        JsonWriter json = new JsonWriter();
        json.beginObject();
        json.field("error", message);
        json.endObject();
        send(exchange, status, json.toString());
    }

    private void send(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        // The state changes all the time, so the browser must not keep an old copy.
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
