package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Generic data-entry dialog built from a list of field descriptions. */
final class FormDialog extends JDialog {
    record Option(String label, String value) { @Override public String toString() { return label; } }

    static final class Field {
        private final String label, name, initial;
        private final boolean password, required;
        private final List<Option> options;

        private Field(String label, String name, String initial, boolean password, boolean required, List<Option> options) {
            this.label = label; this.name = name; this.initial = initial; this.password = password; this.required = required; this.options = options;
        }
        static Field text(String label, String name, String initial, boolean required) { return new Field(label, name, initial, false, required, null); }
        static Field password(String label, String name) { return new Field(label, name, "", true, true, null); }
        static Field combo(String label, String name, List<Option> options, boolean required) { return new Field(label, name, "", false, required, options); }
        /** Combo box with the option whose value equals {@code selectedValue} pre-selected. */
        static Field combo(String label, String name, List<Option> options, boolean required, String selectedValue) { return new Field(label, name, selectedValue == null ? "" : selectedValue, false, required, options); }
    }

    private final List<Field> fields;
    private final Map<String, JComponent> inputs = new LinkedHashMap<>();
    private final Consumer<Map<String, String>> onSubmit;

    FormDialog(Window owner, String title, List<Field> fields, Consumer<Map<String, String>> onSubmit) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        this.fields = fields; this.onSubmit = onSubmit;
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8); c.anchor = GridBagConstraints.WEST;
        int row = 0;
        for (Field f : fields) {
            JComponent in;
            if (f.options != null) {
                JComboBox<Option> cb = new JComboBox<>(f.options.toArray(new Option[0]));
                for (Option o : f.options) if (o.value().equals(f.initial)) { cb.setSelectedItem(o); break; }
                in = cb;
            }
            else if (f.password) in = new JPasswordField(22);
            else { JTextField t = new JTextField(f.initial, 22); in = t; }
            inputs.put(f.name, in);
            c.gridx = 0; c.gridy = row; form.add(new JLabel(f.label + (f.required ? " *" : "")), c);
            c.gridx = 1; form.add(in, c);
            row++;
        }
        JButton ok = Theme.button("Submit"), cancel = new JButton("Cancel");
        ok.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel); buttons.add(ok);
        add(form, BorderLayout.CENTER); add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        pack(); setLocationRelativeTo(owner);
    }

    private void submit() {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> missing = new ArrayList<>();
        for (Field f : fields) {
            JComponent in = inputs.get(f.name);
            String v;
            if (in instanceof JComboBox<?> cb) { Object sel = cb.getSelectedItem(); v = sel instanceof Option o ? o.value() : ""; }
            else if (in instanceof JPasswordField p) v = new String(p.getPassword());
            else v = ((JTextField) in).getText().trim();
            if (f.required && v.isBlank()) missing.add(f.label);
            values.put(f.name, v);
        }
        if (!missing.isEmpty()) { Dialogs.error(this, "Please fill in: " + String.join(", ", missing)); return; }
        dispose();
        onSubmit.accept(values);
    }
}
