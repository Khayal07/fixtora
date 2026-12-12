package app;

import java.util.Scanner;

/** Reads user input safely: letters instead of a number cannot stop the program. */
public class InputReader {

    private final Scanner scanner = new Scanner(System.in);

    public String readText(String question) {
        System.out.print(question);
        return scanner.nextLine().trim();
    }

    /** Asks again and again until the user types a whole number. */
    public int readNumber(String question) {
        while (true) {
            String text = readText(question);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please type a whole number, for example 2.");
            }
        }
    }
}
