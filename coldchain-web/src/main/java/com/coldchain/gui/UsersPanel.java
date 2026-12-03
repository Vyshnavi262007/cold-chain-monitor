package com.coldchain.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Administrator-only screen (the backend rejects everyone else with 403). */
final class UsersPanel extends DataPanel {
    private final JTextField search = new JTextField(16);
    private Map<String, Object> last = Map.of();

    UsersPanel(Services services) {
        super(services, "User management", new String[][]{{"Name", "name"}, {"Email", "email"}, {"Role", "roleLabel"}, {"Status", "activeLabel"}, {"Created", "created_at"}});
        addToolbar(search);
        addAction("Search", this::refresh);
        addAction("Add user", this::addUser);
        addAction("Edit name / email", this::editUser);
        addAction("Activate / Deactivate", this::toggle);
        addAction("Set role", this::setRole);
        addAction("Reset password", this::resetPassword);
    }

    @Override
    protected Map<String, Object> fetchModel() throws ApiException { return services.users().list(search.getText().trim()); }

    @Override
    protected void onModel(Map<String, Object> m) { last = m; }

    @Override
    protected List<Map<String, Object>> rowsOf(Map<String, Object> m) {
        List<Map<String, Object>> rows = Json.rows(m.get("rows"));
        for (Map<String, Object> r : rows) {
            r.put("roleLabel", Theme.pretty(String.valueOf(r.get("role"))));
            r.put("activeLabel", Boolean.TRUE.equals(r.get("active")) ? "Active" : "Inactive");
        }
        return rows;
    }

    private List<FormDialog.Option> roleOptions() {
        List<FormDialog.Option> o = new ArrayList<>();
        for (Object r : Json.list(last.get("roles"))) o.add(new FormDialog.Option(Theme.pretty(String.valueOf(r)), String.valueOf(r)));
        return o;
    }

    private void addUser() {
        List<FormDialog.Field> f = List.of(FormDialog.Field.text("Full name", "name", "", true), FormDialog.Field.text("Email", "email", "", true),
            FormDialog.Field.combo("Role", "role", roleOptions(), true), FormDialog.Field.password("Temporary password (min 8)", "password"));
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Add user", f, v -> perform(() -> services.users().create(v))).setVisible(true);
    }

    private void editUser() {
        Map<String, Object> r = selected();
        if (r != null) userForm(r, Json.text(r.get("name")), Json.text(r.get("email")));
    }

    private void userForm(Map<String, Object> r, String name, String email) {
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Edit user", List.of(
            FormDialog.Field.text("Full name", "name", name, true), FormDialog.Field.text("Email", "email", email, true)), v -> {
            String problem = validateUser(v.get("name"), v.get("email"));
            if (problem != null) { Dialogs.error(this, problem); userForm(r, v.get("name"), v.get("email")); return; }
            perform(() -> services.users().edit(idOf(r), v.get("name").trim(), v.get("email").trim()));
        }).setVisible(true);
    }

    /** Same rules as the backend (name 1-100 characters, plausible email up to 150); the backend remains the authority and also rejects duplicate emails. */
    static String validateUser(String name, String email) {
        String n = name == null ? "" : name.trim(), e = email == null ? "" : email.trim();
        if (n.isEmpty() || n.length() > 100) return "Name is required (max 100 characters).";
        if (e.length() > 150 || !e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) return "Enter a valid email address.";
        return null;
    }

    private void toggle() {
        Map<String, Object> r = selected();
        if (r == null) return;
        boolean active = Boolean.TRUE.equals(r.get("active"));
        if (!active || Dialogs.confirm(this, "Deactivate " + Json.text(r.get("name")) + "? They will no longer be able to sign in.")) perform(() -> services.users().setActive(idOf(r), !active));
    }

    private void setRole() {
        Map<String, Object> r = selected();
        if (r == null) return;
        new FormDialog(SwingUtilities.getWindowAncestor(this), "Set role", List.of(FormDialog.Field.combo("Role", "role", roleOptions(), true)),
            v -> perform(() -> services.users().setRole(idOf(r), v.get("role")))).setVisible(true);
    }

    private void resetPassword() {
        Map<String, Object> r = selected();
        if (r != null && Dialogs.confirm(this, "Generate a new temporary password for " + Json.text(r.get("name")) + "?")) perform(() -> services.users().resetPassword(idOf(r)));
    }
}
