package com.placementtracker.storage;

import com.placementtracker.model.Company;
import com.placementtracker.model.MockTest;
import com.placementtracker.model.Task;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Java File I/O storage. Each entity type is saved in a tab-separated text file
 * inside the "data" folder (no database needed).
 */
public class FileStorage {
    private static final Path DIR = Paths.get("data");
    private static final String TASKS_FILE = "tasks.txt";
    private static final String COMPANIES_FILE = "companies.txt";
    private static final String MOCKS_FILE = "mocktests.txt";

    // ---------- Tasks ----------
    public static List<Task> loadTasks() {
        List<Task> list = new ArrayList<>();
        for (String[] r : read(TASKS_FILE)) {
            if (r.length < 5) continue;
            try {
                list.add(new Task(r[0], r[1], LocalDate.parse(r[2]), r[3], r[4]));
            } catch (DateTimeParseException ignored) { }
        }
        return list;
    }

    public static void saveTasks(List<Task> tasks) {
        List<String[]> rows = new ArrayList<>();
        for (Task t : tasks) {
            rows.add(new String[]{t.getCategory(), t.getTitle(), t.getDueDate().toString(), t.getStatus(), t.getNotes()});
        }
        write(TASKS_FILE, rows);
    }

    // ---------- Companies ----------
    public static List<Company> loadCompanies() {
        List<Company> list = new ArrayList<>();
        for (String[] r : read(COMPANIES_FILE)) {
            if (r.length < 6) continue;
            try {
                list.add(new Company(r[0], r[1], r[2], LocalDate.parse(r[3]), r[4], r[5]));
            } catch (DateTimeParseException ignored) { }
        }
        return list;
    }

    public static void saveCompanies(List<Company> companies) {
        List<String[]> rows = new ArrayList<>();
        for (Company c : companies) {
            rows.add(new String[]{c.getName(), c.getRole(), c.getPackageLpa(), c.getDriveDate().toString(), c.getStatus(), c.getNotes()});
        }
        write(COMPANIES_FILE, rows);
    }

    // ---------- Mock tests ----------
    public static List<MockTest> loadMockTests() {
        List<MockTest> list = new ArrayList<>();
        for (String[] r : read(MOCKS_FILE)) {
            if (r.length < 5) continue;
            try {
                list.add(new MockTest(r[0], r[1], LocalDate.parse(r[2]),
                        Double.parseDouble(r[3]), Double.parseDouble(r[4])));
            } catch (DateTimeParseException | NumberFormatException ignored) { }
        }
        return list;
    }

    public static void saveMockTests(List<MockTest> tests) {
        List<String[]> rows = new ArrayList<>();
        for (MockTest m : tests) {
            rows.add(new String[]{m.getName(), m.getType(), m.getDate().toString(),
                    String.valueOf(m.getScore()), String.valueOf(m.getMaxScore())});
        }
        write(MOCKS_FILE, rows);
    }

    // ---------- Low-level helpers ----------
    private static List<String[]> read(String fileName) {
        List<String[]> rows = new ArrayList<>();
        Path file = DIR.resolve(fileName);
        if (!Files.exists(file)) return rows;
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\t", -1);
                for (int i = 0; i < parts.length; i++) parts[i] = unescape(parts[i]);
                rows.add(parts);
            }
        } catch (IOException e) {
            System.err.println("Could not read " + fileName + ": " + e.getMessage());
        }
        return rows;
    }

    private static void write(String fileName, List<String[]> rows) {
        try {
            Files.createDirectories(DIR);
            try (BufferedWriter bw = Files.newBufferedWriter(DIR.resolve(fileName), StandardCharsets.UTF_8)) {
                for (String[] row : rows) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < row.length; i++) {
                        if (i > 0) sb.append('\t');
                        sb.append(escape(row[i]));
                    }
                    bw.write(sb.toString());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Could not write " + fileName + ": " + e.getMessage());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                if (n == 't') sb.append('\t');
                else if (n == 'n') sb.append('\n');
                else sb.append(n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
