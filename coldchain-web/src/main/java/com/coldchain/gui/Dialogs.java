package com.coldchain.gui;

import java.awt.Component;
import javax.swing.JOptionPane;

final class Dialogs {
    private Dialogs() {}

    static void error(Component c, String message) { JOptionPane.showMessageDialog(c, message == null ? "An unexpected error occurred." : message, "Error", JOptionPane.ERROR_MESSAGE); }
    static void info(Component c, String message) { JOptionPane.showMessageDialog(c, message, "ColdChain Monitor", JOptionPane.INFORMATION_MESSAGE); }
    static boolean confirm(Component c, String message) { return JOptionPane.showConfirmDialog(c, message, "Please confirm", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION; }
    /** Returns the trimmed text, or null if cancelled or empty. */
    static String ask(Component c, String prompt) {
        String s = JOptionPane.showInputDialog(c, prompt);
        return s == null || s.isBlank() ? null : s.trim();
    }
}
