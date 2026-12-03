package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/** Main window: role-based sidebar plus a CardLayout of screens. The backend still authorises every action. */
final class DashboardFrame extends JFrame {
    private static final Map<String, List<String>> NAV = Map.of(
        "admin", List.of("Dashboard", "Shipments", "Inventory", "Alerts", "Reports", "Users"),
        "warehouse", List.of("Dashboard", "Shipments", "Inventory", "Alerts", "Reports"),
        "transport", List.of("Dashboard", "Shipments", "Alerts", "Reports"),
        "driver", List.of("Dashboard", "Shipments", "Alerts"),
        "hospital", List.of("Dashboard", "Shipments", "Alerts"),
        "supplier", List.of("Dashboard", "Shipments", "Inventory", "Alerts"),
        "inspector", List.of("Dashboard", "Shipments", "Inventory", "Alerts", "Reports"));
    private final Services services;
    private final Session session;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Refreshable> screens = new HashMap<>();

    DashboardFrame(Services services, Session session) {
        super("ColdChain Monitor - " + session.roleLabel());
        this.services = services; this.session = session;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.NAVY);
        side.setPreferredSize(new Dimension(190, 0));
        JLabel brand = new JLabel("ColdChain Monitor");
        brand.setForeground(Color.WHITE); brand.setFont(Theme.BOLD);
        side.add(Box.createVerticalStrut(14)); side.add(brand); side.add(Box.createVerticalStrut(14));
        for (String name : NAV.getOrDefault(session.dashboardSlug(), List.of("Dashboard"))) {
            JButton b = Theme.button(name);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            b.setBackground(Theme.NAVY);
            b.addActionListener(e -> showScreen(name));
            side.add(b);
        }
        side.add(Box.createVerticalGlue());
        JLabel who = new JLabel("<html>" + session.displayName() + "<br>" + session.roleLabel() + "</html>");
        who.setForeground(Color.LIGHT_GRAY);
        JButton logout = Theme.button("Sign out");
        logout.addActionListener(e -> signOut());
        side.add(who); side.add(Box.createVerticalStrut(6)); side.add(logout); side.add(Box.createVerticalStrut(10));
        content.setBackground(Theme.BG);
        add(side, BorderLayout.WEST); add(content, BorderLayout.CENTER);
        setSize(1100, 700); setLocationRelativeTo(null);
        showScreen("Dashboard");
    }

    private Refreshable build(String name) {
        JPanel p = switch (name) {
            case "Shipments" -> new ShipmentPanel(services);
            case "Inventory" -> new InventoryPanel(services);
            case "Alerts" -> new AlertsPanel(services);
            case "Reports" -> new ReportsPanel(services);
            case "Users" -> new UsersPanel(services);
            default -> RoleDashboards.create(session.dashboardSlug(), services, this::showScreen);
        };
        content.add(p, name);
        return (Refreshable) p;
    }

    private void showScreen(String name) {
        Refreshable r = screens.get(name);
        if (r == null) { r = build(name); screens.put(name, r); }
        cards.show(content, name);
        r.refresh();
    }

    private void signOut() {
        if (!Dialogs.confirm(this, "Sign out?")) return;
        Async.run(this, () -> { services.auth().logout(); return Boolean.TRUE; }, ok -> {
            dispose();
            new LoginFrame(new Services(new ApiClient(SwingApp.baseUrl()))).setVisible(true);
        });
    }
}
