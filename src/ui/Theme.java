package ui;

import java.awt.*;
import javax.swing.*;

public class Theme {

    // Dark palette
    private static final Color DARK_BG_DEEP       = new Color(0x0f0f1a);
    private static final Color DARK_BG_PANEL      = new Color(0x1a1a2e);
    private static final Color DARK_BG_HEADER     = new Color(0x16213e);
    private static final Color DARK_BG_INPUT      = new Color(0x1e2a3a);
    private static final Color DARK_BG_ROW_ALT    = new Color(0x1e1e30);
    private static final Color DARK_TEXT_PRIMARY   = new Color(0xe0e0f0);
    private static final Color DARK_TEXT_SECONDARY = new Color(0x8888aa);
    private static final Color DARK_TEXT_MUTED     = new Color(0x555570);
    private static final Color DARK_BORDER_COLOR   = new Color(0x2a2a4a);
    private static final Color DARK_PRIORITY_BG    = new Color(0x2a2000);

    // Light palette
    private static final Color LIGHT_BG_DEEP       = new Color(0xf0f2f5);
    private static final Color LIGHT_BG_PANEL      = new Color(0xffffff);
    private static final Color LIGHT_BG_HEADER     = new Color(0xe4e8f0);
    private static final Color LIGHT_BG_INPUT      = new Color(0xf5f7fa);
    private static final Color LIGHT_BG_ROW_ALT    = new Color(0xeef2ff);
    private static final Color LIGHT_TEXT_PRIMARY   = new Color(0x0d0d1a);
    private static final Color LIGHT_TEXT_SECONDARY = new Color(0x44446a);
    private static final Color LIGHT_TEXT_MUTED     = new Color(0x8888aa);
    private static final Color LIGHT_BORDER_COLOR   = new Color(0xc0c4d8);
    private static final Color LIGHT_PRIORITY_BG    = new Color(0xfff8e1);

    // Accents — same for both
    public static final Color ACCENT_BLUE  = new Color(0x3a86ff);
    public static final Color ACCENT_GREEN = new Color(0x06d6a0);
    public static final Color ACCENT_GOLD  = new Color(0xffd166);
    public static final Color ACCENT_RED   = new Color(0xff6b6b);

    // Active palette fields
    public static Color BG_DEEP;
    public static Color BG_PANEL;
    public static Color BG_HEADER;
    public static Color BG_INPUT;
    public static Color BG_ROW_ALT;
    public static Color TEXT_PRIMARY;
    public static Color TEXT_SECONDARY;
    public static Color TEXT_MUTED;
    public static Color BORDER_COLOR;
    public static Color PRIORITY_ROW_BG;

    static { applyTheme(ThemeManager.isDark()); }

    public static void applyTheme(boolean dark) {
        BG_DEEP         = dark ? DARK_BG_DEEP        : LIGHT_BG_DEEP;
        BG_PANEL        = dark ? DARK_BG_PANEL       : LIGHT_BG_PANEL;
        BG_HEADER       = dark ? DARK_BG_HEADER      : LIGHT_BG_HEADER;
        BG_INPUT        = dark ? DARK_BG_INPUT       : LIGHT_BG_INPUT;
        BG_ROW_ALT      = dark ? DARK_BG_ROW_ALT     : LIGHT_BG_ROW_ALT;
        TEXT_PRIMARY    = dark ? DARK_TEXT_PRIMARY    : LIGHT_TEXT_PRIMARY;
        TEXT_SECONDARY  = dark ? DARK_TEXT_SECONDARY  : LIGHT_TEXT_SECONDARY;
        TEXT_MUTED      = dark ? DARK_TEXT_MUTED      : LIGHT_TEXT_MUTED;
        BORDER_COLOR    = dark ? DARK_BORDER_COLOR    : LIGHT_BORDER_COLOR;
        PRIORITY_ROW_BG = dark ? DARK_PRIORITY_BG     : LIGHT_PRIORITY_BG;
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    public static Font sym(int style, int size) {
        return new Font("Segoe UI Symbol", style, size);
    }

    public static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.PLAIN, size));
        l.setForeground(color);
        return l;
    }

    public static JPanel panel(Color bg) {
        JPanel p = new JPanel();
        p.setBackground(bg);
        return p;
    }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.setOpaque(true);
        return b;
    }

    public static void styleField(JTextField f) {
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(TEXT_PRIMARY);
        f.setFont(font(Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    public static void success(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Success",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}