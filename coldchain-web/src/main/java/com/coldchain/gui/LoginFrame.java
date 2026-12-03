package com.coldchain.gui;

import java.awt.GridLayout;
import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

final class LoginFrame extends JFrame {
    private final Services services;
    private final JTextField email = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JComboBox<FormDialog.Option> role = new JComboBox<>(new FormDialog.Option[]{new FormDialog.Option("Select your role", "")});
    private final JButton login = Theme.button("Sign in");

    LoginFrame(Services services) {
        super("ColdChain Monitor - Sign in");
        this.services = services;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        form.add(Theme.title("ColdChain Monitor"));
        form.add(new JLabel("Sign in with your email, password and role"));
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Password")); form.add(password);
        form.add(new JLabel("Role")); form.add(role);
        form.add(login);
        form.add(new JLabel("Local demo accounts: see README. MFA follows sign-in."));
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(login);
        login.addActionListener(e -> attempt());
        pack(); setLocationRelativeTo(null);
        Async.run(this, services.auth()::availableRoles, roles -> {
            for (String r : roles) role.addItem(new FormDialog.Option(Theme.pretty(r), r));
        });
    }

    private void attempt() {
        String em = email.getText().trim();
        String pw = new String(password.getPassword());
        FormDialog.Option r = (FormDialog.Option) role.getSelectedItem();
        if (!em.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) { Dialogs.error(this, "Enter a valid email address."); return; }
        if (pw.isEmpty()) { Dialogs.error(this, "Password is required."); return; }
        if (r == null || r.value().isEmpty()) { Dialogs.error(this, "Please select a role."); return; }
        login.setEnabled(false);
        Async.run(this, () -> { services.auth().login(em, pw, r.value()); return Boolean.TRUE; },
            ok -> { password.setText(""); new MfaFrame(services).setVisible(true); dispose(); },
            () -> login.setEnabled(true));
    }
}
