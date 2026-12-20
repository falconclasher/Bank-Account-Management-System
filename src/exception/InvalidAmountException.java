package exception;

/** Thrown when an amount is invalid or breaks an account rule. */
public class InvalidAmountException extends BankException {
    public InvalidAmountException(String message) {
        super(message);
    }
}
