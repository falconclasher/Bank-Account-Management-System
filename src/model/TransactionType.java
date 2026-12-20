package model;

/** All kinds of entries that can appear in a statement. */
public enum TransactionType {
    OPENING("Opening Deposit", true),
    DEPOSIT("Deposit", true),
    TRANSFER_IN("Transfer In", true),
    INTEREST("Interest", true),
    WITHDRAW("Withdrawal", false),
    TRANSFER_OUT("Transfer Out", false),
    FEE("Fee", false);

    private final String label;
    private final boolean credit;

    TransactionType(String label, boolean credit) {
        this.label = label;
        this.credit = credit;
    }

    public String getLabel() {
        return label;
    }

    public boolean isCredit() {
        return credit;
    }

    @Override
    public String toString() {
        return label;
    }
}
