package service;

import exception.AccountNotFoundException;
import exception.BankException;
import exception.InvalidAmountException;
import exception.InvalidInputException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Account;
import model.CurrentAccount;
import model.Customer;
import model.FixedDepositAccount;
import model.SavingsAccount;
import model.Transaction;
import util.Validator;

/** Business logic of the bank. All accounts are kept in a LinkedHashMap. */
public class BankService {
    public static final String TYPE_SAVINGS = "Savings";
    public static final String TYPE_CURRENT = "Current";
    public static final String TYPE_FIXED = "Fixed Deposit";
    public static final String[] ACCOUNT_TYPES = {TYPE_SAVINGS, TYPE_CURRENT, TYPE_FIXED};

    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final File dataFile;

    public BankService(File dataFile) {
        this.dataFile = dataFile;
    }

    public BankService() {
        this(new File("bank_data.dat"));
    }

    // ---------------- open / find ----------------
    public Account openAccount(String name, String email, String phone, String type,
                               double initialDeposit, String pin, int termMonths)
            throws BankException {
        Validator.validateName(name);
        Validator.validateEmail(email);
        Validator.validatePhone(phone);
        Validator.validatePin(pin);

        Account account;
        // Polymorphism: every account type is stored and used as "Account"
        switch (type) {
            case TYPE_SAVINGS:
                SavingsAccount.checkOpening(initialDeposit);
                account = new SavingsAccount(new Customer(name.trim(), email.trim(), phone.trim()),
                        initialDeposit, pin);
                break;
            case TYPE_CURRENT:
                account = new CurrentAccount(new Customer(name.trim(), email.trim(), phone.trim()),
                        initialDeposit, pin);
                break;
            case TYPE_FIXED:
                FixedDepositAccount.checkOpening(initialDeposit);
                account = new FixedDepositAccount(
                        new Customer(name.trim(), email.trim(), phone.trim()),
                        initialDeposit, pin, termMonths);
                break;
            default:
                throw new InvalidInputException("Please select an account type.");
        }

        accounts.put(account.getAccountNumber(), account);
        return account;
    }

