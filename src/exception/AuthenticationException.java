package exception;

/** Thrown when a login or PIN check fails. */
public class AuthenticationException extends BankException {
    public AuthenticationException(String message) {
        super(message);
    }
}
