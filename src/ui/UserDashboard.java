package ui;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.*;
import model.Notice;
import storage.FileStorage;

public class UserDashboard extends JFrame {

    private static final DateTimeFormatter DATE_FMT   = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter POSTED_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");

    private List<Notice>      notices;
    private List<Notice>      displayedNotices = new java.util.ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable            table;
    private JTextField        searchField;
    private JComboBox<String> categoryCombo;
    private JLabel            emptyLabel;
    private Timer             tickerTimer;
    private JLabel            tickerLabel;
    private int               tickerPos  = 0;
    private String            tickerText = "";
    private final String      currentUser;

    public UserDashboard(String user) {
        this.currentUser = user;
        notices = FileStorage.loadNotices();
        autoArchiveExpired();
        setTitle("Digital Notice Board \u2014 Notice Viewer");
        setSize(980, 650);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { confirmLogout(); }
        });
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DEEP);
        buildUI();
        refreshTable();
        startTicker();

        SwingUtilities.invokeLater(() ->
            ReminderPopup.showIfNeeded(this, notices, currentUser));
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
        setLayout(new BorderLayout());
        add(buildTopBar(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildTicker(),  BorderLayout.SOUTH);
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
        JLabel title = Theme.label("Digital Notice Board", 16, Theme.TEXT_PRIMARY);
        title.setFont(Theme.font(Font.BOLD, 16));
        JLabel roleLabel = new JLabel("USER");
        roleLabel.setFont(Theme.font(Font.BOLD, 10));
        roleLabel.setForeground(Theme.ACCENT_BLUE);
        roleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.ACCENT_BLUE),
            BorderFactory.createEmptyBorder(2, 7, 2, 7)));
        left.add(badge); left.add(title); left.add(roleLabel);

        JPanel right = Theme.panel(Theme.BG_HEADER);
        right.setLayout(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        right.add(Theme.label("\u25CF  " + currentUser, 13, Theme.TEXT_SECONDARY));

        // FIX 1 — Painted theme toggle (sun/moon icon, correct label)
        boolean currentlyDark = ThemeManager.isDark();

        JLabel themeIconLbl = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                if (currentlyDark) {
                    // Dark mode → show SUN (click to go Light)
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
                    // Light mode → show MOON (click to go Dark)
                    g2.setColor(new Color(0x6666cc));
                    g2.fillOval(cx - 7, cy - 7, 14, 14);
                    g2.setColor(Theme.BG_HEADER);
                    g2.fillOval(cx - 3, cy - 9, 12, 12);
                }
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(22, 22); }
        };
        themeIconLbl.setOpaque(false);

        JLabel themeTxtLbl = Theme.label(
            currentlyDark ? "Light Mode" : "Dark Mode",
            12,
            currentlyDark ? Theme.ACCENT_GOLD : new Color(0x6666cc));
        themeTxtLbl.setFont(Theme.font(Font.BOLD, 12));

        JPanel themePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        themePanel.setBackground(new Color(0x2a2a4a));
        themePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                currentlyDark ? new Color(0xccaa00) : new Color(0x6666cc), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        themePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        themePanel.add(themeIconLbl);
        themePanel.add(themeTxtLbl);
        themePanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                boolean nowDark = !ThemeManager.isDark();
                ThemeManager.save(nowDark ? "dark" : "light");
                JOptionPane.showMessageDialog(UserDashboard.this,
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

    private void confirmLogout() {
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            if (tickerTimer != null) tickerTimer.stop();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Theme.BG_DEEP);
        center.add(buildToolbar(),    BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBackground(Theme.BG_DEEP);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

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

        searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(200, 32));
        Theme.styleField(searchField);
        searchField.setText("Search notices...");
        searchField.setForeground(Theme.TEXT_MUTED);
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (searchField.getText().equals("Search notices...")) {
                    searchField.setText(""); searchField.setForeground(Theme.TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (searchField.getText().isEmpty()) {
                    searchField.setText("Search notices..."); searchField.setForeground(Theme.TEXT_MUTED);
                }
            }
        });
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { refreshTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { refreshTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
        });

        String[] cats = {"All Categories", "General", "Exams", "Placements",
                         "Events", "Holidays", "Sports", "Fees", "Other"};
        categoryCombo = new JComboBox<>(cats);
        categoryCombo.setBackground(Theme.BG_INPUT);
        categoryCombo.setForeground(Theme.TEXT_PRIMARY);
        categoryCombo.setFont(Theme.font(Font.PLAIN, 12));
        categoryCombo.setPreferredSize(new Dimension(160, 32));
        categoryCombo.addActionListener(e -> refreshTable());

        JButton detailBtn = Theme.button("View Details", new Color(0x4a5a8a));
        detailBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { Theme.error(this, "Please select a notice."); return; }
            if (row < displayedNotices.size()) {
                Notice n = displayedNotices.get(row);
                n.markReadBy(currentUser);
                FileStorage.saveNotices(notices);
                new NoticeDetailDialog(this, n).setVisible(true);
                refreshTable();
            }
        });

        // Painted star legend — no font rendering issues
        JLabel starLegend = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_GOLD);
                int cx = 8, cy = 10;
                int[] sx = {cx,cx+2,cx+5,cx+2,cx+3,cx,cx-3,cx-2,cx-5,cx-2};
                int[] sy = {cy-6,cy-2,cy-2,cy,cy+5,cy+2,cy+5,cy,cy-2,cy-2};
                g2.fillPolygon(sx, sy, 10);
                g2.setColor(Theme.ACCENT_GOLD);
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.drawString("= Priority", 14, cy + 4);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(95, 20); }
        };
        starLegend.setOpaque(false);

        // Painted dot legend — no font rendering issues
        JLabel dotLegend = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_GREEN);
                g2.fillOval(2, 4, 10, 10);
                g2.setColor(Theme.ACCENT_GREEN);
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.drawString("= Unread", 16, 14);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(90, 20); }
        };
        dotLegend.setOpaque(false);

        toolbar.add(searchIcon);
        toolbar.add(searchField);
        toolbar.add(categoryCombo);
        toolbar.add(detailBtn);
        toolbar.add(starLegend);
        toolbar.add(dotLegend);
        return toolbar;
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BG_DEEP);

        String[] cols = {"", "#", "Title", "Category", "Posted By", "Posted On", "Priority"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String prio = (String) getValueAt(row, 6);
                    c.setBackground("YES".equals(prio)
                        ? Theme.PRIORITY_ROW_BG
                        : (row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT));
                } else {
                    c.setBackground(new Color(0x3a86ff55, true));
                }
                c.setForeground(Theme.TEXT_PRIMARY);
                if (c instanceof JLabel)
                    ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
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

        JTableHeader th = table.getTableHeader();
        th.setBackground(Theme.BG_HEADER);
        th.setForeground(Theme.TEXT_SECONDARY);
        th.setFont(Theme.font(Font.BOLD, 12));
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean s, boolean f, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, row, col);
                l.setBackground(Theme.BG_HEADER);
                l.setForeground(Theme.TEXT_SECONDARY);
                l.setFont(Theme.font(Font.BOLD, 12));
                l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return l;
            }
        });

        int[] widths = {18, 35, 260, 120, 100, 170, 75};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(18);
        table.getColumnModel().getColumn(1).setMaxWidth(40);

        // FIX 2 — Painted green circle for unread dot (no font needed)
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                boolean unread = Boolean.TRUE.equals(v);
                String prio = (String) t.getValueAt(row, 6);
                boolean isPrio = "YES".equals(prio);

                JLabel lbl = new JLabel() {
                    @Override protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (unread) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                                RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(Theme.ACCENT_GREEN);
                            int cx = getWidth() / 2;
                            int cy = getHeight() / 2;
                            g2.fillOval(cx - 4, cy - 4, 8, 8);
                            g2.dispose();
                        }
                    }
                };
                lbl.setOpaque(true);
                if (!sel) {
                    lbl.setBackground(isPrio
                        ? Theme.PRIORITY_ROW_BG
                        : (row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT));
                } else {
                    lbl.setBackground(new Color(0x3a86ff55, true));
                }
                return lbl;
            }
        });

        // Priority column renderer — star painted
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String prio = v == null ? "" : v.toString();
                boolean isPrio = "YES".equals(prio);

                JLabel lbl = new JLabel() {
                    @Override protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                            RenderingHints.VALUE_ANTIALIAS_ON);
                        if (isPrio) {
                            // Draw star
                            g2.setColor(Theme.ACCENT_GOLD);
                            int cx = 10, cy = getHeight() / 2;
                            int[] sx = {cx,cx+2,cx+5,cx+2,cx+3,cx,cx-3,cx-2,cx-5,cx-2};
                            int[] sy = {cy-5,cy-2,cy-2,cy,cy+4,cy+2,cy+4,cy,cy-2,cy-2};
                            g2.fillPolygon(sx, sy, 10);
                            // Draw YES text
                            g2.setFont(Theme.font(Font.BOLD, 12));
                            g2.drawString("YES", 18, cy + 5);
                        } else {
                            g2.setColor(Theme.TEXT_MUTED);
                            g2.setFont(Theme.font(Font.PLAIN, 12));
                            g2.drawString("NO", 8, getHeight() / 2 + 5);
                        }
                        g2.dispose();
                    }
                };
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
                if (!sel) {
                    lbl.setBackground(isPrio
                        ? Theme.PRIORITY_ROW_BG
                        : (row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT));
                } else {
                    lbl.setBackground(new Color(0x3a86ff55, true));
                }
                return lbl;
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedNotices.size()) {
                    Notice n = displayedNotices.get(row);
                    n.markReadBy(currentUser);
                    FileStorage.saveNotices(notices);
                    new NoticeDetailDialog(UserDashboard.this, n).setVisible(true);
                    refreshTable();
                }
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Theme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));

        emptyLabel = new JLabel("No notices found", SwingConstants.CENTER);
        emptyLabel.setFont(Theme.font(Font.BOLD, 14));
        emptyLabel.setForeground(Theme.TEXT_MUTED);
        emptyLabel.setOpaque(true);
        emptyLabel.setBackground(Theme.BG_PANEL);
        emptyLabel.setPreferredSize(new Dimension(0, 40));
        emptyLabel.setVisible(false);

        panel.add(sp,         BorderLayout.CENTER);
        panel.add(emptyLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTicker() {
        JPanel tickerPanel = new JPanel(new BorderLayout());
        tickerPanel.setBackground(new Color(0x1a1a2e));
        tickerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        tickerPanel.setPreferredSize(new Dimension(0, 30));

        // Painted star prefix — no font rendering issues
        JLabel prefixLbl = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_GOLD);
                int cx = 12, cy = getHeight() / 2;
                int[] sx = {cx,cx+2,cx+5,cx+2,cx+3,cx,cx-3,cx-2,cx-5,cx-2};
                int[] sy = {cy-5,cy-2,cy-2,cy,cy+4,cy+2,cy+4,cy,cy-2,cy-2};
                g2.fillPolygon(sx, sy, 10);
                g2.setFont(Theme.font(Font.BOLD, 12));
                g2.drawString(" ANNOUNCEMENTS: ", 20, cy + 5);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(185, 30); }
        };
        prefixLbl.setOpaque(true);
        prefixLbl.setBackground(new Color(0x1a1a2e));

        tickerLabel = new JLabel("");
        tickerLabel.setFont(Theme.font(Font.BOLD, 12));
        tickerLabel.setForeground(Theme.TEXT_PRIMARY);
        tickerLabel.setOpaque(true);
        tickerLabel.setBackground(new Color(0x1a1a2e));

        tickerPanel.add(prefixLbl,   BorderLayout.WEST);
        tickerPanel.add(tickerLabel, BorderLayout.CENTER);
        return tickerPanel;
    }

    private void startTicker() {
        buildTickerText();
        tickerTimer = new Timer(60, e -> {
            if (tickerText.isEmpty()) return;
            tickerPos = (tickerPos + 1) % tickerText.length();
            String display = tickerText.substring(tickerPos)
                           + tickerText.substring(0, tickerPos);
            tickerLabel.setText(display.length() > 90
                ? display.substring(0, 90) : display);
        });
        tickerTimer.start();
    }

    private void buildTickerText() {
        List<Notice> priority = notices.stream()
            .filter(n -> !n.isArchived() && !n.isDeleted() && n.isPriority())
            .collect(Collectors.toList());
        if (priority.isEmpty()) {
            tickerText = "  No priority announcements at this time.        ";
        } else {
            StringBuilder sb = new StringBuilder();
            for (Notice n : priority) {
                sb.append("   >>>   ")
                  .append(n.getTitle())
                  .append("  [")
                  .append(n.getCategory())
                  .append("]        ");
            }
            tickerText = sb.toString();
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        String s = searchField != null ? searchField.getText().trim() : "";
        if ("Search notices...".equals(s)) s = "";
        final String q = s.toLowerCase();

        String selCat = categoryCombo != null
            ? (String) categoryCombo.getSelectedItem() : "All Categories";

        List<Notice> view = notices.stream()
            .filter(n -> !n.isArchived() && !n.isDeleted())
            .filter(n -> q.isEmpty()
                      || n.getTitle().toLowerCase().contains(q)
                      || n.getCategory().toLowerCase().contains(q))
            .filter(n -> "All Categories".equals(selCat)
                      || n.getCategory().equals(selCat))
            .sorted((a, b) -> {
                if (a.isPriority() != b.isPriority()) return a.isPriority() ? -1 : 1;
                return b.getDate().compareTo(a.getDate());
            })
            .collect(Collectors.toList());

        displayedNotices = view;

        if (emptyLabel != null) {
            emptyLabel.setVisible(view.isEmpty());
            emptyLabel.setText(q.isEmpty() && "All Categories".equals(selCat)
                ? "No notices available at this time."
                : "No notices found for your search.");
        }

        int i = 1;
        for (Notice n : view) {
            boolean unread = !n.isReadBy(currentUser);
            String postedOn = n.getPostedAt() != null
                ? n.getPostedAt().format(POSTED_FMT)
                : n.getDate().format(DATE_FMT);
            tableModel.addRow(new Object[]{
                unread,
                String.valueOf(i++),
                n.getTitle(),
                n.getCategory(),
                n.getPostedBy(),
                postedOn,
                n.isPriority() ? "YES" : "NO"
            });
        }
    }
}