    public Account getAccount(String accountNumber) throws BankException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new InvalidInputException("Please select an account.");
        }
        Account account = accounts.get(accountNumber.trim().toUpperCase());
        if (account == null) {
            throw new AccountNotFoundException(accountNumber.trim());
        }
        return account;
    }

    // ---------------- money operations ----------------
    public Account deposit(String accountNumber, double amount, String note)
            throws BankException {
        Account account = getAccount(accountNumber);
        if (note == null || note.trim().isEmpty()) {
            account.deposit(amount);
        } else {
            account.deposit(amount, note.trim());
        }
        return account;
    }

    public Account withdraw(String accountNumber, double amount, String pin, String note)
            throws BankException {
        Account account = getAccount(accountNumber);
        account.verifyPin(pin);
        if (note == null || note.trim().isEmpty()) {
            account.withdraw(amount);
        } else {
            account.withdraw(amount, note.trim());
        }
        return account;
    }

    public void transfer(String fromNumber, String toNumber, double amount, String pin)
            throws BankException {
        Account from = getAccount(fromNumber);
        Account to = getAccount(toNumber);

        if (from == to) {
            throw new InvalidAmountException("You cannot transfer to the same account.");
        }
        from.verifyPin(pin);
        to.ensureActive();   // check first, so money is never taken without being delivered

        from.transferOut(amount, to.getAccountNumber());
        to.receiveTransfer(amount, from.getAccountNumber());
    }

    public double applyInterest(String accountNumber) throws BankException {
        Account account = getAccount(accountNumber);
        account.ensureActive();
        return account.applyInterest();
    }

    public double applyInterestToAll() {
        double total = 0;
        for (Account a : accounts.values()) {
            if (!a.isFrozen()) {
                total += a.applyInterest();
            }
        }
        return total;
    }

    // ---------------- account management ----------------
    public void setFrozen(String accountNumber, boolean frozen) throws BankException {
        getAccount(accountNumber).setFrozen(frozen);
    }

    public void changePin(String accountNumber, String oldPin, String newPin)
            throws BankException {
        getAccount(accountNumber).changePin(oldPin, newPin);
    }

    public void closeAccount(String accountNumber) throws BankException {
        Account account = getAccount(accountNumber);
        if (account.getBalance() < 0) {
            throw new InvalidAmountException(
                    "This account is overdrawn. Clear the negative balance before closing it.");
        }
        accounts.remove(account.getAccountNumber());
    }

    // ---------------- reports ----------------
    public ArrayList<Account> getAllAccounts() {
        return new ArrayList<>(accounts.values());
    }

    public int getAccountCount() {
        return accounts.size();
    }

    public double getTotalBalance() {
        double total = 0;
        for (Account a : accounts.values()) {
            total += a.getBalance();
        }
        return total;
    }

    public int getTransactionCount() {
        int count = 0;
        for (Account a : accounts.values()) {
            count += a.getHistory().size();
        }
        return count;
    }

    public int getFrozenCount() {
        int count = 0;
        for (Account a : accounts.values()) {
            if (a.isFrozen()) {
                count++;
            }
        }
        return count;
    }

    public Map<String, Double> getBalanceByType() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (String type : ACCOUNT_TYPES) {
            result.put(type, 0.0);
        }
        for (Account a : accounts.values()) {
            result.merge(a.getAccountType(), a.getBalance(), Double::sum);
        }
        return result;
    }

    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> all = new ArrayList<>();
        for (Account a : accounts.values()) {
            all.addAll(a.getHistory());
        }
        all.sort(Comparator.comparingInt(Transaction::getId).reversed());
        return all.size() > limit ? new ArrayList<>(all.subList(0, limit)) : all;
    }

    // ---------------- storage ----------------
    public void save() throws IOException {
        FileStorage.save(getAllAccounts(), dataFile);
    }

    /** Loads saved data. Returns false when there is no saved file yet. */
    public boolean load() throws IOException, ClassNotFoundException {
        if (!dataFile.exists()) {
            return false;
        }
        accounts.clear();
        int maxAccount = 1000;
        int maxCustomer = 0;
        int maxTransaction = 0;
        for (Account a : FileStorage.load(dataFile)) {
            accounts.put(a.getAccountNumber(), a);
            maxAccount = Math.max(maxAccount, Integer.parseInt(a.getAccountNumber().substring(3)));
            maxCustomer = Math.max(maxCustomer,
                    Integer.parseInt(a.getOwner().getCustomerId().substring(3)));
            for (Transaction t : a.getHistory()) {
                maxTransaction = Math.max(maxTransaction, t.getId());
            }
        }
        // static counters are not saved, so restore them to avoid duplicate numbers
        Account.syncCounter(maxAccount);
        Customer.syncCounter(maxCustomer);
        Transaction.syncCounter(maxTransaction);
        return true;
    }

    public void loadDemoData() {
        try {
            Account a = openAccount("Rahim Uddin", "rahim@mail.com", "01711111111",
                    TYPE_SAVINGS, 25000, "1234", 0);
            Account b = openAccount("Nusrat Jahan", "nusrat@mail.com", "01822222222",
                    TYPE_CURRENT, 10000, "1234", 0);
            Account c = openAccount("Karim Hossain", "karim@mail.com", "01933333333",
                    TYPE_FIXED, 50000, "1234", 12);
            deposit(a.getAccountNumber(), 5000, "Salary");
            withdraw(a.getAccountNumber(), 2000, "1234", "Shopping");
            transfer(a.getAccountNumber(), b.getAccountNumber(), 3000, "1234");
            deposit(b.getAccountNumber(), 1500, "");
            a.applyInterest();
            c.applyInterest();
        } catch (BankException e) {
            throw new IllegalStateException(e);
        }
    }
}
