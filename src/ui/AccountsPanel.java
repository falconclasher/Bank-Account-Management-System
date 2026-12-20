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
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import model.Account;
import model.FixedDepositAccount;
import service.BankService;
import util.Validator;

/** Open new accounts and manage existing ones (search, freeze, PIN, close). */
public class AccountsPanel extends JPanel {
    private final BankService bank;
    private final MainFrame frame;

    // form
    private final JTextField txtName = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JComboBox<String> cmbType = new JComboBox<>(BankService.ACCOUNT_TYPES);
    private final JComboBox<String> cmbTerm =
            new JComboBox<>(new String[] {"6 months", "12 months", "24 months", "36 months"});
    private final JTextField txtInitial = new JTextField();
    private final JPasswordField txtPin = new JPasswordField();
    private final JPasswordField txtConfirm = new JPasswordField();
    private final JLabel lblTermCaption = Theme.label("Term:", Theme.BASE, Theme.TEXT);
    private final JLabel lblRules = new JLabel();

    // table
    private final ReadOnlyTableModel tableModel = new ReadOnlyTableModel(
            new String[] {"Account No", "Holder", "Type", "Phone", "Balance", "Status", "Opened"},
            new Class<?>[] {String.class, String.class, String.class, String.class,
                Double.class, String.class, String.class});
    private final JTable table = new JTable(tableModel);
    private final TableRowSorter<TableModel> sorter = new TableRowSorter<>(tableModel);
    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cmbFilter = new JComboBox<>();
    private final JLabel lblCount = Theme.label("0 accounts", Theme.BASE, Theme.MUTED);

    private final StyledButton btnFreeze = new StyledButton("Freeze", Theme.WARNING);

    public AccountsPanel(BankService bank, MainFrame frame) {
        this.bank = bank;
        this.frame = frame;

        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        add(buildFormCard(), BorderLayout.WEST);
        add(buildTableCard(), BorderLayout.CENTER);

        cmbType.addActionListener(e -> updateTypeInfo());
        updateTypeInfo();
    }

