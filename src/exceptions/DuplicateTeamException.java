package exceptions;

/** Thrown when a team with the same name is already in the tournament. */
public class DuplicateTeamException extends Exception {

    private static final long serialVersionUID = 1L;

    public DuplicateTeamException(String teamName) {
        super("Team already exists: " + teamName);
    }
}
