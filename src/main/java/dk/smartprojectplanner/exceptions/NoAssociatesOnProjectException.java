package dk.smartprojectplanner.exceptions;

/**
 * Thrown when an operation requires associates on a project, but the project has none.
 */
public class NoAssociatesOnProjectException extends RuntimeException {

    /**
     * Creates the exception with a message describing what went wrong.
     *
     * @param message   the detail message, e.g. which project has no associates
     */
    public NoAssociatesOnProjectException(String message) {
        super(message);
    }
}
