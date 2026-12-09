package ui.exception;

/** Thrown when a .txt file cannot be read/written or contains a corrupted line. */
public class DataFileException extends Exception {
    public DataFileException(String message) {
        super(message);
    }
}
