package ui;

import exception.BankException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Account;
import model.Transaction;
import model.TransactionType;
import service.BankService;
import service.StatementExporter;

/** Account statement with a type filter and CSV export. */
public class HistoryPanel extends JPanel {
    private final BankService bank;
    private final MainFrame frame;

    private final JComboBox<Account> cmbAccount = new JComboBox<>();
    private final JComboBox<Object> cmbType = new JComboBox<>();
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            new String[] {"ID", "Date / Time", "Type", "Description", "Amount", "Balance After"},
            new Class<?>[] {Integer.class, String.class, String.class, String.class,
                Double.class, Double.class});
    private final JTable table = new JTable(model);

    private final JLabel lblIn = Theme.label("Money in: Tk 0.00", Theme.BOLD, Theme.SUCCESS);
    private final JLabel lblOut = Theme.label("Money out: Tk 0.00", Theme.BOLD, Theme.DANGER);
    private final JLabel lblCount = Theme.label("0 entries", Theme.BOLD, Theme.MUTED);

    private boolean updating = false;
    private List<Transaction> shown = new ArrayList<>();

    public HistoryPanel(BankService bank, MainFrame frame) {
        this.bank = bank;
        this.frame = frame;

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        // top bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.label("Account statement", Theme.HEADING, Theme.PRIMARY), BorderLayout.WEST);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tools.setOpaque(false);
        tools.add(Theme.label("Account:", Theme.BASE, Theme.TEXT));
        cmbAccount.setPreferredSize(new Dimension(280, 32));
        tools.add(cmbAccount);
        tools.add(Theme.label("Show:", Theme.BASE, Theme.TEXT));
        cmbType.addItem("All Types");
        for (TransactionType t : TransactionType.values()) {
            cmbType.addItem(t);
        }
        cmbType.setPreferredSize(new Dimension(160, 32));
        tools.add(cmbType);
        StyledButton btnExport = new StyledButton("Export CSV", Theme.ACCENT);
        tools.add(btnExport);
        top.add(tools, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // table
        Theme.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.SignedMoneyRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(260);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(scroll, BorderLayout.CENTER);

        // summary
        JPanel summary = new JPanel(new GridLayout(1, 3, 10, 0));
        summary.setOpaque(false);
        summary.add(lblIn);
        summary.add(lblOut);
        summary.add(lblCount);
        card.add(summary, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);

        cmbAccount.addActionListener(e -> {
            if (!updating) {
                reload();
            }
        });
        cmbType.addActionListener(e -> {
            if (!updating) {
                reload();
            }
        });
        btnExport.addActionListener(e -> exportCsv());
    }

    private void reload() {
        model.setRowCount(0);
        shown = new ArrayList<>();
        double in = 0;
        double out = 0;

        Account a = (Account) cmbAccount.getSelectedItem();
        Object filter = cmbType.getSelectedItem();
        if (a != null) {
            List<Transaction> list = a.getHistory();
            for (int i = list.size() - 1; i >= 0; i--) {   // newest first
                Transaction t = list.get(i);
                if (filter instanceof TransactionType && t.getType() != filter) {
                    continue;
                }
                shown.add(t);
                model.addRow(new Object[] {t.getId(), t.getFormattedTime(), t.getType().getLabel(),
                    t.getNote(), t.getSignedAmount(), t.getBalanceAfter()});
                if (t.getType().isCredit()) {
                    in += t.getAmount();
                } else {
                    out += t.getAmount();
                }
            }
        }
        lblIn.setText("Money in:  " + Theme.money(in));
        lblOut.setText("Money out:  " + Theme.money(out));
        lblCount.setText(shown.size() + " entries");
    }

    private void exportCsv() {
        Account a = (Account) cmbAccount.getSelectedItem();
        if (a == null) {
            frame.showStatus("Select an account first.", false);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save statement");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file (*.csv)", "csv"));
        chooser.setSelectedFile(new File("statement_" + a.getAccountNumber() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        try {
            StatementExporter.exportCsv(a, shown, file);
            frame.showStatus("Statement saved to " + file.getName(), true);
        } catch (IOException ex) {
            frame.showError("Could not save the file: " + ex.getMessage());
        }
    }

    public void refresh() {
        updating = true;
        UiUtil.fillAccountCombo(cmbAccount, bank.getAllAccounts());
        updating = false;
        reload();
    }

    /** Lets other panels open the statement of a specific account. */
    public void showAccount(String accountNumber) throws BankException {
        cmbAccount.setSelectedItem(bank.getAccount(accountNumber));
    }
}
