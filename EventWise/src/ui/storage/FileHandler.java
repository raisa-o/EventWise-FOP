package ui.storage;

import ui.exception.DataFileException;
import ui.model.*;
import java.io.*;

/** All .txt file reading/writing. Uses plain arrays only (no Collections). */
public class FileHandler {
    private final String dir;

    public FileHandler(String dir) {
        this.dir = dir;
    }

    private String path(String file) { return dir + File.separator + file; }

    // ---------- first-run setup ----------
    public void ensureFiles() throws DataFileException {
        File d = new File(dir);
        if (!d.exists() && !d.mkdirs())
            throw new DataFileException("Cannot create data folder: " + dir);

        if (!new File(path("events.txt")).exists())
            writeLines("events.txt", new String[0], 0);
        if (!new File(path("entries.txt")).exists())
            writeLines("entries.txt", new String[0], 0);
        if (!new File(path("categories.txt")).exists()) {
            String[] defaults = {
                "EXPENSE|Food|35", "EXPENSE|Venue|25", "EXPENSE|Decorations|10",
                "EXPENSE|Marketing|10", "EXPENSE|Equipment|10", "EXPENSE|Transport|5",
                "EXPENSE|Other|5", "INCOME|Sponsorship|0", "INCOME|Ticket Sales|0",
                "INCOME|Other|0"
            };
            writeLines("categories.txt", defaults, defaults.length);
        }
    }

    // ---------- low-level helpers ----------
    /** Reads non-blank lines into an exact-size array. */
    private String[] readLines(String file) throws DataFileException {
        String[] lines = new String[16];
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(path(file)))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().length() == 0) continue;
                if (count == lines.length) {
                    String[] bigger = new String[lines.length * 2];
                    for (int i = 0; i < count; i++) bigger[i] = lines[i];
                    lines = bigger;
                }
                lines[count++] = line;
            }
        } catch (IOException e) {
            throw new DataFileException("Cannot read " + file + ": " + e.getMessage());
        }
        String[] exact = new String[count];
        for (int i = 0; i < count; i++) exact[i] = lines[i];
        return exact;
    }

    private void writeLines(String file, String[] lines, int count) throws DataFileException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path(file)))) {
            for (int i = 0; i < count; i++) pw.println(lines[i]);
        } catch (IOException e) {
            throw new DataFileException("Cannot write " + file + ": " + e.getMessage());
        }
    }

    private String[] split(String line, int expected, String file, int lineNo)
            throws DataFileException {
        String[] p = line.split("\\|", -1);
        if (p.length != expected)
            throw new DataFileException(file + " line " + lineNo + ": expected "
                    + expected + " fields but found " + p.length);
        return p;
    }

    // ---------- load ----------
    public Category[] loadCategories() throws DataFileException {
        String[] lines = readLines("categories.txt");
        Category[] result = new Category[lines.length];
        for (int i = 0; i < lines.length; i++) {
            String[] p = split(lines[i], 3, "categories.txt", i + 1);
            if (!p[0].equals("INCOME") && !p[0].equals("EXPENSE"))
                throw new DataFileException("categories.txt line " + (i + 1) + ": unknown type '" + p[0] + "'");
            try {
                result[i] = new Category(p[0], p[1], Double.parseDouble(p[2]));
            } catch (NumberFormatException e) {
                throw new DataFileException("categories.txt line " + (i + 1) + ": bad number");
            }
        }
        return result;
    }

    public Event[] loadEvents() throws DataFileException {
        String[] lines = readLines("events.txt");
        Event[] result = new Event[lines.length];
        for (int i = 0; i < lines.length; i++) {
            String[] p = split(lines[i], 4, "events.txt", i + 1);
            try {
                result[i] = new Event(Integer.parseInt(p[0]), p[1], p[2], Double.parseDouble(p[3]));
            } catch (NumberFormatException e) {
                throw new DataFileException("events.txt line " + (i + 1) + ": bad number");
            }
        }
        return result;
    }

    public BudgetEntry[] loadEntries() throws DataFileException {
        String[] lines = readLines("entries.txt");
        BudgetEntry[] result = new BudgetEntry[lines.length];
        for (int i = 0; i < lines.length; i++) {
            String[] p = split(lines[i], 7, "entries.txt", i + 1);
            try {
                int id = Integer.parseInt(p[1]);
                int eventId = Integer.parseInt(p[2]);
                double amount = Double.parseDouble(p[5]);
                if (p[0].equals("INCOME"))
                    result[i] = new Income(id, eventId, p[3], p[4], amount, p[6]);
                else if (p[0].equals("EXPENSE"))
                    result[i] = new Expense(id, eventId, p[3], p[4], amount, p[6]);
                else
                    throw new DataFileException("entries.txt line " + (i + 1) + ": unknown type '" + p[0] + "'");
            } catch (NumberFormatException e) {
                throw new DataFileException("entries.txt line " + (i + 1) + ": bad number");
            }
        }
        return result;
    }

    // ---------- save ----------
    public void saveEvents(Event[] events, int count) throws DataFileException {
        String[] lines = new String[count];
        for (int i = 0; i < count; i++) lines[i] = events[i].toFileLine();
        writeLines("events.txt", lines, count);
    }

    public void saveEntries(BudgetEntry[] entries, int count) throws DataFileException {
        String[] lines = new String[count];
        for (int i = 0; i < count; i++) lines[i] = entries[i].toFileLine();
        writeLines("entries.txt", lines, count);
    }
}
