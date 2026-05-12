package ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import model.Notice;

public class NoticeDetailDialog extends JDialog {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public NoticeDetailDialog(Window parent, Notice n) {
        super(parent, "Notice Details", ModalityType.APPLICATION_MODAL);
        setSize(520, 420);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_PANEL);
        buildUI(n);
    }

    private void buildUI(Notice n) {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(n.isPriority() ? new Color(0x2a2000) : Theme.BG_HEADER);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)));

        // Title panel with separate star label using sym font
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titlePanel.setBackground(n.isPriority() ? new Color(0x2a2000) : Theme.BG_HEADER);
        if (n.isPriority()) {
            JLabel starLbl = new JLabel("\u2605");
            starLbl.setFont(Theme.sym(Font.BOLD, 18));
            starLbl.setForeground(Theme.ACCENT_GOLD);
            titlePanel.add(starLbl);
        }
        JLabel titleLbl = new JLabel(n.getTitle());
        titleLbl.setFont(Theme.font(Font.BOLD, 16));
        titleLbl.setForeground(n.isPriority() ? Theme.ACCENT_GOLD : Theme.TEXT_PRIMARY);
        titlePanel.add(titleLbl);
        header.add(titlePanel, BorderLayout.CENTER);

        if (n.isPriority()) {
            JLabel pBadge = new JLabel("PRIORITY");
            pBadge.setFont(Theme.font(Font.BOLD, 10));
            pBadge.setForeground(Theme.BG_DEEP);
            pBadge.setBackground(Theme.ACCENT_GOLD);
            pBadge.setOpaque(true);
            pBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            header.add(pBadge, BorderLayout.EAST);
        }

        add(header, BorderLayout.NORTH);

        // Body
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Theme.BG_PANEL);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;

        // Meta row — each chip with visible label and value
        JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        meta.setBackground(Theme.BG_PANEL);
        meta.add(metaChip("Category",  n.getCategory(),         Theme.ACCENT_BLUE));
        meta.add(metaChip("Posted by", n.getPostedBy(),         Theme.ACCENT_GREEN));
        meta.add(metaChip("Event Date",      n.getDate().format(FMT), Theme.ACCENT_BLUE));
        if (n.isArchived()) meta.add(metaChip("Status", "Archived", Theme.ACCENT_RED));

        g.gridy = 0; g.insets = new Insets(0, 0, 14, 0);
        body.add(meta, g);

        // Divider
        g.gridy = 1; g.insets = new Insets(0, 0, 12, 0);
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER_COLOR);
        sep.setBackground(Theme.BORDER_COLOR);
        body.add(sep, g);

        // Description label — made clearly visible
        JLabel descLabel = new JLabel("Description");
        descLabel.setFont(Theme.font(Font.BOLD, 12));
        descLabel.setForeground(Theme.TEXT_PRIMARY);
        descLabel.setOpaque(true);
        descLabel.setBackground(Theme.BG_PANEL);
        g.gridy = 2; g.insets = new Insets(0, 0, 6, 0);
        body.add(descLabel, g);

        // Description text
        JTextArea desc = new JTextArea(n.getDescription());
        desc.setEditable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setBackground(Theme.BG_INPUT);
        desc.setForeground(Theme.TEXT_PRIMARY);
        desc.setFont(Theme.font(Font.PLAIN, 13));
        desc.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(desc);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        scroll.getViewport().setBackground(Theme.BG_INPUT);
        scroll.setPreferredSize(new Dimension(460, 130));

        g.gridy = 3; g.insets = new Insets(0, 0, 0, 0); g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        body.add(scroll, g);

        add(body, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(Theme.BG_HEADER);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        JButton close = Theme.button("Close", Theme.ACCENT_BLUE);
        close.addActionListener(e -> dispose());
        footer.add(close);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel metaChip(String label, String value, Color accent) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        chip.setBackground(new Color(0x1e1e2e));
        chip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        JLabel lbl = new JLabel(label + ":");
        lbl.setFont(Theme.font(Font.PLAIN, 11));
        lbl.setForeground(new Color(0xaaaacc));

        JLabel val = new JLabel(value);
        val.setFont(Theme.font(Font.BOLD, 12));
        val.setForeground(Color.WHITE);

        chip.add(lbl);
        chip.add(val);
        return chip;
    }
}