package ui;

import ui.exception.DataFileException;
import ui.gui.MainFrame;
import ui.gui.Theme;
import ui.service.BudgetAdvisor;
import ui.service.EventManager;
import ui.storage.FileHandler;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;

/**
 * Launcher for the EventWise Swing dashboard. Kept as a facade so the
 * entry point in Main.java does not depend on GUI internals.
 */
public class EventWiseUI {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // fall back to the default look and feel
        }
        final String dir = findDataDir();
        SwingUtilities.invokeLater(() -> {
            try {
                EventManager manager = new EventManager(new FileHandler(dir));
                new MainFrame(manager, new BudgetAdvisor(manager)).setVisible(true);
            } catch (DataFileException ex) {
                Theme.showError(null, ex);
                System.exit(1);
            }
        });
    }

    /** Uses ./data, or ../data if the program was started from inside src/. */
    private static String findDataDir() {
        if (new File("data").isDirectory()) return "data";
        if (new File("../data").isDirectory()) return "../data";
        return "data";
    }
}
