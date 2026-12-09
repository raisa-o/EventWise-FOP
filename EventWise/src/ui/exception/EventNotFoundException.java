package ui.exception;

/** Thrown when an operation refers to an event that does not exist. */
public class EventNotFoundException extends Exception {
    public EventNotFoundException(String message) {
        super(message);
    }
}
