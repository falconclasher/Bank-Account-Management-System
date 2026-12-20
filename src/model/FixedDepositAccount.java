package model;

import exception.BankException;
import exception.InvalidAmountException;
import java.time.LocalDate;

/** Fixed deposit: high interest, but early withdrawal costs a penalty fee. */
public class FixedDepositAccount extends Account {
    private static final long serialVersionUID = 1L;

    public static final double MIN_DEPOSIT = 5000.0;
    public static final double INTEREST_RATE = 0.08;
    public static final double PENALTY_RATE = 0.05;

    private final int termMonths;
    private final LocalDate maturityDate;

    public FixedDepositAccount(Customer owner, double initialDeposit, String pin,
                               int termMonths) throws BankException {
        super(owner, checkOpening(initialDeposit), pin);
        if (termMonths <= 0) {
            throw new InvalidAmountException("Please choose a valid term.");
        }
        this.termMonths = termMonths;
        this.maturityDate = LocalDate.now().plusMonths(termMonths);
    }

    public static double checkOpening(double initialDeposit) throws InvalidAmountException {
        if (initialDeposit < MIN_DEPOSIT) {
            throw new InvalidAmountException(String.format(
                    "A Fixed Deposit needs an opening deposit of at least Tk %,.0f.", MIN_DEPOSIT));
        }
        return initialDeposit;
    }

    public boolean isMatured() {
        return !LocalDate.now().isBefore(maturityDate);
    }

    public int getTermMonths() {
        return termMonths;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    @Override
    public double getAvailableBalance() {
        return isMatured() ? getBalance() : getBalance() / (1 + PENALTY_RATE);
    }

    @Override
    protected double calculateFee(double amount) {
        return isMatured() ? 0 : round(amount * PENALTY_RATE);
    }

    @Override
    protected String getFeeNote() {
        return "Early withdrawal penalty (5%)";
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
        return "Fixed Deposit";
    }

    @Override
    public String getRulesSummary() {
        return String.format("Interest %.0f%% per year. %d-month term, matures on %s. "
                        + "Withdrawing before maturity costs a 5%% penalty.",
                INTEREST_RATE * 100, termMonths, maturityDate);
    }

    @Override
    protected String getInsufficientMessage() {
        return String.format("Not enough balance (a 5%% early-withdrawal penalty applies).%n"
                + "You can withdraw at most Tk %,.2f.", getAvailableBalance());
    }
}
