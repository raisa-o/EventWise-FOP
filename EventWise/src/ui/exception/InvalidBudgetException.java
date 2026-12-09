package ui.exception;

/** Thrown when an event name is empty or the allocated budget is not a positive number. */
public class InvalidBudgetException extends Exception {
    public InvalidBudgetException(String message) {
        super(message);
    }
}
