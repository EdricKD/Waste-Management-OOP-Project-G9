package logic;

/** Thrown when no road path exists between two zones. */
public class RoutingException extends Exception {
    public RoutingException(String message) {
        super(message);
    }
}
