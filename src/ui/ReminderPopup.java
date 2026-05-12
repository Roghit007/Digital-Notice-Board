package ui;

import model.Notice;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class ReminderPopup extends JDialog {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void showIfNeeded(Window parent,
                                    List<Notice> notices,
                                    String currentUser) {
        List<Notice> unreadPriority = notices.stream()
            .filter(n -> !n.isArchived() && !n.isDeleted())
            .filter(n -> n.isPriority() && !n.isReadBy(currentUser))
            .collect(Collectors.toList());

        if (!unreadPriority.isEmpty()) {
            new ReminderPopup(parent, unreadPriority).setVisible(true);
        }
    }

    private ReminderPopup(Window parent, List<Notice> unread) {
        super(parent, "Unread Priority Notices", ModalityType.APPLICATION_MODAL);
        setSize(480, 380);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_PANEL);
        buildUI(unread);
    }

    private void buildUI(List<Notice> unread) {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        header.setBackground(new Color(0x2a2000));
        header.setBorder(BorderFactory.createMatteBorder(
            0, 0, 1, 0, Theme.BORDER_COLOR));

        JLabel starLbl = new JLabel("\u2605");
        starLbl.setFont(Theme.sym(Font.BOLD, 18));
        starLbl.setForeground(Theme.ACCENT_GOLD);

        JLabel titleLbl = Theme.label(
            "You have " + unread.size()
            + " unread priority notice" + (unread.size() > 1 ? "s" : ""),
            14, Theme.ACCENT_GOLD);
        titleLbl.setFont(Theme.font(Font.BOLD, 14));

        header.add(starLbl);
        header.add(titleLbl);
        add(header, BorderLayout.NORTH);

        // List of unread notices
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Theme.BG_PANEL);
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        DateTimeFormatter fmt = FMT;
        for (Notice n : unread) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(Theme.BG_HEADER);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_GOLD, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

            JLabel noticeTitle = new JLabel("\u2605  " + n.getTitle());
            noticeTitle.setFont(Theme.sym(Font.BOLD, 13));
            noticeTitle.setForeground(Theme.ACCENT_GOLD);

            JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
            meta.setBackground(Theme.BG_HEADER);

            JLabel catLbl = Theme.label(n.getCategory(), 11, Theme.ACCENT_BLUE);
            JLabel dateLbl = Theme.label(
                "Event: " + n.getDate().format(fmt), 11, Theme.TEXT_SECONDARY);

            meta.add(catLbl);
            meta.add(Theme.label("|", 11, Theme.TEXT_MUTED));
            meta.add(dateLbl);

            if (n.getExpiryDate() != null) {
                JLabel expLbl = Theme.label(
                    "Expires: " + n.getExpiryDate().format(fmt),
                    11, Theme.ACCENT_RED);
                meta.add(Theme.label("|", 11, Theme.TEXT_MUTED));
                meta.add(expLbl);
            }

            card.add(noticeTitle, BorderLayout.NORTH);
            card.add(meta,        BorderLayout.CENTER);

            listPanel.add(card);
            listPanel.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.getViewport().setBackground(Theme.BG_PANEL);
        scroll.setBorder(BorderFactory.createMatteBorder(
            0, 0, 1, 0, Theme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(Theme.BG_HEADER);
        footer.setBorder(BorderFactory.createMatteBorder(
            1, 0, 0, 0, Theme.BORDER_COLOR));

        JLabel hint = Theme.label(
            "Open each notice to mark it as read.", 11, Theme.TEXT_MUTED);
        JButton closeBtn = Theme.button("OK, Got It", Theme.ACCENT_GOLD);
        closeBtn.setForeground(Theme.BG_DEEP);
        closeBtn.addActionListener(e -> dispose());

        footer.add(hint);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }
}