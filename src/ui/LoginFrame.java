package ui;

import exception.AuthenticationException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import service.AuthService;
import service.BankService;

/** First screen: admin login. */
public class LoginFrame extends JFrame {
    private final BankService bank;
    private final AuthService auth = new AuthService();

    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JLabel lblMessage = Theme.label(" ", Theme.SMALL, Theme.DANGER);
    private final StyledButton btnLogin = new StyledButton("Login", Theme.ACCENT);

    public LoginFrame(BankService bank) {
        this.bank = bank;

        setTitle("Bank Account Management System - Login");
        setSize(480, 560);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(Theme.PRIMARY);

        JPanel card = Theme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        card.setPreferredSize(new Dimension(380, 410));

        JLabel icon = Theme.label("BANK ACCOUNT MANAGEMENT", Theme.SMALL, Theme.ACCENT);
        icon.setAlignmentX(LEFT_ALIGNMENT);
        JLabel title = Theme.label("Welcome back", Theme.TITLE, Theme.PRIMARY);
        title.setAlignmentX(LEFT_ALIGNMENT);
        JLabel subtitle = Theme.label("Sign in to manage bank accounts", Theme.BASE, Theme.MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        card.add(icon);
        card.add(javax.swing.Box.createVerticalStrut(6));
        card.add(title);
        card.add(javax.swing.Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(javax.swing.Box.createVerticalStrut(26));

        card.add(fieldLabel("Username"));
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUser.setPreferredSize(new Dimension(300, 38));
        txtUser.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtUser);
        card.add(javax.swing.Box.createVerticalStrut(14));

        card.add(fieldLabel("Password"));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setPreferredSize(new Dimension(300, 38));
        txtPassword.setAlignmentX(LEFT_ALIGNMENT);
        card.add(txtPassword);
        card.add(javax.swing.Box.createVerticalStrut(8));

        lblMessage.setAlignmentX(LEFT_ALIGNMENT);
        card.add(lblMessage);
        card.add(javax.swing.Box.createVerticalStrut(10));

        btnLogin.setAlignmentX(LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setPreferredSize(new Dimension(300, 42));
        card.add(btnLogin);
        card.add(javax.swing.Box.createVerticalStrut(18));

//        JLabel hint = Theme.label("Default login:  admin  /  admin123", Theme.SMALL, Theme.MUTED);
//        hint.setAlignmentX(LEFT_ALIGNMENT);
//        card.add(hint);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 0);
        background.add(card, gbc);
        add(background, BorderLayout.CENTER);

        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
        txtUser.addActionListener(e -> txtPassword.requestFocusInWindow());
        getRootPane().setDefaultButton(btnLogin);

        setVisible(true);
        txtUser.requestFocusInWindow();
    }

    private JLabel fieldLabel(String text) {
        JLabel label = Theme.label(text, Theme.BOLD, Theme.TEXT);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private void doLogin() {
        try {
            auth.login(txtUser.getText(), new String(txtPassword.getPassword()));
            dispose();
            new MainFrame(bank, txtUser.getText().trim());
        } catch (AuthenticationException ex) {
            lblMessage.setText(ex.getMessage());
            txtPassword.setText("");
            if (auth.isLocked()) {
                btnLogin.setEnabled(false);
            }
        }
    }
}
