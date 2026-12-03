package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** Common behaviour of the table screens: toolbar, JTable, background loading and action handling. Subclasses supply the data. */
abstract class DataPanel extends JPanel implements Refreshable {
    protected final Services services;
    protected final JTable table;
    protected final MapTableModel model;
    private final JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));

    protected DataPanel(Services services, String title, String[][] columns) {
        super(new BorderLayout(0, 6));
        this.services = services;
        this.model = new MapTableModel(columns);
        this.table = new JTable(model);
        Theme.style(table);
        JPanel north = new JPanel(new BorderLayout());
        north.add(Theme.title(title), BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    protected abstract Map<String, Object> fetchModel() throws ApiException;

    protected List<Map<String, Object>> rowsOf(Map<String, Object> m) { return Json.rows(m.get("rows")); }
    protected void onModel(Map<String, Object> m) { }

    @Override
    public final void refresh() {
        Async.run(this, this::fetchModel, m -> { onModel(m); model.setRows(rowsOf(m)); });
    }

    protected final JButton addAction(String text, Runnable r) {
        JButton b = Theme.button(text);
        b.addActionListener(e -> r.run());
        toolbar.add(b);
        return b;
    }

    protected final void addToolbar(Component c) { toolbar.add(c); }
    protected final void addToolbar(String label) { toolbar.add(new JLabel(label)); }

    /** The selected row, or null (after telling the user to select one). */
    protected final Map<String, Object> selected() {
        int r = table.getSelectedRow();
        if (r < 0) { Dialogs.info(this, "Select a row first."); return null; }
        return model.row(table.convertRowIndexToModel(r));
    }

    protected static long idOf(Map<String, Object> row) { return ((Number) row.get("id")).longValue(); }

    /** Runs a backend action, shows its message or validation error, then reloads the table. */
    protected final void perform(Callable<ActionResult> call) {
        Async.run(this, call, res -> {
            if (!res.ok()) Dialogs.error(this, res.error());
            else if (res.message() != null) Dialogs.info(this, res.message());
            refresh();
        });
    }

    protected static List<FormDialog.Option> options(List<Map<String, Object>> rows, String valueKey, java.util.function.Function<Map<String, Object>, String> label, boolean withBlank) {
        List<FormDialog.Option> o = new java.util.ArrayList<>();
        if (withBlank) o.add(new FormDialog.Option("(none)", ""));
        for (Map<String, Object> r : rows) o.add(new FormDialog.Option(label.apply(r), Json.text(r.get(valueKey))));
        return o;
    }
}
