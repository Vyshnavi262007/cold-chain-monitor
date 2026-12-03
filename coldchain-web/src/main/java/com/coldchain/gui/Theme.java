package com.coldchain.gui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;

/** Shared look: light background, navy and blue accents. */
final class Theme {
    static final Color NAVY = new Color(0x0b1a33), BLUE = new Color(0x1d4ed8), BG = new Color(0xf4f8fc), BORDER = new Color(0xdbe4ee), RED = new Color(0xb91c1c);
    static final Font BASE = new Font("Segoe UI", Font.PLAIN, 13);
    static final Font BOLD = BASE.deriveFont(Font.BOLD);

    private Theme() {}

    static JButton button(String text) {
        JButton b = new JButton(text);
        b.setBackground(BLUE); b.setForeground(Color.WHITE); b.setFont(BASE);
        b.setFocusPainted(false); b.setContentAreaFilled(false); b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return b;
    }

    static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BASE.deriveFont(Font.BOLD, 20f)); l.setForeground(NAVY);
        return l;
    }

    static void style(JTable t) {
        t.setRowHeight(24); t.setFont(BASE); t.getTableHeader().setFont(BOLD);
        t.setFillsViewportHeight(true); t.setAutoCreateRowSorter(true);
    }

    /** "WAREHOUSE_MANAGER" becomes "Warehouse Manager". */
    static String pretty(String enumName) {
        StringBuilder b = new StringBuilder();
        for (String w : enumName.split("_")) { if (b.length() > 0) b.append(' '); b.append(w.charAt(0)).append(w.substring(1).toLowerCase()); }
        return b.toString();
    }
}
