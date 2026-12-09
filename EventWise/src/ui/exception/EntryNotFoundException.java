package ui.exception;

/** Thrown when an income/expense record to edit or delete does not exist. */
public class EntryNotFoundException extends Exception {
    public EntryNotFoundException(String message) {
        super(message);
    }
}
