package com.coldchain.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

final class InventoryPanel extends DataPanel {
    private final JTextField search = new JTextField(16);
    private final JComboBox<FormDialog.Option> filter = new JComboBox<>(new FormDialog.Option[]{
        new FormDialog.Option("All batches", ""), new FormDialog.Option("Low stock", "low"), new FormDialog.Option("Expired", "expired")});
    private final List<JButton> writeButtons = new ArrayList<>();
    private JButton deleteButton, deleteProductButton;
    private Map<String, Object> last = Map.of();

    InventoryPanel(Services services) {
        super(services, "Inventory", new String[][]{{"Product", "name"}, {"Batch", "batch_no"}, {"On hand", "quantity_on_hand"}, {"Reserved", "reserved"}, {"Available", "available"}, {"Expiry", "expiry_date"}, {"Location", "storage_location"}, {"Status", "stock"}});
        addToolbar(search); addToolbar(filter);
        addAction("Search", this::refresh);
        writeButtons.add(addAction("Add product", this::addProduct));
        writeButtons.add(addAction("Edit product", this::editProduct));
        writeButtons.add(addAction("Add batch", this::addBatch));
        writeButtons.add(addAction("Edit batch", this::editBatch));
        deleteButton = addAction("Delete batch", this::deleteBatch);
        deleteProductButton = addAction("Delete product", this::deleteProduct);
        deleteProductButton.setVisible(false);
        writeButtons.forEach(b -> b.setVisible(false));
        deleteButton.setVisible(false);
    }

    @Override
    protected Map<String, Object> fetchModel() throws ApiException {
        return services.inventory().list(search.getText().trim(), ((FormDialog.Option) filter.getSelectedItem()).value());
    }

    @Override
    protected void onModel(Map<String, Object> m) {
        last = m;
        writeButtons.forEach(b -> b.setVisible(Boolean.TRUE.equals(m.get("canWrite"))));
        deleteButton.setVisible(Boolean.TRUE.equals(m.get("canDelete")));
        deleteProductButton.setVisible(Boolean.TRUE.equals(m.get("canDelete")));
    }

    private void addProduct() {
        List<FormDialog.Field> f = new ArrayList<>(List.of(
            FormDialog.Field.text("Code", "code", "", true), FormDialog.Field.text("Name", "name", "", true), FormDialog.Field.text("Category", "category", "", true),
            FormDialog.Field.text("Description", "description", "", false), FormDialog.Field.text("Unit (e.g. vials)", "unit", "", true),
            FormDialog.Field.text("Reorder level", "reorderLevel", "20", true), FormDialog.Field.text("Min temperature C", "minTemp", "", true), FormDialog.Field.text("Max temperature C", "maxTemp", "", true),
            FormDialog.Field.text("Min humidity %", "minHumidity", "", true), FormDialog.Field.text("Max humidity %", "maxHumidity", "", true)));
        if (!Boolean.TRUE.equals(last.get("isSupplier")))
            f.add(FormDialog.Field.combo("Supplier", "supplierId", options(Json.rows(last.get("suppliers")), "id", r -> Json.text(r.get("name")), true), false));
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Add product", f, v -> perform(() -> services.inventory().addProduct(v))).setVisible(true);
    }

    private void addBatch() {
        List<FormDialog.Field> f = List.of(
            FormDialog.Field.combo("Product", "productId", options(Json.rows(last.get("products")), "id", r -> Json.text(r.get("code")) + " " + Json.text(r.get("name")), false), true),
            FormDialog.Field.text("Batch number", "batchNo", "", true), FormDialog.Field.text("Quantity", "quantity", "", true),
            FormDialog.Field.text("Expiry (yyyy-MM-dd)", "expiry", "", true), FormDialog.Field.text("Storage location", "location", "", true));
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Add batch", f, v -> perform(() -> services.inventory().addBatch(v))).setVisible(true);
    }

    private void editBatch() {
        Map<String, Object> r = selected();
        if (r == null) return;
        List<FormDialog.Field> f = List.of(
            FormDialog.Field.text("Quantity on hand", "quantity", Json.text(r.get("quantity_on_hand")), true),
            FormDialog.Field.text("Expiry (yyyy-MM-dd)", "expiry", Json.text(r.get("expiry_date")), true),
            FormDialog.Field.text("Storage location", "location", Json.text(r.get("storage_location")), true));
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Edit batch " + Json.text(r.get("batch_no")), f, v -> perform(() -> services.inventory().updateBatch(idOf(r), v))).setVisible(true);
    }

