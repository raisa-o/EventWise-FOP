package ui.exception;

/** Thrown when a category does not exist for the entry type. */
public class InvalidCategoryException extends Exception {
    public InvalidCategoryException(String message) {
        super(message);
    }
}
