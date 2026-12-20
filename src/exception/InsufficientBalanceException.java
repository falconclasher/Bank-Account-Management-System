package exception;

/** Thrown when a withdrawal or transfer is bigger than the available balance. */
public class InsufficientBalanceException extends BankException {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
