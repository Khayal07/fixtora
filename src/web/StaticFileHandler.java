package web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/** Sends the files of the website from the "public" folder. */
class StaticFileHandler implements HttpHandler {

    private final Path root;

    StaticFileHandler(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                sendText(exchange, 405, "Method not allowed");
                return;
            }
            Path file = findFile(exchange.getRequestURI().getPath());
            if (file == null) {
                sendText(exchange, 404, "Not found");
                return;
            }
            exchange.getResponseHeaders().set("Content-Type", getContentType(file));
            exchange.getResponseHeaders().set("Cache-Control", getCacheRule(file));
            send(exchange, 200, Files.readAllBytes(file));
        } finally {
            exchange.close();
        }
    }

    /** Returns null if the file does not exist or is outside the public folder. */
    private Path findFile(String urlPath) {
        String relative = urlPath.substring(1);
        if (relative.isEmpty()) {
            relative = "index.html";
        }
        try {
            Path file = root.resolve(relative).normalize();
            // A path like "/../src/app/Main.java" must not leave the public folder.
            if (file.startsWith(root) && Files.isRegularFile(file)) {
                return file;
            }
        } catch (InvalidPathException e) {
            // The address has characters that a file name cannot have, so there is no such file.
            return null;
        }
        return null;
    }

    private String getContentType(Path file) {
        String name = file.getFileName().toString();
        String extension = name.substring(name.lastIndexOf('.') + 1);
        switch (extension) {
            case "html":
                return "text/html; charset=utf-8";
            case "js":
                return "text/javascript; charset=utf-8";
            case "css":
                return "text/css; charset=utf-8";
            case "svg":
                return "image/svg+xml";
            case "png":
                return "image/png";
            case "woff2":
                return "font/woff2";
            case "woff":
                return "font/woff";
            default:
                return "application/octet-stream";
        }
    }

    /** Files in "assets" have a new name after every build, so the browser can keep them. */
    private String getCacheRule(Path file) {
        if (file.startsWith(root.resolve("assets"))) {
            return "public, max-age=31536000, immutable";
        }
        return "no-cache";
    }

    private void sendText(HttpExchange exchange, int status, String text) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        send(exchange, status, text.getBytes(StandardCharsets.UTF_8));
    }

    private void send(HttpExchange exchange, int status, byte[] bytes) throws IOException {
        if (exchange.getRequestMethod().equals("HEAD")) {
            // HEAD asks only for the headers. -1 means "no body".
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
