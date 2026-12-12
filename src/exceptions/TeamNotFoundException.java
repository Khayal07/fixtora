package exceptions;

/** Thrown when we look for a team that is not in the tournament. */
public class TeamNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    public TeamNotFoundException(String teamName) {
        super("Team not found: " + teamName);
    }
}
