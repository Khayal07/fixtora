package exceptions;

/**
 * Thrown when a score is not allowed, for example a negative number.
 * It is checked, so the caller is forced to handle it.
 */
public class InvalidScoreException extends Exception {

    // Exception is Serializable, so Java recommends a version number.
    private static final long serialVersionUID = 1L;

    public InvalidScoreException(String message) {
        super(message);
    }
}
