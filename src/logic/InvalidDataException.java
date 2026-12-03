package logic;

/** Thrown when a data file has a bad line. Reports the line number. */
public class InvalidDataException extends Exception {
    public InvalidDataException(int line, String message) {
        super(line > 0 ? "Line " + line + ": " + message : message);
    }
}
