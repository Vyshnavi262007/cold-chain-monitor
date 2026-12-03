package com.coldchain.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/** Second step of sign-in. The dashboard opens only after the backend accepts the MFA code. */
final class MfaFrame extends JFrame {
    private final Services services;
    private final JTextField code = new JTextField(10);
    private final JButton verify = Theme.button("Verify and continue");

    MfaFrame(Services services) {
        super("ColdChain Monitor - Verify your identity");
        this.services = services;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));
        form.add(Theme.title("Verify your identity"));
        form.add(new JLabel("Demonstration MFA (development code, not email or SMS)."));
        form.add(new JLabel("Six-digit code")); form.add(code);
        JButton back = new JButton("Back to sign in");
        form.add(verify); form.add(back);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(verify);
        verify.addActionListener(e -> check());
        back.addActionListener(e -> { services.auth().logout(); dispose(); new LoginFrame(new Services(new ApiClient(SwingApp.baseUrl()))).setVisible(true); });
        pack(); setLocationRelativeTo(null);
    }

    private void check() {
        String c = code.getText().trim();
        if (!c.matches("\\d{6}")) { Dialogs.error(this, "Enter the six-digit code."); return; }
        verify.setEnabled(false);
        Async.run(this, () -> services.auth().verifyMfa(c),
            session -> { new DashboardFrame(services, session).setVisible(true); dispose(); },
            () -> verify.setEnabled(true));
    }
}
