package ui;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.*;
import model.Notice;
import storage.FileStorage;

public class AdminDashboard extends JFrame {

    private static final DateTimeFormatter FMT     = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private List<Notice>      notices;
    private List<Notice>      displayedNotices = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable            table;
    private JTextField        searchField;
    private JLabel            statTotal, statPriority, statArchived;
    private JComboBox<String> dateFilterCombo;
    private int               currentTab = 0;
    private final String      currentUser;
    private boolean           updatingCombo = false;

    public AdminDashboard(String user) {
        this.currentUser = user;
        notices = FileStorage.loadNotices();
        autoArchiveExpired();
        setTitle("Digital Notice Board \u2014 Admin Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { confirmLogout(); }
        });
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DEEP);
        buildUI();
        refreshStats();
        refreshTable();
    }

    private void autoArchiveExpired() {
        boolean changed = false;
        for (Notice n : notices) {
            if (!n.isArchived() && !n.isDeleted() && n.isExpired()) {
                n.setArchived(true);
                changed = true;
            }
        }
        if (changed) FileStorage.saveNotices(notices);
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Theme.BG_HEADER);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));

        JPanel left = Theme.panel(Theme.BG_HEADER);
        left.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));

        JLabel badge = new JLabel("DNB");
        badge.setFont(Theme.font(Font.BOLD, 13));
        badge.setForeground(Theme.BG_DEEP);
        badge.setBackground(Theme.ACCENT_GOLD);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel titleLbl = Theme.label("Digital Notice Board", 16, Theme.TEXT_PRIMARY);
        titleLbl.setFont(Theme.font(Font.BOLD, 16));

        JLabel roleBadge = new JLabel("ADMIN");
        roleBadge.setFont(Theme.font(Font.BOLD, 10));
        roleBadge.setForeground(Theme.ACCENT_GREEN);
        roleBadge.setBackground(new Color(0x06d6a020, true));
        roleBadge.setOpaque(true);
        roleBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.ACCENT_GREEN, 1),
            BorderFactory.createEmptyBorder(2, 7, 2, 7)));

        left.add(badge); left.add(titleLbl); left.add(roleBadge);

        JPanel right = Theme.panel(Theme.BG_HEADER);
        right.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        right.add(Theme.label("\u25CF  " + currentUser, 13, Theme.TEXT_SECONDARY));

        // FIXED:
        // Dark mode = moon icon shown when currently IN dark mode (click to go light)
        // Light mode = sun icon shown when currently IN light mode (click to go dark)
        // Currently dark  → show moon + "Light Mode" (switch to light)
        // Currently light → show sun  + "Dark Mode"  (switch to dark)
        boolean currentlyDark = ThemeManager.isDark();

JLabel iconLbl = new JLabel() {
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        if (currentlyDark) {
            // In dark mode → button offers "Light Mode" → show SUN icon
            g2.setColor(Theme.ACCENT_GOLD);
            g2.fillOval(cx - 5, cy - 5, 10, 10);
            g2.setStroke(new BasicStroke(1.8f));
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45);
                int x1 = (int)(cx + 7  * Math.cos(angle));
                int y1 = (int)(cy + 7  * Math.sin(angle));
                int x2 = (int)(cx + 10 * Math.cos(angle));
                int y2 = (int)(cy + 10 * Math.sin(angle));
                g2.drawLine(x1, y1, x2, y2);
            }
        } else {
            // In light mode → button offers "Dark Mode" → show MOON icon
            g2.setColor(new Color(0x6666cc));
            g2.fillOval(cx - 7, cy - 7, 14, 14);
            g2.setColor(Theme.BG_HEADER);
            g2.fillOval(cx - 3, cy - 9, 12, 12);
        }
        g2.dispose();
    }
    @Override public Dimension getPreferredSize() { return new Dimension(22, 22); }
};
iconLbl.setOpaque(false);

JLabel themeTxtLbl = Theme.label(
    currentlyDark ? "Light Mode" : "Dark Mode",
    12,
    currentlyDark ? Theme.ACCENT_GOLD : new Color(0x6666cc));
themeTxtLbl.setFont(Theme.font(Font.BOLD, 12));

