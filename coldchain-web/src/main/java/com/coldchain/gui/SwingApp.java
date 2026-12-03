package com.coldchain.gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Desktop entry point. Start the Spring Boot backend first; override the address with -Dcoldchain.url=http://host:port */
public final class SwingApp {
    private SwingApp() {}

    public static String baseUrl() { return System.getProperty("coldchain.url", "http://localhost:8080"); }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { /* default look and feel */ }
        SwingUtilities.invokeLater(() -> new LoginFrame(new Services(new ApiClient(baseUrl()))).setVisible(true));
    }
}
