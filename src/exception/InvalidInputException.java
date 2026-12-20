package exception;

/** Thrown when a field is empty or contains invalid text. */
public class InvalidInputException extends BankException {
    public InvalidInputException(String message) {
        super(message);
    }
}
