import exception.DataFileException;
import gui.MainFrame;
import gui.Theme;
import service.BudgetAdvisor;
import service.EventManager;
import storage.FileHandler;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;

/** Program entry point: loads the .txt data through the backend, then opens the Swing GUI. */
public class Main {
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
                new MainFrame(manager, new BudgetAdvisor(manager), new File(dir).getAbsolutePath())
                        .setVisible(true);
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
