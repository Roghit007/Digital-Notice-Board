package ui;

import java.io.*;
import java.util.Properties;

public class ThemeManager {

    private static final String PREFS_FILE = "data/theme.properties";
    private static boolean dark = true;

    static { load(); }

    public static boolean isDark() { return dark; }

    public static void load() {
        File f = new File(PREFS_FILE);
        if (!f.exists()) { dark = true; return; }
        try (FileInputStream fis = new FileInputStream(f)) {
            Properties p = new Properties();
            p.load(fis);
            dark = !"light".equalsIgnoreCase(p.getProperty("theme", "dark"));
        } catch (IOException e) { dark = true; }
    }

    public static void save(String theme) {
        dark = "dark".equalsIgnoreCase(theme);
        new File("data").mkdirs();
        Properties p = new Properties();
        p.setProperty("theme", theme);
        try (FileOutputStream fos = new FileOutputStream(PREFS_FILE)) {
            p.store(fos, "DNB Theme");
        } catch (IOException e) { e.printStackTrace(); }
    }
}