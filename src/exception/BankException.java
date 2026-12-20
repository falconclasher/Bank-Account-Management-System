package exception;

/** Parent of all custom exceptions of the banking system. */
public class BankException extends Exception {
    public BankException(String message) {
        super(message);
    }
}