    // ===================== form =====================
    private JPanel buildFormCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(360, 0));
        card.add(Theme.label("Open a new account", Theme.HEADING, Theme.PRIMARY), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        int row = 0;
        addRow(form, row++, Theme.label("Full name:", Theme.BASE, Theme.TEXT), txtName);
        addRow(form, row++, Theme.label("Email:", Theme.BASE, Theme.TEXT), txtEmail);
        addRow(form, row++, Theme.label("Phone:", Theme.BASE, Theme.TEXT), txtPhone);
        addRow(form, row++, Theme.label("Account type:", Theme.BASE, Theme.TEXT), cmbType);
        addRow(form, row++, lblTermCaption, cmbTerm);
        addRow(form, row++, Theme.label("Initial deposit:", Theme.BASE, Theme.TEXT), txtInitial);
        addRow(form, row++, Theme.label("4-digit PIN:", Theme.BASE, Theme.TEXT), txtPin);
        addRow(form, row++, Theme.label("Confirm PIN:", Theme.BASE, Theme.TEXT), txtConfirm);

        lblRules.setFont(Theme.SMALL);
        lblRules.setForeground(Theme.MUTED);
        lblRules.setVerticalAlignment(JLabel.TOP);
        lblRules.setPreferredSize(new Dimension(300, 80));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 4, 0);
        form.add(lblRules, gbc);

        StyledButton btnOpen = new StyledButton("Open Account", Theme.SUCCESS);
        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(btnOpen, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weighty = 1;
        form.add(new JLabel(), gbc);

        card.add(form, BorderLayout.CENTER);
        btnOpen.addActionListener(e -> openAccount());
        return card;
    }

    private void addRow(JPanel panel, int row, JLabel label, Component field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(6, 0, 6, 12);
        panel.add(label, gbc);

        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        if (field instanceof JTextField) {
            ((JTextField) field).setPreferredSize(new Dimension(170, 32));
        }
        panel.add(field, gbc);
    }

    private void updateTypeInfo() {
        String type = (String) cmbType.getSelectedItem();
        boolean fixed = BankService.TYPE_FIXED.equals(type);
        lblTermCaption.setVisible(fixed);
        cmbTerm.setVisible(fixed);

        String info;
        if (BankService.TYPE_SAVINGS.equals(type)) {
            info = "Min. opening deposit Tk 500. Keep at least Tk 500 in the account. "
                    + "Earns 5% interest per year.";
        } else if (BankService.TYPE_CURRENT.equals(type)) {
            info = "Any opening deposit. Overdraft up to Tk 5,000 allowed. No interest.";
        } else {
            info = "Min. opening deposit Tk 5,000. Earns 8% interest per year. "
                    + "Early withdrawal costs a 5% penalty.";
        }
        lblRules.setText("<html>" + info + "</html>");
    }

    private void openAccount() {
        try {
            double initial = Validator.parseAmount(txtInitial.getText());
            String pin = new String(txtPin.getPassword());
            String confirm = new String(txtConfirm.getPassword());
            if (!pin.equals(confirm)) {
                throw new InvalidInputException("The two PINs do not match.");
            }
            String type = (String) cmbType.getSelectedItem();
            int term = 0;
            if (BankService.TYPE_FIXED.equals(type)) {
                term = Integer.parseInt(((String) cmbTerm.getSelectedItem()).split(" ")[0]);
            }

            Account account = bank.openAccount(txtName.getText(), txtEmail.getText(),
                    txtPhone.getText(), type, initial, pin, term);

            frame.dataChanged();
            clearForm();
            JOptionPane.showMessageDialog(this,
                    "Account opened successfully!\n\n"
                            + "Account Number:  " + account.getAccountNumber() + "\n"
                            + "Holder:  " + account.getOwner().getName() + "\n"
                            + "Type:  " + account.getAccountType() + "\n"
                            + "Balance:  " + Theme.money(account.getBalance()),
                    "Account Created", JOptionPane.INFORMATION_MESSAGE);
            frame.showStatus("Account " + account.getAccountNumber() + " created for "
                    + account.getOwner().getName() + ".", true);
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    private void clearForm() {
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtInitial.setText("");
        txtPin.setText("");
        txtConfirm.setText("");
        cmbType.setSelectedIndex(0);
        txtName.requestFocusInWindow();
    }

    // ===================== table =====================
    private JPanel buildTableCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));

        // top: title + search + filter
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(Theme.label("All accounts", Theme.HEADING, Theme.PRIMARY), BorderLayout.WEST);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tools.setOpaque(false);
        tools.add(Theme.label("Search:", Theme.BASE, Theme.TEXT));
        txtSearch.setPreferredSize(new Dimension(200, 32));
        tools.add(txtSearch);
        cmbFilter.addItem("All Types");
        for (String t : BankService.ACCOUNT_TYPES) {
            cmbFilter.addItem(t);
        }
        tools.add(cmbFilter);
        top.add(tools, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // table
        Theme.styleTable(table);
        table.setRowSorter(sorter);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(5).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                if ("Frozen".equals(value)) {
                    setForeground(Theme.DANGER);
                    setFont(Theme.BOLD);
                } else {
                    setForeground(Theme.SUCCESS);
                }
                return this;
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(105);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(scroll, BorderLayout.CENTER);

        // bottom: actions
        JPanel buttons = new JPanel(new GridLayout(1, 5, 10, 0));
        buttons.setOpaque(false);
        StyledButton btnDetails = new StyledButton("View Details", Theme.ACCENT);
        StyledButton btnPin = new StyledButton("Change PIN", Theme.PRIMARY);
        StyledButton btnInterest = new StyledButton("Add Interest", Theme.SUCCESS);
        StyledButton btnClose = new StyledButton("Close Account", Theme.DANGER);
        buttons.add(btnDetails);
        buttons.add(btnFreeze);
        buttons.add(btnPin);
        buttons.add(btnInterest);
        buttons.add(btnClose);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(lblCount, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        // events
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });
        cmbFilter.addActionListener(e -> applyFilter());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateFreezeButton();
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });
        btnDetails.addActionListener(e -> showDetails());
        btnFreeze.addActionListener(e -> toggleFreeze());
        btnPin.addActionListener(e -> changePin());
        btnInterest.addActionListener(e -> addInterest());
        btnClose.addActionListener(e -> closeAccount());
        return card;
    }

    private void applyFilter() {
        final String text = txtSearch.getText().trim().toLowerCase();
        final String type = (String) cmbFilter.getSelectedItem();
        sorter.setRowFilter(new RowFilter<TableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> entry) {
                if (type != null && !"All Types".equals(type)
                        && !type.equals(entry.getStringValue(2))) {
                    return false;
                }
                if (text.isEmpty()) {
                    return true;
                }
                for (int i = 0; i < entry.getValueCount(); i++) {
                    if (entry.getStringValue(i).toLowerCase().contains(text)) {
                        return true;
                    }
                }
                return false;
            }
        });
        lblCount.setText(table.getRowCount() + " account(s) shown");
    }

    private String selectedNumber() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0).toString();
    }

    private Account requireSelected() throws BankException {
        String number = selectedNumber();
        if (number == null) {
            throw new InvalidInputException("Please click an account in the table first.");
        }
        return bank.getAccount(number);
    }

    private void updateFreezeButton() {
        String number = selectedNumber();
        boolean frozen = false;
        if (number != null) {
            try {
                frozen = bank.getAccount(number).isFrozen();
            } catch (BankException ignored) {
                // the account disappeared; keep default text
            }
        }
        btnFreeze.setText(frozen ? "Unfreeze" : "Freeze");
    }

    // ===================== actions =====================
    private void showDetails() {
        try {
            Account a = requireSelected();
            String extra = "";
            if (a instanceof FixedDepositAccount) {
                FixedDepositAccount fd = (FixedDepositAccount) a;
                extra = "<tr><td><b>Maturity</b></td><td>" + fd.getMaturityDate()
                        + (fd.isMatured() ? " (matured)" : " (not matured yet)") + "</td></tr>";
            }
            String html = "<html><table cellpadding='3'>"
                    + "<tr><td><b>Account No</b></td><td>" + a.getAccountNumber() + "</td></tr>"
                    + "<tr><td><b>Holder</b></td><td>" + a.getOwner().getName() + "</td></tr>"
                    + "<tr><td><b>Customer ID</b></td><td>" + a.getOwner().getCustomerId() + "</td></tr>"
                    + "<tr><td><b>Email</b></td><td>" + a.getOwner().getEmail() + "</td></tr>"
                    + "<tr><td><b>Phone</b></td><td>" + a.getOwner().getPhone() + "</td></tr>"
                    + "<tr><td><b>Type</b></td><td>" + a.getAccountType() + "</td></tr>"
                    + "<tr><td><b>Balance</b></td><td>" + Theme.money(a.getBalance()) + "</td></tr>"
                    + "<tr><td><b>Available</b></td><td>" + Theme.money(a.getAvailableBalance()) + "</td></tr>"
                    + "<tr><td><b>Today's limit left</b></td><td>" + Theme.money(a.getRemainingDailyLimit()) + "</td></tr>"
                    + "<tr><td><b>Opened on</b></td><td>" + a.getOpenedOn() + "</td></tr>"
                    + "<tr><td><b>Status</b></td><td>" + (a.isFrozen() ? "Frozen" : "Active") + "</td></tr>"
                    + extra
                    + "<tr><td valign='top'><b>Rules</b></td><td width='260'>" + a.getRulesSummary() + "</td></tr>"
                    + "</table></html>";
            JOptionPane.showMessageDialog(this, new JLabel(html),
                    "Account Details", JOptionPane.PLAIN_MESSAGE);
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    private void toggleFreeze() {
        try {
            Account a = requireSelected();
            boolean freeze = !a.isFrozen();
            bank.setFrozen(a.getAccountNumber(), freeze);
            frame.dataChanged();
            frame.showStatus("Account " + a.getAccountNumber()
                    + (freeze ? " has been frozen." : " has been unfrozen."), true);
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    private void changePin() {
        try {
            Account a = requireSelected();
            JPasswordField oldPin = new JPasswordField();
            JPasswordField newPin = new JPasswordField();
            JPasswordField confirm = new JPasswordField();
            JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
            panel.add(new JLabel("Current PIN:"));
            panel.add(oldPin);
            panel.add(new JLabel("New 4-digit PIN:"));
            panel.add(newPin);
            panel.add(new JLabel("Confirm new PIN:"));
            panel.add(confirm);

            int choice = JOptionPane.showConfirmDialog(this, panel,
                    "Change PIN - " + a.getAccountNumber(),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }
            String np = new String(newPin.getPassword());
            if (!np.equals(new String(confirm.getPassword()))) {
                throw new InvalidInputException("The two new PINs do not match.");
            }
            bank.changePin(a.getAccountNumber(), new String(oldPin.getPassword()), np);
            frame.dataChanged();
            frame.showStatus("PIN changed for " + a.getAccountNumber() + ".", true);
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    private void addInterest() {
        try {
            Account a = requireSelected();
            double interest = bank.applyInterest(a.getAccountNumber());
            frame.dataChanged();
            if (interest > 0) {
                frame.showStatus("Interest of " + Theme.money(interest) + " added to "
                        + a.getAccountNumber() + ".", true);
            } else {
                frame.showStatus("This account earns no interest.", false);
            }
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    private void closeAccount() {
        try {
            Account a = requireSelected();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Close account " + a.getAccountNumber() + " (" + a.getOwner().getName() + ")?\n"
                            + "Remaining balance: " + Theme.money(a.getBalance()) + "\n"
                            + "This cannot be undone.",
                    "Close Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                bank.closeAccount(a.getAccountNumber());
                frame.dataChanged();
                frame.showStatus("Account " + a.getAccountNumber() + " was closed.", true);
            }
        } catch (BankException ex) {
            frame.showError(ex.getMessage());
        }
    }

    // ===================== refresh =====================
    public void refresh() {
        String keep = selectedNumber();
        tableModel.setRowCount(0);
        for (Account a : bank.getAllAccounts()) {
            tableModel.addRow(new Object[] {a.getAccountNumber(), a.getOwner().getName(),
                a.getAccountType(), a.getOwner().getPhone(), a.getBalance(),
                a.isFrozen() ? "Frozen" : "Active", a.getOpenedOn().toString()});
        }
        applyFilter();
        if (keep != null) {
            for (int i = 0; i < table.getRowCount(); i++) {
                if (keep.equals(tableModel.getValueAt(table.convertRowIndexToModel(i), 0))) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
        }
        updateFreezeButton();
    }
}
