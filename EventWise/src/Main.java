import arrays.EventManager;
import gui.MainFrame;
import java.io.File;
import java.io.IOException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import model.Event;
import storage.FileHandler;

/** Entry point: loads the saved events, then opens the GUI. */
public class Main {

    private static final String DATA_FILE = "events.txt";

    // Message shown to the user if some saved lines could not be read
    private static String loadWarning = null;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // fall back to the default look and feel
        }

        File dataDir = findDataDir();
        File dataFile = new File(dataDir, DATA_FILE);
        String dataPath = dataFile.getPath();

        EventManager manager = new EventManager();
        FileHandler fileHandler = new FileHandler(dataPath);
        loadData(manager, fileHandler, dataFile);

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(manager, fileHandler);
            frame.setVisible(true);
            if (loadWarning != null) {
                gui.Theme.showError(frame, "Some saved data could not be read", loadWarning);
            }
        });
    }

    // Finds the data/ folder (creates it on first run)
    private static File findDataDir() {
        File local = new File("data");
        if (local.isDirectory()) {
            return local;
        }
        File up = new File("../data");
        if (up.isDirectory()) {
            return up;
        }
        // first run: create data/ in the working directory
        local.mkdirs();
        return local;
    }

    // Loads the saved events; falls back to line-by-line recovery if loading fails
    private static void loadData(EventManager manager, FileHandler fileHandler, File dataFile) {
        Event[] loaded = new Event[100];
        int count;
        try {
            count = fileHandler.loadEvents(loaded, 0);
        } catch (IOException | RuntimeException e) {
            // corrupted line or more than 100 events: recover instead of opening empty
            System.err.println("Warning: could not load " + dataFile.getName()
                    + " normally (" + e.getMessage() + "). Recovering line by line...");
            recoverLineByLine(manager, dataFile);
            return;
        }
        try {
            for (int i = 0; i < count; i++) {
                manager.addExistingEvent(loaded[i]);
            }
        } catch (arrays.InvalidInputException e) {
            System.err.println("Could not load data: " + e.getMessage());
        }
    }

    // Reads the file line by line, skipping corrupted lines
    private static void recoverLineByLine(EventManager manager, File dataFile) {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.FileReader(dataFile))) {
            String line;
            int skipped = 0;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length == 0) {
                    // a line of only commas
                    skipped++;
                    continue;
                }
                try {
                    if ("EVENT".equals(parts[0].trim()) && parts.length >= 5) {
                        manager.addExistingEvent(new model.Event(
                                parts[1].trim(), parts[2].trim(),
                                Double.parseDouble(parts[3].trim()), parts[4].trim()));
                    } else if (("INCOME".equals(parts[0].trim())
                            || "EXPENSE".equals(parts[0].trim())) && parts.length >= 6) {
                        model.Event target = null;
                        model.Event[] all = manager.getAllEvents();
                        for (int i = 0; i < all.length; i++) {
                            if (all[i].getEventId().equals(parts[1].trim())) {
                                target = all[i];
                                break;
                            }
                        }
                        if (target != null) {
                            model.Transaction t = "INCOME".equals(parts[0].trim())
                                    ? new model.Income(parts[1].trim(), parts[2].trim(),
                                            Double.parseDouble(parts[3].trim()),
                                            parts[4].trim(), parts[5].trim())
                                    : new model.Expense(parts[1].trim(), parts[2].trim(),
                                            Double.parseDouble(parts[3].trim()),
                                            parts[4].trim(), parts[5].trim());
                            target.addTransaction(t);
                        }
                    }
                } catch (RuntimeException | arrays.InvalidInputException skip) {
                    System.err.println("Warning: skipped corrupted line: " + line);
                    skipped++;
                }
            }
            if (skipped > 0) {
                loadWarning = skipped + (skipped == 1 ? " line" : " lines") + " in "
                        + dataFile.getName() + " could not be read and were skipped."
                        + " Everything else was loaded.";
            }
        } catch (java.io.IOException e) {
            System.err.println("Recovery failed: " + e.getMessage());
            loadWarning = "EventWise could not read " + dataFile.getName() + " (" + e.getMessage()
                    + "). Close the app without making changes and check the file,"
                    + " or the next save will replace it.";
        }
    }
}
