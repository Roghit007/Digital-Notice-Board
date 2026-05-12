package ui;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import model.Notice;

public class AddEditNoticeDialog extends JDialog {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final int MAX_DESC = 500;

    private JTextField        titleField;
    private JTextArea         descArea;
    private JComboBox<String> categoryCombo;
    private JTextField        dateField;
    private JTextField        expiryField;
    private JCheckBox         priorityCheck;
    private JLabel            charCountLabel;
    private Notice            result = null;
    private final String      currentUser;

    public AddEditNoticeDialog(Window parent, Notice existing, String currentUser) {
        super(parent, existing == null ? "Add Notice" : "Edit Notice",
              ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        setSize(500, 580);
        setLocationRelativeTo(parent);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_PANEL);
        buildUI(existing);
    }

    private void buildUI(Notice existing) {
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        header.setBackground(Theme.BG_HEADER);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_COLOR));
        JLabel titleLbl = Theme.label(
            existing == null ? "Add New Notice" : "Edit Notice", 14, Theme.TEXT_PRIMARY);
        titleLbl.setFont(Theme.font(Font.BOLD, 14));
        header.add(titleLbl);
        add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(4, 0, 4, 0);

        // Title
        g.gridx = 0; g.gridy = 0;
        form.add(Theme.label("Title *", 12, Theme.TEXT_SECONDARY), g);
        g.gridy = 1;
        titleField = new JTextField(existing != null ? existing.getTitle() : "");
        titleField.setBackground(Theme.BG_INPUT);
        titleField.setForeground(Theme.TEXT_PRIMARY);
        titleField.setCaretColor(Theme.TEXT_PRIMARY);
        titleField.setFont(Theme.font(Font.PLAIN, 13));
        titleField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        form.add(titleField, g);

        // Category
        g.gridy = 2;
        form.add(Theme.label("Category *", 12, Theme.TEXT_SECONDARY), g);
        g.gridy = 3;
        String[] cats = {"General", "Exams", "Placements", "Events",
                         "Holidays", "Sports", "Fees", "Other"};
        categoryCombo = new JComboBox<>(cats);
        categoryCombo.setBackground(Theme.BG_INPUT);
        categoryCombo.setForeground(Theme.TEXT_PRIMARY);
        categoryCombo.setFont(Theme.font(Font.PLAIN, 13));
        if (existing != null) categoryCombo.setSelectedItem(existing.getCategory());
        form.add(categoryCombo, g);

        // Event Date
        g.gridy = 4;
        form.add(Theme.label("Event Date (dd-MM-yyyy) *", 12, Theme.TEXT_SECONDARY), g);
        g.gridy = 5;
        dateField = new JTextField(existing != null
            ? existing.getDate().format(FMT)
            : LocalDate.now().format(FMT));
        dateField.setBackground(Theme.BG_INPUT);
        dateField.setForeground(Theme.TEXT_PRIMARY);
        dateField.setCaretColor(Theme.TEXT_PRIMARY);
        dateField.setFont(Theme.font(Font.PLAIN, 13));
        dateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        form.add(dateField, g);

        // Expiry Date
        g.gridy = 6;
        form.add(Theme.label("Expiry Date (dd-MM-yyyy) — optional, auto-archives after this date",
            11, Theme.TEXT_MUTED), g);
        g.gridy = 7;
        expiryField = new JTextField(
            existing != null && existing.getExpiryDate() != null
                ? existing.getExpiryDate().format(FMT) : "");
        expiryField.setBackground(Theme.BG_INPUT);
        expiryField.setForeground(Theme.TEXT_PRIMARY);
        expiryField.setCaretColor(Theme.TEXT_PRIMARY);
        expiryField.setFont(Theme.font(Font.PLAIN, 13));
        expiryField.setToolTipText("Leave blank for no expiry");
        expiryField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        form.add(expiryField, g);

        // Description header with char counter
        g.gridy = 8;
        JPanel descHeader = new JPanel(new BorderLayout());
        descHeader.setBackground(Theme.BG_PANEL);
        descHeader.add(Theme.label("Description *", 12, Theme.TEXT_SECONDARY), BorderLayout.WEST);
        charCountLabel = new JLabel("0 / " + MAX_DESC);
        charCountLabel.setFont(Theme.font(Font.PLAIN, 11));
        charCountLabel.setForeground(Theme.TEXT_MUTED);
        descHeader.add(charCountLabel, BorderLayout.EAST);
        form.add(descHeader, g);

        // Description text area — FIXED: explicit colors + caret + bigger size
        g.gridy = 9; g.weighty = 1; g.fill = GridBagConstraints.BOTH;
        descArea = new JTextArea(existing != null ? existing.getDescription() : "");
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBackground(Theme.BG_INPUT);
        descArea.setForeground(Theme.TEXT_PRIMARY);
        descArea.setCaretColor(Theme.TEXT_PRIMARY);
        descArea.setSelectionColor(new Color(0x3a86ff));
        descArea.setSelectedTextColor(Color.WHITE);
        descArea.setFont(Theme.font(Font.PLAIN, 13));
        descArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        // Character counter listener
        descArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { updateCharCount(); }
            public void removeUpdate(DocumentEvent e)  { updateCharCount(); }
            public void changedUpdate(DocumentEvent e) { updateCharCount(); }
        });
        updateCharCount();

        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        descScroll.getViewport().setBackground(Theme.BG_INPUT);
        descScroll.setPreferredSize(new Dimension(440, 110));
        descScroll.setMinimumSize(new Dimension(440, 110));
        form.add(descScroll, g);

        // Priority checkbox
        g.gridy = 10; g.weighty = 0; g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(8, 0, 4, 0);
        priorityCheck = new JCheckBox("Mark as Priority Notice");
        priorityCheck.setBackground(Theme.BG_PANEL);
        priorityCheck.setForeground(Theme.ACCENT_GOLD);
        priorityCheck.setFont(Theme.font(Font.BOLD, 12));
        priorityCheck.setFocusPainted(false);
        if (existing != null) priorityCheck.setSelected(existing.isPriority());
        form.add(priorityCheck, g);

        add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(Theme.BG_HEADER);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_COLOR));
        JButton cancel = Theme.button("Cancel", new Color(0x3a3a5a));
        JButton save   = Theme.button(existing == null ? "Add Notice" : "Save Changes",
                                      Theme.ACCENT_GREEN);
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> doSave(existing));
        footer.add(cancel);
        footer.add(save);
        add(footer, BorderLayout.SOUTH);
    }

    private void updateCharCount() {
        int len = descArea.getText().length();
        charCountLabel.setText(len + " / " + MAX_DESC);
        if (len > MAX_DESC) {
            charCountLabel.setForeground(Theme.ACCENT_RED);
        } else if (len > MAX_DESC * 0.8) {
            charCountLabel.setForeground(Theme.ACCENT_GOLD);
        } else {
            charCountLabel.setForeground(Theme.TEXT_MUTED);
        }
    }

    private void doSave(Notice existing) {
        String t    = titleField.getText().trim();
        String desc = descArea.getText().trim();
        String cat  = (String) categoryCombo.getSelectedItem();
        String ds   = dateField.getText().trim();
        String exp  = expiryField.getText().trim();

        if (t.isEmpty() || desc.isEmpty() || ds.isEmpty()) {
            Theme.error(this, "Title, Date and Description are required.");
            return;
        }
        if (desc.length() > MAX_DESC) {
            Theme.error(this, "Description exceeds " + MAX_DESC + " characters.");
            return;
        }

        LocalDate date;
        try { date = LocalDate.parse(ds, FMT); }
        catch (DateTimeParseException ex) {
            Theme.error(this, "Invalid date format. Use dd-MM-yyyy.");
            return;
        }

        LocalDate expiry = null;
        if (!exp.isEmpty()) {
            try { expiry = LocalDate.parse(exp, FMT); }
            catch (DateTimeParseException ex) {
                Theme.error(this, "Invalid expiry date format. Use dd-MM-yyyy.");
                return;
            }
            if (expiry.isBefore(LocalDate.now())) {
                Theme.error(this, "Expiry date cannot be in the past.");
                return;
            }
        }

        if (existing != null) {
            existing.setTitle(t);
            existing.setDescription(desc);
            existing.setCategory(cat);
            existing.setDate(date);
            existing.setPriority(priorityCheck.isSelected());
            existing.setExpiryDate(expiry);
            result = existing;
        } else {
            result = new Notice(t, desc, cat, currentUser, date,
                                priorityCheck.isSelected());
            result.setExpiryDate(expiry);
        }
        dispose();
    }

    public Notice getResult() { return result; }
}