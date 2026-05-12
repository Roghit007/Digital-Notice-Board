package storage;

import java.io.*;
import java.util.*;
import model.Notice;

public class FileStorage {

    private static final String DATA_DIR     = "data";
    private static final String NOTICES_FILE = "data/notices.dat";
    private static final String HISTORY_FILE = "data/history.dat";

    @SuppressWarnings("unchecked")
    public static List<Notice> loadNotices() {
        File file = new File(NOTICES_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Notice>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Could not load notices: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveNotices(List<Notice> notices) {
        new File(DATA_DIR).mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(NOTICES_FILE))) {
            oos.writeObject(notices);
        } catch (IOException e) {
            System.err.println("Could not save notices: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Notice> loadHistory() {
        File file = new File(HISTORY_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<Notice>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Could not load history: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveHistory(List<Notice> history) {
        new File(DATA_DIR).mkdirs();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HISTORY_FILE))) {
            oos.writeObject(history);
        } catch (IOException e) {
            System.err.println("Could not save history: " + e.getMessage());
        }
    }
}