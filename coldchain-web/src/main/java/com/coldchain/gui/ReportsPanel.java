package com.coldchain.gui;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JTextField;

/** Report viewer with date/text filters, paging and CSV download (the CSV is produced and escaped by the backend). */
final class ReportsPanel extends DataPanel {
    private final JComboBox<FormDialog.Option> type = new JComboBox<>();
    private final JTextField from = new JTextField(8), to = new JTextField(8), query = new JTextField(10);
    private final JLabel info = new JLabel(" ");
    private int page;

    ReportsPanel(Services services) {
        super(services, "Reports", new String[][]{});
        addToolbar(type); addToolbar("From (yyyy-MM-dd)"); addToolbar(from); addToolbar("To"); addToolbar(to); addToolbar(query);
        addAction("Run", () -> { page = 0; refresh(); });
        addAction("Previous", () -> { if (page > 0) { page--; refresh(); } });
        addAction("Next", () -> { page++; refresh(); });
        addAction("Download CSV", this::download);
        addToolbar(info);
    }

    private String selectedType() { return type.getSelectedItem() instanceof FormDialog.Option o ? o.value() : ""; }

    @Override
    protected Map<String, Object> fetchModel() throws ApiException {
        return services.reports().report(selectedType(), from.getText().trim(), to.getText().trim(), query.getText().trim(), page);
    }

    @Override
    protected void onModel(Map<String, Object> m) {
        if (type.getItemCount() == 0)
            for (Map.Entry<String, Object> e : Json.map(m.get("types")).entrySet()) {
                type.addItem(new FormDialog.Option(Json.text(e.getValue()), e.getKey()));
                if (e.getKey().equals(m.get("type"))) type.setSelectedIndex(type.getItemCount() - 1);
            }
        List<String> headers = new ArrayList<>();
        for (Object h : Json.list(Json.map(m.get("table")).get("headers"))) headers.add(String.valueOf(h));
        model.setColumns(headers.toArray(new String[0]), headers.toArray(new String[0]));
        info.setText(Json.text(m.get("total")) + " rows, page " + (Long.parseLong(Json.text(m.get("page"))) + 1) + " of " + Json.text(m.get("pages")));
        page = Integer.parseInt(Json.text(m.get("page")));
    }

    @Override
    protected List<Map<String, Object>> rowsOf(Map<String, Object> m) {
        Map<String, Object> t = Json.map(m.get("table"));
        List<Object> headers = Json.list(t.get("headers"));
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Object r : Json.list(t.get("rows"))) {
            List<Object> cells = Json.list(r);
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 0; i < headers.size() && i < cells.size(); i++) row.put(String.valueOf(headers.get(i)), cells.get(i));
            rows.add(row);
        }
        return rows;
    }

    private void download() {
        Async.run(this, () -> services.reports().exportCsv(selectedType(), from.getText().trim(), to.getText().trim(), query.getText().trim()), bytes -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File(selectedType() + ".csv"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            try { Files.write(chooser.getSelectedFile().toPath(), bytes); Dialogs.info(this, "Saved " + chooser.getSelectedFile().getName()); }
            catch (IOException e) { Dialogs.error(this, "Could not save the file: " + e.getMessage()); }
        });
    }
}
