package com.coldchain.gui;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

final class ShipmentPanel extends DataPanel {
    private final JTextField search = new JTextField(16);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"All statuses", "CREATED", "IN_TRANSIT", "DELAYED", "DELIVERED", "CANCELLED"});
    private final JButton newButton;

    ShipmentPanel(Services services) {
        super(services, "Shipments", new String[][]{{"Tracking", "tracking_no"}, {"Product", "product"}, {"Qty", "quantity"}, {"Origin", "origin"}, {"Destination", "destination"}, {"Driver", "driver"}, {"Status", "status"}});
        addToolbar(search); addToolbar(status);
        addAction("Search", this::refresh);
        addAction("Details", this::openSelected);
        newButton = addAction("New shipment", this::newShipment);
        newButton.setVisible(false);
        table.addMouseListener(new MouseAdapter() { @Override public void mouseClicked(MouseEvent e) { if (e.getClickCount() == 2) openSelected(); } });
    }

    @Override
    protected Map<String, Object> fetchModel() throws ApiException {
        return services.shipments().list(search.getText().trim(), status.getSelectedIndex() == 0 ? "" : (String) status.getSelectedItem());
    }

    @Override
    protected void onModel(Map<String, Object> m) { newButton.setVisible(Boolean.TRUE.equals(m.get("canCreate"))); }

    private void openSelected() {
        Map<String, Object> row = selected();
        if (row == null) return;
        new ShipmentDialog(SwingUtilities.getWindowAncestor(this), services, idOf(row)).setVisible(true);
        refresh();
    }

    private void newShipment() {
        Async.run(this, () -> services.shipments().newForm(), m -> {
            List<FormDialog.Option> hubs = new ArrayList<>();
            for (Object h : Json.list(m.get("hubs"))) hubs.add(new FormDialog.Option(String.valueOf(h), String.valueOf(h)));
            List<FormDialog.Field> f = List.of(
                FormDialog.Field.combo("Product batch", "batchId", options(Json.rows(m.get("batches")), "id", r -> Json.text(r.get("name")) + " / " + Json.text(r.get("batch_no")) + " (available " + Json.text(r.get("available")) + ")", false), true),
                FormDialog.Field.text("Quantity", "quantity", "", true),
                FormDialog.Field.combo("Origin", "origin", hubs, true), FormDialog.Field.combo("Destination", "destination", hubs, true),
                FormDialog.Field.text("Expected delivery (yyyy-MM-ddTHH:mm)", "expected", LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).toString(), true),
                FormDialog.Field.combo("Driver", "driverId", options(Json.rows(m.get("drivers")), "id", r -> Json.text(r.get("name")), true), false),
                FormDialog.Field.combo("Transport manager", "transportManagerId", options(Json.rows(m.get("tms")), "id", r -> Json.text(r.get("name")), true), false),
                FormDialog.Field.combo("Receiving hospital", "hospitalId", options(Json.rows(m.get("hospitals")), "id", r -> Json.text(r.get("name")), true), false),
                FormDialog.Field.text("Delivery instructions", "instructions", "", false));
            new FormDialog(SwingUtilities.getWindowAncestor(this), "New shipment", f, v -> perform(() -> services.shipments().create(v))).setVisible(true);
        });
    }
}