    /** Lets the user pick one of the products the backend returned for this role (suppliers only receive their own). */
    private void chooseProduct(String title, java.util.function.Consumer<Map<String, Object>> then) {
        List<Map<String, Object>> products = Json.rows(last.get("products"));
        if (products.isEmpty()) { Dialogs.info(this, "There are no products to choose from."); return; }
        new FormDialog(SwingUtilities.getWindowAncestor(this), title, List.of(
            FormDialog.Field.combo("Product", "id", options(products, "id", r -> Json.text(r.get("code")) + " " + Json.text(r.get("name")), false), true)),
            v -> {
                for (Map<String, Object> p : products) if (Json.text(p.get("id")).equals(v.get("id"))) { then.accept(p); return; }
            }).setVisible(true);
    }

    private void editProduct() { chooseProduct("Edit product", p -> productForm(p, Map.of())); }

    private void productForm(Map<String, Object> p, Map<String, String> entered) {
        java.util.function.BiFunction<String, String, String> val = (k, key) -> entered.containsKey(k) ? entered.get(k) : Json.text(p.get(key));
        List<FormDialog.Field> f = List.of(
            FormDialog.Field.text("Name", "name", val.apply("name", "name"), true), FormDialog.Field.text("Category", "category", val.apply("category", "category"), true),
            FormDialog.Field.text("Description", "description", val.apply("description", "description"), false), FormDialog.Field.text("Unit", "unit", val.apply("unit", "unit"), true),
            FormDialog.Field.text("Reorder level", "reorderLevel", val.apply("reorderLevel", "reorder_level"), true),
            FormDialog.Field.text("Min temperature C", "minTemp", val.apply("minTemp", "min_temp"), true), FormDialog.Field.text("Max temperature C", "maxTemp", val.apply("maxTemp", "max_temp"), true),
            FormDialog.Field.text("Min humidity %", "minHumidity", val.apply("minHumidity", "min_humidity"), true), FormDialog.Field.text("Max humidity %", "maxHumidity", val.apply("maxHumidity", "max_humidity"), true));
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Edit product " + Json.text(p.get("code")) + " (code cannot be changed)", f, v -> {
            String problem = validateProduct(v);
            if (problem != null) { Dialogs.error(this, problem); productForm(p, v); return; }
            perform(() -> services.inventory().updateProduct(idOf(p), v));
        }).setVisible(true);
    }

    /** Mirrors the backend's product rules for quick feedback; the backend still validates everything. */
    static String validateProduct(Map<String, String> v) {
        try {
            int reorder = Integer.parseInt(v.get("reorderLevel").trim());
            double minT = Double.parseDouble(v.get("minTemp").trim()), maxT = Double.parseDouble(v.get("maxTemp").trim());
            double minH = Double.parseDouble(v.get("minHumidity").trim()), maxH = Double.parseDouble(v.get("maxHumidity").trim());
            if (v.get("name").length() > 120) return "Product name is limited to 120 characters.";
            if (v.get("category").length() > 60) return "Category is limited to 60 characters.";
            if (v.get("unit").length() > 20) return "Unit is limited to 20 characters.";
            if (reorder < 0) return "Reorder level cannot be negative.";
            if (minT >= maxT) return "Minimum temperature must be lower than maximum temperature.";
            if (minH >= maxH || minH < 0 || maxH > 100) return "Humidity range must be within 0-100 with minimum below maximum.";
            return null;
        } catch (NumberFormatException e) { return "Reorder level must be a whole number and temperatures/humidity must be numbers."; }
    }

    private void deleteProduct() {
        chooseProduct("Delete product", p -> {
            if (Dialogs.confirm(this, "Delete product " + Json.text(p.get("code")) + " " + Json.text(p.get("name")) + "? Products that have batches or shipments cannot be deleted."))
                perform(() -> services.inventory().deleteProduct(idOf(p)));
        });
    }

    private void deleteBatch() {
        Map<String, Object> r = selected();
        if (r != null && Dialogs.confirm(this, "Delete batch " + Json.text(r.get("batch_no")) + "? This cannot be undone.")) perform(() -> services.inventory().deleteBatch(idOf(r)));
    }
}
