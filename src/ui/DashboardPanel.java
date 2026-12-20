package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import model.Transaction;
import service.BankService;

/** Overview screen: key numbers, a chart and the latest transactions. */
public class DashboardPanel extends JPanel {
    private final BankService bank;
    private final MainFrame frame;

    private final JLabel lblAccounts = Theme.label("0", Theme.BIG, Theme.TEXT);
    private final JLabel lblBalance = Theme.label("Tk 0.00", Theme.BIG, Theme.TEXT);
    private final JLabel lblTransactions = Theme.label("0", Theme.BIG, Theme.TEXT);
    private final JLabel lblFrozen = Theme.label("0", Theme.BIG, Theme.TEXT);

    private final BarChartPanel chart = new BarChartPanel();
    private final ReadOnlyTableModel recentModel = new ReadOnlyTableModel(
            new String[] {"Time", "Account", "Type", "Amount", "Balance After"},
            new Class<?>[] {String.class, String.class, String.class, Double.class, Double.class});
    private final StyledButton btnDemo = new StyledButton("Load Demo Data", Theme.WARNING);

    public DashboardPanel(BankService bank, MainFrame frame) {
        this.bank = bank;
        this.frame = frame;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // stat cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(statCard("Total Accounts", lblAccounts, Theme.ACCENT));
        cards.add(statCard("Total Balance", lblBalance, Theme.SUCCESS));
        cards.add(statCard("Transactions", lblTransactions, Theme.WARNING));
        cards.add(statCard("Frozen Accounts", lblFrozen, Theme.DANGER));
        cards.setPreferredSize(new Dimension(0, 96));
        add(cards, BorderLayout.NORTH);

        // chart + recent table
        JPanel chartCard = Theme.card();
        chartCard.setLayout(new BorderLayout(0, 8));
        chartCard.add(Theme.label("Balance by account type", Theme.HEADING, Theme.PRIMARY),
                BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);

        JTable recentTable = new JTable(recentModel);
        Theme.styleTable(recentTable);
        recentTable.setDefaultRenderer(Double.class, new Theme.StripedRenderer());
        recentTable.getColumnModel().getColumn(3).setCellRenderer(new Theme.SignedMoneyRenderer());
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(80);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        recentTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        recentTable.getColumnModel().getColumn(4).setPreferredWidth(130);

        JPanel recentCard = Theme.card();
        recentCard.setLayout(new BorderLayout(0, 8));
        recentCard.add(Theme.label("Recent transactions", Theme.HEADING, Theme.PRIMARY),
                BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        recentCard.add(scroll, BorderLayout.CENTER);

        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.weightx = 0.36;
        gbc.insets = new Insets(0, 0, 0, 16);
        middle.add(chartCard, gbc);
        gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.weightx = 0.64;
        middle.add(recentCard, gbc);
        add(middle, BorderLayout.CENTER);

        // actions
        StyledButton btnInterest = new StyledButton("Add Monthly Interest to All Accounts", Theme.ACCENT);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnInterest);
        actions.add(btnDemo);
        add(actions, BorderLayout.SOUTH);

        btnInterest.addActionListener(e -> addInterestToAll());
        btnDemo.addActionListener(e -> loadDemo());
    }

    private JPanel statCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel strip = new JPanel();
        strip.setBackground(accent);
        strip.setPreferredSize(new Dimension(6, 0));
        card.add(strip, BorderLayout.WEST);

        JPanel body = new JPanel(new GridLayout(2, 1));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        body.add(Theme.label(title, Theme.BASE, Theme.MUTED));
        body.add(value);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private void addInterestToAll() {
        if (bank.getAccountCount() == 0) {
            frame.showStatus("There are no accounts yet.", false);
            return;
        }
        double total = bank.applyInterestToAll();
        frame.dataChanged();
        frame.showStatus(String.format("Monthly interest added. Total paid: %s", Theme.money(total)), true);
    }

    private void loadDemo() {
        if (bank.getAccountCount() > 0) {
            frame.showStatus("Demo data can only be loaded into an empty bank.", false);
            return;
        }
        bank.loadDemoData();
        frame.dataChanged();
        JOptionPane.showMessageDialog(this,
                "Demo data loaded: 3 accounts with some transactions.\n"
                        + "All demo accounts use the PIN 1234.",
                "Demo Data", JOptionPane.INFORMATION_MESSAGE);
        frame.showStatus("Demo data loaded.", true);
    }

    public void refresh() {
        lblAccounts.setText(String.valueOf(bank.getAccountCount()));
        lblBalance.setText(Theme.money(bank.getTotalBalance()));
        lblTransactions.setText(String.valueOf(bank.getTransactionCount()));
        lblFrozen.setText(String.valueOf(bank.getFrozenCount()));
        chart.setData(bank.getBalanceByType());

        recentModel.setRowCount(0);
        for (Transaction t : bank.getRecentTransactions(12)) {
            recentModel.addRow(new Object[] {t.getShortTime(), t.getAccountNumber(),
                    t.getType().getLabel(), t.getSignedAmount(), t.getBalanceAfter()});
        }
        btnDemo.setEnabled(bank.getAccountCount() == 0);
    }
}
