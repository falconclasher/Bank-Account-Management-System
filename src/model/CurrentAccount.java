package model;

import exception.BankException;

/** Current account: allows an overdraft but pays no interest. */
public class CurrentAccount extends Account {
    private static final long serialVersionUID = 1L;

    public static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(Customer owner, double initialDeposit, String pin)
            throws BankException {
        super(owner, initialDeposit, pin);
    }

    @Override
    public double getAvailableBalance() {
        return getBalance() + OVERDRAFT_LIMIT;
    }

    @Override
    public double calculateInterest() {
        return 0;
    }

    @Override
    public double getInterestRate() {
        return 0;
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    @Override
    public String getRulesSummary() {
        return String.format("Overdraft up to Tk %,.0f allowed. No interest.", OVERDRAFT_LIMIT);
    }

    @Override
    protected String getInsufficientMessage() {
        return String.format("Overdraft limit of Tk %,.0f exceeded.%nYou can use at most Tk %,.2f.",
                OVERDRAFT_LIMIT, getAvailableBalance());
    }
}
