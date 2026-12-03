package com.coldchain.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/** Read-only table model over a list of JSON objects. */
final class MapTableModel extends AbstractTableModel {
    private String[] headers = new String[0];
    private String[] keys = new String[0];
    private List<Map<String, Object>> rows = new ArrayList<>();

    MapTableModel(String[][] columns) {
        String[] h = new String[columns.length], k = new String[columns.length];
        for (int i = 0; i < columns.length; i++) { h[i] = columns[i][0]; k[i] = columns[i][1]; }
        setColumns(h, k);
    }

    void setColumns(String[] h, String[] k) { headers = h; keys = k; fireTableStructureChanged(); }
    void setRows(List<Map<String, Object>> r) { rows = r; fireTableDataChanged(); }
    Map<String, Object> row(int i) { return rows.get(i); }
    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return headers.length; }
    @Override public String getColumnName(int c) { return headers[c]; }
    @Override public Object getValueAt(int r, int c) { return Json.text(rows.get(r).get(keys[c])); }
}
