package web;

import java.io.IOException;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

import com.sun.net.httpserver.HttpServer;

import service.Tournament;

/** Starts the web server: the website on "/" and the JSON API on "/api/...". */
public class ApiServer {

    private static final int DEFAULT_PORT = 8080;
    private static final Path PUBLIC_FOLDER = Path.of("public");

    private final Tournament tournament = new Tournament();

    public void start() {
        if (!Files.isRegularFile(PUBLIC_FOLDER.resolve("index.html"))) {
            System.out.println("Warning: public/index.html was not found.");
            System.out.println("Start the program from the fixtora folder.");
        }

        int port = readPort();
        try {
            // 0.0.0.0 = accept connections from other computers too. Hosting services need this.
            HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
            addHandlers(server);
            // We set no executor on purpose: the server then handles one request at a time,
            // so two requests can never change the tournament at the same moment.
            server.start();
            System.out.println("Fixtora is running: http://localhost:" + port);
            System.out.println("Stop it with Ctrl+C, or with the red button in Eclipse.");
        } catch (BindException e) {
            System.out.println("Port " + port + " is already in use.");
            System.out.println("Stop the other program or set the PORT environment variable.");
        } catch (IOException e) {
            System.out.println("The web server could not start: " + e.getMessage());
        }
    }

    private void addHandlers(HttpServer server) {
        server.createContext("/api/state", new StateHandler(tournament));
        server.createContext("/api/teams/add", new AddTeamHandler(tournament));
        server.createContext("/api/teams/remove", new RemoveTeamHandler(tournament));
        server.createContext("/api/demo", new LoadDemoHandler(tournament));
        server.createContext("/api/fixtures", new GenerateFixturesHandler(tournament));
        server.createContext("/api/result", new RecordResultHandler(tournament));
        server.createContext("/api/rule", new ChangeRuleHandler(tournament));
        server.createContext("/api/knockout", new StartKnockoutHandler(tournament));
        server.createContext("/api/reset", new ResetHandler(tournament));
        server.createContext("/", new StaticFileHandler(PUBLIC_FOLDER));
    }

    /** Hosting services choose the port and tell us with an environment variable. */
    private int readPort() {
        String value = System.getenv("PORT");
        if (value == null || value.isEmpty()) {
            return DEFAULT_PORT;
        }
        try {
            int port = Integer.parseInt(value);
            if (port >= 1 && port <= 65535) {
                return port;
            }
        } catch (NumberFormatException e) {
            // Same answer as for a number that is out of range, see below.
        }
        System.out.println("PORT is not a valid port: " + value + ". Using " + DEFAULT_PORT + ".");
        return DEFAULT_PORT;
    }
}
