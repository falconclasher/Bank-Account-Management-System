package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Enumeration;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/** Colors, fonts and small styling helpers shared by all screens. */
public final class Theme {
    private Theme() {
    }

    public static final Color PRIMARY = new Color(0x1F3A5F);
    public static final Color ACCENT = new Color(0x2E86DE);
    public static final Color SUCCESS = new Color(0x1E9E5A);
    public static final Color DANGER = new Color(0xD64545);
    public static final Color WARNING = new Color(0xE08E0B);
    public static final Color BACKGROUND = new Color(0xF2F5F9);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(0x2C3E50);
    public static final Color MUTED = new Color(0x7B8794);
    public static final Color BORDER = new Color(0xD9E0E8);
    public static final Color STRIPE = new Color(0xF7F9FC);

    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font HEADING = new Font("SansSerif", Font.BOLD, 17);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font BIG = new Font("SansSerif", Font.BOLD, 26);

    public static void applyGlobalFont() {
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(BASE));
            }
        }
    }

    public static String money(double value) {
        return String.format("Tk %,.2f", value);
    }

    public static String shortMoney(double value) {
        if (Math.abs(value) >= 1_000_000) {
            return String.format("Tk %.1fM", value / 1_000_000);
        }
        if (Math.abs(value) >= 1_000) {
            return String.format("Tk %.1fK", value / 1_000);
        }
        return String.format("Tk %.0f", value);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** A white panel with a thin border, used like a "card". */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(16, 18, 16, 18)));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFont(BASE);
        table.setForeground(TEXT);
        table.setSelectionBackground(new Color(0xD6E9FB));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, new StripedRenderer());
        table.setDefaultRenderer(Double.class, new StripedRenderer());
        table.setDefaultRenderer(Integer.class, new StripedRenderer());
    }

    /** Dark blue table header. */
    public static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setBackground(PRIMARY);
            setForeground(Color.WHITE);
            setFont(BOLD);
            setHorizontalAlignment(LEFT);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    /** Zebra-striped rows; money columns (Double) are formatted and right aligned. */
    public static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            if (value instanceof Double) {
                setText(money((Double) value));
                setHorizontalAlignment(RIGHT);
            } else {
                setHorizontalAlignment(LEFT);
            }
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setFont(BASE);
            if (!isSelected) {
                setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
                setForeground(TEXT);
            }
            return this;
        }
    }

    /** Shows +Tk 100.00 in green and -Tk 100.00 in red. */
    public static class SignedMoneyRenderer extends StripedRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value instanceof Double) {
                double v = (Double) value;
                setText((v >= 0 ? "+" : "-") + money(Math.abs(v)));
                setHorizontalAlignment(RIGHT);
                setForeground(v >= 0 ? SUCCESS : DANGER);
                setFont(BOLD);
            }
            return this;
        }
    }
}
