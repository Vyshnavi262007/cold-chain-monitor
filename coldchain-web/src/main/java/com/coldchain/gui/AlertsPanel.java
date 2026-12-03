package com.coldchain.gui;

import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;

final class AlertsPanel extends DataPanel {
    private final JComboBox<String> status = new JComboBox<>(new String[]{"All", "OPEN", "ACKNOWLEDGED", "RESOLVED"});
    private final JButton ack, note, resolve;

    AlertsPanel(Services services) {
        super(services, "Alerts", new String[][]{{"Source", "tracking_no"}, {"Type", "type"}, {"Severity", "severity"}, {"Status", "status"}, {"Details", "message"}, {"Created", "created_at"}, {"Investigation notes", "investigation_notes"}});
        addToolbar(status);
        addAction("Filter", this::refresh);
        ack = addAction("Acknowledge", () -> { Map<String, Object> r = selected(); if (r != null) perform(() -> services.alerts().acknowledge(idOf(r))); });
        note = addAction("Add note", () -> {
            Map<String, Object> r = selected(); if (r == null) return;
            String t = Dialogs.ask(this, "Investigation note:");
            if (t != null) perform(() -> services.alerts().addNote(idOf(r), t));
        });
        resolve = addAction("Resolve", () -> {
            Map<String, Object> r = selected(); if (r == null) return;
            String t = Dialogs.ask(this, "Resolution note (required):");
            if (t != null) perform(() -> services.alerts().resolve(idOf(r), t));
        });
        ack.setVisible(false); note.setVisible(false); resolve.setVisible(false);
    }

    @Override
    protected Map<String, Object> fetchModel() throws ApiException { return services.alerts().list(status.getSelectedIndex() == 0 ? "" : (String) status.getSelectedItem()); }

    @Override
    protected void onModel(Map<String, Object> m) {
        ack.setVisible(Boolean.TRUE.equals(m.get("canAck")));
        note.setVisible(Boolean.TRUE.equals(m.get("canResolve")));
        resolve.setVisible(Boolean.TRUE.equals(m.get("canResolve")));
    }
}
