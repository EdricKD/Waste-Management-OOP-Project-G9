package logic;

public class InvalidDataException extends Exception {
    public InvalidDataException(int line, String message) {
        super(line > 0 ? "Line " + line + ": " + message : message);
    }
}
