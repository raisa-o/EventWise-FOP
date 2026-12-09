package ui.exception;

/** Thrown when a date is not a real DD/MM/YYYY date. */
public class InvalidDateException extends Exception {
    public InvalidDateException(String message) {
        super(message);
    }
}
