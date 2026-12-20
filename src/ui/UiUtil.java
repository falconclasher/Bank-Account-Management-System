package ui;

import java.util.List;
import javax.swing.JComboBox;
import model.Account;

/** Small helpers used by several panels. */
public final class UiUtil {
    private UiUtil() {
    }

    /** Refills an account combo box and keeps the previously selected account. */
    public static void fillAccountCombo(JComboBox<Account> combo, List<Account> accounts) {
        Account selected = (Account) combo.getSelectedItem();
        String keep = selected == null ? null : selected.getAccountNumber();
        Account toSelect = null;

        combo.removeAllItems();
        for (Account a : accounts) {
            combo.addItem(a);
            if (a.getAccountNumber().equals(keep)) {
                toSelect = a;
            }
        }
        if (toSelect != null) {
            combo.setSelectedItem(toSelect);
        }
    }
}
