package ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;
import model.Notice;
import storage.FileStorage;

public class NoticeHistoryFrame extends JFrame {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public NoticeHistoryFrame(List<Notice> notices) {
        setTitle("Notice History");
        setSize(860, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DEEP);
        buildUI(notices);
    }

    private void buildUI(List<Notice> notices) {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));
        JLabel badge = new JLabel("DNB");
        badge.setFont(Theme.font(Font.BOLD, 12));
        badge.setForeground(Theme.BG_DEEP);
        badge.setBackground(Theme.ACCENT_GOLD);
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        JLabel title = Theme.label("Notice History \u2014 All Records", 14, Theme.TEXT_PRIMARY);
        title.setFont(Theme.font(Font.BOLD, 14));
        header.add(badge); header.add(title);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"#", "Title", "Category", "Date", "Priority", "Archived", "Description"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        int i = 1;
        for (Notice n : notices) {
            model.addRow(new Object[]{
                i++,
                n.getTitle(),
                n.getCategory(),
                n.getDate().format(FMT),
                n.isPriority() ? "YES" : "NO",
                n.isArchived() ? "Yes" : "No",
                n.getDescription()
            });
        }

        JTable table = new JTable(model);
        table.setBackground(Theme.BG_PANEL);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setFont(Theme.font(Font.PLAIN, 12));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));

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

        int[] widths = {40, 220, 110, 100, 75, 70, 220};
        for (int j = 0; j < widths.length; j++)
            table.getColumnModel().getColumn(j).setPreferredWidth(widths[j]);

        // Default renderer for all columns
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String prio = (String) t.getValueAt(row, 4);
                    c.setBackground("YES".equals(prio)
                        ? Theme.PRIORITY_ROW_BG
                        : (row % 2 == 0 ? Theme.BG_PANEL : Theme.BG_ROW_ALT));
                    c.setForeground("YES".equals(prio) ? Theme.ACCENT_GOLD : Theme.TEXT_PRIMARY);
                }
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        // Custom renderer for Priority column — single JLabel with star + text, same font
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String prio = v == null ? "" : v.toString();
                boolean isPrio = "YES".equals(prio);

                JLabel lbl = new JLabel();
                lbl.setOpaque(true);
                lbl.setFont(Theme.sym(Font.BOLD, 12));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                if (isPrio) {
                    lbl.setText("\u2605 YES");
                    lbl.setForeground(Theme.ACCENT_GOLD);
                } else {
                    lbl.setText("NO");
                    lbl.setForeground(Theme.TEXT_MUTED);
                }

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

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(Theme.BG_PANEL);
        sp.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        add(sp, BorderLayout.CENTER);

        // Footer with Clear History button
        JLabel footer = Theme.label("  Total records: " + notices.size(), 11, Theme.TEXT_MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 0));

        JButton clearBtn = Theme.button("Clear History", Theme.ACCENT_RED);
        clearBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all history?\nThis cannot be undone.",
                "Clear History",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                FileStorage.saveHistory(new java.util.ArrayList<>());
                JOptionPane.showMessageDialog(this, "History cleared successfully.");
                dispose();
            }
        });

        JPanel footPanel = Theme.panel(Theme.BG_HEADER);
        footPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        footPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        footPanel.add(footer);
        footPanel.add(clearBtn);
        add(footPanel, BorderLayout.SOUTH);
    }
}