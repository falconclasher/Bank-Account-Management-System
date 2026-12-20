package main;

import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import service.BankService;
import ui.LoginFrame;
import ui.Theme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            Theme.applyGlobalFont();

            BankService bank = new BankService();
            try {
                bank.load();   // reads bank_data.dat if it exists
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null,
                        "Saved data could not be loaded, starting with an empty bank.\n" + e.getMessage(),
                        "Load Error", JOptionPane.WARNING_MESSAGE);
            }
            new LoginFrame(bank);
        });
    }
}
