package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.Timer;
import service.BankService;

/** Main window with tabs: Dashboard, Accounts, Transactions and Statements. */
public class MainFrame extends JFrame {
    private final BankService bank;

    private final DashboardPanel dashboard;
    private final AccountsPanel accounts;
    private final TransactionPanel transactions;
    private final HistoryPanel history;

    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusLabel = Theme.label("Ready", Theme.BASE, Theme.MUTED);
    private final Timer statusTimer;

    public MainFrame(BankService bank, String username) {
        this.bank = bank;

        setTitle("Bank Account Management System");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ----- header -----
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JPanel titleBox = new JPanel(new BorderLayout());
        titleBox.setOpaque(false);
        titleBox.add(Theme.label("Bank Account Management System", Theme.TITLE, Color.WHITE),
                BorderLayout.NORTH);
        titleBox.add(Theme.label("Manage accounts, transactions and statements",
                Theme.SMALL, new Color(0xB9C7DA)), BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        JPanel userBox = new JPanel();
        userBox.setOpaque(false);
        userBox.add(Theme.label("Signed in as  " + username, Theme.BASE, Color.WHITE));
        StyledButton btnLogout = new StyledButton("Logout", Theme.DANGER);
        userBox.add(btnLogout);
        header.add(userBox, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ----- tabs -----
        dashboard = new DashboardPanel(bank, this);
        accounts = new AccountsPanel(bank, this);
        transactions = new TransactionPanel(bank, this);
        history = new HistoryPanel(bank, this);

        tabs.setFont(Theme.BOLD);
        tabs.addTab("  Dashboard  ", dashboard);
        tabs.addTab("  Accounts  ", accounts);
        tabs.addTab("  Transactions  ", transactions);
        tabs.addTab("  Statements  ", history);
        add(tabs, BorderLayout.CENTER);

        // ----- status bar -----
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Color.WHITE);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 22, 8, 22)));
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);

        statusTimer = new Timer(6000, e -> {
            statusLabel.setText("Ready");
            statusLabel.setForeground(Theme.MUTED);
        });
        statusTimer.setRepeats(false);

        btnLogout.addActionListener(e -> logout());

        refreshAll();
        setVisible(true);
    }

    /** Called by every panel after it changed data: save to file and refresh screens. */
    public void dataChanged() {
        try {
            bank.save();
        } catch (IOException ex) {
            showStatus("Could not save data: " + ex.getMessage(), false);
        }
        refreshAll();
    }

    public void refreshAll() {
        dashboard.refresh();
        accounts.refresh();
        transactions.refresh();
        history.refresh();
    }

    public void goToTab(int index) {
        tabs.setSelectedIndex(index);
    }

    public void showStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? Theme.SUCCESS : Theme.DANGER);
        statusTimer.restart();
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Something went wrong",
                JOptionPane.ERROR_MESSAGE);
        showStatus(message.replace("\n", " "), false);
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Do you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dataChanged();
            dispose();
            new LoginFrame(bank);
        }
    }
}
