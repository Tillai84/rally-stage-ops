package hu.rallyops.exception;

public class RallyDomainException extends Exception {

    public RallyDomainException(String message) {
        super(message);
    }

    public RallyDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}