package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Shared dashboard behaviour. Role dashboards (see RoleDashboards) inherit it and override audienceNote() and accent();
 * the screen calls those methods through this base type, which is runtime polymorphism.
 */
abstract class BaseDashboardPanel extends JPanel implements Refreshable {
    private static final Map<String, String> SCREENS = Map.of("/users", "Users", "/reports", "Reports", "/alerts", "Alerts",
        "/inventory", "Inventory", "/shipments", "Shipments", "/shipments/new", "Shipments");
    private final Contracts.ReportOperations reports;
    private final String slug;
    private final Consumer<String> navigator;
    private final JPanel body = new JPanel();
    private final JLabel heading = Theme.title(" ");
    private final JLabel tip = new JLabel(" ");

    protected BaseDashboardPanel(Services services, String slug, Consumer<String> navigator) {
        super(new BorderLayout(0, 8));
        this.reports = services.reports(); this.slug = slug; this.navigator = navigator;
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JPanel north = new JPanel(new GridLayout(0, 1));
        JLabel audience = new JLabel(audienceNote());
        audience.setForeground(accent());
        north.add(heading); north.add(tip); north.add(audience);
        north.add(new JLabel("Temperature, humidity and GPS values are simulated by software. No physical hardware is connected."));
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(body), BorderLayout.CENTER);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    /** Role-specific sentence describing what this dashboard is for. */
    protected abstract String audienceNote();

    protected Color accent() { return Theme.BLUE; }

    @Override
    public void refresh() { Async.run(this, () -> reports.dashboard(slug), this::render); }

    private void render(Map<String, Object> m) {
        heading.setText(Json.text(m.get("title"))); tip.setText(Json.text(m.get("tip")));
        body.removeAll();
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Object a : Json.list(m.get("actions"))) {
            List<Object> pair = Json.list(a);
            String screen = SCREENS.get(String.valueOf(pair.get(1)));
            if (screen == null) continue;
            JButton b = Theme.button(String.valueOf(pair.get(0)));
            b.addActionListener(e -> navigator.accept(screen));
            actions.add(b);
        }
        body.add(actions);
        List<Object> cards = Json.list(m.get("cards"));
        JPanel row = new JPanel(new GridLayout(1, Math.max(1, cards.size()), 10, 10));
        for (Object c : cards) {
            List<Object> card = Json.list(c);
            JPanel p = new JPanel(new GridLayout(2, 1));
            p.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            JLabel value = new JLabel(Json.text(card.get(1)), JLabel.CENTER);
            value.setFont(Theme.BASE.deriveFont(java.awt.Font.BOLD, 22f));
            value.setForeground("crit".equals(card.get(2)) ? Theme.RED : Theme.NAVY);
            p.add(new JLabel(Json.text(card.get(0)), JLabel.CENTER)); p.add(value);
            row.add(p);
        }
        body.add(row);
        for (Map<String, Object> g : Json.rows(m.get("grids"))) {
            body.add(Box.createVerticalStrut(10));
            JLabel t = new JLabel(Json.text(g.get("title"))); t.setFont(Theme.BOLD);
            t.setAlignmentX(LEFT_ALIGNMENT);
            body.add(t);
            DefaultTableModel tm = new DefaultTableModel() { @Override public boolean isCellEditable(int r, int c) { return false; } };
            for (Object h : Json.list(g.get("headers"))) tm.addColumn(Json.text(h));
            for (Object r : Json.list(g.get("rows"))) { List<Object> cells = Json.list(r); Object[] line = new Object[cells.size()]; for (int i = 0; i < line.length; i++) line[i] = Json.text(cells.get(i)); tm.addRow(line); }
            JTable table = new JTable(tm);
            Theme.style(table);
            JScrollPane sp = new JScrollPane(table);
            sp.setPreferredSize(new java.awt.Dimension(600, Math.min(220, 40 + 24 * Math.max(1, tm.getRowCount()))));
            sp.setAlignmentX(LEFT_ALIGNMENT);
            body.add(sp);
        }
        body.revalidate(); body.repaint();
    }
}
