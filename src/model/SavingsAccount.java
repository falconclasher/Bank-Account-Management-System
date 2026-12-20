package model;

import exception.BankException;
import exception.InvalidAmountException;

/** Savings account: must keep a minimum balance and earns interest. */
public class SavingsAccount extends Account {
    private static final long serialVersionUID = 1L;

    public static final double MIN_BALANCE = 500.0;
    public static final double INTEREST_RATE = 0.05;

    public SavingsAccount(Customer owner, double initialDeposit, String pin)
            throws BankException {
        super(owner, checkOpening(initialDeposit), pin);
    }

    public static double checkOpening(double initialDeposit) throws InvalidAmountException {
        if (initialDeposit < MIN_BALANCE) {
            throw new InvalidAmountException(String.format(
                    "A Savings account needs an opening deposit of at least Tk %,.0f.", MIN_BALANCE));
        }
        return initialDeposit;
    }

    @Override
    public double getAvailableBalance() {
        return Math.max(0, getBalance() - MIN_BALANCE);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 12;
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public String getRulesSummary() {
        return String.format("Minimum balance Tk %,.0f. Interest %.0f%% per year, added monthly.",
                MIN_BALANCE, INTEREST_RATE * 100);
    }

    @Override
    protected String getInsufficientMessage() {
        return String.format("A Savings account must keep Tk %,.0f.%nYou can use at most Tk %,.2f.",
                MIN_BALANCE, getAvailableBalance());
    }
}
