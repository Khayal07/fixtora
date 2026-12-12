package app;

import java.util.NoSuchElementException;

import web.ApiServer;

/**
 * Starts the program.
 * "--console" or "--web" chooses the mode directly, without an argument we ask the user.
 */
public class Main {

    public static void main(String[] args) {
        InputReader input = new InputReader();
        try {
            if (args.length == 0) {
                askForMode(input);
            } else {
                startFromArgument(args[0], input);
            }
        } catch (NoSuchElementException e) {
            // The input was closed (for example Ctrl+Z), so nobody can answer any more.
            System.out.println();
            System.out.println("Input was closed. Goodbye!");
        }
    }

    private static void startFromArgument(String argument, InputReader input) {
        if (argument.equals("--console")) {
            startConsole(input);
        } else if (argument.equals("--web")) {
            startWeb();
        } else {
            System.out.println("Unknown argument: " + argument);
            System.out.println("Use --console or --web");
        }
    }

    private static void askForMode(InputReader input) {
        System.out.println("Welcome to Fixtora!");
        System.out.println("1. Console mode");
        System.out.println("2. Web mode");
        int mode = input.readNumber("Choose: ");
        while (mode != 1 && mode != 2) {
            mode = input.readNumber("Please choose 1 or 2: ");
        }
        if (mode == 1) {
            startConsole(input);
        } else {
            startWeb();
        }
    }

    private static void startConsole(InputReader input) {
        ConsoleMenu menu = new ConsoleMenu(input);
        menu.run();
    }

    private static void startWeb() {
        ApiServer server = new ApiServer();
        server.start();
    }
}
