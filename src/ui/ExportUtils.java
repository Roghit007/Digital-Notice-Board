package ui;

import model.Notice;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExportUtils {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter POSTED_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void exportToCSV(Component parent, List<Notice> notices) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Notices as CSV");
        chooser.setSelectedFile(new File("notices_export.csv"));

        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), "UTF-8"))) {

            // UTF-8 BOM for Excel compatibility
            pw.print('\uFEFF');

            // Header row
            pw.println("\"#\",\"Title\",\"Category\",\"Posted By\","
                + "\"Posted On\",\"Event Date\",\"Expiry Date\","
                + "\"Priority\",\"Status\",\"Description\"");

            int i = 1;
            for (Notice n : notices) {
                String postedOn = n.getPostedAt() != null
                    ? n.getPostedAt().format(POSTED_FMT) : "";
                String expiry = n.getExpiryDate() != null
                    ? n.getExpiryDate().format(FMT) : "";
                String status = n.isDeleted()  ? "Deleted"
                              : n.isArchived() ? "Archived"
                              : "Active";

                pw.println(
                    i++ + ","
                    + csvWrap(n.getTitle())          + ","
                    + csvWrap(n.getCategory())       + ","
                    + csvWrap(n.getPostedBy())       + ","
                    + csvText(postedOn)               + ","
                    + csvText(n.getDate().format(FMT)) + ","
                    + csvText(expiry)                 + ","
                    + csvWrap(n.isPriority() ? "YES" : "NO") + ","
                    + csvWrap(status)                 + ","
                    + csvWrap(n.getDescription())
                );
            }

            JOptionPane.showMessageDialog(parent,
                "Exported " + (i - 1) + " notices to:\n" + file.getAbsolutePath(),
                "Export Successful", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent,
                "Export failed: " + e.getMessage(),
                "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String csvText(String val) {
        if (val == null || val.isEmpty()) return "\"\"";
        return csvWrap("'" + val);
    }

    private static String csvWrap(String val) {
        if (val == null) return "\"\"";
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }
}