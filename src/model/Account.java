package model;

import exception.AccountFrozenException;
import exception.AuthenticationException;
import exception.BankException;
import exception.InsufficientBalanceException;
import exception.InvalidAmountException;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import util.SecurityUtil;
import util.Validator;

/**
 * Abstract base class of all bank accounts.
 * Shows: abstraction, encapsulation, interface implementation, overloading,
 * static members, abstract methods and the template-method pattern.
 */
public abstract class Account implements Transactable, Serializable {
    private static final long serialVersionUID = 1L;

    public static final double DAILY_LIMIT = 50000.0;       // constant
    private static int accountCounter = 1000;               // static member

    private final String accountNumber;
    private final Customer owner;
    private final LocalDate openedOn;
    private double balance;                                 // private: no setter
    private String pinHash;                                 // PIN is stored hashed
    private boolean frozen;
    private final ArrayList<Transaction> history = new ArrayList<>();

    protected Account(Customer owner, double initialDeposit, String pin)
            throws BankException {
        if (initialDeposit < 0) {
            throw new InvalidAmountException("Initial deposit cannot be negative.");
        }
        Validator.validatePin(pin);
        this.owner = owner;
        this.accountNumber = "ACC" + (++accountCounter);
        this.openedOn = LocalDate.now();
        this.pinHash = SecurityUtil.hash(pin);
        if (initialDeposit > 0) {
            credit(initialDeposit, TransactionType.OPENING, "Account opened");
        }
    }

    public static void syncCounter(int highest) {
        accountCounter = Math.max(accountCounter, highest);
    }

    // ---------- helpers ----------
    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private void record(TransactionType type, double amount, String note) {
        history.add(new Transaction(accountNumber, type, amount, note, balance));
    }

    protected void credit(double amount, TransactionType type, String note) {
        balance = round(balance + amount);
        record(type, amount, note);
    }

    protected void debit(double amount, TransactionType type, String note) {
        balance = round(balance - amount);
        record(type, amount, note);
    }

    protected static void validateAmount(double amount) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
    }

    public void ensureActive() throws AccountFrozenException {
        if (frozen) {
            throw new AccountFrozenException(accountNumber);
        }
    }

    // ---------- security ----------
    public void verifyPin(String pin) throws AuthenticationException {
        if (pin == null || !SecurityUtil.hash(pin).equals(pinHash)) {
            throw new AuthenticationException("Incorrect PIN. Please try again.");
        }
    }

    public void changePin(String oldPin, String newPin) throws BankException {
        verifyPin(oldPin);
        Validator.validatePin(newPin);
        pinHash = SecurityUtil.hash(newPin);
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    // ---------- deposits ----------
    @Override
    public void deposit(double amount) throws BankException {
        deposit(amount, "Cash deposit");
    }

    // Method OVERLOADING: same name, different parameters
    public void deposit(double amount, String note) throws BankException {
        ensureActive();
        validateAmount(amount);
        credit(amount, TransactionType.DEPOSIT, note);
    }

    public void receiveTransfer(double amount, String fromAccountNumber)
            throws BankException {
        ensureActive();
        validateAmount(amount);
        credit(amount, TransactionType.TRANSFER_IN, "Transfer from " + fromAccountNumber);
    }

    // ---------- withdrawals ----------
    @Override
    public void withdraw(double amount) throws BankException {
        withdraw(amount, "Cash withdrawal");
    }

    public void withdraw(double amount, String note) throws BankException {
        debitWithChecks(amount, note, TransactionType.WITHDRAW);
    }

    public void transferOut(double amount, String toAccountNumber) throws BankException {
        debitWithChecks(amount, "Transfer to " + toAccountNumber, TransactionType.TRANSFER_OUT);
    }

    /** Template method: the steps are fixed, child classes fill in the details. */
    private void debitWithChecks(double amount, String note, TransactionType type)
            throws BankException {
        ensureActive();
        validateAmount(amount);

        if (getTodayDebits() + amount > DAILY_LIMIT + 0.005) {
            throw new InvalidAmountException(String.format(
                    "Daily limit of Tk %,.0f exceeded.%nYou can still withdraw/transfer Tk %,.2f today.",
                    DAILY_LIMIT, getRemainingDailyLimit()));
        }
        if (amount > getAvailableBalance() + 0.005) {
            throw new InsufficientBalanceException(getInsufficientMessage());
        }

        double fee = calculateFee(amount);
        debit(amount, type, note);
        if (fee > 0) {
            debit(fee, TransactionType.FEE, getFeeNote());
        }
    }

    private double getTodayDebits() {
        double total = 0;
        LocalDate today = LocalDate.now();
        for (Transaction t : history) {
            boolean outgoing = t.getType() == TransactionType.WITHDRAW
                    || t.getType() == TransactionType.TRANSFER_OUT;
            if (outgoing && t.getDateTime().toLocalDate().equals(today)) {
                total += t.getAmount();
            }
        }
        return total;
    }

    public double getRemainingDailyLimit() {
        return Math.max(0, DAILY_LIMIT - getTodayDebits());
    }

    // ---------- hooks that child classes override (polymorphism) ----------
    public abstract double getAvailableBalance();

    public abstract double calculateInterest();

    public abstract double getInterestRate();

    public abstract String getAccountType();

    public abstract String getRulesSummary();

    protected abstract String getInsufficientMessage();

    protected double calculateFee(double amount) {
        return 0;
    }

    protected String getFeeNote() {
        return "Fee";
    }

    public double applyInterest() {
        double interest = round(calculateInterest());
        if (interest > 0) {
            credit(interest, TransactionType.INTEREST, "Monthly interest added");
        }
        return interest;
    }

    // ---------- getters ----------
    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public ArrayList<Transaction> getHistory() {
        return new ArrayList<>(history);
    }

    public void displayDetails() {
        System.out.println("Account No: " + accountNumber);
        System.out.println("Type: " + getAccountType());
        owner.displayDetails();
        System.out.println("Balance: " + balance);
    }

    @Override
    public String toString() {
        return accountNumber + " - " + owner.getName() + " (" + getAccountType() + ")";
    }
}
