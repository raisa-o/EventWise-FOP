package ui.exception;

/** Thrown when an income/expense amount is not a positive number. */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