JPanel themePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
themePanel.setBackground(new Color(0x2a2a4a));
themePanel.setBorder(BorderFactory.createCompoundBorder(
    BorderFactory.createLineBorder(currentlyDark
        ? new Color(0xccaa00) : new Color(0x6666cc), 1),
    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
themePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
themePanel.add(iconLbl);
themePanel.add(themeTxtLbl);
themePanel.addMouseListener(new MouseAdapter() {
    @Override public void mouseClicked(MouseEvent e) {
        boolean nowDark = !ThemeManager.isDark();
        ThemeManager.save(nowDark ? "dark" : "light");
        JOptionPane.showMessageDialog(AdminDashboard.this,
            "Switched to " + (nowDark ? "Dark" : "Light")
            + " Mode!\nPlease restart the app to apply.",
            "Theme Changed", JOptionPane.INFORMATION_MESSAGE);
    }
    @Override public void mouseEntered(MouseEvent e) {
        themePanel.setBackground(new Color(0x3a3a5a));
    }
    @Override public void mouseExited(MouseEvent e) {
        themePanel.setBackground(new Color(0x2a2a4a));
    }
});

        right.add(themePanel);

        JButton logout = Theme.button("Logout", new Color(0x3a3a5a));
        logout.addActionListener(e -> confirmLogout());
        right.add(logout);

        bar.add(left,  BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setBackground(Theme.BG_DEEP);

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setBackground(Theme.BG_DEEP);
        north.add(buildStatsRow());
        north.add(buildTabsAndSearch());
        north.add(buildActionBar());

        center.add(north,            BorderLayout.NORTH);
        center.add(buildTable(),     BorderLayout.CENTER);
        center.add(buildStatusBar(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel buildStatsRow() {
    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    row.setBackground(Theme.BG_DEEP);

    statTotal    = statCard("Total",    "0", Theme.ACCENT_BLUE,  "total");
    statPriority = statCard("Priority", "0", Theme.ACCENT_GOLD,  "star");
    statArchived = statCard("Archived", "0", Theme.TEXT_SECONDARY,"archive");

    row.add(statTotal.getParent().getParent());
    row.add(statPriority.getParent().getParent());
    row.add(statArchived.getParent().getParent());
    return row;
}

    private JLabel statCard(String label, String val, Color accent, String iconType) {
    JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
    card.setBackground(Theme.BG_PANEL);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(accent, 1),
        BorderFactory.createEmptyBorder(2, 6, 2, 10)));

    // Painted icon
    JLabel iconLbl = new JLabel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                                               BasicStroke.JOIN_ROUND));
            int cx = 8, cy = 8;
            switch (iconType) {
                case "total": // document/list icon
                    g2.drawRect(3, 2, 10, 12);
                    g2.drawLine(5, 6,  11, 6);
                    g2.drawLine(5, 9,  11, 9);
                    g2.drawLine(5, 12, 9,  12);
                    break;
                case "star": // star icon
                    int[] sx = {cx,cx+2,cx+5,cx+2,cx+3,cx,cx-3,cx-2,cx-5,cx-2};
                    int[] sy = {cy-6,cy-2,cy-2,cy,cy+5,cy+2,cy+5,cy,cy-2,cy-2};
                    g2.fillPolygon(sx, sy, 10);
                    break;
                case "archive": // box/archive icon
                    g2.drawRect(2, 6, 12, 8);
                    g2.drawLine(2, 3, 14, 3);
                    g2.drawLine(2, 3, 2,  6);
                    g2.drawLine(14,3, 14, 6);
                    g2.drawLine(6, 10, 10, 10);
                    break;
            }
            g2.dispose();
        }
        @Override public Dimension getPreferredSize() { return new Dimension(18, 18); }
    };
    iconLbl.setOpaque(false);

    JLabel lbl  = Theme.label(label + ":", 12, Theme.TEXT_SECONDARY);
    JLabel val2 = Theme.label(val, 13, accent);
    val2.setFont(Theme.font(Font.BOLD, 13));

    card.add(iconLbl);
    card.add(lbl);
    card.add(val2);

    JPanel wrap = Theme.panel(Theme.BG_DEEP);
    wrap.add(card);
    return val2;
}
    private JPanel buildTabsAndSearch() {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Theme.BG_DEEP);
        row.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
        tabs.setBackground(Theme.BG_DEEP);

        long allCount      = notices.stream().filter(n -> !n.isArchived() && !n.isDeleted()).count();
        long priorityCount = notices.stream().filter(n -> !n.isArchived() && !n.isDeleted() && n.isPriority()).count();

        String[][] tabDefs = {
            {"All Notices (" + allCount + ")",  "0"},
            {"Priority (" + priorityCount + ")", "1"},
            {"Date Filter",                      "2"},
            {"Notice History",                   "3"}
        };

        ButtonGroup bg = new ButtonGroup();
        for (String[] td : tabDefs) {
            JToggleButton tb = makeTab(td[0], Integer.parseInt(td[1]));
            bg.add(tb);
            tabs.add(tb);
            if (td[1].equals("0")) tb.setSelected(true);
        }

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        dateRow.setBackground(Theme.BG_DEEP);
        dateFilterCombo = new JComboBox<>();
        dateFilterCombo.setBackground(Theme.BG_INPUT);
        dateFilterCombo.setForeground(Theme.TEXT_PRIMARY);
        dateFilterCombo.setFont(Theme.font(Font.PLAIN, 12));
        dateFilterCombo.setPreferredSize(new Dimension(180, 30));
        dateFilterCombo.addActionListener(e -> {
            if (!updatingCombo) refreshTable();
        });
        dateRow.add(Theme.label("Date:", 12, Theme.TEXT_SECONDARY));
        dateRow.add(dateFilterCombo);
        dateRow.setVisible(false);
        dateFilterCombo.putClientProperty("rowPanel", dateRow);
        tabs.add(dateRow);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        searchPanel.setBackground(Theme.BG_DEEP);

        searchField = new JTextField(20);
        searchField.setPreferredSize(new Dimension(220, 32));
        Theme.styleField(searchField);
        searchField.setToolTipText("Search title or category...");
        searchField.setText("Search title or category...");
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search title or category...")) {
                    searchField.setText("");
                    searchField.setForeground(Theme.TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search title or category...");
                    searchField.setForeground(Theme.TEXT_MUTED);
                }
            }
        });
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });

        // Painted search icon
        JLabel searchIcon = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEXT_SECONDARY);
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND,
                                                   BasicStroke.JOIN_ROUND));
                g2.drawOval(2, 2, 13, 13);
                g2.drawLine(13, 13, 19, 19);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(24, 24); }
        };

        searchPanel.add(searchIcon);
        searchPanel.add(searchField);

        row.add(tabs,        BorderLayout.WEST);
        row.add(searchPanel, BorderLayout.EAST);
        return row;
    }

    private JToggleButton makeTab(String text, int tabIdx) {
    JToggleButton tb = new JToggleButton() {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            // Background
            if (isSelected()) {
                g2.setColor(Theme.ACCENT_BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            } else {
                g2.setColor(Theme.BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
            }

            // Draw icon based on tab index
            g2.setColor(isSelected() ? Color.WHITE : Theme.TEXT_SECONDARY);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                                               BasicStroke.JOIN_ROUND));
            int ix = 12, iy = getHeight() / 2;
            switch (tabIdx) {
                case 0: // All Notices — list icon
                    g2.drawLine(ix - 4, iy - 4, ix + 4, iy - 4);
                    g2.drawLine(ix - 4, iy,     ix + 4, iy);
                    g2.drawLine(ix - 4, iy + 4, ix + 4, iy + 4);
                    g2.fillOval(ix - 6, iy - 5, 2, 2);
                    g2.fillOval(ix - 6, iy - 1, 2, 2);
                    g2.fillOval(ix - 6, iy + 3, 2, 2);
                    break;
                case 1: // Priority — star icon
                    int[] sx = {ix, ix+2, ix+5, ix+2, ix+3,
                                ix, ix-3, ix-2, ix-5, ix-2};
                    int[] sy = {iy-5, iy-2, iy-2, iy, iy+4,
                                iy+2, iy+4, iy,  iy-2, iy-2};
                    g2.fillPolygon(sx, sy, 10);
                    break;
                case 2: // Date Filter — calendar icon
                    g2.drawRect(ix - 5, iy - 4, 10, 9);
                    g2.drawLine(ix - 5, iy - 1, ix + 5, iy - 1);
                    g2.drawLine(ix - 2, iy - 6, ix - 2, iy - 3);
                    g2.drawLine(ix + 2, iy - 6, ix + 2, iy - 3);
                    g2.fillOval(ix - 1, iy + 1, 2, 2);
                    break;
                case 3: // Notice History — clock icon
                    g2.drawOval(ix - 5, iy - 5, 10, 10);
                    g2.drawLine(ix, iy - 3, ix, iy);
                    g2.drawLine(ix, iy, ix + 3, iy + 2);
                    break;
            }
            g2.dispose();

            // Draw text
            FontMetrics fm = getFontMetrics(getFont());
            String display = text;
            // strip star from priority tab text since we paint it
            if (tabIdx == 1) display = display.replace("\u2605  ", "");
            int tx = 22;
            int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
           g2 = (Graphics2D) g.create();
g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
g2.setColor(isSelected() ? Color.WHITE : Theme.TEXT_PRIMARY);
g2.setFont(getFont());
g2.drawString(display, tx, ty);
g2.dispose();
        }

        @Override public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            // strip star for width calc
            String display = text;
            if (tabIdx == 1) display = display.replace("\u2605  ", "");
            return new Dimension(fm.stringWidth(display) + 36, 34);
        }
    };
    tb.setFont(Theme.font(Font.BOLD, 12));
    tb.setFocusPainted(false);
    tb.setBorderPainted(false);
    tb.setContentAreaFilled(false);
    tb.setOpaque(false);
    tb.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
    tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    tb.addActionListener(e -> {
        currentTab = tabIdx;
        Object rowPanel = dateFilterCombo.getClientProperty("rowPanel");
        if (rowPanel instanceof JPanel) {
            ((JPanel) rowPanel).setVisible(tabIdx == 2);
        }
        if (tabIdx == 3) {
            List<Notice> allHistory = new ArrayList<>(notices);
            List<Notice> deletedHistory = FileStorage.loadHistory();
            for (Notice h : deletedHistory) {
                boolean alreadyIn = allHistory.stream()
                    .anyMatch(x -> x.getId().equals(h.getId()));
                if (!alreadyIn) allHistory.add(h);
            }
            allHistory.sort((a, b) -> {
                int statusA = a.isDeleted() ? 2 : a.isArchived() ? 1 : 0;
                int statusB = b.isDeleted() ? 2 : b.isArchived() ? 1 : 0;
                if (statusA != statusB) return statusA - statusB;
                return b.getDate().compareTo(a.getDate());
            });
            new NoticeHistoryFrame(allHistory).setVisible(true);
            return;
        }
        refreshTable();
    });
    return tb;
}

    private JPanel buildActionBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Theme.BG_DEEP);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // Each button uses a painted icon + text for guaranteed rendering
        JButton addBtn     = makeIconButton("add",     "Add Notice",    Theme.ACCENT_GREEN);
        JButton editBtn    = makeIconButton("edit",    "Edit",    Theme.ACCENT_BLUE);
        JButton deleteBtn  = makeIconButton("delete",  "Delete",          Theme.ACCENT_RED);
        JButton prioBtn    = makeIconButton("star",    "Toggle Priority", Theme.ACCENT_GOLD);
        JButton archBtn    = makeIconButton("archive", "Archive/Restore", new Color(0x5a6a8a));
        JButton detailBtn  = makeIconButton("detail",  "View Details",    new Color(0x4a5a8a));
        JButton refreshBtn = makeIconButton("refresh", "Refresh",         new Color(0x3a4a6a));
        JButton exportBtn  = makeIconButton("export",  "Export CSV",      new Color(0x2a5a4a));

        prioBtn.setForeground(Theme.BG_DEEP);

        addBtn.addActionListener(e -> doAdd());
        editBtn.addActionListener(e -> doEdit());
        deleteBtn.addActionListener(e -> doDelete());
        prioBtn.addActionListener(e -> doTogglePriority());
        archBtn.addActionListener(e -> doArchive());
        detailBtn.addActionListener(e -> doViewDetails());
        refreshBtn.addActionListener(e -> {
            notices = FileStorage.loadNotices();
            autoArchiveExpired();
            refreshStats(); refreshTable();
        });
        exportBtn.addActionListener(e -> {
            Notice selected = selectedNotice();
            if (selected != null) {
                ExportUtils.exportToCSV(this, Collections.singletonList(selected));
            } else {
                ExportUtils.exportToCSV(this, notices);
            }
        });

        bar.add(addBtn); bar.add(editBtn); bar.add(deleteBtn);
        bar.add(prioBtn); bar.add(archBtn); bar.add(detailBtn);
        bar.add(refreshBtn); bar.add(exportBtn);
        return bar;
    }

    // Paints a small icon inside the button using Graphics2D — no unicode needed
    private JButton makeIconButton(String iconType, String label, Color bg) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

                // Draw icon
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND,
                                                   BasicStroke.JOIN_ROUND));
                int ix = 10, iy = getHeight() / 2;
                switch (iconType) {
                    case "add":
                        g2.drawLine(ix, iy - 4, ix, iy + 4);
                        g2.drawLine(ix - 4, iy, ix + 4, iy);
                        break;
                    case "edit":
                        g2.drawLine(ix - 1, iy + 4, ix + 4, iy - 3);
                        g2.drawLine(ix + 4, iy - 3, ix + 2, iy - 5);
                        g2.drawLine(ix + 2, iy - 5, ix - 3, iy + 2);
                        g2.drawLine(ix - 3, iy + 2, ix - 1, iy + 4);
                        g2.drawLine(ix - 1, iy + 4, ix - 3, iy + 6);
                        g2.drawLine(ix - 3, iy + 6, ix - 1, iy + 4);
                        g2.drawLine(ix + 2, iy - 5, ix + 4, iy - 3);
                        break;
                    case "delete":
                        g2.drawLine(ix - 3, iy - 3, ix + 3, iy + 3);
                        g2.drawLine(ix + 3, iy - 3, ix - 3, iy + 3);
                        break;
                    case "star":
                        // Draw a filled star using polygon
                        g2.setColor(Theme.BG_DEEP);
                        int[] sx = {ix, ix+2, ix+5, ix+2, ix+3, ix, ix-3, ix-2, ix-5, ix-2};
                        int[] sy = {iy-5, iy-2, iy-2, iy, iy+4, iy+2, iy+4, iy, iy-2, iy-2};
                        g2.fillPolygon(sx, sy, 10);
                        break;
                    case "archive":
                        g2.drawRect(ix - 4, iy - 1, 8, 5);
                        g2.drawLine(ix - 3, iy - 3, ix + 3, iy - 3);
                        g2.drawLine(ix - 1, iy + 1, ix + 1, iy + 1);
                        break;
                    case "detail":
                        g2.drawOval(ix - 4, iy - 4, 8, 8);
                        g2.drawLine(ix, iy, ix, iy + 3);
                        g2.fillOval(ix - 1, iy - 3, 2, 2);
                        break;
                    case "refresh":
                        g2.drawArc(ix - 4, iy - 4, 8, 8, 40, 280);
                        g2.drawLine(ix + 4, iy - 4, ix + 6, iy - 1);
                        g2.drawLine(ix + 4, iy - 4, ix + 2, iy - 6);
                        break;
                    case "export":
                        g2.drawLine(ix, iy - 4, ix, iy + 2);
                        g2.drawLine(ix - 3, iy - 1, ix, iy + 2);
                        g2.drawLine(ix + 3, iy - 1, ix, iy + 2);
                        g2.drawLine(ix - 4, iy + 4, ix + 4, iy + 4);
                        break;
                }
                g2.dispose();

                // Draw text
                FontMetrics fm = getFontMetrics(getFont());
                String text = label;
                int tx = 22;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2 = (Graphics2D) g.create();
                g2.setColor(iconType.equals("star") ? Theme.BG_DEEP : Color.WHITE);
                g2.setFont(getFont());
                g2.drawString(text, tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(Theme.font(Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(
            btn.getFontMetrics(Theme.font(Font.BOLD, 12))
               .stringWidth(label) + 36, 34));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JScrollPane buildTable() {
        String[] cols = {"#", "Title", "Category", "Posted By", "Posted On", "Priority"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c)        { return String.class; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String title = (String) getValueAt(row, 1);
                    String prio  = (String) getValueAt(row, 5);
                    if (title != null && title.startsWith("[Archived]")) {
                        c.setBackground(ThemeManager.isDark()
                            ? new Color(0x2a2a3a) : new Color(0xe0e0ee));
                        c.setForeground(Theme.TEXT_SECONDARY);
                    } else if ("\u2605 YES".equals(prio)) {
                        c.setBackground(Theme.PRIORITY_ROW_BG);
                        c.setForeground(Theme.TEXT_PRIMARY);
                    } else {
                        c.setBackground(row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT);
                        c.setForeground(Theme.TEXT_PRIMARY);
                    }
                } else {
                    c.setBackground(new Color(0x3a86ff55, true));
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                if (c instanceof JLabel)
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        };

        table.setBackground(Theme.BG_PANEL);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0x3a86ff55, true));
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = table.getTableHeader();
        th.setBackground(Theme.BG_HEADER);
        th.setForeground(Theme.TEXT_SECONDARY);
        th.setFont(Theme.font(Font.BOLD, 12));
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(
                        t, v, sel, foc, row, col);
                l.setBackground(Theme.BG_HEADER);
                l.setForeground(Theme.TEXT_SECONDARY);
                l.setFont(Theme.font(Font.BOLD, 12));
                l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return l;
            }
        });

        int[] widths = {40, 280, 130, 110, 180, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            if (i == 0) table.getColumnModel().getColumn(i).setMaxWidth(50);
        }

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) doViewDetails();
            }
        });

        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String val   = v == null ? "" : v.toString();
                String title = (String) t.getValueAt(row, 1);
                boolean isPrio = "\u2605 YES".equals(val);
                boolean isArch = title != null && title.startsWith("[Archived]");

                JLabel lbl = new JLabel(val);
                lbl.setOpaque(true);
                lbl.setFont(Theme.sym(Font.BOLD, 13));
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setForeground(isPrio ? Theme.ACCENT_GOLD : Theme.TEXT_MUTED);

                if (!sel) {
                    if (isArch) {
                        lbl.setBackground(ThemeManager.isDark()
                            ? new Color(0x2a2a3a) : new Color(0xe0e0ee));
                    } else {
                        lbl.setBackground(isPrio
                            ? Theme.PRIORITY_ROW_BG
                            : (row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT));
                    }
                } else {
                    lbl.setBackground(new Color(0x3a86ff55, true));
                }
                return lbl;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Theme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        sp.setBackground(Theme.BG_PANEL);
        sp.getVerticalScrollBar().setBackground(Theme.BG_DEEP);
        sp.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                this.thumbColor = Theme.BG_INPUT;
                this.trackColor = Theme.BG_DEEP;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
        return sp;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        bar.setBackground(Theme.BG_HEADER);
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        bar.add(Theme.label(
            "Double-click a row to view details.  [Archived] notices shown in grey — select and click Archive/Restore to unarchive.",
            11, Theme.TEXT_MUTED));
        return bar;
    }

    private void refreshStats() {
        long total    = notices.stream().filter(n -> !n.isArchived() && !n.isDeleted()).count();
        long priority = notices.stream().filter(n -> !n.isArchived() && !n.isDeleted() && n.isPriority()).count();
        long archived = notices.stream().filter(n -> n.isArchived() && !n.isDeleted()).count();
        statTotal.setText(String.valueOf(total));
        statPriority.setText(String.valueOf(priority));
        statArchived.setText(String.valueOf(archived));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        updateDateFilterOptions();

        String search = searchField != null ? searchField.getText().trim() : "";
        if ("Search title or category...".equals(search)) search = "";
        final String q = search.toLowerCase();

        List<Notice> view;
        switch (currentTab) {
            case 1:
                view = notices.stream()
                    .filter(n -> !n.isArchived() && !n.isDeleted() && n.isPriority())
                    .collect(Collectors.toList());
                break;
            case 2:
                String sel = dateFilterCombo != null
                    ? (String) dateFilterCombo.getSelectedItem() : null;
                view = notices.stream()
                    .filter(n -> !n.isArchived() && !n.isDeleted())
                    .filter(n -> sel == null || "All".equals(sel)
                              || n.getDate().format(DATE_FMT).equals(sel))
                    .collect(Collectors.toList());
                break;
            default:
                view = notices.stream()
                    .filter(n -> !n.isDeleted())
                    .collect(Collectors.toList());
                break;
        }

        if (!q.isEmpty()) {
            view = view.stream()
                .filter(n -> n.getTitle().toLowerCase().contains(q)
                          || n.getCategory().toLowerCase().contains(q))
                .collect(Collectors.toList());
        }

        view.sort((a, b) -> {
            if (a.isArchived() != b.isArchived()) return a.isArchived() ? 1 : -1;
            if (a.isPriority() != b.isPriority()) return a.isPriority() ? -1 : 1;
            return b.getDate().compareTo(a.getDate());
        });

        displayedNotices = view;

        int i = 1;
        for (Notice n : view) {
            String postedOn = n.getPostedAt() != null
                ? n.getPostedAt().format(FMT)
                : n.getDate().format(DATE_FMT);
            tableModel.addRow(new Object[]{
                String.valueOf(i++),
                (n.isArchived() ? "[Archived] " : "") + n.getTitle(),
                n.getCategory(),
                n.getPostedBy(),
                postedOn,
                n.isPriority() ? "\u2605 YES" : "NO"
            });
        }
    }

    private void updateDateFilterOptions() {
        if (dateFilterCombo == null) return;
        updatingCombo = true;
        Object cur = dateFilterCombo.getSelectedItem();
        dateFilterCombo.removeAllItems();
        dateFilterCombo.addItem("All");
        notices.stream()
            .filter(n -> !n.isArchived() && !n.isDeleted())
            .map(n -> n.getDate().format(DATE_FMT))
            .distinct().sorted()
            .forEach(dateFilterCombo::addItem);
        if (cur != null) dateFilterCombo.setSelectedItem(cur);
        updatingCombo = false;
    }

    private Notice selectedNotice() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedNotices.size()) return null;
        return displayedNotices.get(row);
    }

    private void doAdd() {
        AddEditNoticeDialog dlg = new AddEditNoticeDialog(this, null, currentUser);
        dlg.setVisible(true);
        Notice result = dlg.getResult();
        if (result != null) {
            notices.add(result);
            save(); refreshStats(); refreshTable();
            Theme.success(this, "Notice added successfully.");
        }
    }

    private void doEdit() {
        Notice n = selectedNotice();
        if (n == null) { Theme.error(this, "Please select a notice to edit."); return; }
        if (n.isArchived()) { Theme.error(this, "Cannot edit an archived notice. Restore it first."); return; }
        AddEditNoticeDialog dlg = new AddEditNoticeDialog(this, n, currentUser);
        dlg.setVisible(true);
        if (dlg.getResult() != null) {
            save(); refreshStats(); refreshTable();
            Theme.success(this, "Notice updated.");
        }
    }

    private void doDelete() {
        Notice n = selectedNotice();
        if (n == null) { Theme.error(this, "Please select a notice to delete."); return; }
        int conf = JOptionPane.showConfirmDialog(this,
            "Delete notice:\n\"" + n.getTitle() + "\"?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conf == JOptionPane.YES_OPTION) {
            n.setDeleted(true);
            List<Notice> history = FileStorage.loadHistory();
            history.add(n);
            FileStorage.saveHistory(history);
            notices.remove(n);
            save(); refreshStats(); refreshTable();
            Theme.success(this, "Notice deleted and moved to history.");
        }
    }

    private void doTogglePriority() {
        Notice n = selectedNotice();
        if (n == null) { Theme.error(this, "Please select a notice."); return; }
        n.setPriority(!n.isPriority());
        save(); refreshStats(); refreshTable();
    }

    private void doArchive() {
        Notice n = selectedNotice();
        if (n == null) { Theme.error(this, "Please select a notice."); return; }
        n.setArchived(!n.isArchived());
        save(); refreshStats(); refreshTable();
        Theme.success(this, n.isArchived() ? "Notice archived." : "Notice restored successfully.");
    }

    private void doViewDetails() {
        Notice n = selectedNotice();
        if (n == null) { Theme.error(this, "Please select a notice."); return; }
        new NoticeDetailDialog(this, n).setVisible(true);
    }

    private void save() {
        FileStorage.saveNotices(notices);
    }

    private void confirmLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}