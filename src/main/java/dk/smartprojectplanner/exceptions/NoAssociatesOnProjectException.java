package dk.smartprojectplanner.exceptions;

public class NoAssociatesOnProjectException extends RuntimeException {
    public NoAssociatesOnProjectException(String message) {
        super(message);
    }
}
