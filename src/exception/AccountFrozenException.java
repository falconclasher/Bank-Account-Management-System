package exception;

/** Thrown when someone tries to use a frozen account. */
public class AccountFrozenException extends BankException {
    public AccountFrozenException(String accountNumber) {
        super("Account " + accountNumber + " is frozen. Unfreeze it to continue.");
    }
}
