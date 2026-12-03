package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;

/** Shipment details with simulated readings, alerts, history and the actions the backend allows for this user. */
final class ShipmentDialog extends JDialog {
    private final Services services;
    private final long id;
    private final JPanel content = new JPanel(new BorderLayout(0, 8));

    ShipmentDialog(Window owner, Services services, long id) {
        super(owner, "Shipment", ModalityType.APPLICATION_MODAL);
        this.services = services; this.id = id;
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(content);
        setSize(860, 580); setLocationRelativeTo(owner);
        reload();
    }

    private void reload() { Async.run(this, () -> services.shipments().details(id), this::render); }

    private static JScrollPane tableOf(String[][] columns, Object rows) {
        MapTableModel m = new MapTableModel(columns);
        m.setRows(Json.rows(rows));
        JTable t = new JTable(m);
        Theme.style(t);
        return new JScrollPane(t);
    }

    private void render(Map<String, Object> m) {
        Map<String, Object> sh = Json.map(m.get("sh"));
        setTitle("Shipment " + Json.text(sh.get("tracking_no")));
        content.removeAll();
        StringBuilder info = new StringBuilder();
        info.append("Status: ").append(Json.text(sh.get("status"))).append("    Quantity: ").append(Json.text(sh.get("quantity"))).append('\n')
            .append("Product: ").append(Json.text(sh.get("product"))).append(" (").append(Json.text(sh.get("code"))).append(")    Batch: ").append(Json.text(sh.get("batch_no"))).append('\n')
            .append("Route: ").append(Json.text(sh.get("origin"))).append(" to ").append(Json.text(sh.get("destination"))).append("    Driver: ").append(Json.text(sh.get("driver"))).append('\n')
            .append("Expected delivery: ").append(Json.text(sh.get("expected_delivery"))).append('\n')
            .append("Permitted temperature: ").append(Json.text(sh.get("min_temp"))).append(" to ").append(Json.text(sh.get("max_temp"))).append(" C    humidity: ")
            .append(Json.text(sh.get("min_humidity"))).append(" to ").append(Json.text(sh.get("max_humidity"))).append(" %\n");
        if (!Json.text(sh.get("instructions")).isEmpty()) info.append("Instructions: ").append(Json.text(sh.get("instructions"))).append('\n');
        if ("DELIVERED".equals(sh.get("status"))) info.append("Received ").append(Json.text(sh.get("received_qty"))).append(" of ").append(Json.text(sh.get("quantity")))
            .append(Boolean.TRUE.equals(sh.get("discrepancy")) ? "  (DISCREPANCY)" : "").append("  ").append(Json.text(sh.get("delivery_note"))).append('\n');
        Map<String, Object> latest = Json.map(m.get("latest"));
        if (!latest.isEmpty()) info.append("Last simulated position: ").append(Json.text(latest.get("latitude"))).append(", ").append(Json.text(latest.get("longitude"))).append("  (simulated data)\n");
        JTextArea area = new JTextArea(info.toString());
        area.setEditable(false); area.setFont(Theme.BASE); area.setBackground(Theme.BG);
        content.add(area, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        ReadingsChart chart = new ReadingsChart();
        List<Map<String, Object>> series = Json.rows(m.get("series"));
        if (series.isEmpty()) { series = new java.util.ArrayList<>(Json.rows(m.get("readings"))); java.util.Collections.reverse(series); }
        chart.setData(series, sh);
        tabs.addTab("Temperature history", chart);
        tabs.addTab("Simulated readings", tableOf(new String[][]{{"Sensor", "sensor_id"}, {"Temp C", "temperature"}, {"Humidity %", "humidity"}, {"Latitude", "latitude"}, {"Longitude", "longitude"}, {"Time", "recorded_at"}}, m.get("readings")));
        tabs.addTab("Alerts", tableOf(new String[][]{{"Type", "type"}, {"Severity", "severity"}, {"Status", "status"}, {"Message", "message"}, {"Time", "created_at"}}, m.get("alerts")));
        tabs.addTab("History", tableOf(new String[][]{{"From", "from_status"}, {"To", "to_status"}, {"By", "changed_by_name"}, {"Note", "note"}, {"Time", "changed_at"}}, m.get("history")));
        content.add(tabs, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if (Boolean.TRUE.equals(m.get("canUpdate")))
            for (Object st : Json.list(m.get("next"))) {
                String status = String.valueOf(st);
                JButton b = Theme.button("Mark " + status);
                b.addActionListener(e -> act(() -> services.shipments().updateStatus(id, status, Dialogs.ask(this, "Note (optional):"))));
                actions.add(b);
            }
        if (Boolean.TRUE.equals(m.get("canCancel"))) {
            JButton b = Theme.button("Cancel shipment");
            b.addActionListener(e -> { if (Dialogs.confirm(this, "Cancel this shipment and release its reserved stock?")) act(() -> services.shipments().updateStatus(id, "CANCELLED", "")); });
            actions.add(b);
        }
        if (Boolean.TRUE.equals(m.get("canDeliver"))) {
            JButton b = Theme.button("Confirm delivery");
            b.addActionListener(e -> {
                Object qty = sh.get("quantity");
                String received = JOptionPane.showInputDialog(this, "Received quantity (shipped " + Json.text(qty) + "):", Json.text(qty));
                if (received == null) return;
                String note = Dialogs.ask(this, "Delivery note (optional):");
                act(() -> services.shipments().deliver(id, received.trim(), note));
            });
            actions.add(b);
        }
        if (Boolean.TRUE.equals(m.get("canEdit"))) {
            JButton b = Theme.button("Edit shipment");
            b.addActionListener(e -> editShipment(sh, Map.of()));
            actions.add(b);
        }
        if (Boolean.TRUE.equals(m.get("canAssign"))) {
            JButton b = Theme.button("Assign driver / manager");
            b.addActionListener(e -> new FormDialog(this, "Assign", List.of(
                FormDialog.Field.combo("Driver", "driverId", DataPanel.options(Json.rows(m.get("drivers")), "id", r -> Json.text(r.get("name")), true), false),
                FormDialog.Field.combo("Transport manager", "tm", DataPanel.options(Json.rows(m.get("tms")), "id", r -> Json.text(r.get("name")), true), false)),
                v -> act(() -> services.shipments().assign(id, v.get("driverId"), v.get("tm")))).setVisible(true));
            actions.add(b);
        }
        content.add(actions, BorderLayout.SOUTH);
        content.revalidate(); content.repaint();
    }

    /** Opens the edit form (prefilled from the shipment, or from {@code entered} after a failed validation) using the backend's own hub and hospital lists. */
    private void editShipment(Map<String, Object> sh, Map<String, String> entered) {
        Async.run(this, () -> services.shipments().newForm(), form -> {
            List<FormDialog.Option> hubs = new java.util.ArrayList<>();
            for (Object h : Json.list(form.get("hubs"))) hubs.add(new FormDialog.Option(String.valueOf(h), String.valueOf(h)));
            java.util.function.BiFunction<String, String, String> val = (k, dflt) -> entered.containsKey(k) ? entered.get(k) : dflt;
            String expected = Json.localMinute(sh.get("expected_delivery"));
            List<FormDialog.Field> f = List.of(
                FormDialog.Field.text("Quantity", "quantity", val.apply("quantity", Json.text(sh.get("quantity"))), true),
                FormDialog.Field.combo("Origin", "origin", hubs, true, val.apply("origin", Json.text(sh.get("origin")))),
                FormDialog.Field.combo("Destination", "destination", hubs, true, val.apply("destination", Json.text(sh.get("destination")))),
                FormDialog.Field.text("Expected delivery (yyyy-MM-ddTHH:mm)", "expected", val.apply("expected", expected), true),
                FormDialog.Field.combo("Receiving hospital", "hospitalId", DataPanel.options(Json.rows(form.get("hospitals")), "id", r -> Json.text(r.get("name")), true), false, val.apply("hospitalId", Json.text(sh.get("hospital_id")))),
                FormDialog.Field.text("Delivery instructions", "instructions", val.apply("instructions", Json.text(sh.get("instructions"))), false));
            new FormDialog(this, "Edit shipment " + Json.text(sh.get("tracking_no")), f, v -> {
                String problem = validateEdit(v);
                if (problem != null) { Dialogs.error(this, problem); editShipment(sh, v); return; }
                act(() -> services.shipments().edit(id, v));
            }).setVisible(true);
        });
    }

    /** Client-side checks that mirror the backend's rules so most mistakes are caught before a round trip; the backend remains the authority. */
    static String validateEdit(Map<String, String> v) {
        int qty;
        try { qty = Integer.parseInt(v.get("quantity").trim()); } catch (NumberFormatException e) { return "Quantity must be a whole number."; }
        if (qty <= 0) return "Quantity must be greater than zero.";
        if (v.get("origin").equals(v.get("destination"))) return "Choose two different locations.";
        try {
            if (java.time.LocalDateTime.parse(v.get("expected").trim()).isBefore(java.time.LocalDateTime.now())) return "Expected delivery must be in the future.";
        } catch (java.time.format.DateTimeParseException e) { return "Expected delivery must look like 2026-12-31T14:30."; }
        if (v.get("instructions").length() > 300) return "Instructions are limited to 300 characters.";
        return null;
    }

    private void act(Callable<ActionResult> call) {
        Async.run(this, call, res -> {
            if (!res.ok()) Dialogs.error(this, res.error());
            else if (res.message() != null) Dialogs.info(this, res.message());
            reload();
        });
    }
}
