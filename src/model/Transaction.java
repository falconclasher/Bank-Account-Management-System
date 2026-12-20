package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One entry of an account's transaction history. */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int transactionCounter = 0;
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm:ss");

    private static final DateTimeFormatter SHORT_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    private final int id;
    private final String accountNumber;
    private final TransactionType type;
    private final double amount;
    private final String note;
    private final double balanceAfter;
    private final LocalDateTime dateTime;

    public Transaction(String accountNumber, TransactionType type, double amount,
                       String note, double balanceAfter) {
        this.id = ++transactionCounter;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.note = note;
        this.balanceAfter = balanceAfter;
        this.dateTime = LocalDateTime.now();
    }

    public static void syncCounter(int highest) {
        transactionCounter = Math.max(transactionCounter, highest);
    }

    public int getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    /** Positive for money coming in, negative for money going out. */
    public double getSignedAmount() {
        return type.isCredit() ? amount : -amount;
    }

    public String getNote() {
        return note;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getShortTime() {
        return dateTime.format(SHORT_FORMAT);
    }

    public String getFormattedTime() {
        return dateTime.format(FORMAT);
    }
}
