package ui;

import exception.BankException;
import exception.InvalidInputException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.Account;
import model.Transaction;
import service.BankService;
import util.Validator;

/** Deposit, withdraw and transfer money. The form adapts to the chosen operation. */
public class TransactionPanel extends JPanel {
    private static final String DEPOSIT = "Deposit";
    private static final String WITHDRAW = "Withdraw";
    private static final String TRANSFER = "Transfer";

    private final BankService bank;
    private final MainFrame frame;

    private final JComboBox<Account> cmbAccount = new JComboBox<>();
    private final JComboBox<Account> cmbTarget = new JComboBox<>();
    private final JComboBox<String> cmbOperation =
            new JComboBox<>(new String[] {DEPOSIT, WITHDRAW, TRANSFER});
    private final JTextField txtAmount = new JTextField();
    private final JPasswordField txtPin = new JPasswordField();
    private final JTextField txtNote = new JTextField();
    private final JLabel lblTargetCaption = Theme.label("Transfer to:", Theme.BASE, Theme.TEXT);
    private final JLabel lblPinCaption = Theme.label("Account PIN:", Theme.BASE, Theme.TEXT);
    private final StyledButton btnSubmit = new StyledButton("Confirm Deposit", Theme.SUCCESS);

    private final JLabel lblBalance = Theme.label("Tk 0.00", Theme.BIG, Theme.PRIMARY);
    private final JLabel lblAvailable = Theme.label("-", Theme.BASE, Theme.TEXT);
    private final JLabel lblLimit = Theme.label("-", Theme.BASE, Theme.TEXT);
    private final JLabel lblInfo = Theme.label("-", Theme.BASE, Theme.TEXT);
    private final ReadOnlyTableModel activityModel = new ReadOnlyTableModel(
            new String[] {"Time", "Type", "Amount", "Balance After"},
            new Class<?>[] {String.class, String.class, Double.class, Double.class});

    private boolean updating = false;

    public TransactionPanel(BankService bank, MainFrame frame) {
        this.bank = bank;
        this.frame = frame;

        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(buildFormCard(), BorderLayout.WEST);
        add(buildSummaryCard(), BorderLayout.CENTER);

        cmbOperation.addActionListener(e -> updateForm());
        cmbAccount.addActionListener(e -> {
            if (!updating) {
                refreshTargets();
                updateSummary();
            }
        });
        btnSubmit.addActionListener(e -> submit());
        updateForm();
    }

