package ui;

import java.awt.*;
import javax.swing.*;

public class LoginFrame extends JFrame {

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         statusLabel;

    private static final String[][] USERS = {
        { "admin", "admin123", "admin" },
        { "alice", "alice123", "user"  }
    };

    public LoginFrame() {
        setTitle("Digital Notice Board \u2014 Login");
        setSize(460, 540);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_DEEP);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG_DEEP);

        // ── HEADER ────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(Theme.BG_PANEL);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(26, 20, 22, 20)));

        // DNB badge
        JLabel badge = new JLabel("DNB", SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 20));
        badge.setForeground(Theme.BG_DEEP);
        badge.setBackground(Theme.ACCENT_GOLD);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        badge.setAlignmentX(CENTER_ALIGNMENT);

        // Icon label (simple text icon, no emoji)
        JLabel iconLbl = new JLabel("\uD83D\uDCCB", SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLbl.setForeground(Theme.ACCENT_BLUE);
        iconLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Digital Notice Board", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        header.add(badge);
        header.add(Box.createVerticalStrut(10));
        header.add(iconLbl);
        header.add(Box.createVerticalStrut(6));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        // ── FORM ──────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        GridBagConstraints g = new GridBagConstraints();
        g.fill    = GridBagConstraints.HORIZONTAL;
        g.gridx   = 0;
        g.weightx = 1;

        // Username
        g.gridy = 0; g.insets = new Insets(0, 0, 5, 0);
        form.add(formLabel("Username"), g);
        g.gridy = 1; g.insets = new Insets(0, 0, 14, 0);
        usernameField = new JTextField();
        styleField(usernameField);
        form.add(usernameField, g);

        // Password
        g.gridy = 2; g.insets = new Insets(0, 0, 5, 0);
        form.add(formLabel("Password"), g);
        g.gridy = 3; g.insets = new Insets(0, 0, 6, 0);
        passwordField = new JPasswordField();
        styleField(passwordField);
        form.add(passwordField, g);

        // Status label (error message shown inline)
        g.gridy = 4; g.insets = new Insets(0, 0, 12, 0);
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(Theme.ACCENT_RED);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(statusLabel, g);

        // Login button
        g.gridy = 5; g.insets = new Insets(0, 0, 18, 0);
        JButton loginBtn = new JButton("Login  \u2192");
        loginBtn.setBackground(Theme.ACCENT_BLUE);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setOpaque(true);
        loginBtn.setPreferredSize(new Dimension(340, 44));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> handleLogin());
        form.add(loginBtn, g);

        // ── CREDENTIALS BOX (fixed alignment) ─────────────────────────
        g.gridy = 6; g.insets = new Insets(0, 0, 0, 0);

        JPanel creds = new JPanel(new GridLayout(2, 1, 0, 6));
        creds.setBackground(Theme.BG_INPUT);
        creds.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        creds.add(credRow("Admin :", "admin / admin123", Theme.ACCENT_BLUE));
        creds.add(credRow("User  :", "alice / alice123",  Theme.ACCENT_GREEN));
        form.add(creds, g);

        usernameField.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());

        root.add(header, BorderLayout.NORTH);
        root.add(form,   BorderLayout.CENTER);
        setContentPane(root);
    }

    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        for (String[] u : USERS) {
            if (u[0].equals(user) && u[1].equals(pass)) {
                dispose();
                if ("admin".equals(u[2])) new AdminDashboard(user).setVisible(true);
                else                       new UserDashboard(user).setVisible(true);
                return;
            }
        }
        statusLabel.setText("Invalid username or password.");
        passwordField.setText("");
        passwordField.requestFocus();
    }

    // ── Helpers ────────────────────────────────────────────────────────

    private JLabel formLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(Theme.TEXT_SECONDARY);
        return lbl;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBackground(Theme.BG_INPUT);
        f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.TEXT_PRIMARY);
        f.setPreferredSize(new Dimension(340, 40));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    // FIXED: No □ symbol — uses colored role label + plain credential text
    private JPanel credRow(String role, String cred, Color roleColor) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setBackground(Theme.BG_INPUT);

        JLabel roleLbl = new JLabel(role);
        roleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        roleLbl.setForeground(roleColor);

        JLabel credLbl = new JLabel(cred);
        credLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        credLbl.setForeground(Theme.TEXT_PRIMARY);

        row.add(roleLbl);
        row.add(credLbl);
        return row;
    }
}