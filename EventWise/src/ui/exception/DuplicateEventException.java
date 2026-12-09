package ui.exception;

/** Thrown when an event with the same name already exists. */
public class DuplicateEventException extends Exception {
    public DuplicateEventException(String message) {
        super(message);
    }
}
