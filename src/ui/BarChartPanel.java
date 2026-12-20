package ui;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

/** A simple hand-drawn bar chart (balance per account type). */
public class BarChartPanel extends JPanel {
    private static final Color[] COLORS = {Theme.ACCENT, Theme.SUCCESS, Theme.WARNING};
    private Map<String, Double> data = new LinkedHashMap<>();

    public BarChartPanel() {
        setOpaque(false);
    }

    public void setData(Map<String, Double> data) {
        this.data = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data.isEmpty()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int padTop = 30;
        int padBottom = 34;
        int chartHeight = Math.max(10, h - padTop - padBottom);

        double max = 1;
        for (double v : data.values()) {
            max = Math.max(max, v);
        }

        // baseline
        g2.setColor(Theme.BORDER);
        g2.drawLine(10, h - padBottom, w - 10, h - padBottom);

        int slot = (w - 20) / data.size();
        int barWidth = Math.max(20, Math.min(90, slot - 40));
        int i = 0;
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            int barHeight = (int) (chartHeight * (entry.getValue() / max));
            int x = 10 + i * slot + (slot - barWidth) / 2;
            int y = h - padBottom - barHeight;

            g2.setColor(COLORS[i % COLORS.length]);
            if (barHeight > 0) {
                g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10);
            }

            g2.setFont(Theme.BOLD);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Theme.TEXT);
            String value = Theme.shortMoney(entry.getValue());
            g2.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, y - 8);

            g2.setFont(Theme.SMALL);
            fm = g2.getFontMetrics();
            g2.setColor(Theme.MUTED);
            String name = entry.getKey();
            g2.drawString(name, x + (barWidth - fm.stringWidth(name)) / 2, h - padBottom + 20);
            i++;
        }
        g2.dispose();
    }
}