    // ===================== form =====================
    private JPanel buildFormCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(470, 0));
        card.add(Theme.label("New transaction", Theme.HEADING, Theme.PRIMARY), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        int row = 0;
        addRow(form, row++, Theme.label("Account:", Theme.BASE, Theme.TEXT), cmbAccount);
        addRow(form, row++, Theme.label("Operation:", Theme.BASE, Theme.TEXT), cmbOperation);

        JPanel amountBox = new JPanel(new BorderLayout(0, 6));
        amountBox.setOpaque(false);
        txtAmount.setPreferredSize(new Dimension(200, 34));
        amountBox.add(txtAmount, BorderLayout.NORTH);
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        quick.setOpaque(false);
        for (String value : new String[] {"500", "1000", "5000", "10000"}) {
            StyledButton b = new StyledButton(String.format("%,d", Integer.parseInt(value)), Theme.MUTED);
            b.setFont(Theme.SMALL);
            b.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
            b.addActionListener(e -> txtAmount.setText(value));
            quick.add(b);
        }
        amountBox.add(quick, BorderLayout.SOUTH);
        addRow(form, row++, Theme.label("Amount (Tk):", Theme.BASE, Theme.TEXT), amountBox);

        addRow(form, row++, lblTargetCaption, cmbTarget);
        addRow(form, row++, lblPinCaption, txtPin);
        addRow(form, row++, Theme.label("Note (optional):", Theme.BASE, Theme.TEXT), txtNote);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(16, 0, 0, 0);
        btnSubmit.setPreferredSize(new Dimension(200, 44));
        form.add(btnSubmit, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weighty = 1;
        form.add(new JLabel(), gbc);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private void addRow(JPanel panel, int row, JLabel label, Component field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(10, 0, 6, 14);
        panel.add(label, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        if (field instanceof JTextField) {
            ((JTextField) field).setPreferredSize(new Dimension(200, 34));
        }
        panel.add(field, gbc);
    }

    private void updateForm() {
        String op = (String) cmbOperation.getSelectedItem();
        boolean transfer = TRANSFER.equals(op);
        boolean needsPin = !DEPOSIT.equals(op);
        lblTargetCaption.setVisible(transfer);
        cmbTarget.setVisible(transfer);
        lblPinCaption.setVisible(needsPin);
        txtPin.setVisible(needsPin);
        btnSubmit.setText("Confirm " + op);
        revalidate();
        repaint();
    }

    // ===================== summary =====================
    private JPanel buildSummaryCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new GridLayout(0, 1, 0, 4));
        top.setOpaque(false);
        top.add(Theme.label("Current balance", Theme.BASE, Theme.MUTED));
        top.add(lblBalance);
        top.add(lblAvailable);
        top.add(lblLimit);
        top.add(lblInfo);
        card.add(top, BorderLayout.NORTH);

        JTable table = new JTable(activityModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new Theme.SignedMoneyRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(110);

        JPanel activity = new JPanel(new BorderLayout(0, 8));
        activity.setOpaque(false);
        activity.add(Theme.label("Latest activity on this account", Theme.HEADING, Theme.PRIMARY),
                BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        activity.add(scroll, BorderLayout.CENTER);
        card.add(activity, BorderLayout.CENTER);
        return card;
    }

    private void updateSummary() {
        Account a = (Account) cmbAccount.getSelectedItem();
        activityModel.setRowCount(0);
        if (a == null) {
            lblBalance.setText("Tk 0.00");
            lblAvailable.setText("No account selected. Open one in the Accounts tab.");
            lblLimit.setText(" ");
            lblInfo.setText(" ");
            return;
        }
        lblBalance.setText(Theme.money(a.getBalance()));
        lblAvailable.setText("Available to withdraw:  " + Theme.money(a.getAvailableBalance()));
        lblLimit.setText("Daily limit left:  " + Theme.money(a.getRemainingDailyLimit()));
        lblInfo.setText(a.isFrozen() ? "Status:  FROZEN" : "Status:  Active");
        lblInfo.setForeground(a.isFrozen() ? Theme.DANGER : Theme.SUCCESS);

        List<Transaction> list = a.getHistory();
        for (int i = list.size() - 1, shown = 0; i >= 0 && shown < 12; i--, shown++) {
            Transaction t = list.get(i);
            activityModel.addRow(new Object[] {t.getShortTime(), t.getType().getLabel(),
                t.getSignedAmount(), t.getBalanceAfter()});
        }
    }

    private void refreshTargets() {
        Account from = (Account) cmbAccount.getSelectedItem();
        List<Account> others = new ArrayList<>();
        for (Account a : bank.getAllAccounts()) {
            if (from == null || !a.getAccountNumber().equals(from.getAccountNumber())) {
                others.add(a);
            }
        }
        boolean wasUpdating = updating;
        updating = true;
        UiUtil.fillAccountCombo(cmbTarget, others);
        updating = wasUpdating;
    }

    // ===================== submit =====================
    private void submit() {
        try {
            Account from = (Account) cmbAccount.getSelectedItem();
            if (from == null) {
                throw new InvalidInputException("Please open an account first (Accounts tab).");
            }
            double amount = Validator.parseAmount(txtAmount.getText());
            String op = (String) cmbOperation.getSelectedItem();
            String pin = new String(txtPin.getPassword());
            String note = txtNote.getText();
            String number = from.getAccountNumber();
            String message;

            if (DEPOSIT.equals(op)) {
                bank.deposit(number, amount, note);
                message = Theme.money(amount) + " deposited into " + number + ".";
            } else if (WITHDRAW.equals(op)) {
                bank.withdraw(number, amount, pin, note);
                message = Theme.money(amount) + " withdrawn from " + number + ".";
            } else {
                Account to = (Account) cmbTarget.getSelectedItem();
                if (to == null) {
                    throw new InvalidInputException("Please choose the account to transfer to.");
                }
                bank.transfer(number, to.getAccountNumber(), amount, pin);
                message = Theme.money(amount) + " transferred from " + number
                        + " to " + to.getAccountNumber() + ".";
            }

            txtAmount.setText("");
            txtPin.setText("");
            txtNote.setText("");
            frame.dataChanged();
            frame.showStatus(message + "  New balance: " + Theme.money(from.getBalance()), true);
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    // ===================== refresh =====================
    public void refresh() {
        updating = true;
        UiUtil.fillAccountCombo(cmbAccount, bank.getAllAccounts());
        updating = false;
        refreshTargets();
        updateSummary();
    }
}
