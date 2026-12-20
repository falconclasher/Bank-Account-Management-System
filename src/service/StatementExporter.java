package service;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import model.Account;
import model.Transaction;

/** Exports an account statement as a CSV file (opens in Excel). */
public final class StatementExporter {
    private StatementExporter() {
    }

    public static void exportCsv(Account account, List<Transaction> rows, File file)
            throws IOException {
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            out.println("Account," + account.getAccountNumber());
            out.println("Holder," + csv(account.getOwner().getName()));
            out.println("Type," + account.getAccountType());
            out.println(String.format("Balance,%.2f", account.getBalance()));
            out.println();
            out.println("ID,Date/Time,Type,Description,Amount,Balance After");
            for (Transaction t : rows) {
                out.println(t.getId() + "," + csv(t.getFormattedTime()) + ","
                        + csv(t.getType().getLabel()) + "," + csv(t.getNote()) + ","
                        + String.format("%.2f", t.getSignedAmount()) + ","
                        + String.format("%.2f", t.getBalanceAfter()));
            }
        }
    }

    private static String csv(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
